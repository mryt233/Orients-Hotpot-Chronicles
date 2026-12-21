// 作者：mryt233；mryt233 改（批 2C）
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import cn.blockforge.orient.framework.pure.ConfigStore;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class WildCropConfigTest {
    @TempDir Path directory;
    @BeforeAll static void bootstrap() { Opt3AttributesTest.bootstrapMinecraft(); }
    @AfterEach void reset() { Config.clearClient(); Config.setServer(null); }

    @Test void missingConfigDefaultsAndWritesAllKeys() throws Exception {
        Config.init(directory, false);
        assertTrue(Config.WILD_CROP_IDS.stream().allMatch(Config::wildCropEnabled));
        Config.saveDefaultsIfNeeded();
        var file = directory.resolve(HotPot.MOD_ID + ".json");
        var template = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
        var worldgen = template.getAsJsonObject("worldgen");
        assertTrue(worldgen.get("wild_crops_enabled").getAsBoolean());
        assertEquals(1.0, worldgen.get("wild_crop_density_multiplier").getAsDouble());
        assertEquals(9, worldgen.getAsJsonObject("wild_crops").size());
        assertTrue(Files.readString(file).contains("worldgen.wild_crops.tomato"));
        assertEquals(9, Config.serverSnapshot().getAsJsonObject("worldgen").getAsJsonObject("wild_crops").size());
    }

    @Test void individualGlobalInvalidAndBrokenDocumentsAffectRealLegacyFilter() throws Exception {
        Config.init(directory, false);
        Path file = directory.resolve(HotPot.MOD_ID + ".json");
        var tomato = decode("tomato", null);
        var garlic = decode("garlic", null);
        assertTrial(tomato, 0.999F, true, 0);
        Files.writeString(file, "{\"worldgen\":{\"wild_crops\":{\"tomato\":false}}}");
        assertEquals(0, Config.reload().warnings().size());
        assertTrial(tomato, 0F, false, 0);
        assertTrial(garlic, 0.999F, true, 0);
        Files.writeString(file, "{\"worldgen\":{\"wild_crops_enabled\":false,\"wild_crops\":{\"garlic\":true}}}");
        assertEquals(0, Config.reload().warnings().size());
        assertTrial(garlic, 0F, false, 0);
        Files.writeString(file, "{\"worldgen\":{\"wild_crops\":{\"tomato\":\"no\",\"tomtao\":false,\"garlic\":false}}}");
        assertEquals(2, Config.reload().warnings().size());
        assertTrial(tomato, 0F, true, 0);
        assertTrial(garlic, 0F, false, 0);
        Files.writeString(file, "{broken");
        var bad = Config.reload();
        assertEquals(cn.blockforge.orient.framework.pure.ConfigStore.SaveStatus.FAILED, bad.saveStatus());
        assertFalse(bad.reason().isBlank());
        Config.saveDefaultsIfNeeded();
        assertTrial(garlic, 0F, false, 0);
        assertEquals("{broken", Files.readString(file));
    }

    @Test void optionalChanceHasOneDrawAtStrictBoundaryAndClampsToOne() throws Exception {
        Config.init(directory, false);
        var nominal = decode("scallion", 60);
        assertTrial(nominal, Math.nextDown(1F / 60), true, 1);
        assertTrial(nominal, 1F / 60, false, 1);
        var controlled = decode("soybean", 2);
        load(true, 0.25, true);
        assertTrial(controlled, Math.nextDown(0.125F), true, 1);
        assertTrial(controlled, 0.125F, false, 1);
        load(true, 2, true);
        assertTrial(controlled, Math.nextDown(1F), true, 1);
        load(true, 4, true);
        assertTrial(controlled, Math.nextDown(1F), true, 1);
        assertTrial(decode("soybean", null), Math.nextDown(1F), true, 0);
        load(true, 0, true);
        assertTrial(controlled, 0F, false, 0);
        assertTrial(decode("soybean", null), 0F, false, 0);
        load(true, 4, false);
        assertTrial(controlled, 0F, false, 0);
        load(false, 4, true);
        assertTrial(controlled, 0F, false, 0);
    }

    @Test void legacyFormatsRoundTripAndInvalidAgricultureIsRejected() {
        var codec = WildCropConfigFilter.CODEC.codec();
        for (String raw : new String[]{"{\"crop\":\"tomato\"}", "{\"crop\":\"tomato\",\"base_chance\":56}"}) {
            var json = JsonParser.parseString(raw);
            var filter = codec.parse(JsonOps.INSTANCE, json).getOrThrow();
            assertEquals(json, codec.encodeStart(JsonOps.INSTANCE, filter).getOrThrow());
        }
        for (String raw : new String[]{"{\"crop\":\"tomtao\"}", "{\"crop\":\"tomato\",\"base_chance\":0}",
            "{\"crop\":\"tomato\",\"base_chance\":-1}", "{\"crop\":\"tomato\",\"base_chance\":\"invalid\"}"}) {
            assertTrue(codec.parse(JsonOps.INSTANCE, JsonParser.parseString(raw)).error().isPresent(), raw);
        }
    }

    @Test void validatesReloadAndOnlyProjectsDensityToClient() throws Exception {
        Config.init(directory, false);
        load(true, 2.5, true);
        var wire = Config.clientSyncSnapshot();
        assertEquals(1, wire.getAsJsonObject("worldgen").size());
        assertEquals(2.5, wire.getAsJsonObject("worldgen").get("wild_crop_density_multiplier").getAsDouble());
        assertTrue(Config.hasAuthorityChanges(wire));
        Config.acceptServer(wire);
        load(true, 0, true); // 服务端为 0，但客户端上一代仍显示 2.5。
        var view = Config.defaultsCopy();
        Config.displaySyncedWildCropDensity(view);
        assertEquals(2.5, view.getAsJsonObject("worldgen").get("wild_crop_density_multiplier").getAsDouble());
        assertTrial(decode("soybean", 1), 0F, false, 0);
        Config.clearClient();
        Config.displaySyncedWildCropDensity(view);
        assertEquals(1.0, view.getAsJsonObject("worldgen").get("wild_crop_density_multiplier").getAsDouble());
        for (String invalid : new String[]{"-0.1", "4.01", "\"2\""}) {
            Files.writeString(directory.resolve(HotPot.MOD_ID + ".json"),
                "{\"worldgen\":{\"wild_crop_density_multiplier\":" + invalid + "}}");
            assertEquals(1, Config.reload().warnings().size());
            assertEquals(1F, Config.wildCropMultiplier("soybean"));
        }
    }

    @Test void generationWorkerNeverCombinesDisagreeingSnapshots() throws Exception {
        Config.init(directory, false);
        // 不靠磁盘读写时机；直接交替发布三份各自都不许生成的有效配置。
        var field = Config.class.getDeclaredField("STORE");
        field.setAccessible(true);
        var store = (ConfigStore) field.get(null);
        var a = data(true, 0, true);
        var b = data(false, 4, true);
        var c = data(true, 4, false);
        store.replaceServer(a);
        var start = new CountDownLatch(1);
        var worker = new FutureTask<>(() -> {
            start.await();
            var filter = decode("soybean", 1);
            var random = new Draw(0F);
            for (int i = 0; i < 50_000; i++) assertEquals(0, filter.getPositions(null, random, BlockPos.ZERO).count());
            assertEquals(0, random.calls);
            return null;
        });
        Thread.ofPlatform().name("worldgen-test-reader").start(worker);
        start.countDown();
        for (int i = 0; i < 1_200; i++) store.replaceServer(switch (i % 3) { case 0 -> b; case 1 -> c; default -> a; });
        worker.get();
    }

    private void load(boolean total, double multiplier, boolean crop) throws Exception {
        Files.writeString(directory.resolve(HotPot.MOD_ID + ".json"), data(total, multiplier, crop).toString());
        assertTrue(Config.reload().warnings().isEmpty());
    }

    private static JsonObject data(boolean total, double multiplier, boolean crop) {
        var data = new JsonObject();
        var worldgen = ConfigStore.make(data, "worldgen");
        worldgen.addProperty("wild_crops_enabled", total);
        worldgen.addProperty("wild_crop_density_multiplier", multiplier);
        ConfigStore.make(worldgen, "wild_crops").addProperty("soybean", crop);
        return data;
    }

    private static WildCropConfigFilter decode(String crop, Integer chance) {
        var json = new JsonObject();
        json.addProperty("crop", crop);
        if (chance != null) json.addProperty("base_chance", chance);
        return WildCropConfigFilter.CODEC.codec().parse(JsonOps.INSTANCE, json).getOrThrow();
    }

    private static void assertTrial(WildCropConfigFilter filter, float value, boolean expected, int draws) {
        var random = new Draw(value);
        assertEquals(expected ? 1 : 0, filter.getPositions(null, random, BlockPos.ZERO).count());
        assertEquals(draws, random.calls);
    }

    private static final class Draw extends LegacyRandomSource {
        private final float value;
        private int calls;
        private Draw(float value) { super(0); this.value = value; }
        @Override public float nextFloat() { calls++; return value; }
    }
}
