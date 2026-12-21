// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.mixin;

import cn.blockforge.generated.orientshotpotchronicles.client.KnifeHandModel;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.renderer.block.model.ItemTransforms.TransformType;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** 只选择模型，不改变原版手部姿态、光照、附魔或绘制流程。 */
@Mixin(ItemRenderer.class)
abstract class KnifeHandModelMixin {
    @ModifyVariable(method = "render", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private BakedModel hotpot$knifeHand(BakedModel model, ItemStack stack, TransformType context) {
        return KnifeHandModel.select(model, stack, context);
    }
}
