package cn.blockforge.generated.orientshotpotchronicles.client;

// mryt233 改（2026-11-11）：限定类名改用 import，逻辑不变。
// mryt233 改（4H）：特殊桌面方块与整件叠加绘制改走 TableBlockRenderers 回调表。
import cn.blockforge.generated.orientshotpotchronicles.hotpot.Chopsticks;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.SoupBowlItem;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.SoupDef;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.SoupVisual;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.PlateBlock;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.PlateHolderBlock;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.PlateHolderBlockEntity;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.PlateSize;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import com.mojang.math.Axis;

/**
 * 画一格里摆着的每个盘子和盘里的菜。盘子用它自己的方块模型（中心在方块中央、按 AXIS 选方向），
 * 平移到它的位置；菜怎么摆见 {@link PlateFoodRenderer}（手里 / 物品栏里的盘子也用它）。
 * <p>
 * 直接摆在桌面上的竹筷（{@link cn.blockforge.generated.orientshotpotchronicles.hotpot.ChopstickRestBlock}，r136b 新增，2026-11-05 用户）不画方块模型，
 * 通过 {@link TableBlockRenderers} 登记的 {@link #renderChopstickRest} 用代码画一个迷你筷架，再把筷子垫在架子上——方块本身没有模型 json。
 */
public final class PlateHolderRenderer implements BlockEntityRenderer<PlateHolderBlockEntity> {
    private final ItemRenderer itemRenderer;
    private final BlockRenderDispatcher blocks;

