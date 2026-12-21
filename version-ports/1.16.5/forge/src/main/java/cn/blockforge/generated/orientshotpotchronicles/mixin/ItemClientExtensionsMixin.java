// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.mixin;

import cn.blockforge.orient.framework.client.ClientItemRenderers;
import cn.blockforge.orient.framework.platform.forge.ForgeClientExtensions;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.ItemTransforms.TransformType;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 1.16.5 在自定义模型的原版绘制入口调用本模组登记的渲染器。 */
@Mixin(BlockEntityWithoutLevelRenderer.class)
abstract class ItemClientExtensionsMixin {
    @Inject(method="renderByItem", at=@At("HEAD"), cancellable=true)
    private void orient$render(ItemStack stack, TransformType context, PoseStack pose,
                               MultiBufferSource buffers, int light, int overlay, CallbackInfo ci) {
        ClientItemRenderers.Renderer renderer = ForgeClientExtensions.renderer(stack.getItem());
        if (renderer != null) {
            renderer.render(stack, context, pose, buffers, light, overlay);
            ci.cancel();
        }
    }
}
