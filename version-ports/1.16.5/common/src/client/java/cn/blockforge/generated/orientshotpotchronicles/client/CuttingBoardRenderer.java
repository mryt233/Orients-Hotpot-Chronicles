// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client;

// mryt233 改（2026-11-11）：限定类名改用 import，逻辑不变。
import cn.blockforge.generated.orientshotpotchronicles.hotpot.Pounding;
import java.util.EnumMap;
import com.mojang.math.Matrix4f;
import net.minecraft.core.Direction;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.CuttingBoardBlock;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.CuttingBoardBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import cn.blockforge.orient.framework.client.ClientContent.BlockRendererFactory;
import net.minecraft.client.renderer.block.model.ItemTransforms.TransformType;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import com.mojang.math.Vector3f;

/**
 * 砧板上放着的东西（2026-10-23）：平躺在板面中间，半格大小，像原版物品展示框里的样子；
 * 捣丸子捣到一半时换成捶碎 / 肉浆的样子（用户：每一下都要有变化，而且要和原版食材放上去一样是立体的）。
 * 网页预览 viewer/animations.js 的 cutting_board 场景与本类对应。
 * 作者：mryt233 */
public class CuttingBoardRenderer extends BlockEntityRenderer<CuttingBoardBlockEntity> {
    private final EnumMap<Direction, Matrix4f> knifePoses = new EnumMap<>(Direction.class);

    private final EnumMap<Direction, com.mojang.math.Matrix3f> knifeNormals = new EnumMap<>(Direction.class);

    public CuttingBoardRenderer(net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher ctx) {
        super(ctx);
        for (Direction side : Direction.Plane.HORIZONTAL) {
            Matrix4f pose = BoardKnifeRenderPose.itemTransform(side);
            knifePoses.put(side, pose);
            com.mojang.math.Matrix3f normal = new com.mojang.math.Matrix3f(pose);
            normal.mul(1f/.56f);
            knifeNormals.put(side, normal);
        }
    }

    @Override
    public void render(CuttingBoardBlockEntity be, float tickDelta, PoseStack matrices, MultiBufferSource consumers,
                       int light, int overlay) {
        ItemStack food = be.item();
        ItemStack knife = be.storedKnife();
        // mryt233 改：阶段 0 不做配方查询，空板仍允许显示存放的刀。
        if (food.isEmpty() && knife.isEmpty()) return;
        if (!food.isEmpty()) renderFood(be, food, matrices, consumers, light);
        if (!knife.isEmpty()) {
            matrices.pushPose();
            try {
                net.minecraft.core.Direction side = be.getBlockState().getValue(CuttingBoardBlock.FACING);
                matrices.last().pose().multiply(knifePoses.get(side));
                // 位置矩阵相乘不会同步法线；刀位只有正的等比缩放。
                matrices.last().normal().mul(knifeNormals.get(side));
                // FIXED 会从物品父模型带入额外的 180°；刀位矩阵以 NONE 的居中模型为输入。
                Minecraft.getInstance().getItemRenderer().renderStatic(knife, TransformType.NONE, light,
                    OverlayTexture.NO_OVERLAY, matrices, consumers);
            } finally { matrices.popPose(); }
        }
    }

    static ItemStack displayFood(Level level, ItemStack food, int stage) {
        return stage <= 0 || food.isEmpty() ? food : Pounding.display(level, food, stage);
    }

    private static void renderFood(CuttingBoardBlockEntity be, ItemStack food, PoseStack matrices, MultiBufferSource consumers, int light) {
        ItemStack stack = displayFood(be.getLevel(), food, be.cuts());
        matrices.pushPose();
        try {
            matrices.translate(0.5, CuttingBoardBlock.TOP + 0.02, 0.5);
            Direction away = be.itemFacing().getOpposite();   // 食材独立于砧板朝向。
            matrices.mulPose(Vector3f.YP.rotationDegrees(-away.toYRot()));
            matrices.mulPose(Vector3f.XP.rotationDegrees(90));
            matrices.scale(0.5F, 0.5F, 0.5F);
            FoodBallRenderer.renderFood(Minecraft.getInstance().getItemRenderer(), stack, net.minecraft.client.renderer.block.model.ItemTransforms.TransformType.FIXED,
                light, matrices, consumers, be.getLevel(), 0);
        } finally { matrices.popPose(); }
    }
}
