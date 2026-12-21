// mryt233 改：0.4.3-beta 适配 1.16.5。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(net.minecraft.world.level.storage.loot.entries.CompositeEntryBase.class)
public interface FishChildrenAccessor {
    @Accessor("children") net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer[] hotpot$fishChildren();
}
