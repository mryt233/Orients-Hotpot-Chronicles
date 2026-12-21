// mryt233 改：0.4.2-beta 适配 26.3。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client;

import cn.blockforge.orient.framework.client.RenderFrame;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotContent;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** 裸物品走原版平面模型；摆放或夹住的丸子和虾滑用同一个立体模型。 */
final class FoodBallRenderer {
    static final float DIAMETER = 6F / 16F;
    record Box(float x0, float y0, float z0, float x1, float y1, float z1) {}
    static final List<Box> BOXES = List.of(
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
    static void renderFood(ItemStack stack, ItemDisplayContext context, int light,
                           PoseStack pose, RenderFrame buffers, Level level, int seed) {
        if (isBall(stack)) {
            // mryt233 改：沿用 26.3 原生物品提取，不修改 RenderFrame。
            var state = new net.minecraft.client.renderer.item.ItemStackRenderState();
            net.minecraft.client.Minecraft.getInstance().getItemModelResolver().updateForTopItem(state, stack, context, level, null, seed);
            var material = state.pickParticleMaterial(net.minecraft.util.RandomSource.create(0));
            if (material == null) { buffers.item(state, light, OverlayTexture.NO_OVERLAY, pose); return; }
            renderBall(material.sprite(), pose, buffers, light);
        } else {
            buffers.item(stack, context, light, OverlayTexture.NO_OVERLAY, pose, level, seed);
        }
    }

    /** 精灵由当前物品模型提供，不缓存，重载资源包后仍使用当前图集。 */
    static void renderBall(TextureAtlasSprite sprite, PoseStack pose, RenderFrame buffers, int light) {
        var out = buffers.getBuffer(RenderTypes.entityCutout(sprite.atlasLocation()));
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
