// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.platform;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.FilefishTrades;
import net.fabricmc.fabric.api.object.builder.v1.trade.TradeOfferHelper;
import net.minecraft.world.entity.npc.VillagerProfession;

final class FilefishTradeHooks {
    private FilefishTradeHooks() { }

    static void install() {
        TradeOfferHelper.registerVillagerOffers(VillagerProfession.FISHERMAN, FilefishTrades.EXPERT_LEVEL,
            trades -> trades.add(FilefishTrades.EXPERT));
        TradeOfferHelper.registerVillagerOffers(VillagerProfession.FISHERMAN, FilefishTrades.MASTER_LEVEL,
            trades -> trades.add(FilefishTrades.MASTER));
    }
}
