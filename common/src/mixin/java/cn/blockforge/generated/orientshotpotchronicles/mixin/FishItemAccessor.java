// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(net.minecraft.world.level.storage.loot.entries.LootItem.class)
public interface FishItemAccessor {
    @Accessor("item") net.minecraft.core.Holder<net.minecraft.world.item.Item> hotpot$fishItem();
}
