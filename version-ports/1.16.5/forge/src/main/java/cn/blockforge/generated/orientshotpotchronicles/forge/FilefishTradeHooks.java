// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.forge;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.FilefishTrades;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraftforge.event.village.VillagerTradesEvent;

final class FilefishTradeHooks {
    private FilefishTradeHooks() { }

    static void addFisherman(VillagerTradesEvent event) {
        if (event.getType() != VillagerProfession.FISHERMAN) return;
        event.getTrades().get(FilefishTrades.EXPERT_LEVEL).add(FilefishTrades.EXPERT);
        event.getTrades().get(FilefishTrades.MASTER_LEVEL).add(FilefishTrades.MASTER);
    }
}
