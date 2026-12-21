// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.neoforge;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.FilefishTrades;
import cn.blockforge.orient.framework.loader.internal.VillagerTradeDeclarations;
import net.minecraft.resources.ResourceLocation;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.npc.VillagerTrades;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NeoForgeFilefishTradesTest {
    @Test void exactFisherLevelsDoNotReplaceOrDuplicateTrades() {
        // 无加载器的 NeoForge 测试 JVM 不引导原生 FeatureFlag；真实职业另由生产专服验证。
        Object fisherman = new Object(), farmer = new Object();
        var declarations = new VillagerTradeDeclarations<ResourceLocation, Object, VillagerTrades.ItemListing>();
        var expert = ResourceLocation.fromNamespaceAndPath("orients_hotpot_chronicles", "filefish_fisherman_expert");
        var master = ResourceLocation.fromNamespaceAndPath("orients_hotpot_chronicles", "filefish_fisherman_master");
        assertTrue(declarations.declare(expert, fisherman, FilefishTrades.EXPERT_LEVEL, FilefishTrades.EXPERT));
        assertTrue(declarations.declare(master, fisherman, FilefishTrades.MASTER_LEVEL, FilefishTrades.MASTER));
        assertFalse(declarations.declare(expert, fisherman, FilefishTrades.EXPERT_LEVEL, FilefishTrades.EXPERT));
        var levels = new Int2ObjectOpenHashMap<List<VillagerTrades.ItemListing>>();
        VillagerTrades.ItemListing original = (v, r) -> null;
        levels.put(4, new ArrayList<>(List.of(original)));
        declarations.apply(farmer, (level, offer) -> fail("污染非渔夫交易"));
        assertEquals(java.util.Set.of(4), levels.keySet());
        declarations.apply(fisherman, (level, offer) ->
            levels.computeIfAbsent(level.intValue(), ignored -> new ArrayList<>()).add(offer));
        assertEquals(List.of("filefish_fisherman_expert", "filefish_fisherman_master"),
            declarations.seal().stream().map(entry -> entry.id().getPath()).toList());
        assertEquals(List.of(original, FilefishTrades.EXPERT), levels.get(4));
        assertEquals(List.of(FilefishTrades.MASTER), levels.get(5));
        assertEquals(java.util.Set.of(4, 5), levels.keySet());
    }
}
