// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(net.minecraft.world.level.storage.loot.entries.CompositeEntryBase.class)
public interface FishChildrenAccessor {
    @Accessor("children") java.util.List<net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer> hotpot$fishChildren();
}
