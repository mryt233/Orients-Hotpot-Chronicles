// mryt233 改：0.4.2-beta 适配 26.1。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.ClothApronItem;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.Config;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.PrepRackDisplay;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.PrepRackDisplay.Hanger;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.PrepRackDisplay.Point;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPot;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.PrepRackBlock;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.PrepRackBlockEntity;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.PrepRackGeometry;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.RackRuleDef;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.RackRuleDef.Layout;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.RackRules;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.TableDecor;
import cn.blockforge.orient.framework.client.BakedQuadRemap;
import cn.blockforge.orient.framework.client.FrameBlockEntityRenderer;
import cn.blockforge.orient.framework.client.RenderFrame;
import cn.blockforge.orient.framework.client.mixin.ItemStackRenderStateAccessor;
import cn.blockforge.orient.framework.client.mixin.LayerRenderStateAccessor;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** mryt233 改：提取阶段测量真实物品层并冻结布局，提交阶段不访问世界。 */
public final class PrepRackRenderer extends FrameBlockEntityRenderer<PrepRackBlockEntity> {
    private static final int QUAD_LIMIT = 2048;
    private static final int LAYER_LIMIT = 128, CACHE_LIMIT = 256;
    private final Map<List<Object>, Bounds> geometry = new LinkedHashMap<>(16, .75F, true);
    private long atlasGeneration = -1;

    /** 只保存有界的模型身份；绝不把物品数量或完整组件栈用作键。 */
    private static final class MeasuredItem extends ItemStackRenderState {
        final List<Object> identity = new ArrayList<>(8);
        boolean tooLarge;
        @Override public void appendModelIdentityElement(Object element) {
            if (identity.size() < 32 && element != null) identity.add(element);
            else tooLarge = true;
        }
    }
    private static final Bounds CUSTOM = new Bounds(.5,.5,.5,1.15,1.15,1.15,null,false);
    private static final Bounds BALL = new Bounds(.5,.5,.5,FoodBallRenderer.DIAMETER,FoodBallRenderer.DIAMETER,
        FoodBallRenderer.DIAMETER,null,false);
    private static final Bounds ICON = new Bounds(.5,.5,.5,1,1,.09,null,false);

    public PrepRackRenderer(BlockEntityRendererProvider.Context ctx) { }

    @Override
    protected void extractFrame(PrepRackBlockEntity be, float tickDelta, PoseStack pose, RenderFrame frame,
                                int light, int overlay) {
        if (be.isRemoved() || be.getLevel()==null || !(be.getBlockState().getBlock() instanceof PrepRackBlock rack)) return;
        long generation = BakedQuadRemap.spriteGeneration();
        if (generation != atlasGeneration) { geometry.clear(); atlasGeneration = generation; }
        var state = be.getBlockState();
        double lift = TableDecor.liftOf(be.getLevel(),be.getBlockPos(),state);
        var kind = rack.kind();
        var mount = state.getValue(PrepRackBlock.MOUNT);
        pose.pushPose();
        try {
            pose.translate(.5,lift,.5);
            pose.mulPose(Axis.YN.rotationDegrees(state.getValue(PrepRackBlock.FACING).toYRot()));
            for (int i=0;i<kind.slots();i++) {
                ItemStack stack=be.itemAt(i);
                if (!stack.isEmpty()) renderSlot(be,kind,mount,i,stack,pose,frame,light);
            }
        } finally { pose.popPose(); }
    }

