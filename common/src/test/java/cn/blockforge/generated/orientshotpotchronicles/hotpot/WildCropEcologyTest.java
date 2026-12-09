// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WildCropEcologyTest {
    private static final Map<String, Set<String>> EXPECTED = Map.ofEntries(
        Map.entry("plains", Set.of("scallion", "greens")), Map.entry("sunflower_plains", Set.of("scallion", "greens")),
        Map.entry("meadow", Set.of("scallion", "garlic")), Map.entry("cherry_grove", Set.of("garlic")),
        Map.entry("forest", Set.of("soybean")), Map.entry("flower_forest", Set.of("greens", "cilantro")),
        Map.entry("birch_forest", Set.of("soybean", "cilantro")), Map.entry("old_growth_birch_forest", Set.of("soybean", "cilantro")),
        Map.entry("dark_forest", Set.of("zhe_er_gen")), Map.entry("river", Set.of("cilantro", "zhe_er_gen")),
        Map.entry("taiga", Set.of("garlic")), Map.entry("old_growth_pine_taiga", Set.of("garlic")),
        Map.entry("old_growth_spruce_taiga", Set.of("garlic")), Map.entry("windswept_forest", Set.of("garlic")),
        Map.entry("savanna", Set.of("tomato", "peanut")), Map.entry("savanna_plateau", Set.of("tomato", "peanut")),
        Map.entry("windswept_savanna", Set.of("tomato", "peanut")), Map.entry("wooded_badlands", Set.of("chili_pepper")),
        Map.entry("jungle", Set.of("chili_pepper", "zhe_er_gen")), Map.entry("bamboo_jungle", Set.of("chili_pepper", "zhe_er_gen")),
        Map.entry("sparse_jungle", Set.of("peanut", "zhe_er_gen")),
        Map.entry("swamp", Set.of("zhe_er_gen")), Map.entry("mangrove_swamp", Set.of("zhe_er_gen")));
    private static Map<String, Set<String>> VANILLA;
    private static Map<String, Set<String>> CONVENTIONS;
    private static final Map<String, Integer> CHANCE = Map.of("scallion", 60, "greens", 64, "soybean", 60,
        "cilantro", 52, "garlic", 48, "tomato", 56, "chili_pepper", 52, "peanut", 52, "zhe_er_gen", 44);

    @BeforeAll static void bootstrap() {
        Opt3AttributesTest.bootstrapMinecraft();
        VANILLA = Arrays.stream(new String[]{"is_overworld", "is_beach", "is_forest", "is_taiga"}).collect(Collectors.toMap(
            name -> "minecraft:" + name, name -> values("minecraft:" + name).entrySet().stream()
                .filter(e -> !e.getKey().startsWith("#")).map(Map.Entry::getKey).collect(Collectors.toUnmodifiableSet())));
        // 双端 1.21.1 缓存的实际自带成员；跨模组新增成员由合成用例和实机注册矩阵另测。
        CONVENTIONS = Map.ofEntries(
            Map.entry("c:is_plains", ids("plains sunflower_plains")), Map.entry("c:is_flower_forest", ids("flower_forest")),
            Map.entry("c:is_swamp", ids("swamp mangrove_swamp")), Map.entry("c:is_desert", ids("desert")),
            Map.entry("c:is_beach", VANILLA.get("minecraft:is_beach")),
            Map.entry("c:is_tree/coniferous", ids("taiga old_growth_pine_taiga old_growth_spruce_taiga snowy_taiga grove")),
            Map.entry("c:is_wet/overworld", ids("swamp mangrove_swamp jungle bamboo_jungle sparse_jungle beach lush_caves dripstone_caves")),
            Map.entry("c:is_snowy", ids("snowy_beach snowy_plains ice_spikes snowy_taiga grove snowy_slopes jagged_peaks frozen_peaks")),
            Map.entry("c:is_icy", ids("ice_spikes frozen_peaks")), Map.entry("c:is_aquatic_icy", ids("frozen_river frozen_ocean deep_frozen_ocean")));
    }

    @Test void everyVanillaOverworldBiomeHasTheExactCropSetAndEightIntervalsStayInRange() {
        var biomes = VanillaRegistries.createLookup().lookupOrThrow(Registries.BIOME);
        var byCrop = Arrays.stream(WildCropEcology.values()).collect(Collectors.toMap(WildCropEcology::id,
            crop -> Set.copyOf(values(HotPot.MOD_ID + ":has_wild_" + crop.id()).keySet())));
        Set<String> overworld = VANILLA.get("minecraft:is_overworld");
        assertEquals(53, overworld.size());
        assertEquals(Set.copyOf(Config.WILD_CROP_IDS), byCrop.keySet());
        for (String id : overworld) {
            var key = biome(id);
            float temperature = biomes.getOrThrow(key).value().getBaseTemperature();
            Set<String> hits = Arrays.stream(WildCropEcology.values()).filter(crop -> crop.matches(key, temperature, tag -> {
                var tl = tag.location().toString();
                for (var group : byCrop.entrySet()) {
                    if (tl.equals(HotPot.MOD_ID + ":has_wild_" + group.getKey())) {
                        return group.getValue().stream().anyMatch(entry -> entry.charAt(0) != '#'
                            ? entry.equals(id) : hasExternal(entry.substring(1), id));
                    }
                }
                return hasExternal(tl, id);
            })).map(WildCropEcology::id).collect(Collectors.toUnmodifiableSet());
            assertEquals(EXPECTED.getOrDefault(key.location().getPath(), Set.of()), hits, id + " @ " + temperature);
        }
        for (String name : new String[]{"plains", "forest", "birch_forest", "meadow", "savanna", "jungle", "river", "mangrove_swamp"}) {
            var chances = EXPECTED.get(name).stream().mapToDouble(crop -> 1.0 / CHANCE.get(crop)).toArray();
            double none = Arrays.stream(chances).map(p -> 1 - p).reduce(1, (a, b) -> a * b);
            double interval = 1 / (1 - none);
            assertTrue(interval >= 24 - 1e-9 && interval <= 60 + 1e-9, name + ": " + interval);
        }
    }

    @Test void floatClosedIntervalsAndOptionalTagsStillRespectBiomeExclusions() {
        float[][] ends = {{.45F,.90F},{.45F,.85F},{.50F,.85F},{.45F,.85F},{.10F,.55F},
                          {.90F,2F},{.90F,2F},{.75F,2F},{.45F,1F}};
        var crops = WildCropEcology.values();
        for (int i = 0; i < crops.length; i++) {
            var crop = crops[i]; float lo = ends[i][0], hi = ends[i][1];
            assertTrue(matches(crop, "test:accepted", lo));
            assertTrue(matches(crop, "test:accepted", hi));
            assertFalse(matches(crop, "test:accepted", Math.nextDown(lo)));
            assertFalse(matches(crop, "test:accepted", Math.nextUp(hi)));
            for (String denied : ids("dripstone_caves lush_caves deep_dark mushroom_fields snowy_beach snowy_plains ice_spikes snowy_taiga grove snowy_slopes jagged_peaks frozen_peaks frozen_river frozen_ocean deep_frozen_ocean")) {
                assertFalse(matches(crop, denied, lo), denied);
            }
            for (String tag : new String[]{"c:is_snowy", "c:is_icy", "c:is_aquatic_icy"})
                assertFalse(matches(crop, "test:snow", lo, tag));
        }
        assertTrue(matches(WildCropEcology.GARLIC, "minecraft:taiga", .25F, "c:is_cold/overworld"));
        assertTrue(matches(WildCropEcology.ZHE_ER_GEN, "minecraft:jungle", .95F));
        assertFalse(matches(WildCropEcology.SOYBEAN, "test:flower_forest", .70F, "c:is_flower_forest"));
        assertFalse(matches(WildCropEcology.TOMATO, "test:wet_savanna", 1.2F, "c:is_wet/overworld"));
        assertFalse(matches(WildCropEcology.TOMATO, "test:dry_desert", 1.2F, "c:is_desert"));
        assertFalse(matches(WildCropEcology.ZHE_ER_GEN, "test:beach", .85F, "c:is_beach"));
        assertTrue(matches(WildCropEcology.CHILI_PEPPER, "minecraft:wooded_badlands", 2F, "minecraft:is_badlands"));
        assertFalse(WildCropEcology.GARLIC.matches(biome("test:forest"), .25F, tag -> false));
    }

    private static boolean matches(WildCropEcology crop, String id, float t, String... more) {
        return crop.matches(biome(id), t, tag -> tag.location().toString().equals(HotPot.MOD_ID + ":has_wild_" + crop.id())
            || Arrays.asList(more).contains(tag.location().toString()));
    }

    private static ResourceKey<net.minecraft.world.level.biome.Biome> biome(String id) {
        return ResourceKey.create(Registries.BIOME, ResourceLocation.parse(id));
    }

    private static boolean hasExternal(String key, String id) {
        return VANILLA.getOrDefault(key, CONVENTIONS.getOrDefault(key, Set.of())).contains(id);
    }

    private static Set<String> ids(String ids) {
        return Arrays.stream(ids.split(" ")).map(id -> "minecraft:" + id).collect(Collectors.toUnmodifiableSet());
    }

    private static Map<String, Boolean> values(String tag) {
        String[] parts = tag.split(":", 2);
        String path = "/data/" + parts[0] + "/tags/worldgen/biome/" + parts[1] + ".json";
        var in = WildCropEcologyTest.class.getResourceAsStream(path);
        assertNotNull(in, path);
        try (var reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
            var raw = JsonParser.parseReader(reader).getAsJsonObject().getAsJsonArray("values");
            var result = new java.util.HashMap<String, Boolean>();
            for (var node : raw) {
                if (node.isJsonPrimitive()) result.put(node.getAsString(), true);
                else {
                    var optional = node.getAsJsonObject();
                    assertFalse(optional.get("required").getAsBoolean(), path);
                    result.put(optional.get("id").getAsString(), false);
                }
            }
            return result;
        } catch (java.io.IOException e) { throw new java.io.UncheckedIOException(e); }
    }
}
