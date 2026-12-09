// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntry;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class FilefishTest {
    @TempDir Path configDir;
    @BeforeAll static void bootstrap() { Opt3AttributesTest.bootstrapMinecraft(); }
    @AfterEach void clearConfig() { Config.clearClient(); Config.setServer(null); }

    @Test void redBrothRequiresRawPeeledFishAndTheCorrectCookedResult() throws Exception {
        var oldPeeled = HotPotContent.PEELED_FILEFISH;
        var oldCooked = HotPotContent.COOKED_PEELED_FILEFISH;
        var oldFlag = HotPotContent.RED_BROTH_FILEFISH;
        HotPotContent.PEELED_FILEFISH = Items.COD;
        HotPotContent.COOKED_PEELED_FILEFISH = Items.COOKED_COD;
        HotPotContent.RED_BROTH_FILEFISH = DataComponentType.<Boolean>builder().persistent(com.mojang.serialization.Codec.BOOL).build();
        try {
            Config.init(configDir, true);
            var peeled = new ItemStack(Items.COD);
            var cooked = new ItemStack(Items.COOKED_COD, 3);
            var spicy = SoupBase.SPICY.def();
            FilefishPairing.mark(peeled, cooked, spicy);
            assertTrue(FilefishPairing.active(cooked.copyWithCount(1)));
            assertEquals(3, cooked.getCount());
            var unpeeled = new ItemStack(Items.SALMON);
            assertFalse(FilefishPairing.qualifies(unpeeled, new ItemStack(Items.COOKED_SALMON), spicy, true));
            assertFalse(FilefishPairing.qualifies(unpeeled, cooked, spicy, true));
            assertFalse(FilefishPairing.qualifies(peeled, cooked, SoupBase.TOMATO.def(), true));
            assertFalse(FilefishPairing.active(new ItemStack(Items.COOKED_COD)));
            var clear = cooked.copy();
            FilefishPairing.mark(peeled, clear, SoupBase.CLEAR.def());
            assertFalse(clear.has(HotPotContent.RED_BROTH_FILEFISH));
            Files.writeString(configDir.resolve(HotPot.MOD_ID+".json"), "{\"filefish\":{\"red_broth_enabled\":false}}");
            assertTrue(Config.reload().warnings().isEmpty());
            assertFalse(FilefishPairing.active(cooked));
            FilefishPairing.mark(peeled, cooked, spicy);
            assertFalse(cooked.has(HotPotContent.RED_BROTH_FILEFISH));
            assertFalse(Config.clientSyncSnapshot().getAsJsonObject("filefish").get("red_broth_enabled").getAsBoolean());
        } finally {
            HotPotContent.PEELED_FILEFISH = oldPeeled;
            HotPotContent.COOKED_PEELED_FILEFISH = oldCooked;
            HotPotContent.RED_BROTH_FILEFISH = oldFlag;
        }
    }

    @Test void remoteViewCopiesServerSettingsWithoutSavingThemLocally() {
        var sync = com.google.gson.JsonParser.parseString("""
            {"filefish":{"red_broth_enabled":false,"red_broth_regen_ticks":300,"red_broth_regen_level":2},
             "loot":{"filefish_fishing":{"weight":21},"shrimp_fishing":{"weight":20}}}
            """).getAsJsonObject();
        Config.acceptServer(sync);
        var view = Config.defaultsCopy();
        Config.displaySyncedFilefish(view);
        assertEquals(sync.get("filefish"), view.get("filefish"));
        assertEquals(21, view.getAsJsonObject("loot").getAsJsonObject("filefish_fishing").get("weight").getAsInt());
        Config.keepLocalFilefishSettings(sync);
        assertFalse(sync.has("filefish"));
        assertFalse(sync.getAsJsonObject("loot").has("filefish_fishing"));
        assertTrue(sync.getAsJsonObject("loot").has("shrimp_fishing"));
    }

    @Test void fishingWeightUpdatesWithoutRebuildingTheEntryAndDoesNotAlterShrimp() throws Exception {
        Config.init(configDir, true);
        var entry = new FilefishFishing.Builder().build();
        var selected = new ArrayList<LootPoolEntry>();
        assertTrue(entry.expand(null, selected::add)); // 无条件条目不访问上下文
        assertEquals(8, selected.getLast().getWeight(3));
        var target = configDir.resolve(HotPot.MOD_ID+".json");
        Files.writeString(target, "{\"loot\":{\"filefish_fishing\":{\"weight\":0}}}");
        assertTrue(Config.reload().warnings().isEmpty());
        assertFalse(entry.expand(null, selected::add));
        assertEquals(1, selected.size());
        Files.writeString(target, "{\"loot\":{\"filefish_fishing\":{\"weight\":41}}}");
        assertTrue(Config.reload().warnings().isEmpty());
        assertTrue(entry.expand(null, selected::add));
        assertEquals(41, selected.getLast().getWeight(0));
        assertEquals(8, selected.getFirst().getWeight(0));
        assertEquals(ShrimpFishing.WEIGHT, Config.lootShrimpFishingWeight());
    }
}
