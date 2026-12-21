// mryt233 改：0.4.2-beta 适配 26.3。
// 作者：mryt233；mryt233 改（2026-11-10）
package cn.blockforge.generated.orientshotpotchronicles.neoforge;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.ShrimpFishing;
import cn.blockforge.generated.orientshotpotchronicles.mixin.LootTableAccessor;
import cn.blockforge.generated.orientshotpotchronicles.mixin.LootPoolAccessor;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.LootTableLoadEvent;

import java.util.ArrayList;
import cn.blockforge.generated.orientshotpotchronicles.platform.FishPoolAccess;

/** 原生事件只提供建好的表，虾必须修改既有鱼池，保留访问器适配。通用追加池已由框架消费。 */
public final class NeoForgeLootListeners {
    private static boolean installed = false;

    private NeoForgeLootListeners() {
    }

    public static void install() {
        if (installed) return;
        NeoForge.EVENT_BUS.addListener(NeoForgeLootListeners::onLootTableLoad);
        installed = true;
    }

    private static void onLootTableLoad(LootTableLoadEvent event) {
        if (!ShrimpFishing.FISHING_FISH.equals(event.getName())) return;
        var pools = ((LootTableAccessor) event.getTable()).hotpot$getPools();
        var plan = FishPoolAccess.inspect(pools);
        if (plan.target() < 0) return;
        var pool = (LootPoolAccessor) pools.get(plan.target());
        var entries = new ArrayList<>(pool.hotpot$getEntries());
        plan.append(candidate -> entries.add(candidate.build()));
        if (entries.size() != pool.hotpot$getEntries().size()) pool.hotpot$setEntries(java.util.List.copyOf(entries));
    }
}
