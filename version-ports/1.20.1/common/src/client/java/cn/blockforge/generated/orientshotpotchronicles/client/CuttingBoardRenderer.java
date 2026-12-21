package cn.blockforge.generated.orientshotpotchronicles.client;

// mryt233 改（2026-11-11）：限定类名改用 import，逻辑不变。
import cn.blockforge.generated.orientshotpotchronicles.hotpot.BoardKnifePose;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.Pounding;
import java.util.EnumMap;
import org.joml.Matrix4f;
import net.minecraft.core.Direction;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.CuttingBoardBlock;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.CuttingBoardBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemDisplayContext;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import com.mojang.math.Axis;

/**
 * 砧板上放着的东西（2026-10-23）：平躺在板面中间，半格大小，像原版物品展示框里的样子；
 * 捣丸子捣到一半时换成捶碎 / 肉浆的样子（用户：每一下都要有变化，而且要和原版食材放上去一样是立体的）。
 * 网页预览 viewer/animations.js 的 cutting_board 场景与本类对应。
 * 作者：mryt233 */
public class CuttingBoardRenderer implements BlockEntityRenderer<CuttingBoardBlockEntity> {
    private final EnumMap<Direction, Matrix4f> knifePoses = new EnumMap<>(Direction.class);

    private final EnumMap<Direction, org.joml.Quaternionf> knifeNormals = new EnumMap<>(Direction.class);

    public CuttingBoardRenderer(BlockEntityRendererProvider.Context ctx) {
        for (Direction side : Direction.Plane.HORIZONTAL) {
            Matrix4f pose = BoardKnifePose.itemTransform(side);
            knifePoses.put(side, pose);
            knifeNormals.put(side, pose.getUnnormalizedRotation(new org.joml.Quaternionf()));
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
                var side = be.getBlockState().getValue(CuttingBoardBlock.FACING);
                matrices.mulPoseMatrix(knifePoses.get(side));
                // 1.20.1 的 mulPoseMatrix 不同步法线；刀位只有正的等比缩放。
                matrices.last().normal().rotate(knifeNormals.get(side));
                // FIXED 会从物品父模型带入额外的 180°；刀位矩阵以 NONE 的居中模型为输入。
                Minecraft.getInstance().getItemRenderer().renderStatic(knife, ItemDisplayContext.NONE, light,
                    OverlayTexture.NO_OVERLAY, matrices, consumers, be.getLevel(), 0);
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
            matrices.mulPose(Axis.YP.rotationDegrees(-away.toYRot()));
            matrices.mulPose(Axis.XP.rotationDegrees(90));
            matrices.scale(0.5F, 0.5F, 0.5F);
            FoodBallRenderer.renderFood(Minecraft.getInstance().getItemRenderer(), stack, ItemDisplayContext.FIXED,
                light, matrices, consumers, be.getLevel(), 0);
        } finally { matrices.popPose(); }
    }
}
