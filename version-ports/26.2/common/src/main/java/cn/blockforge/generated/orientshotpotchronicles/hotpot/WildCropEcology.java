// mryt233 改：0.4.2-beta 适配 26.2。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/** 两种加载器共同使用的群系挂载规则；不读配置，也不参与放置抽签。 */
public enum WildCropEcology {
    SCALLION("scallion", 0.45F, 0.90F),
    GREENS("greens", 0.45F, 0.85F),
    SOYBEAN("soybean", 0.50F, 0.85F),
    CILANTRO("cilantro", 0.45F, 0.85F),
    GARLIC("garlic", 0.10F, 0.55F),
    TOMATO("tomato", 0.90F, 2.00F),
    CHILI_PEPPER("chili_pepper", 0.90F, 2.00F),
    PEANUT("peanut", 0.75F, 2.00F),
    ZHE_ER_GEN("zhe_er_gen", 0.45F, 1.00F);

    private static final Map<String, WildCropEcology> BY_ID = Arrays.stream(values())
        .collect(Collectors.toUnmodifiableMap(WildCropEcology::id, Function.identity()));
    public static final Codec<WildCropEcology> CODEC = Codec.STRING.comapFlatMap(id -> {
        var crop = BY_ID.get(id);
        return crop != null ? DataResult.success(crop) : DataResult.error(() -> "Unknown wild crop: " + id);
    }, WildCropEcology::id);

    private static final Set<Identifier> EXCLUDED = vanillaIds(
        // mryt233 改：26.2 主世界标签新增硫磺洞穴，和既有地下群系一样不挂载野植。
        "dripstone_caves", "lush_caves", "deep_dark", "sulfur_caves", "mushroom_fields",
        "snowy_beach", "snowy_plains", "ice_spikes", "snowy_taiga", "grove", "snowy_slopes", "jagged_peaks",
        "frozen_peaks", "frozen_river", "frozen_ocean", "deep_frozen_ocean");
    private static final Set<Identifier> NO_GREENS = vanillaIds("meadow", "cherry_grove");
    // mryt233 改：26.1 的原版森林标签包含苍白之园，不把它当普通森林新增大豆。
    private static final Set<Identifier> NO_SOYBEAN = vanillaIds("dark_forest", "flower_forest", "pale_garden");
    private static final Set<Identifier> NO_CHILI = vanillaIds("badlands", "eroded_badlands");
    private static final Set<Identifier> BEACHES = vanillaIds("beach", "snowy_beach");
    private static final Identifier DESERT = Identifier.withDefaultNamespace("desert");
    private static final TagKey<Biome> SNOW = biomeTag("c", "is_snowy");
    private static final TagKey<Biome> ICE = biomeTag("c", "is_icy");
    private static final TagKey<Biome> WATER_ICE = biomeTag("c", "is_aquatic_icy");
    private static final TagKey<Biome> FLOWER_FOREST = biomeTag("c", "is_flower_forest");
    private static final TagKey<Biome> DESERTS = biomeTag("c", "is_desert");
    private static final TagKey<Biome> WET = biomeTag("c", "is_wet/overworld");
    private static final TagKey<Biome> BEACH = biomeTag("c", "is_beach");
    private static final TagKey<Biome> VANILLA_BEACH = biomeTag("minecraft", "is_beach");

    private final String id;
    private final float minTemperature, maxTemperature;
    private final TagKey<Biome> habitat;
    private final ResourceKey<PlacedFeature> feature;

    WildCropEcology(String id, float minTemperature, float maxTemperature) {
        this.id = id;
        this.minTemperature = minTemperature;
        this.maxTemperature = maxTemperature;
        this.habitat = biomeTag(HotPot.MOD_ID, "has_wild_" + id);
        this.feature = ResourceKey.create(Registries.PLACED_FEATURE, HotPot.id("wild_" + id));
    }

    public String id() { return id; }
    public ResourceKey<PlacedFeature> feature() { return feature; }

    public boolean matches(ResourceKey<Biome> biome, float temperature, Predicate<TagKey<Biome>> hasTag) {
        if (!hasTag.test(habitat) || !(temperature >= minTemperature && temperature <= maxTemperature)) return false;
        var location = biome.identifier();
        // 偏冷的非雪针叶林仍可长大蒜；不能用宽泛的 is_cold/overworld。
        if (EXCLUDED.contains(location) || hasTag.test(SNOW) || hasTag.test(ICE) || hasTag.test(WATER_ICE)) return false;
        return switch (this) {
            case GREENS -> !NO_GREENS.contains(location);
            case SOYBEAN -> !NO_SOYBEAN.contains(location) && !hasTag.test(FLOWER_FOREST);
            case TOMATO -> !DESERT.equals(location) && !hasTag.test(DESERTS) && !hasTag.test(WET);
            case CHILI_PEPPER -> !NO_CHILI.contains(location);
            case ZHE_ER_GEN -> !BEACHES.contains(location) && !hasTag.test(BEACH) && !hasTag.test(VANILLA_BEACH);
            default -> true;
        };
    }

    private static TagKey<Biome> biomeTag(String namespace, String path) {
        return TagKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(namespace, path));
    }

    private static Set<Identifier> vanillaIds(String... ids) {
        return Arrays.stream(ids).map(Identifier::withDefaultNamespace).collect(Collectors.toUnmodifiableSet());
    }
}
