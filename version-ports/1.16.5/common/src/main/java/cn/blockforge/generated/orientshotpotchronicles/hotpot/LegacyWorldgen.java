// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import net.minecraft.core.Registry;
import net.minecraft.data.BuiltinRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.blockplacers.SimpleBlockPlacer;
import net.minecraft.world.level.levelgen.feature.configurations.DecoratorConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.stateproviders.SimpleStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.levelgen.feature.trunkplacers.StraightTrunkPlacer;
import net.minecraft.world.level.levelgen.placement.ChanceDecoratorConfiguration;
import net.minecraft.world.level.levelgen.placement.FeatureDecorator;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/** 1.16.5 使用已配置特性；高度和稀有度仍在原版世界生成流水线。 */
public final class LegacyWorldgen {
    private static final Set<String> ORANGE_BIOMES = biomes("forest", "flower_forest", "plains", "jungle_edge", "jungle");
    // mryt233 改：橙树保持原始分布；野生作物另用九种精确群系与闭温区。
    private static final ResourceLocation ORANGE_CHECKED = HotPot.id("orange_tree_checked");
    private static final Map<ResourceLocation, WildCropEcology> CROPS = new LinkedHashMap<>();
    private static final Set<ResourceLocation> FEATURES = new LinkedHashSet<>();
    private static ConfiguredFeature<TreeConfiguration, ?> orangeTree;

    private LegacyWorldgen() {}
    private static Set<String> biomes(String... names) {
        return Collections.unmodifiableSet(new LinkedHashSet<>(Arrays.asList(names)));
    }
    public static void register() { register(true); }
    public static void register(boolean installDecorator) {
        if (orangeTree != null) throw new IllegalStateException("world features already registered");
        if (installDecorator) Registry.register(Registry.DECORATOR, WildCropConfigFilter.ID, WildCropConfigFilter.TYPE);
        WeightedStateProvider foliage = new WeightedStateProvider();
        int[] weights = {5, 2, 2, 3};
        for (int stage = 0; stage < weights.length; stage++) {
            foliage.add(HotPotContent.ORANGE_LEAVES.defaultBlockState().setValue(OrangeLeavesBlock.STAGE, stage), weights[stage]);
        }
        TreeConfiguration config = new TreeConfiguration.TreeConfigurationBuilder(
            new SimpleStateProvider(HotPotContent.ORANGE_LOG.defaultBlockState()), foliage,
            new OrangeFoliagePlacer(UniformInt.fixed(1), UniformInt.fixed(0), 2, 0.65F, 0.45F),
            new StraightTrunkPlacer(2, 0, 0), new TwoLayersFeatureSize(1, 0, 1)).ignoreVines().build();
        orangeTree = Feature.TREE.configured(config);
        BuiltinRegistries.register(BuiltinRegistries.CONFIGURED_FEATURE, HotPot.id("orange_tree"), orangeTree);
        put(ORANGE_CHECKED, dispersed(orangeTree, 24));
        for (WildCropEcology crop : WildCropEcology.values()) registerCrop(crop);
    }
    private static void registerCrop(WildCropEcology crop) {
        ResourceLocation id = crop.feature();
        Block block = Registry.BLOCK.getOptional(id).orElseThrow(() -> new IllegalStateException("Missing wild plant: " + id));
        RandomPatchConfiguration config = new RandomPatchConfiguration.GrassConfigurationBuilder(
            new SimpleStateProvider(block.defaultBlockState()), SimpleBlockPlacer.INSTANCE)
            .tries(crop.tries()).xspread(5).yspread(2).zspread(5).noProjection().build();
        ConfiguredFeature<?,?> patch = Feature.RANDOM_PATCH.configured(config)
            .decorated(FeatureDecorator.HEIGHTMAP_WORLD_SURFACE.configured(DecoratorConfiguration.NONE))
            .decorated(FeatureDecorator.SQUARE.configured(DecoratorConfiguration.NONE))
            .decorated(WildCropConfigFilter.TYPE.configured(new WildCropConfigFilter(crop.id(), crop.baseChance())));
        put(id, patch);
        CROPS.put(id, crop);
    }
    private static ConfiguredFeature<?,?> dispersed(ConfiguredFeature<?,?> feature, int rarity) {
        return feature.decorated(FeatureDecorator.HEIGHTMAP_WORLD_SURFACE.configured(DecoratorConfiguration.NONE))
            .decorated(FeatureDecorator.SQUARE.configured(DecoratorConfiguration.NONE))
            .decorated(FeatureDecorator.CHANCE.configured(new ChanceDecoratorConfiguration(rarity)));
    }
    private static void put(ResourceLocation id, ConfiguredFeature<?,?> feature) {
        BuiltinRegistries.register(BuiltinRegistries.CONFIGURED_FEATURE, id, feature);
        FEATURES.add(id);
    }
    public static Set<ResourceLocation> features() { return Collections.unmodifiableSet(FEATURES); }
    public static boolean matches(ResourceLocation feature, ResourceLocation biome, float temperature, boolean snowy) {
        if (ORANGE_CHECKED.equals(feature)) {
            return biome != null && "minecraft".equals(biome.getNamespace()) && ORANGE_BIOMES.contains(biome.getPath());
        }
        WildCropEcology crop = CROPS.get(feature);
        return crop != null && crop.matches(biome, temperature, snowy);
    }
    public static ConfiguredFeature<TreeConfiguration, ?> orangeTree() { return orangeTree; }
}