    private void renderSlot(PrepRackBlockEntity be, PrepRackBlock.Kind kind, PrepRackBlock.Mount mount,
                                   int slot, ItemStack stack, PoseStack pose, RenderFrame frame, int light) {
        var cell = PrepRackGeometry.cell(kind,mount,slot);
        var patch = RackRules.profile(be.getLevel(),stack,kind);
        Layout layout = RackRules.clientReady() ? RackRules.layout(kind,stack,patch) : Layout.SINGLE;
        // mryt233 改：每槽只解析一次；测量与所有展示副本使用同一个渲染状态。
        MeasuredItem item = new MeasuredItem();
        try {
            Minecraft.getInstance().getItemModelResolver().updateForTopItem(item,stack,ItemDisplayContext.NONE,be.getLevel(),null,0);
        } catch (RuntimeException | StackOverflowError failure) {
            item = new MeasuredItem(); // mryt233 改：损坏模型退回有界代理，不提交半成品状态。
        }
        boolean ball = FoodBallRenderer.isBall(stack);
        int layerKind = ball ? 2 : inspectLayers(item);
        boolean special = layerKind==1;
        boolean trusted = BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace().equals(HotPot.MOD_ID);
        Bounds size = ball ? BALL : layerKind<0 ? null : special ? (trusted ? CUSTOM : null) : measured(item);
        boolean proxy = size==null;
        if (proxy) size=ICON;
        double target = patch.scale() == null ? PrepRackDisplay.BASE_SCALE : patch.scale();
        TextureAtlasSprite sprite = null;
        if (proxy || ball) {
            var material = item.pickParticleMaterial(RandomSource.create(42));
            sprite = material == null ? RenderSprites.sprite(MissingTextureAtlasSprite.getLocation()) : material.sprite();
        }
        if (kind == PrepRackBlock.Kind.HANGING) {
            renderHanging(stack, item, size, sprite, ball, layout, cell, target, pose, frame, light);
            return;
        }
        if (RackRules.clientReady() && PrepRackDisplay.autoCube(kind,
            stack.getItem() instanceof net.minecraft.world.item.BlockItem, size.unitCube(), patch.layout())) {
            int cap = Math.min(Config.rackMaxVisualItems(), patch.maxVisual() == null ? 4 : patch.maxVisual());
            var grid = PrepRackDisplay.cubeGrid(cell, stack.getCount(), cap, target);
            for (int i = 0; i < grid.count(); i++) {
                pose.pushPose();
                try {
                    pose.translate(cell.x() + grid.x(i), cell.floor() + PrepRackDisplay.GAP + grid.scale()/2, cell.z() + grid.z(i));
                    recordItem(item, null, false, size.x, size.y, size.z, grid.scale(), pose, frame, light);
                } finally { pose.popPose(); }
            }
            return;
        }
        if ((layout == Layout.ROW_DEPTH && (size.d > .24 || layerKind == 2)) || proxy || special) layout = Layout.SINGLE;
        int layoutLimit = switch (layout) {
            case ROW_DEPTH -> 10;
            case FLAT_PILE -> 4;
            case UPRIGHT -> 3;
            case SINGLE, HANGING -> 1;
        };
        int n = Math.min(stack.getCount(), Math.min(RackRuleDef.VISUAL_LIMIT,
            Math.min(Config.rackMaxVisualItems(), patch.maxVisual() == null ? layoutLimit : patch.maxVisual())));
        if (n <= 0) return;
        float tilt = patch.tilt() != null ? patch.tilt() : (layout == Layout.ROW_DEPTH ? 8 : 0);
        if (layout == Layout.FLAT_PILE && size.d < .24) tilt += 90;
        var fit = PrepRackDisplay.shelf(cell, layout, n, size.w, size.h, size.d, Math.toRadians(tilt), target,
            patch.spacing() != null ? patch.spacing() : .042);
        if (!Double.isFinite(fit.scale()) || fit.scale() < .01) return;
        var rotation = Axis.XP.rotationDegrees(tilt);
        double y0 = cell.floor() + fit.height() * fit.scale() * .5 + PrepRackDisplay.GAP;
        for (int i = 0; i < fit.count(); i++) {
            pose.pushPose();
            try {
                double off = (i - (fit.count() - 1) * .5) * fit.step();
                double rise = (fit.count() - 1 - i) * fit.stagger();
                pose.translate(cell.x() + (layout == Layout.UPRIGHT ? off : 0),
                    y0 + rise + (layout == Layout.FLAT_PILE ? i * fit.step() : 0), cell.z() + (layout == Layout.ROW_DEPTH ? off : 0));
                if (tilt != 0) pose.mulPose(rotation);
                recordItem(item, sprite, ball, size.x, size.y, size.z, fit.scale(), pose, frame, light);
            } finally { pose.popPose(); }
        }
    }

