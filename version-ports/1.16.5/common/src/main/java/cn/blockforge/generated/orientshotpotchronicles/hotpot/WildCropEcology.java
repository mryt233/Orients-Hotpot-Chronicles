// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;

/** 1.16.5 原版群系 ID；现代无同名群系时不扩成宽泛的气候标签。 */
public enum WildCropEcology {
    SCALLION("scallion", .45F, .90F, 60, 20, "plains", "sunflower_plains"),
    GREENS("greens", .45F, .85F, 64, 20, "plains", "sunflower_plains", "flower_forest"),
    SOYBEAN("soybean", .50F, .85F, 60, 24, "forest", "wooded_hills", "birch_forest", "birch_forest_hills", "tall_birch_forest", "tall_birch_hills"),
    CILANTRO("cilantro", .45F, .85F, 52, 24, "flower_forest", "birch_forest", "birch_forest_hills", "tall_birch_forest", "tall_birch_hills", "river"),
    GARLIC("garlic", .10F, .55F, 48, 24, "taiga", "taiga_hills", "taiga_mountains", "giant_tree_taiga", "giant_tree_taiga_hills", "giant_spruce_taiga", "giant_spruce_taiga_hills", "wooded_mountains"),
    TOMATO("tomato", .90F, 2F, 56, 22, "savanna", "savanna_plateau", "shattered_savanna", "shattered_savanna_plateau"),
    CHILI_PEPPER("chili_pepper", .90F, 2F, 52, 22, "jungle", "jungle_hills", "modified_jungle", "bamboo_jungle", "bamboo_jungle_hills", "wooded_badlands_plateau", "modified_wooded_badlands_plateau"),
    PEANUT("peanut", .75F, 2F, 52, 20, "savanna", "savanna_plateau", "shattered_savanna", "shattered_savanna_plateau", "jungle_edge", "modified_jungle_edge"),
    ZHE_ER_GEN("zhe_er_gen", .45F, 1F, 44, 24, "swamp", "swamp_hills", "dark_forest", "dark_forest_hills", "jungle", "jungle_hills", "modified_jungle", "bamboo_jungle", "bamboo_jungle_hills", "river");

    private final String id;
    private final float min, max;
    private final int chance, tries;
    private final Set<String> biomes;

    WildCropEcology(String id, float min, float max, int chance, int tries, String... biomes) {
        this.id=id; this.min=min; this.max=max; this.chance=chance; this.tries=tries;
        this.biomes=Collections.unmodifiableSet(new HashSet<>(Arrays.asList(biomes)));
    }

    public String id() { return id; }
    public int baseChance() { return chance; }
    public int tries() { return tries; }
    public ResourceLocation feature() { return HotPot.id("wild_" + id); }

    public boolean matches(ResourceLocation biome, float temperature, boolean snowy) {
        return biome != null && "minecraft".equals(biome.getNamespace()) && !snowy
            && temperature >= min && temperature <= max && biomes.contains(biome.getPath());
    }
}
