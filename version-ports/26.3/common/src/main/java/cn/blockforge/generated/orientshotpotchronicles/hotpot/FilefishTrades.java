// mryt233 改：26.1 原生接口。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.trading.VillagerTrade;

/** 26.1 的渔夫交易由原版数据注册表加载；两端共用同一组增量标签。 */
public final class FilefishTrades {
    public static final ResourceKey<VillagerTrade> EXPERT = key("fisherman/filefish_expert");
    public static final ResourceKey<VillagerTrade> MASTER = key("fisherman/filefish_master");

    private FilefishTrades() { }

    private static ResourceKey<VillagerTrade> key(String path) {
        return ResourceKey.create(Registries.VILLAGER_TRADE, HotPot.id(path));
    }
}
