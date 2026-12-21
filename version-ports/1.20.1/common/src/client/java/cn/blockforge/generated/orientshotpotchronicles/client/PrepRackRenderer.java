// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.ClothApronItem;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.Config;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPot;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.PrepRackBlock;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.PrepRackBlockEntity;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.PrepRackDisplay;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.PrepRackDisplay.Hanger;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.PrepRackDisplay.Point;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.PrepRackGeometry;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.RackRuleDef;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.RackRuleDef.Layout;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.RackRules;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.TableDecor;
import cn.blockforge.orient.framework.client.BakedQuadRemap;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** 架内陈列优先保留物品真实比例；净空限制尺寸，视觉预算与实际库存分离。mryt233 改。 */
public final class PrepRackRenderer implements BlockEntityRenderer<PrepRackBlockEntity> {
    private static final int MODEL_CACHE_LIMIT = 256;
    private static final Direction[] FACES = Direction.values();
    private static final Bounds CUSTOM = new Bounds(.5, .5, .5, 1.15, 1.15, 1.15, null, false);
    private static final Bounds ICON = new Bounds(.5, .5, .5, 1, 1, .09, null, false);
    private static final double BALL_SIZE = FoodBallRenderer.DIAMETER;
    private static final Bounds BALL = new Bounds(.5, .5, .5, BALL_SIZE, BALL_SIZE, BALL_SIZE, null, false);
    private final Map<BakedModel, Bounds> bounds = new IdentityHashMap<>();
    private final RandomSource random = RandomSource.create(42);
    private long atlasGeneration = -1;

    public PrepRackRenderer(BlockEntityRendererProvider.Context ctx) { }

    @Override
    public void render(PrepRackBlockEntity be, float tickDelta, PoseStack pose, MultiBufferSource buffers,
                       int light, int overlay) {
        if (be.isRemoved() || be.getLevel() == null || !(be.getBlockState().getBlock() instanceof PrepRackBlock rack)) return;
        long generation = BakedQuadRemap.spriteGeneration();
        if (generation != atlasGeneration) { atlasGeneration = generation; bounds.clear(); }
        var state = be.getBlockState();
        double lift = TableDecor.liftOf(be.getLevel(), be.getBlockPos(), state);
        var kind = rack.kind();
        var mount = state.getValue(PrepRackBlock.MOUNT);
        var itemRenderer = Minecraft.getInstance().getItemRenderer();
        pose.pushPose();
        try {
            pose.translate(.5, lift, .5);
            pose.mulPose(Axis.YN.rotationDegrees(state.getValue(PrepRackBlock.FACING).toYRot()));
            for (int i = 0; i < kind.slots(); i++) {
                ItemStack stack = be.itemAt(i);
                if (!stack.isEmpty()) renderSlot(be, itemRenderer, kind, mount, i, stack, pose, buffers, light);
            }
        } finally { pose.popPose(); }
    }

    private void renderSlot(PrepRackBlockEntity be, ItemRenderer renderer, PrepRackBlock.Kind kind,
                            PrepRackBlock.Mount mount, int slot, ItemStack stack, PoseStack pose,
                            MultiBufferSource buffers, int light) {
        var cell = PrepRackGeometry.cell(kind, mount, slot);
        var patch = RackRules.profile(be.getLevel(), stack, kind);
        Layout layout = RackRules.clientReady() ? RackRules.layout(kind, stack, patch) : Layout.SINGLE;
        // 与槽号无关，保证同物品在不同层使用相同的模型变体和比例。
        boolean ball = FoodBallRenderer.isBall(stack);
        BakedModel model = renderer.getModel(stack, ball ? null : be.getLevel(), null, 0);
        boolean custom = !ball && model.isCustomRenderer();
        boolean trusted = !custom || BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace().equals(HotPot.MOD_ID);
        Bounds size = ball ? BALL : custom ? (trusted ? CUSTOM : null) : measured(model);
        boolean proxy = size == null;
        if (proxy) size = ICON;
        double target = patch.scale() == null ? PrepRackDisplay.BASE_SCALE : patch.scale();
        if (kind == PrepRackBlock.Kind.HANGING) {
            renderHanging(renderer, stack, model, size, ball, proxy, layout, cell, target, pose, buffers, light);
            return;
        }
        if (RackRules.clientReady() && PrepRackDisplay.autoCube(kind,
            stack.getItem() instanceof net.minecraft.world.item.BlockItem, size.unitCube, patch.layout())) {
            int cap = Math.min(Config.rackMaxVisualItems(), patch.maxVisual() == null ? 4 : patch.maxVisual());
            var grid = PrepRackDisplay.cubeGrid(cell, stack.getCount(), cap, target);
            for (int i = 0; i < grid.count(); i++) {
                pose.pushPose();
                try {
                    pose.translate(cell.x() + grid.x(i), cell.floor() + PrepRackDisplay.GAP + grid.scale() / 2, cell.z() + grid.z(i));
                    draw(renderer, stack, model, false, false, size.x, size.y, size.z, grid.scale(), pose, buffers, light);
                } finally { pose.popPose(); }
            }
            return;
        }
        if ((layout == Layout.ROW_DEPTH && (ball || size.d > .24 || model.isGui3d())) || proxy || custom) layout = Layout.SINGLE;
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
        var rotate = Axis.XP.rotationDegrees(tilt);
        double y0 = cell.floor() + fit.height() * fit.scale() * .5 + PrepRackDisplay.GAP;
        for (int i = 0; i < fit.count(); i++) {
            pose.pushPose();
            try {
                double off = (i - (fit.count() - 1) * .5) * fit.step();
                double rise = (fit.count() - 1 - i) * fit.stagger();
                pose.translate(cell.x() + (layout == Layout.UPRIGHT ? off : 0),
                    y0 + rise + (layout == Layout.FLAT_PILE ? i * fit.step() : 0), cell.z() + (layout == Layout.ROW_DEPTH ? off : 0));
                if (tilt != 0) pose.mulPose(rotate);
                draw(renderer, stack, model, ball, proxy, size.x, size.y, size.z, fit.scale(), pose, buffers, light);
            } finally { pose.popPose(); }
        }
    }

