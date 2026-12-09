// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.neoforge;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPot;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.WildCropEcology;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;

/** 只在挂载阶段执行公共生态判定；正式放置仍由公共过滤器负责。 */
public record WildCropBiomeModifier(WildCropEcology crop, Holder<PlacedFeature> feature) implements BiomeModifier {
    public static final ResourceLocation ID = HotPot.id("wild_crop_ecology");
    public static final MapCodec<WildCropBiomeModifier> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        WildCropEcology.CODEC.fieldOf("crop").forGetter(WildCropBiomeModifier::crop),
        PlacedFeature.CODEC.fieldOf("feature").forGetter(WildCropBiomeModifier::feature)
    ).apply(instance, WildCropBiomeModifier::new));

    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase != Phase.ADD) return;
        biome.unwrapKey().filter(key -> crop.matches(key, biome.value().getBaseTemperature(), biome::is))
            .ifPresent(key -> builder.getGenerationSettings().addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, feature));
    }

    @Override
    public MapCodec<? extends BiomeModifier> codec() { return CODEC; }
}
