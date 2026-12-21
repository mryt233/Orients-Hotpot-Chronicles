// mryt233 改：0.4.3-beta 适配 1.16.5。
// 作者：mryt233；mryt233 改（2026-11-10）
package cn.blockforge.generated.orientshotpotchronicles.platform;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.ShrimpFishing;
import net.fabricmc.fabric.api.loot.v1.event.LootTableLoadingCallback;

/** Fabric 原生 modifyPools 保留鱼池的条目、条件和每次仅掉一件的语义。 */
public final class ShrimpLoot {
    /** 保留旧常量入口，数值的唯一定义在公共代码。 */
    public static final int WEIGHT = ShrimpFishing.WEIGHT;
    private static boolean registered;

    private ShrimpLoot() {
    }

    static synchronized void register() {
        if (registered) {
            return;
        }
        registered = true;
        LootTableLoadingCallback.EVENT.register((resourceManager, lootManager, key, builder, source) -> {
            if (key.equals(ShrimpFishing.FISHING_FISH)) {
                java.util.List<net.minecraft.world.level.storage.loot.LootPool> pools =
                    ((cn.blockforge.generated.orientshotpotchronicles.fabric.mixin.FabricLootTableAccessor) (Object) builder).hotpot$getPools();
            ShrimpFishing.Plan plan = new ShrimpFishing.Plan();
        for (int i = 0; i < pools.size(); i++) {
            java.util.Deque<net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer> queue = new java.util.ArrayDeque<>();
            java.util.Collections.addAll(queue, ((cn.blockforge.generated.orientshotpotchronicles.mixin.LootPoolAccessor) pools.get(i)).hotpot$getEntries());
            if (!queue.isEmpty()) plan.nonEmpty(i);
            while (!queue.isEmpty()) {
                Object entry = queue.removeFirst();
                if (entry instanceof cn.blockforge.generated.orientshotpotchronicles.hotpot.FilefishFishing) plan.found(((cn.blockforge.generated.orientshotpotchronicles.hotpot.FilefishFishing) entry).kind());
                else if (entry instanceof cn.blockforge.generated.orientshotpotchronicles.mixin.FishItemAccessor) plan.found(i, ((cn.blockforge.generated.orientshotpotchronicles.mixin.FishItemAccessor) entry).hotpot$fishItem());
                else if (entry instanceof cn.blockforge.generated.orientshotpotchronicles.mixin.FishChildrenAccessor) java.util.Collections.addAll(queue, ((cn.blockforge.generated.orientshotpotchronicles.mixin.FishChildrenAccessor) entry).hotpot$fishChildren());
            }
        }
        if (plan.target() < 0) return;
        cn.blockforge.generated.orientshotpotchronicles.mixin.LootPoolAccessor pool = (cn.blockforge.generated.orientshotpotchronicles.mixin.LootPoolAccessor) pools.get(plan.target());
        java.util.List<net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer> entries = new java.util.ArrayList<>(java.util.Arrays.asList(pool.hotpot$getEntries()));
        plan.append(candidate -> entries.add(candidate.build()));
        pool.hotpot$setEntries(entries.toArray(new net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer[0]));
            }
        });
    }
}