    private static void renderHanging(ItemRenderer renderer, ItemStack stack, BakedModel model, Bounds size,
                                     boolean ball, boolean proxy, Layout layout, PrepRackGeometry.Cell cell,
                                     double target, PoseStack pose, MultiBufferSource buffers, int light) {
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
            draw(renderer, stack, model, ball, proxy, hanger.anchor().x(), hanger.anchor().y(), size.z, scale, pose, buffers, light);
        } finally { pose.popPose(); }
    }

    private static void draw(ItemRenderer renderer, ItemStack stack, BakedModel model, boolean ball, boolean proxy,
                             double x, double y, double z, double scale, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.scale((float) scale, (float) scale, (float) scale);
        pose.translate(.5 - x, .5 - y, .5 - z);
        if (ball) {
            FoodBallRenderer.renderBall(model.getParticleIcon(), pose, buffers, light);
        } else if (!proxy) {
            renderer.render(stack, ItemDisplayContext.NONE, false, pose, buffers, light, OverlayTexture.NO_OVERLAY, model);
        } else {
            var sprite = model.getParticleIcon();
            if (sprite != null) {
                pose.translate(-.5, -.5, -.5);
                RendererBoxes.box(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS)),
                    sprite, light, 0, 0, 7.3F, 16, 16, 8.7F, 0xFFFFFFFF);
            }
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

    private Bounds measured(BakedModel model) {
        if (bounds.containsKey(model)) return bounds.get(model);
        if (bounds.size() >= MODEL_CACHE_LIMIT) bounds.clear();
        Bounds result;
        try { result = scan(model); }
        catch (RuntimeException | StackOverflowError error) { result = null; }
        bounds.put(model, result);
        return result;
    }

    private Bounds scan(BakedModel model) {
        double x = 20, y = 20, z = 20, maxX = -20, maxY = -20, maxZ = -20;
        int stride = DefaultVertexFormat.BLOCK.getVertexSize() / 4, quads = 0;
        boolean flat = !model.isGui3d();
        boolean cube = !flat && model instanceof net.minecraft.client.resources.model.SimpleBakedModel;
        int faces = 0;
        var outline = new ArrayList<Point>();
        double minRimX = 20, maxRimX = -20;
        Point bottom = null, top = null;
        for (int f = -1; f < FACES.length; f++) {
            random.setSeed(42);
            for (var quad : model.getQuads(null, f < 0 ? null : FACES[f], random)) {
                if (++quads > 2048) return null;
                int[] v = quad.getVertices();
                Direction face = quad.getDirection();
                int corners = 0;
                boolean side = flat && face.getAxis() != Direction.Axis.Z;
                double left = 20, right = -20, low = 20, high = -20;
                for (int i = 0; i + 2 < v.length; i += stride) {
                    double a = Float.intBitsToFloat(v[i]), b = Float.intBitsToFloat(v[i + 1]), c = Float.intBitsToFloat(v[i + 2]);
                    if (!Double.isFinite(a + b + c) || Math.max(Math.max(Math.abs(a), Math.abs(b)), Math.abs(c)) > 16) return null;
                    if (cube) {
                        int corner = PrepRackDisplay.faceCorner(face, a, b, c);
                        if (corner < 0) cube = false;
                        else corners |= 1 << corner;
                    }
                    x = Math.min(x, a); y = Math.min(y, b); z = Math.min(z, c);
                    maxX = Math.max(maxX, a); maxY = Math.max(maxY, b); maxZ = Math.max(maxZ, c);
                    if (side) {
                        left = Math.min(left, a); right = Math.max(right, a);
                        low = Math.min(low, b); high = Math.max(high, b);
                        outline.add(new Point(a, b));
                    }
                }
                if (cube) {
                    int bit = 1 << face.ordinal();
                    cube = v.length == 4 * stride && corners == 15 && (faces & bit) == 0;
                    faces |= bit;
                }
                if (side) {
                    minRimX = Math.min(minRimX, left); maxRimX = Math.max(maxRimX, right);
                    if (face.getAxis() == Direction.Axis.Y && high - low < 1e-5 && right - left > 1e-5) {
                        bottom = nearerEdge(bottom, left, right, low, false);
                        top = nearerEdge(top, left, right, high, true);
                    }
                }
            }
        }
        if (quads == 0) return null;
        Rim rim = null;
        // 生成式物品的正背面是全幅贴图，不透明的真实范围来自挤出的侧边。
        if (maxZ - z <= .24 && bottom != null && top != null && top.y() > bottom.y() && maxRimX > minRimX) {
            x = minRimX; maxX = maxRimX;
            y = bottom.y(); maxY = top.y();
            double cx = (x + maxX) / 2, cy = (y + maxY) / 2;
            rim = new Rim(PrepRackDisplay.hanger(outline, top, cx, cy, false),
                PrepRackDisplay.hanger(outline, bottom, cx, cy, true));
        }
        return new Bounds((x + maxX) / 2, (y + maxY) / 2, (z + maxZ) / 2,
            Math.max(.02, maxX - x), Math.max(.02, maxY - y), Math.max(.02, maxZ - z), rim, cube && quads == 6 && faces == 63);
    }
}
