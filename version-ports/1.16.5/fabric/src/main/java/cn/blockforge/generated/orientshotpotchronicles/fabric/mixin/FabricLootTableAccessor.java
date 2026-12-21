// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.fabric.mixin;

import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import java.util.List;

@Mixin(LootTable.Builder.class)
public interface FabricLootTableAccessor {
    @Accessor("pools") List<LootPool> hotpot$getPools();
}
