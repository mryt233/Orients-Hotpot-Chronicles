// 作者：mryt233
package cn.blockforge.orient.framework.compat.mixin;

import cn.blockforge.orient.framework.client.ClientContent;
import cn.blockforge.orient.framework.client.LegacyArmorRenderers;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 仅给已登记的围裙等物品替换旧版原版盔甲绘制。 */
@Mixin(HumanoidArmorLayer.class)
abstract class LegacyArmorLayerMixin {
    @Inject(method="renderArmorPiece", at=@At("HEAD"), cancellable=true)
    @SuppressWarnings({"unchecked","rawtypes"})
    private void orient$render(PoseStack pose, MultiBufferSource buffers, LivingEntity entity,
                               EquipmentSlot slot, int light, HumanoidModel oldModel, CallbackInfo ci) {
        ItemStack stack = entity.getItemBySlot(slot);
        if (!(stack.getItem() instanceof ArmorItem)) return;
        ArmorItem armor = (ArmorItem) stack.getItem();
        ClientContent.ArmorModel factory = LegacyArmorRenderers.find(armor);
        if (factory == null || armor.getSlot()!=slot) return;
        HumanoidModel model = factory.model(entity, stack, slot, oldModel);
        if (model == null) return;
        oldModel.copyPropertiesTo(model);
        model.setAllVisible(false);
        model.body.visible = slot==EquipmentSlot.CHEST || slot==EquipmentSlot.LEGS;
        model.head.visible = slot==EquipmentSlot.HEAD;
        model.hat.visible = model.head.visible;
        model.leftArm.visible = model.rightArm.visible = slot==EquipmentSlot.CHEST;
        model.leftLeg.visible = model.rightLeg.visible = slot==EquipmentSlot.LEGS || slot==EquipmentSlot.FEET;
        ResourceLocation name = new ResourceLocation(armor.getMaterial().getName());
        ResourceLocation texture = new ResourceLocation(name.getNamespace(), "textures/models/armor/"+ name.getPath()
            +(slot==EquipmentSlot.LEGS?"_layer_2.png":"_layer_1.png"));
        model.renderToBuffer(pose,buffers.getBuffer(RenderType.armorCutoutNoCull(texture)),light,OverlayTexture.NO_OVERLAY,1,1,1,1);
        ci.cancel();
    }
}
