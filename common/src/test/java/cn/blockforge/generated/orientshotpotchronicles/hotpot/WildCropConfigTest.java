// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class WildCropConfigTest {
    @TempDir Path directory;
    @BeforeAll static void bootstrap() { Opt3AttributesTest.bootstrapMinecraft(); }
    @AfterEach void reset() { Config.init(directory.resolve("reset"), false); }

    @Test void missingConfigDefaultsAndWritesAllKeys() throws Exception {
        Config.init(directory, false);
        assertTrue(Config.WILD_CROP_IDS.stream().allMatch(Config::wildCropEnabled));
        Config.saveDefaultsIfNeeded();
        var file = directory.resolve(HotPot.MOD_ID + ".json");
        var template = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
        var worldgen = template.getAsJsonObject("worldgen");
        assertTrue(worldgen.get("wild_crops_enabled").getAsBoolean());
        assertEquals(9, worldgen.getAsJsonObject("wild_crops").size());
        assertTrue(Files.readString(file).contains("worldgen.wild_crops.tomato"));
        assertFalse(Config.clientSyncSnapshot().has("worldgen"));
        assertTrue(Config.serverSnapshot().has("worldgen"));
    }

    @Test void individualGlobalInvalidAndBrokenDocumentsAffectRealFilter() throws Exception {
        // false 模拟集成服尚未附着服务器时的线程口径；过滤器仍应只读服务端快照。
        Config.init(directory, false);
        Path file = directory.resolve(HotPot.MOD_ID + ".json");
        var tomato = new WildCropConfigFilter("tomato");
        var garlic = new WildCropConfigFilter("garlic");
        assertTrue(passes(tomato));
        Files.writeString(file, "{\"worldgen\":{\"wild_crops\":{\"tomato\":false}}}");
        assertEquals(0, Config.reload().warnings().size());
        assertFalse(passes(tomato));
        assertTrue(passes(garlic));
        Files.writeString(file, "{\"worldgen\":{\"wild_crops_enabled\":false,\"wild_crops\":{\"garlic\":true}}}");
        assertEquals(0, Config.reload().warnings().size());
        assertFalse(passes(garlic));
        Files.writeString(file, "{\"worldgen\":{\"wild_crops\":{\"tomato\":\"no\",\"tomtao\":false,\"garlic\":false}}}");
        assertEquals(2, Config.reload().warnings().size());
        assertTrue(passes(tomato));
        assertFalse(passes(garlic));
        Files.writeString(file, "{broken");
        assertFalse(Config.reload().warnings().isEmpty());
        Config.saveDefaultsIfNeeded();
        assertTrue(passes(garlic));
        assertEquals("{broken", Files.readString(file));
    }

    @Test void filterCodecRejectsUnknownCropKeys() {
        var codec = WildCropConfigFilter.CODEC.codec();
        assertTrue(codec.parse(JsonOps.INSTANCE, JsonParser.parseString("{\"crop\":\"tomato\"}")).result().isPresent());
        assertTrue(codec.parse(JsonOps.INSTANCE, JsonParser.parseString("{\"crop\":\"tomtao\"}")).error().isPresent());
    }

    private static boolean passes(WildCropConfigFilter filter) {
        return filter.getPositions(null, RandomSource.create(42), BlockPos.ZERO).count() == 1L;
    }
}
