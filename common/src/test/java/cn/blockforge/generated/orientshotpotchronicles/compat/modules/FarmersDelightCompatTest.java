// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.compat.modules;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotFuel;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.SoupBase;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FarmersDelightCompatTest {
    @BeforeAll static void bootstrap() { SharedConstants.tryDetectVersion(); Bootstrap.bootStrap(); }

    @Test void rawTomatoNeverRegisteredAsBrothSource() {
        var mod = Map.of("tomato", Items.BEETROOT, "tomato_sauce", Items.HONEY_BOTTLE,
            "rich_soup", Items.MUSHROOM_STEW, "cabbage_leaf", Items.KELP);
        Map<Item, SoupBase> sources = new HashMap<>();
        Map<Item, HotPotFuel> fuels = new HashMap<>();
        assertEquals(2, FarmersDelightCompat.registerSources(mod::get, sources::put, fuels::put));
        assertFalse(sources.containsKey(Items.BEETROOT));
        assertEquals(SoupBase.TOMATO, sources.get(Items.HONEY_BOTTLE));
        assertEquals(SoupBase.MUSHROOM, sources.get(Items.MUSHROOM_STEW));
        assertEquals(HotPotFuel.WOOD, fuels.get(Items.KELP));
        assertEquals(0, FarmersDelightCompat.registerSources(Map.of("tomato", (Item) Items.BEETROOT)::get,
            (item, soup) -> fail("生番茄不能替代缺失的番茄酱"), (item, fuel) -> fail("没有燃料")));
    }
}
