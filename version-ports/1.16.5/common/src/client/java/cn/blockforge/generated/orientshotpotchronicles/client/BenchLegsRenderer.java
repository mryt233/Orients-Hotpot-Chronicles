// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.BenchBlock;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.BenchBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.RenderType;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import cn.blockforge.orient.framework.client.ClientContent.BlockRendererFactory;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.core.Direction;
import com.mojang.math.Vector3f;
import net.minecraft.world.phys.AABB;

/**
 * 条凳的四条斜腿：每头两条，上端在凳面下（y=14、z 6.5 / 9.5），到地面各往前后岔开 2 像素，像「A」字。
 * 单独一张腿在两头；连成长凳时两头的腿往里收 3 像素，中间没有腿（同凳面模型的规则）。
 * 坐标按朝北的模型算，再按 FACING 转（和 blockstate 的 y 旋转一致）。查看器 animations.js 的 benchLegs 是同一份算法。
 */
public final class BenchLegsRenderer extends PartBoundedRenderer<BenchBlockEntity> {
    private static final float LEG_W = 2F;
    private static final float LEG_T = 1.5F;

    public BenchLegsRenderer(net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher context) {
        super(context);
    }

    @Override
    public void render(BenchBlockEntity be, float tickDelta, PoseStack matrices,
                       MultiBufferSource vertexConsumers, int light, int overlay) {
        renderLegs(be.getBlockState(), matrices, vertexConsumers, light);
    }

    @Override
    public AABB getRenderBoundingBox(BenchBlockEntity be) {
        net.minecraft.world.level.block.state.BlockState state = be.getBlockState();
        boolean hasLegs = state.getBlock() instanceof BenchBlock && !(state.getValue(BenchBlock.LEFT) && state.getValue(BenchBlock.RIGHT));
        double foot = hasLegs ? -LEG_T / 2 * BenchBlock.LEG_SPREAD / Math.hypot(BenchBlock.LEG_TOP, BenchBlock.LEG_SPREAD) / 16 : 0;
        return PartLighting.extended(be.getBlockPos(), foot, 1, Direction.NORTH, 0);
    }

    public static void renderLegs(BlockState state, PoseStack matrices, MultiBufferSource vertexConsumers, int light) {
        final Object[] orient$subject1 = new Object[1];
if (!((orient$subject1[0] = state.getBlock()) instanceof BenchBlock)) {
            return;
        }
        TextureAtlasSprite sprite = Minecraft.getInstance().getBlockRenderer().getBlockModelShaper()
            .getParticleIcon(((BenchBlock) orient$subject1[0]).planks().defaultBlockState());
        VertexConsumer vc = vertexConsumers.getBuffer(RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS));
        boolean left = state.getValue(BenchBlock.LEFT);
        boolean right = state.getValue(BenchBlock.RIGHT);
        boolean single = !left && !right;
        float angle = (float) Math.atan2(BenchBlock.LEG_SPREAD, BenchBlock.LEG_TOP);
        float len = (float) Math.hypot(BenchBlock.LEG_SPREAD, BenchBlock.LEG_TOP);
        float yRot = cn.blockforge.orient.framework.pure.Java8.evaluate(() -> { switch (state.getValue(BenchBlock.FACING)) {
            case EAST : return  90F;
            case SOUTH : return  180F;
            case WEST : return  270F;
            default : return  0F;
        } });
        matrices.pushPose();
        matrices.translate(0.5, 0, 0.5);
        matrices.mulPose(Vector3f.YN.rotationDegrees(yRot));
        matrices.translate(-0.5, 0, -0.5);
        float[] ends = new float[2];
        int n = 0;
        if (!left) {
            ends[n++] = single ? 1.5F : 4.5F;
        }
        if (!right) {
            ends[n++] = single ? 12.5F : 9.5F;
        }
        for (int i = 0; i < n; i++) {
            for (int side = 0; side < 2; side++) {
                float zc = side == 0 ? 6.5F : 9.5F;
                float sign = side == 0 ? 1F : -1F;
                matrices.pushPose();
                matrices.translate(ends[i] / 16F, BenchBlock.LEG_TOP / 16F, zc / 16F);
                matrices.mulPose(Vector3f.XP.rotation(sign * angle));
                box(matrices, vc, sprite, light, 0, -len, -LEG_T / 2, LEG_W, 0, LEG_T / 2);
                matrices.popPose();
            }
        }
        matrices.popPose();
    }

    /** 一个贴木板贴图的长方体（像素坐标），每个面按自己的尺寸取贴图。 */
    private static void box(PoseStack matrices, VertexConsumer vc, TextureAtlasSprite s, int light,
                            float x0, float y0, float z0, float x1, float y1, float z1) {
        PoseStack.Pose e = matrices.last();
        // mryt233 改：方块和条凳物品共用这一套外向面；各原角仍取原 UV。
        OutwardBoxFaces.emit(x0, y0, z0, x1, y1, z1,
            (nx, ny, nz, uw, vh, ax, ay, az, bx, by, bz, cx, cy, cz, dx, dy, dz) -> {
                float u0 = s.getU(0F), u1 = s.getU(Math.min(1F, uw / 16F));
                float v0 = s.getV(0F), v1 = s.getV(Math.min(1F, vh / 16F));
                vertex(vc, e, ax / 16F, ay / 16F, az / 16F, u0, v0, light, nx, ny, nz);
                vertex(vc, e, bx / 16F, by / 16F, bz / 16F, u0, v1, light, nx, ny, nz);
                vertex(vc, e, cx / 16F, cy / 16F, cz / 16F, u1, v1, light, nx, ny, nz);
                vertex(vc, e, dx / 16F, dy / 16F, dz / 16F, u1, v0, light, nx, ny, nz);
            });
    }

    private static void vertex(VertexConsumer vc, PoseStack.Pose e, float x, float y, float z, float u, float v,
                               int light, float nx, float ny, float nz) {
        vc.vertex(e.pose(), x, y, z).color(255, 255, 255, 255).uv(u, v)
            .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(e.normal(), nx, ny, nz).endVertex();
    }
}
