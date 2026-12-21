// mryt233 改：0.4.2-beta 适配 26.2。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.neoforge;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPot;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.WildCropEcology;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;

/** 只在挂载阶段执行公共生态判定；正式放置仍由公共过滤器负责。 */
public record WildCropBiomeModifier(WildCropEcology crop, Holder<PlacedFeature> feature) implements BiomeModifier {
    public static final Identifier ID = HotPot.id("wild_crop_ecology");
    public static final MapCodec<WildCropBiomeModifier> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        WildCropEcology.CODEC.fieldOf("crop").forGetter(WildCropBiomeModifier::crop),
        PlacedFeature.CODEC.fieldOf("feature").forGetter(WildCropBiomeModifier::feature)
    ).apply(instance, WildCropBiomeModifier::new));

    @Override
    public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
        if (phase != Phase.ADD) return;
        // mryt233 改：用两版均提供的 NeoForge 原生列表入口，不依赖新原版构建器的继承签名。
        biome.unwrapKey().filter(key -> crop.matches(key, biome.value().getBaseTemperature(), biome::is))
            .ifPresent(key -> builder.getGenerationSettings().getFeatures(GenerationStep.Decoration.VEGETAL_DECORATION).add(feature));
    }

    @Override
    public MapCodec<? extends BiomeModifier> codec() { return CODEC; }
}
