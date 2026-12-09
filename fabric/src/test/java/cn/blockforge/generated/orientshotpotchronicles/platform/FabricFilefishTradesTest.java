// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.platform;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.FilefishTrades;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotContent;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FabricFilefishTradesTest {
    @Test void appendsOneOfferAndKeepsTheOriginal() {
        SharedConstants.tryDetectVersion(); Bootstrap.bootStrap();
        VillagerTrades.ItemListing original = (v, r) -> null;
        var old = HotPotContent.FILEFISH;
        HotPotContent.FILEFISH = Items.COD;
        try {
            for (var special : List.of(FilefishTrades.EXPERT, FilefishTrades.MASTER)) {
                var entries = new ArrayList<>(List.of(original));
                FabricPlatform.addFilefishTrade(entries, special);
                FabricPlatform.addFilefishTrade(entries, special);
                assertEquals(List.of(original, special), entries);
                var trade = entries.getLast().getOffer(null, null);
                assertTrue(trade.getBaseCostA().is(Items.EMERALD));
                assertEquals(special == FilefishTrades.EXPERT ? 3 : 5, trade.getBaseCostA().getCount());
                assertEquals(special == FilefishTrades.EXPERT ? 1 : 2, trade.getResult().getCount());
                assertTrue(trade.getResult().is(Items.COD));
            }
        } finally { HotPotContent.FILEFISH = old; }
    }
}
