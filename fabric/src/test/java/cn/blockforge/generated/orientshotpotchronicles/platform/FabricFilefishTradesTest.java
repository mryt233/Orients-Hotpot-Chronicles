// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.platform;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.FilefishTrades;
import cn.blockforge.orient.framework.loader.RuntimeEvents;
import cn.blockforge.orient.framework.loader.internal.VillagerTradeDeclarations;
import java.lang.reflect.Proxy;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.VillagerProfession;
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
        var declarations = new VillagerTradeDeclarations<ResourceLocation, VillagerProfession, VillagerTrades.ItemListing>();
        var events = (RuntimeEvents) Proxy.newProxyInstance(RuntimeEvents.class.getClassLoader(), new Class<?>[]{RuntimeEvents.class},
            (proxy, method, args) -> {
                assertEquals("addVillagerTrade", method.getName());
                declarations.declare((ResourceLocation) args[0], (VillagerProfession) args[1],
                    (Integer) args[2], (VillagerTrades.ItemListing) args[3]);
                return null;
            });
        FilefishTrades.register(events);
        FilefishTrades.register(events);
        VillagerTrades.ItemListing original = (v, r) -> null;
        var old = HotPotContent.FILEFISH;
        HotPotContent.FILEFISH = Items.COD;
        try {
            for (var special : List.of(FilefishTrades.EXPERT, FilefishTrades.MASTER)) {
                var entries = new ArrayList<>(List.of(original));
                int selectedLevel = special == FilefishTrades.EXPERT ? 4 : 5;
                declarations.apply(VillagerProfession.FISHERMAN, (level, offer) -> {
                    if (selectedLevel == level) entries.add(offer);
                });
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