    public PlateHolderRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
        this.blocks = Minecraft.getInstance().getBlockRenderer();
    }

    /** 画哪个模型：见 {@link cn.blockforge.generated.orientshotpotchronicles.hotpot.PlateHolderBlock#modelState}（挖掉时的碎屑也用它）。 */
    public static BlockState modelState(PlateHolderBlockEntity.Placed p) {
        return PlateHolderBlock.modelState(p);
    }

    @Override
    public void render(PlateHolderBlockEntity be, float tickDelta, PoseStack matrices,
                       MultiBufferSource vertexConsumers, int light, int overlay) {
        BlockState holder = be.getBlockState();
        if (!(holder.getBlock() instanceof PlateHolderBlock)) {
            return;
        }
        double lift = PlateHolderBlock.lift(holder);
        int seed = (int) be.getBlockPos().asLong();
        for (PlateHolderBlockEntity.Placed p : be.plates()) {
            matrices.pushPose();
            matrices.translate((p.x - 8) / 16.0, lift / 16.0, (p.z - 8) / 16.0);
            TableBlockRenderers.BlockRenderer blockRenderer = TableBlockRenderers.blockRenderer(p.plate);
            if (blockRenderer != null) {
                blockRenderer.render(be, p, matrices, vertexConsumers, light, overlay, itemRenderer, seed);
                matrices.popPose();
                continue;
            }
            blocks.renderSingleBlock(modelState(p), matrices, vertexConsumers, light, OverlayTexture.NO_OVERLAY);
            TableBlockRenderers.SelfOverlayRenderer overlayRenderer =
                TableBlockRenderers.overlayRenderer(p.self.getItem());
            if (overlayRenderer != null) {
                overlayRenderer.render(p, matrices, vertexConsumers, light);
            } else if (p.self.getItem() instanceof SoupBowlItem bowl) {
                SoupDef def = bowl.soupDef(p.self);
                String raw = bowl.rawSoupId(p.self);
                if ((def != null && def.visual() == SoupVisual.OTHER) || (def == null && raw != null)) {
                    HotPotBlockEntityRenderer.renderBowlSurface(def, matrices, vertexConsumers, light);
                }
            }
            PlateFoodRenderer.render(p.plate.size(), p.axis, p.items, matrices, vertexConsumers, light,
                be.getLevel(), seed, itemRenderer);
            if (!p.chopsticks.isEmpty()) {
                renderChopsticks(p, matrices, vertexConsumers, light);
            }
            matrices.popPose();
        }
    }

    /** 直接摆在桌上的竹筷：方块本身没有模型 json（r136b，2026-11-05 用户），迷你筷架 + 垫在上面的一双筷子全由代码画。 */
    public static void renderChopstickRest(PlateHolderBlockEntity be, PlateHolderBlockEntity.Placed p,
                                           PoseStack matrices, MultiBufferSource buffers,
                                           int light, int overlay, ItemRenderer itemRenderer, int seed) {
        matrices.pushPose();
        matrices.translate(0.5, 0, 0.5);
        // mryt233 改：局部 +x 是筷尖，依照完整四向旋转。
        matrices.mulPose(Axis.YP.rotationDegrees(-90F - p.facing.toYRot()));
        matrices.translate(-0.5, 0, -0.5);
        BlockRenderDispatcher blocks = Minecraft.getInstance().getBlockRenderer();
        renderMiniChopstickRest(blocks, matrices, buffers, light);
        renderTableChopsticks(p, matrices, buffers, light, itemRenderer);
        matrices.popPose();
    }

    // mryt233 改（r146e）：与 viewer/animations.js 共用同一套像素尺寸和变换顺序。
    private static final double LENGTH = 8.5, THICK = 0.55, TIP_THICK = 0.38, GAP = 1.0;
    private static final double HANDLE = LENGTH * 0.45;
    private static final double REST_LEN = 3.8, REST_DEPTH = 1.2, REST_H = 1.2, REST_LIP = 1.6;
    // 支点在全长 88%；鞍谷靠尾端的边缘接触竹条下表面，向前的部分不会穿入竹条。
    private static final double TILT = Math.atan(REST_H / (LENGTH * 0.88));
    private static final double TAIL_X = 8 - LENGTH * Math.cos(TILT) / 2;
    private static final double REST_X = TAIL_X + REST_H / Math.tan(TILT) + 0.55;
    private static final ResourceLocation BAMBOO =
        ResourceLocation.fromNamespaceAndPath("orients_hotpot_chronicles", "textures/block/resting_bamboo.png");

    private void renderChopsticks(PlateHolderBlockEntity.Placed p, PoseStack matrices,
                                  MultiBufferSource buffers, int light) {
        matrices.pushPose();
        matrices.translate(0.5, PlateHolderBlockEntity.heightOf(p) / 16, 0.5);
        matrices.mulPose(Axis.YP.rotationDegrees(-90F - p.chopsticksYaw));
        // 尖端位于碗心；后段横搭近侧碗沿，尾端自然探出。
        matrices.translate(-LENGTH / 16, 0, 0);
        renderBamboo(matrices, buffers, light, p.chopsticks, itemRenderer);
        matrices.popPose();
    }

    private static void renderMiniChopstickRest(BlockRenderDispatcher blocks, PoseStack matrices,
                                                MultiBufferSource buffers, int light) {
        BlockState porcelain = Blocks.SMOOTH_QUARTZ.defaultBlockState();
        BlockState wood = Blocks.DARK_OAK_PLANKS.defaultBlockState();
        double halfL = REST_LEN / 2, halfD = REST_DEPTH / 2;
        miniBox(blocks, matrices, buffers, light, wood, REST_X-halfD-0.1, REST_X+halfD+0.1, 0, 0.35, 8-halfL-0.1, 8+halfL+0.1);
        miniBox(blocks, matrices, buffers, light, porcelain, REST_X-halfD+0.05, REST_X+halfD-0.05, 0.35, REST_H, 8-halfL+0.15, 8+halfL-0.15);
        miniBox(blocks, matrices, buffers, light, porcelain, REST_X-halfD+0.05, REST_X+halfD-0.05, 0.35, REST_LIP, 8-halfL, 8-halfL+0.4);
        miniBox(blocks, matrices, buffers, light, porcelain, REST_X-halfD+0.05, REST_X+halfD-0.05, 0.35, REST_LIP, 8+halfL-0.4, 8+halfL);
    }

    private static void miniBox(BlockRenderDispatcher blocks, PoseStack matrices, MultiBufferSource buffers,
                                int light, BlockState state,
                                double x0, double x1, double y0, double y1, double z0, double z1) {
        matrices.pushPose();
        matrices.translate(x0 / 16, y0 / 16, z0 / 16);
        matrices.scale((float)((x1-x0)/16), (float)((y1-y0)/16), (float)((z1-z0)/16));
        blocks.renderSingleBlock(state, matrices, buffers, light, OverlayTexture.NO_OVERLAY);
        matrices.popPose();
    }

    private static void renderTableChopsticks(PlateHolderBlockEntity.Placed p, PoseStack matrices,
                                              MultiBufferSource buffers, int light, ItemRenderer itemRenderer) {
        matrices.pushPose();
        matrices.translate(TAIL_X / 16, 0, 0.5);
        matrices.mulPose(Axis.ZP.rotation((float)TILT));
        renderBamboo(matrices, buffers, light, p.self, itemRenderer);
        matrices.popPose();
    }

    private static void renderBamboo(PoseStack matrices, MultiBufferSource buffers, int light,
                                     ItemStack stack, ItemRenderer itemRenderer) {
        var vc = buffers.getBuffer(RenderType.entityCutoutNoCull(BAMBOO));
        for (int side : new int[]{-1, 1}) {
            double z = side * (GAP + THICK) / 2;
            bambooBox(matrices, vc, light, 0, HANDLE, THICK, z, 0.25F);
            bambooBox(matrices, vc, light, HANDLE, LENGTH, TIP_THICK, z, 0.75F);
        }
        ItemStack food = Chopsticks.held(stack);
        if (!food.isEmpty()) {
            matrices.pushPose();
            // 菜的厚度垂直，两根筷尖插到菜的近侧边缘；整段跟随桌面竹筷的倾斜。
            matrices.translate(LENGTH / 16, (TIP_THICK / 2 + 1.4) / 16, 0);
            matrices.scale(0.175F, 0.175F, 0.175F);
            FoodBallRenderer.renderFood(itemRenderer, food, ItemDisplayContext.FIXED, light,
                matrices, buffers, null, 0);
            matrices.popPose();
        }
    }

    private static void bambooBox(PoseStack matrices, VertexConsumer vc, int light,
                                   double x0, double x1, double thick, double z, float u) {
        var pose = matrices.last();
        UvWindow uv = bambooUv(u);
        OutwardBoxFaces.emit((float) x0, 0F, (float) (z - thick / 2),
            (float) x1, (float) thick, (float) (z + thick / 2),
            (nx, ny, nz, w, h, ax, ay, az, bx, by, bz, cx, cy, cz, dx, dy, dz) -> {
                bambooVertex(vc, pose, light, uv.u0(), uv.v0(), nx, ny, nz, ax, ay, az);
                bambooVertex(vc, pose, light, uv.u0(), uv.v1(), nx, ny, nz, bx, by, bz);
                bambooVertex(vc, pose, light, uv.u1(), uv.v1(), nx, ny, nz, cx, cy, cz);
                bambooVertex(vc, pose, light, uv.u1(), uv.v0(), nx, ny, nz, dx, dy, dz);
            });
    }

    record UvWindow(float u0, float v0, float u1, float v1) { }

    // mryt233 改：仍取竹柄/竹尖的原色带，不再把四角挤在一个 UV 点。
    static UvWindow bambooUv(float center) {
        float pad = 1F / 32F;
        return new UvWindow(center - pad, .5F - pad, center + pad, .5F + pad);
    }

    private static void bambooVertex(VertexConsumer vc, PoseStack.Pose pose, int light, float u, float v,
                                     float nx, float ny, float nz, float x, float y, float z) {
        vc.addVertex(pose, x / 16F, y / 16F, z / 16F).setColor(255,255,255,255).setUv(u,v)
            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose,nx,ny,nz);
    }

}