    private static void renderHanging(ItemStack stack, MeasuredItem item, Bounds size, TextureAtlasSprite sprite, boolean ball,
                                      Layout layout, PrepRackGeometry.Cell cell, double target, PoseStack pose,
                                      RenderFrame frame, int light) {
        Hanger hanger;
        if (size.rim == null) {
            hanger = new Hanger(new Point(size.x, size.y + size.h / 2), 0, size.w / 2, size.h);
        } else if (layout == Layout.HANGING && !(stack.getItem() instanceof ClothApronItem) && !stack.is(Items.BUCKET)) {
            hanger = size.rim.grip;
        } else {
            hanger = size.rim.upright;
        }
        double scale = PrepRackDisplay.hungScale(cell, hanger, size.d, target);
        if (!Double.isFinite(scale) || scale < .01) return;
        pose.pushPose();
        try {
            pose.translate(cell.x(), cell.top(), cell.z());
            if (hanger.angle() != 0) pose.mulPose(Axis.ZP.rotation((float) hanger.angle()));
            recordItem(item, sprite, ball, hanger.anchor().x(), hanger.anchor().y(), size.z, scale, pose, frame, light);
        } finally { pose.popPose(); }
    }

    private static void recordItem(MeasuredItem item, TextureAtlasSprite sprite, boolean ball, double x, double y, double z,
                                   double scale, PoseStack pose, RenderFrame frame, int light) {
        pose.scale((float) scale, (float) scale, (float) scale);
        pose.translate(.5 - x, .5 - y, .5 - z);
        if (sprite != null && ball) {
            FoodBallRenderer.renderBall(sprite, pose, frame, light);
        } else if (sprite != null) {
            pose.translate(-.5, -.5, -.5);
            RendererBoxes.box(pose, frame.getBuffer(RenderTypes.entityCutout(sprite.atlasLocation())),
                sprite, light, 0, 0, 7.3F, 16, 16, 8.7F, 0xFFFFFFFF);
        } else {
            frame.item(item, light, OverlayTexture.NO_OVERLAY, pose);
        }
    }

    private record Rim(Hanger upright, Hanger grip) { }
    private record Bounds(double x, double y, double z, double w, double h, double d, Rim rim, boolean unitCube) { }

    private static Point nearerEdge(Point current, double left, double right, double y, boolean upper) {
        double x = (left + right) * .5;
        if (current == null || (upper ? y > current.y() : y < current.y())
            || y == current.y() && Math.abs(x - .5) < Math.abs(current.x() - .5)) return new Point(x, y);
        return current;
    }

    // -1：状态不可安全读取；0：平面模型；1：特殊渲染；2：使用方块光照的模型。
    private static int inspectLayers(ItemStackRenderState state) {
        if (!(state instanceof ItemStackRenderStateAccessor access)) return -1;
        int count=access.orient$activeLayerCount();
        if (count<0 || count>LAYER_LIMIT || count>access.orient$layers().length) return -1;
        boolean special=false, blockLight=false;
        for (int i=0;i<count;i++) {
            if (!(access.orient$layers()[i] instanceof LayerRenderStateAccessor layer)) return -1;
            special |= layer.orient$specialRenderer()!=null;
            blockLight |= layer.orient$usesBlockLight();
        }
        return special ? 1 : blockLight ? 2 : 0;
    }

    private Bounds measured(MeasuredItem state) {
        try {
            if (state.tooLarge || state.identity.isEmpty() || state.isAnimated()) return scan(state);
            List<Object> key = List.copyOf(state.identity);
            if (geometry.containsKey(key)) return geometry.get(key);
            Bounds size = scan(state);
            geometry.put(key, size);
            if (geometry.size() > CACHE_LIMIT) geometry.remove(geometry.keySet().iterator().next());
            return size;
        }
        catch (RuntimeException | StackOverflowError error) { return null; }
    }

