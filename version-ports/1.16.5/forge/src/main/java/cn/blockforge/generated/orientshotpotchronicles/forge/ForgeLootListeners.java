// mryt233 改：0.4.3-beta 适配 1.16.5。
// 作者：mryt233；mryt233 改（2026-11-10）
package cn.blockforge.generated.orientshotpotchronicles.forge;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.ShrimpFishing;
import cn.blockforge.generated.orientshotpotchronicles.mixin.LootPoolAccessor;
import cn.blockforge.generated.orientshotpotchronicles.mixin.LootTableAccessor;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.LootTableLoadEvent;
import java.util.ArrayList;
import java.util.Arrays;

/** 原生事件只提供建好的表，虾必须修改既有鱼池，保留访问器适配。通用追加池已由框架消费。 */
public final class ForgeLootListeners {
    private static boolean installed;

    private ForgeLootListeners() {
    }

    public static synchronized void install() {
        if (installed) {
            return;
        }
        installed = true;
        MinecraftForge.EVENT_BUS.addListener(ForgeLootListeners::onLootTableLoad);
    }

    private static void onLootTableLoad(LootTableLoadEvent event) {
        if (!ShrimpFishing.FISHING_FISH.equals(event.getName())) {
            return;
        }
        java.util.List<net.minecraft.world.level.storage.loot.LootPool> pools = ((LootTableAccessor) event.getTable()).hotpot$getPools();
        ShrimpFishing.Plan plan = new ShrimpFishing.Plan();
        for (int i = 0; i < pools.size(); i++) {
            java.util.Deque<net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer> queue = new java.util.ArrayDeque<>();
            queue.addAll(((cn.blockforge.generated.orientshotpotchronicles.mixin.LootPoolAccessor) pools.get(i)).hotpot$getEntries());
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
        java.util.List<net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer> entries = new java.util.ArrayList<>(pool.hotpot$getEntries());
        plan.append(candidate -> entries.add(candidate.build()));
        pool.hotpot$setEntries(entries);
    }
}
