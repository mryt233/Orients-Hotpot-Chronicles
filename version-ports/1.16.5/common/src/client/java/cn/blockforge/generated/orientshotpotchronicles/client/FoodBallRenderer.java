// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotContent;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.item.Item;
import net.minecraft.client.renderer.block.model.ItemTransforms.TransformType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** 裸物品走原版平面模型；摆放或夹住的丸子和虾滑用同一个立体模型。 */
final class FoodBallRenderer {
    static final float DIAMETER = 6F / 16F;
    static final class Box {
        private final float x0;
        private final float y0;
        private final float z0;
        private final float x1;
        private final float y1;
        private final float z1;
        Box(float x0, float y0, float z0, float x1, float y1, float z1) {
            this.x0 = x0;
            this.y0 = y0;
            this.z0 = z0;
            this.x1 = x1;
            this.y1 = y1;
            this.z1 = z1;
        }
        public float x0() { return x0; }
        public float y0() { return y0; }
        public float z0() { return z0; }
        public float x1() { return x1; }
        public float y1() { return y1; }
        public float z1() { return z1; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            Box value = (Box) other;
            return true && java.util.Objects.equals(x0, value.x0) && java.util.Objects.equals(y0, value.y0) && java.util.Objects.equals(z0, value.z0) && java.util.Objects.equals(x1, value.x1) && java.util.Objects.equals(y1, value.y1) && java.util.Objects.equals(z1, value.z1);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(x0);
            hash = 31 * hash + java.util.Objects.hashCode(y0);
            hash = 31 * hash + java.util.Objects.hashCode(z0);
            hash = 31 * hash + java.util.Objects.hashCode(x1);
            hash = 31 * hash + java.util.Objects.hashCode(y1);
            hash = 31 * hash + java.util.Objects.hashCode(z1);
            return hash;
        }
        @Override public String toString() { return "Box[" + "x0=" + x0 + ", y0=" + y0 + ", z0=" + z0 + ", x1=" + x1 + ", y1=" + y1 + ", z1=" + z1 + "]"; }
}
    static final List<Box> BOXES = cn.blockforge.orient.framework.pure.Java8.list(
        new Box(6, 5, 6, 10, 11, 10),
        new Box(5, 6, 6, 11, 10, 10),
        new Box(6, 6, 5, 10, 10, 11),
        new Box(5.5F, 5.5F, 5.5F, 10.5F, 10.5F, 10.5F)
    );

    private FoodBallRenderer() {}

    static boolean isBall(ItemStack stack) {
        return !stack.isEmpty() && isBall(stack.getItem());
    }

    static boolean isBall(Item item) {
        // 直接比较登记结果，不按名字猜测；也不在注册前缓存尚未赋值的字段。
        return item != null && (item == HotPotContent.BEEF_MEATBALL
            || item == HotPotContent.PORK_MEATBALL || item == HotPotContent.MUTTON_MEATBALL || item == HotPotContent.FISH_BALL
            || item == HotPotContent.CILANTRO_BEEF_MEATBALL || item == HotPotContent.CILANTRO_PORK_MEATBALL
            || item == HotPotContent.CILANTRO_MUTTON_MEATBALL || item == HotPotContent.CILANTRO_FISH_BALL
            || item == HotPotContent.COOKED_BEEF_MEATBALL || item == HotPotContent.COOKED_PORK_MEATBALL
            || item == HotPotContent.COOKED_MUTTON_MEATBALL || item == HotPotContent.COOKED_FISH_BALL
            || item == HotPotContent.COOKED_CILANTRO_BEEF_MEATBALL || item == HotPotContent.COOKED_CILANTRO_PORK_MEATBALL
            || item == HotPotContent.COOKED_CILANTRO_MUTTON_MEATBALL || item == HotPotContent.COOKED_CILANTRO_FISH_BALL
            || item == HotPotContent.SHRIMP_PASTE || item == HotPotContent.COOKED_SHRIMP_PASTE);
    }

    /** 仅由摆放和夹菜的渲染器调用；非丸类仍保留原显示变换和模型种子。 */
    static void renderFood(ItemRenderer renderer, ItemStack stack, net.minecraft.client.renderer.block.model.ItemTransforms.TransformType context, int light,
                           PoseStack pose, MultiBufferSource buffers, Level level, int seed) {
        if (isBall(stack)) {
            renderBall(renderer.getModel(stack, null, null).getParticleIcon(), pose, buffers, light);
        } else {
            renderer.renderStatic(null, stack, context, false, pose, buffers, level, light, OverlayTexture.NO_OVERLAY);
        }
    }

    /** 精灵由当前物品模型提供，不缓存，重载资源包后仍使用当前图集。 */
    static void renderBall(TextureAtlasSprite sprite, PoseStack pose, MultiBufferSource buffers, int light) {
        com.mojang.blaze3d.vertex.VertexConsumer out = buffers.getBuffer(RenderType.entityCutout(TextureAtlas.LOCATION_BLOCKS));
        pose.pushPose();
        try {
            // 与旧模型的 FIXED（无附加变换）和 NONE 对齐：模型中心在调用者的原点。
            pose.translate(-0.5, -0.5, -0.5);
            for (Box box : BOXES) {
                RendererBoxes.box(pose, out, sprite, light,
                    box.x0(), box.y0(), box.z0(), box.x1(), box.y1(), box.z1(), 0xFFFFFFFF);
            }
        } finally {
            pose.popPose();
        }
    }
}
