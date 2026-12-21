// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.mixin;

import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.renderer.item.ItemPropertyFunction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ItemProperties.class)
public interface ItemPropertyInvoker {
    @Invoker("register") static void hotpot$register(Item item, ResourceLocation id, ItemPropertyFunction property) {
        throw new AssertionError("旧版物品模型状态登记未接线");
    }
}