    private static Bounds scan(ItemStackRenderState state) {
        if (!(state instanceof ItemStackRenderStateAccessor access)) return null;
        int count=access.orient$activeLayerCount();
        if (count<0 || count>LAYER_LIMIT || count>access.orient$layers().length) return null;
        double x=20,y=20,z=20,X=-20,Y=-20,Z=-20,minRimX=20,maxRimX=-20;
        Point bottom = null, top = null;
        var outline = new ArrayList<Point>();
        boolean cube = count == 1 && !state.isAnimated();
        int faces = 0, quads=0;
        Vector3f[] points={new Vector3f(),new Vector3f(),new Vector3f(),new Vector3f()};
        for (int layerIndex=0;layerIndex<count;layerIndex++) {
            var layer=access.orient$layers()[layerIndex];
            if (!(layer instanceof LayerRenderStateAccessor accessor) || accessor.orient$specialRenderer()!=null) return null;
            PoseStack layerPose=new PoseStack();
            accessor.orient$applyTransform(layerPose.last());
            Matrix4f transform=layerPose.last().pose();
            for (BakedQuad quad : layer.prepareQuadList()) {
                if (++quads>QUAD_LIMIT) return null;
                double left=20,right=-20,low=20,high=-20;
                for (int i=0;i<4;i++) {
                    // applyTransform 包含原版的 -0.5；加回 0.5 保持主线坐标约定。
                    Vector3f p=points[i].set(quad.position(i)).mulPosition(transform).add(.5F,.5F,.5F);
                    double a=p.x(),b=p.y(),c=p.z();
                    if (!Double.isFinite(a+b+c) || Math.max(Math.max(Math.abs(a),Math.abs(b)),Math.abs(c))>16) return null;
                    x=Math.min(x,a); y=Math.min(y,b); z=Math.min(z,c);
                    X=Math.max(X,a); Y=Math.max(Y,b); Z=Math.max(Z,c);
                    left=Math.min(left,a); right=Math.max(right,a); low=Math.min(low,b); high=Math.max(high,b);
                }
                if (cube) {
                    int faceBit = 0;
                    for (var face : net.minecraft.core.Direction.values()) {
                        int corners = 0;
                        for (Vector3f v : points) {
                            int corner = PrepRackDisplay.faceCorner(face, v.x(), v.y(), v.z());
                            if (corner < 0) break;
                            corners |= 1 << corner;
                        }
                        if (corners == 15) { faceBit = 1 << face.ordinal(); break; }
                    }
                    cube = faceBit != 0 && (faces & faceBit) == 0;
                    faces |= faceBit;
                }
                Vector3f normal=new Vector3f(points[1]).sub(points[0]).cross(new Vector3f(points[2]).sub(points[0]));
                boolean side=normal.lengthSquared()>1e-12F && Math.abs(normal.z())<1e-5F;
                if (side) {
                    for (var point : points) outline.add(new Point(point.x(), point.y()));
                    minRimX=Math.min(minRimX,left); maxRimX=Math.max(maxRimX,right);
                    if (high-low<1e-5 && right-left>1e-5) {
                        bottom=nearerEdge(bottom,left,right,low,false);
                        top=nearerEdge(top,left,right,high,true);
                    }
                }
            }
        }
        if (quads == 0) return null;
        Rim rim = null;
        // 挤出侧边给出不透明轮廓，正背面的透明边框不参与挂接。
        if (Z - z <= .24 && bottom != null && top != null && top.y() > bottom.y() && maxRimX > minRimX) {
            x = minRimX; X = maxRimX;
            y = bottom.y(); Y = top.y();
            double cx = (x + X) / 2, cy = (y + Y) / 2;
            rim = new Rim(PrepRackDisplay.hanger(outline, top, cx, cy, false),
                PrepRackDisplay.hanger(outline, bottom, cx, cy, true));
        }
        return new Bounds((x + X) / 2, (y + Y) / 2, (z + Z) / 2,
            Math.max(.02, X - x), Math.max(.02, Y - y), Math.max(.02, Z - z), rim, faces == 63 && quads == 6 && cube);
    }
}
