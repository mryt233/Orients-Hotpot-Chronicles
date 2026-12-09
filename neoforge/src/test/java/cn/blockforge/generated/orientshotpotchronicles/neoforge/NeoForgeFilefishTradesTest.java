// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.neoforge;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.FilefishTrades;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.npc.VillagerTrades;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NeoForgeFilefishTradesTest {
    @Test void exactFisherLevelsDoNotReplaceOrDuplicateTrades() {
        // 不用无加载器的 JVM 引导 NeoForge 世界；原生事件与交易成交另由隔离客户端验证。
        var levels = new Int2ObjectOpenHashMap<List<VillagerTrades.ItemListing>>();
        VillagerTrades.ItemListing original = (v, r) -> null;
        levels.put(4, new ArrayList<>(List.of(original)));
        HotPotNeoForge.addFilefishTrades(false, levels);
        assertEquals(java.util.Set.of(4), levels.keySet());
        HotPotNeoForge.addFilefishTrades(true, levels);
        HotPotNeoForge.addFilefishTrades(true, levels);
        assertEquals(List.of(original, FilefishTrades.EXPERT), levels.get(4));
        assertEquals(List.of(FilefishTrades.MASTER), levels.get(5));
        assertEquals(java.util.Set.of(4, 5), levels.keySet());
    }
}
