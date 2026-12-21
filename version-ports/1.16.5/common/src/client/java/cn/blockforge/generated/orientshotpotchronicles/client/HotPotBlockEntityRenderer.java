// mryt233 改：0.4.3-beta 适配 1.16.5。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client;

import static cn.blockforge.generated.orientshotpotchronicles.client.RenderSprites.sprite;

// mryt233 改（2026-11-11）：限定类名改用 import，逻辑不变。
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotBlock;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotMaterial;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.StoveBlock;
import java.util.Arrays;
import net.minecraft.nbt.CompoundTag;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPot;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotBlockEntity;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotContent;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotInteraction;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.PotLayout;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.SoupDef;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.Soups;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.SoupIds;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.SoupVisual;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.RenderType;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import cn.blockforge.orient.framework.client.ClientContent.BlockRendererFactory;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.block.model.ItemTransforms.TransformType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.world.level.block.state.BlockState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import com.mojang.math.Vector3f;

/** 将后台 9x9 槽按九个大格映射到锅面，并按格子相位做水面浮动。 */
public final class HotPotBlockEntityRenderer<T extends HotPotBlockEntity>
    extends PartBoundedRenderer<T> {
    private static final float AMPLITUDE = 0.022F;
    // 冷锅（用户报：没开锅时食材在汤面上闪、一沉一浮）：以前冷锅食材压在汤面下 0.007，
    // 和汤面几乎同高在打架；轮换食材还照沸腾的快节奏。现在冷锅时浮在汤面上方一点，很慢地上下漂（约 6 秒一个来回），
    // 随火力在冷 / 沸两套之间平滑过渡。
    private static final float COLD_OMEGA = HotPotBlockEntity.BOB_COLD_OMEGA;
    private static final float COLD_AMPLITUDE = 0.004F;
    private static final float COLD_FLOAT = 0.009F;
    // 水面/内底高度与锅腔范围都跟着模型走：独立锅腔 1.5..14.5、汤面 y=5.6、内底 y=1.25；
    // 灶上锅坐进 7.6/16 深的锅槽，锅腔 1.837..14.163，汤面 y=14.32、内底 y=9.1。
    // mryt233 改（2026-11-04）：汤面高度改用 HotPotInteraction 里那份（服务端算准星格子也用同一个值，别各写一个数）。
    private static final float STANDALONE_SURFACE = (float) HotPotInteraction.STANDALONE_SURFACE;
    private static final float STANDALONE_FLOOR = (float) HotPotInteraction.STANDALONE_FLOOR;
    private static final float STOVE_SURFACE = (float) HotPotInteraction.STOVE_SURFACE;
    private static final float STOVE_FLOOR = (float) HotPotInteraction.STOVE_FLOOR;

    /** 漂在汤面上的食材大小（物品模型的倍率）。 */
    private static final float FOOD_SCALE = 0.24F;

    private final ItemRenderer itemRenderer;
    /**
     * 每帧复用的格子缓冲（渲染与右键瞄准都只在客户端主线程跑）：[大格][这一格里的第几个小格]。
     * mryt233 改：以前每帧对 9 个大格各扫一遍 81 格（多汤锅 9 × 81 = 729 次 getItem），现在一次扫完。
     */
    private final int[][] cellSlots = new int[9][HotPotBlockEntity.SLOTS];
    private final int[] cellSlotCount = new int[9];
    /** 汤面贴图的 ID 按汤底预先拼好，不再每帧拼字符串（代码检查 W5）。 */
    // mryt233 改（2026-11-11，4B-2）：不再按枚举序号建数组，改成按登记表里的汤底定义（ID）缓存贴图，
    // 贴图名仍是 block/hot_pot_top_<名字>[_boiling]，命名空间跟着汤底 ID，内置汤底的结果与以前相同。
    private static final java.util.concurrent.ConcurrentHashMap<ResourceLocation, ResourceLocation> STILL_TEXTURES =
        new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.concurrent.ConcurrentHashMap<ResourceLocation, ResourceLocation> BOILING_TEXTURES =
        new java.util.concurrent.ConcurrentHashMap<>();

    /** 九宫格锅整面沸腾叠层（按方块状态里的汤面种类；NONE 与 OTHER 不走静态叠层数组）。 */
    private static final ResourceLocation[] OVERLAY = new ResourceLocation[SoupVisual.values().length];
    private static final ResourceLocation CLEAR_STILL = HotPot.id("block/hot_pot_top_clear");
    private static final ResourceLocation CLEAR_BOILING = HotPot.id("block/hot_pot_top_clear_boiling");
    private static final int UNKNOWN_SOUP_COLOR = 0xFF8A8094;
    private static final int UNKNOWN_BOIL_COLOR = 0xFFB8AEC8;

    private static final class SoupSurface {
        private final net.minecraft.client.renderer.texture.TextureAtlasSprite sprite;
        private final int argb;
        private SoupSurface(net.minecraft.client.renderer.texture.TextureAtlasSprite sprite, int argb) {
            this.sprite = sprite;
            this.argb = argb;
        }
        public net.minecraft.client.renderer.texture.TextureAtlasSprite sprite() { return sprite; }
        public int argb() { return argb; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            SoupSurface value = (SoupSurface) other;
            return true && java.util.Objects.equals(sprite, value.sprite) && java.util.Objects.equals(argb, value.argb);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(sprite);
            hash = 31 * hash + java.util.Objects.hashCode(argb);
            return hash;
        }
        @Override public String toString() { return "SoupSurface[" + "sprite=" + sprite + ", argb=" + argb + "]"; }
 }

    static {
        for (SoupVisual visual : SoupVisual.values()) {
            if (visual != SoupVisual.NONE && visual != SoupVisual.OTHER) {
                OVERLAY[visual.ordinal()] = HotPot.id("block/hot_pot_top_" + visual.getSerializedName() + "_boiling");
            }
        }
    }

    /** 汤面静态贴图（textures/block/hot_pot_top_&lt;名字&gt;.png）。 */
    private static ResourceLocation stillTexture(SoupDef soup) {
        return STILL_TEXTURES.computeIfAbsent(soup.id(),
            id -> new ResourceLocation(id.getNamespace(), "block/hot_pot_top_" + id.getPath()));
    }

    /** 汤面沸腾贴图（…_boiling.png）。 */
    private static ResourceLocation boilingTexture(SoupDef soup) {
        return BOILING_TEXTURES.computeIfAbsent(soup.id(),
            id -> new ResourceLocation(id.getNamespace(), "block/hot_pot_top_" + id.getPath() + "_boiling"));
    }

    /** 若自定义汤面贴图已进方块图集则直接原色使用，否则按清汤基底+定义底色染色（纯 JSON 数据包无贴图时不显示紫黑块）。 */
    private static SoupSurface stillSurface(SoupDef soup) {
        if (soup != null) {
            TextureAtlasSprite custom = sprite(stillTexture(soup));
            if (!custom.getName().equals(MissingTextureAtlasSprite.getLocation())) {
                return new SoupSurface(custom, 0xFFFFFFFF);
            }
            return new SoupSurface(sprite(CLEAR_STILL), soup.screenBase());
        }
        return new SoupSurface(sprite(CLEAR_STILL), UNKNOWN_SOUP_COLOR);
    }

    private static SoupSurface boilingSurface(SoupDef soup) {
        if (soup != null) {
            TextureAtlasSprite custom = sprite(boilingTexture(soup));
            if (!custom.getName().equals(MissingTextureAtlasSprite.getLocation())) {
                return new SoupSurface(custom, 0xFFFFFFFF);
            }
            return new SoupSurface(sprite(CLEAR_BOILING), soup.bubbleBody());
        }
        return new SoupSurface(sprite(CLEAR_BOILING), UNKNOWN_BOIL_COLOR);
    }

    @Override
    public AABB getRenderBoundingBox(T be) {
        // mryt233 改：仅高灶的汤料与蒸腾区域越出原格，锅壳仍是原版区块模型。
        float lift = StoveBlock.liftOf(be.getBlockState());
        return PartLighting.extended(be.getBlockPos(), 0, lift > 0 && be.hasPot() ? lift + STOVE_SURFACE + .18 : 1,
            Direction.NORTH, 0);
    }

    private static int upperLight(HotPotBlockEntity be, double x, double y, double z, int fallback) {
        net.minecraft.core.BlockPos origin = be.getBlockPos();
        net.minecraft.core.BlockPos sample = new BlockPos(origin.getX() + x, origin.getY() + y, origin.getZ() + z);
        return PartLighting.at(be.getLevel(), origin, sample, fallback);
    }

    public HotPotBlockEntityRenderer(net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher context) {
        super(context);
        this.itemRenderer = net.minecraft.client.Minecraft.getInstance().getItemRenderer();
    }

    @Override
    public void render(T be, float tickDelta, PoseStack matrices,
                       MultiBufferSource vertexConsumers, int light, int overlay) {
        if (!be.hasPot() || be.getLevel() == null) {
            return;
        }

        boolean onStove = StoveBlock.isStove(be.getBlockState());
        // 高灶台：锅、汤面整体抬高
        float lift = StoveBlock.liftOf(be.getBlockState());
        float innerMin = (float) (onStove
            ? HotPotInteraction.STOVE_INNER_MIN : HotPotInteraction.STANDALONE_INNER_MIN);
        float innerSize = (float) (onStove
            ? HotPotInteraction.STOVE_INNER_SIZE : HotPotInteraction.STANDALONE_INNER_SIZE);
        float soupY = lift + (onStove ? STOVE_SURFACE : STANDALONE_SURFACE);
        float floorY = lift + (onStove ? STOVE_FLOOR : STANDALONE_FLOOR);
        float surfaceY = be.hasSoup() ? soupY : floorY;
        float heat = be.clientHeat(tickDelta);
        PotLayout layout = be.layout();
        boolean rotated = HotPotInteraction.rotated(be.getBlockState());
        int soupLight = lift > 0 ? upperLight(be, .5, soupY, .5, light) : light;
        if (layout.multiSoup()) {
            renderSideSoups(be, layout, rotated, soupY, innerMin, innerSize, heat, tickDelta, matrices, vertexConsumers, soupLight);
        } else if (be.hasSoup()) {
            SoupDef singleSoup = Soups.byIndex(be.base());
            SoupVisual visual = be.soupVisual();
            BlockState state = be.getBlockState();
            boolean blockIsOther = (state.hasProperty(HotPotBlock.SOUP) && state.getValue(HotPotBlock.SOUP) == SoupVisual.OTHER)
                || (state.hasProperty(StoveBlock.SOUP) && state.getValue(StoveBlock.SOUP) == SoupVisual.OTHER);
            if (visual == SoupVisual.OTHER || blockIsOther) {
                SoupSurface still = stillSurface(singleSoup);
                renderFullSurface(still.sprite(), still.argb(), 255, surfaceY, innerMin, innerSize,
                    vertexConsumers.getBuffer(RenderType.entityCutout(TextureAtlas.LOCATION_BLOCKS)), matrices, soupLight);
            }
            if (heat > 0.01F) {
                if (visual == SoupVisual.OTHER || blockIsOther) {
                    SoupSurface boiling = boilingSurface(singleSoup);
                    renderFullSurface(boiling.sprite(), boiling.argb(), Math.max(0, Math.min(255, Math.round(heat * 210F))),
                        surfaceY + 0.001F, innerMin, innerSize,
                        vertexConsumers.getBuffer(RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS)), matrices, soupLight);
                } else {
                    renderBoilingOverlay(visual, surfaceY + 0.001F, innerMin, innerSize,
                        heat, matrices, vertexConsumers, soupLight);
                }
                // 立体气泡与滚包（大滚效果）
                BoilingEffects.render(singleSoup, surfaceY + 0.002F, innerMin, innerSize, heat,
                    be.bubbleSeconds(tickDelta), be.getBlockPos().hashCode() & 0x3FF, matrices, vertexConsumers, soupLight);
            }
        }

        collectSlots(be, layout);
        for (int bigCell = 0; bigCell < 9; bigCell++) {
            int n = cellSlotCount[bigCell];
            if (n == 0) {
                continue;
            }
            // 鸳鸯 / 田字锅：这一格那边有汤才浮在汤面上，没汤的那边沉在锅底
            int side = layout.sideOfCell(bigCell);
            if (side == PotLayout.NONE) {
                continue;
            }
            boolean cellSoup = be.baseOfSide(side) != SoupIds.EMPTY;
            float cellY = cellSoup ? soupY : floorY;
            double[] cc = layout.cellCenter(bigCell);   // 以前这一句里调了两次，每次都 new 一个 double[2]
            double[] center = PotLayout.toWorld(cc[0], cc[1], rotated && layout.multiSoup());
            // 相位与轮换共用同一条连续插值后的 cycleAngle，换食材与冷/沸过渡均在波谷无缝衔接（mryt233 改，r153）
            float phase = bigCell * 1.37F;
            double angle = be.cycleAngle(side, tickDelta) + phase;
            float cold = cellSoup ? 1F - heat : 0F;

            // 一格里有几样食材就轮流显示：每个浮动周期在最低点（sin = -1）换下一样
            double cycle = displayCycle(be, side, bigCell, tickDelta);
            int slot = cellSlots[bigCell][Math.floorMod((int) Math.floor(cycle), n)];
            ItemStack stack = be.getItem(slot);
            // 换的前后一小段：当前这样沉进汤里，下一样再浮上来（大小不变）
            float dip = 0F;
            if (n > 1) {
                double f = cycle - Math.floor(cycle);
                double edge = Math.min(f, 1 - f);
                if (edge < 0.15) {
                    dip = (float) Math.pow(1 - edge / 0.15, 2);
                }
            }

            float amp = cellSoup ? COLD_AMPLITUDE * cold + AMPLITUDE * heat : 0F;
            float yOffset = amp * (float) Math.sin(angle);
            float drift = 0.006F * heat * (float) Math.cos(angle * 0.7);
            float tilt = (cellSoup ? 1.0F * cold + 3.5F * heat : 0F) * (float) Math.sin(angle * 0.55);
            float x = innerMin + innerSize * (float) center[0] + drift;
            float z = innerMin + innerSize * (float) center[1] - drift;
            // 有汤：沸腾时压进汤面 0.007，冷锅浮在上面 COLD_FLOAT；没汤：抬离锅底一点，免得和锅底打架
            float submerged = (cellSoup ? 0.007F * (1F - cold) - COLD_FLOAT * cold : -0.003F) + 0.03F * dip;
            // 大小始终不变（用户 2026-11-01：浮动时放大缩小不合理）；换下一样只靠上面的下沉：当前这样沉进汤面以下，下一样再浮上来
            float scale = FOOD_SCALE;

            matrices.pushPose();
            matrices.translate(x, cellY - submerged + yOffset, z);
            matrices.mulPose(Vector3f.YP.rotationDegrees((slot * 47) % 360));
            matrices.mulPose(Vector3f.XP.rotationDegrees(90.0F + tilt));
            matrices.mulPose(Vector3f.ZP.rotationDegrees(tilt * 0.55F));
            matrices.scale(scale, scale, scale);
            int foodLight = lift > 0 ? upperLight(be, x, cellY - submerged + yOffset, z, light) : light;
            FoodBallRenderer.renderFood(itemRenderer, stack, net.minecraft.client.renderer.block.model.ItemTransforms.TransformType.FIXED,
                foodLight, matrices, vertexConsumers, be.getLevel(), be.getBlockPos().hashCode() + slot);
            matrices.popPose();
        }
    }

    /**
     * 鸳鸯 / 田字锅的汤面：方块模型里只有锅身和隔板，各边的汤面在这里按 {@link PotLayout#regions}
     * 一块块画，贴图按汤底名取（hot_pot_top_&lt;汤底&gt;，沸腾时叠 _boiling），所以任何汤底、以后新加的汤底都能放任何一边。
     * 沸腾的立体气泡也只冒在各自那边。
     */
    private static void renderSideSoups(HotPotBlockEntity be, PotLayout layout, boolean rotated, float y,
                                        float innerMin, float innerSize, float heat, float tickDelta,
                                        PoseStack matrices, MultiBufferSource consumers, int light) {
        for (int side = 0; side < layout.sides(); side++) {
            int baseId = be.baseOfSide(side);
            if (baseId == SoupIds.EMPTY) {
                continue;
            }
            SoupDef soup = Soups.byIndex(baseId);
            List<float[]> regions = layout.regions(side);
            SoupSurface still = stillSurface(soup);
            drawRegions(regions, rotated, y, innerMin, innerSize, still.sprite(), still.argb(), 255,
                consumers.getBuffer(RenderType.entityCutout(TextureAtlas.LOCATION_BLOCKS)), matrices, light);
            if (heat > 0.01F) {
                SoupSurface boiling = boilingSurface(soup);
                drawRegions(regions, rotated, y + 0.001F, innerMin, innerSize, boiling.sprite(), boiling.argb(),
                    Math.max(0, Math.min(255, Math.round(heat * 210F))),
                    consumers.getBuffer(RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS)), matrices, light);
                // mryt233 改：只给可见且达到气泡阈值的汤区提交候选，不装箱坐标。
                if (heat >= 0.05F && !regions.isEmpty()) {
                    BoilingEffects.render(soup, y + 0.002F, innerMin, innerSize, heat,
                        be.bubbleSeconds(tickDelta), (be.getBlockPos().hashCode() + side * 97) & 0x3FF, matrices, consumers, light,
                        layout, rotated, side);
                }
            }
        }
    }

    /** 4F-3（mryt233）：通用汤碗（桌上或手持）的汤面平面，对齐 bowl_b_soup_*.json 的 [5.5..10.5] 与 y=2.51。 */
    public static void renderBowlSurface(SoupDef soup, PoseStack matrices, MultiBufferSource consumers, int light) {
        SoupSurface surface = stillSurface(soup);
        TextureAtlasSprite sprite = surface.sprite();
        float min = 5.5F / 16F;
        float max = 10.5F / 16F;
        float y = 2.51F / 16F;
        float u0 = sprite.getU0() + (sprite.getU1() - sprite.getU0()) * min;
        float u1 = sprite.getU0() + (sprite.getU1() - sprite.getU0()) * max;
        float v0 = sprite.getV0() + (sprite.getV1() - sprite.getV0()) * min;
        float v1 = sprite.getV0() + (sprite.getV1() - sprite.getV0()) * max;
        VertexConsumer vertices = consumers.getBuffer(RenderType.entityCutout(TextureAtlas.LOCATION_BLOCKS));
        PoseStack.Pose entry = matrices.last();
        addSoupVertex(vertices, entry, min, y, max, u0, v1, surface.argb(), 255, light);
        addSoupVertex(vertices, entry, max, y, max, u1, v1, surface.argb(), 255, light);
        addSoupVertex(vertices, entry, max, y, min, u1, v0, surface.argb(), 255, light);
        addSoupVertex(vertices, entry, min, y, min, u0, v0, surface.argb(), 255, light);
    }

    /**
     * 鸳鸯 / 田字锅的物品图标（收起来的锅、掉在地上的锅）：锅身由方块模型画，这里按物品里存的每边汤底画汤面，
     * 和摆在地上时同一套画法，所以任意汤底组合、以后新加的汤底都对（用户 2026-10-24 报：收起来的新锅图标没汤）。
     * 坐标是方块坐标 0..1（独立锅：汤面 5.6 像素高、锅腔 1.5..14.5）。
     */
    public static void renderItemSoups(HotPotMaterial material,
                                       CompoundTag data, PoseStack matrices,
                                       MultiBufferSource consumers, int light) {
        PotLayout layout = material.layout();
        for (int side = 0; side < layout.sides(); side++) {
            String rawId = SoupIds.fromPotTag(data, side);
            if (rawId.isEmpty()) {
                continue;
            }
            SoupSurface still = stillSurface(Soups.get(rawId));
            drawRegions(layout.regions(side), false, STANDALONE_SURFACE,
                (float) HotPotInteraction.STANDALONE_INNER_MIN, (float) HotPotInteraction.STANDALONE_INNER_SIZE,
                still.sprite(), still.argb(), 255,
                consumers.getBuffer(RenderType.entityCutout(TextureAtlas.LOCATION_BLOCKS)), matrices, light);
        }
    }

    /** 一边汤面的每一块：模型坐标的长方形换到世界（锅转了 90° 也跟着转），贴图按模型坐标取，和整张汤面贴图对得上。 */
    private static void drawRegions(List<float[]> regions, boolean rotated, float y, float innerMin, float innerSize,
                                    TextureAtlasSprite sprite, int color, int alpha,
                                    VertexConsumer vertices, PoseStack matrices, int light) {
        PoseStack.Pose entry = matrices.last();
        float du = sprite.getU1() - sprite.getU0();
        float dv = sprite.getV1() - sprite.getV0();
        for (float[] r : regions) {
            // mryt233 改：按原逆时针顺序提交四角，沿用 PotLayout.toWorld 的双精度旋转，不分配临时数组。
            float u0 = r[0], v0 = r[1], u1 = r[2], v1 = r[3];
            for (int corner = 0; corner < 4; corner++) {
                float u = corner == 1 || corner == 2 ? u1 : u0;
                float v = corner < 2 ? v1 : v0;
                float x = rotated ? (float) (1.0 - v) : u;
                float z = rotated ? u : v;
                addSoupVertex(vertices, entry, innerMin + innerSize * x, y, innerMin + innerSize * z,
                    sprite.getU0() + du * u, sprite.getV0() + dv * v, color, alpha, light);
            }
        }
    }

    /**
     * 轮换显示的进度：整数部分 = 轮到第几样，每个浮动周期在最低点换下一样。
     * 相位用锅自己按边累计的 {@link HotPotBlockEntity#cycleAngle}，冷 / 沸换档时连续不跳（代码检查 B4）。
     */
    private static double displayCycle(HotPotBlockEntity be, int side, int bigCell, float partial) {
        double angle = be.cycleAngle(side, partial) + bigCell * 1.37F;
        return (angle - 1.5 * Math.PI) / (2 * Math.PI);
    }

    /**
     * 这一刻这个大格浮在汤面上显示的是哪一小格（和 render 用同一套算法）；空格返回 -1。
     * 筷子直接右键锅时，客户端用它告诉服务端「我看到的是这一样」（ChopsticksAimPayload；用户 2026-10-25：
     * 看到的是牛肉，夹起来却是同一格别的东西。新增）。
     */
    public static int shownSlot(HotPotBlockEntity be, int bigCell, float partial) {
        PotLayout layout = be.layout();
        if (bigCell < 0 || bigCell > 8 || !layout.usesCell(bigCell)) {
            return -1;
        }
        int side = layout.sideOfCell(bigCell);
        if (side == PotLayout.NONE) {
            return -1;
        }
        // 和渲染共用一份「大格 → 小格」结果，不再每次右键都 new 一个 int[81]
        int[][] slots = SLOT_SCRATCH.get();
        int[] counts = COUNT_SCRATCH.get();
        collectSlots(be, layout, slots, counts);
        int n = counts[bigCell];
        if (n == 0) {
            return -1;
        }
        return slots[bigCell][Math.floorMod((int) Math.floor(displayCycle(be, side, bigCell, partial)), n)];
    }

    /** 右键瞄准用的临时缓冲（只在客户端主线程用；单独一份，不去踩渲染器实例上的状态）。 */
    private static final ThreadLocal<int[][]> SLOT_SCRATCH = ThreadLocal.withInitial(
        () -> new int[9][HotPotBlockEntity.SLOTS]);
    private static final ThreadLocal<int[]> COUNT_SCRATCH = ThreadLocal.withInitial(() -> new int[9]);

    /**
     * 一次扫完 81 格，把有东西的小格按大格分好，写进 slots / counts（渲染每帧、右键瞄准都走这一份）。
     * mryt233 改：以前按大格各扫一遍（多汤锅 9 × 81 次 getItem），现在只扫一遍。
     */
    private static void collectSlots(HotPotBlockEntity be, PotLayout layout, int[][] slots, int[] counts) {
        Arrays.fill(counts, 0);
        boolean multi = layout.multiSoup();
        for (int slot = 0; slot < HotPotBlockEntity.SLOTS; slot++) {
            if (be.getItem(slot).isEmpty()) {
                continue;
            }
            // 九宫格：81 格本来就是 9 大格各 9 格；鸳鸯 / 田字：按 spotOfSlot 归位
            int cell = multi ? layout.spotOfSlot(slot) : PotLayout.cellOfSlot(slot);
            if (cell < 0 || cell > 8) {
                continue;
            }
            slots[cell][counts[cell]++] = slot;
        }
    }

    /** 渲染用的那一份（渲染器实例上的缓冲，不分配）。 */
    private void collectSlots(HotPotBlockEntity be, PotLayout layout) {
        collectSlots(be, layout, cellSlots, cellSlotCount);
    }

    /**
     * 燃烧时叠加动画精灵；clientHeat 下降时透明度随之衰减，视觉上平滑回到静态汤面。
     */
    private static void renderBoilingOverlay(SoupVisual soup, float y, float innerMin, float innerSize,
                                              float heat, PoseStack matrices,
                                              MultiBufferSource vertexConsumers, int light) {
        if (!soup.hasSoup() || OVERLAY[soup.ordinal()] == null) {
            return;
        }
        TextureAtlasSprite sprite = sprite(OVERLAY[soup.ordinal()]);
        int alpha = Math.max(0, Math.min(255, Math.round(heat * 210F)));
        renderFullSurface(sprite, 0xFFFFFFFF, alpha, y, innerMin, innerSize,
            vertexConsumers.getBuffer(RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS)), matrices, light);
    }

    private static void renderFullSurface(TextureAtlasSprite sprite, int color, int alpha, float y,
                                          float innerMin, float innerSize, VertexConsumer vertices,
                                          PoseStack matrices, int light) {
        PoseStack.Pose entry = matrices.last();
        float min = innerMin;
        float max = innerMin + innerSize;
        addSoupVertex(vertices, entry, min, y, max, sprite.getU0(), sprite.getV1(), color, alpha, light);
        addSoupVertex(vertices, entry, max, y, max, sprite.getU1(), sprite.getV1(), color, alpha, light);
        addSoupVertex(vertices, entry, max, y, min, sprite.getU1(), sprite.getV0(), color, alpha, light);
        addSoupVertex(vertices, entry, min, y, min, sprite.getU0(), sprite.getV0(), color, alpha, light);
    }

    private static void addSoupVertex(VertexConsumer vertices, PoseStack.Pose entry,
                                      float x, float y, float z, float u, float v,
                                      int color, int alpha, int light) {
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;
        vertices.vertex(entry.pose(), x, y, z)
            .color(r, g, b, alpha)
            .uv(u, v)
            .overlayCoords(OverlayTexture.NO_OVERLAY)
            .uv2(light)
            .normal(entry.normal(), 0F, 1F, 0F).endVertex();
    }

}
