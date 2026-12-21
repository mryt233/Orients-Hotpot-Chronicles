// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.forge;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPot;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.WildCropEcology;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.common.world.ModifiableBiomeInfo;

/** Forge 47 挂载使用与 Fabric 同一生态筛选；不在此重复抽签。 */
public record WildCropBiomeModifier(WildCropEcology crop, Holder<PlacedFeature> feature) implements BiomeModifier {
    public static final ResourceLocation ID = HotPot.id("wild_crop");
    public static final Codec<WildCropBiomeModifier> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        WildCropEcology.CODEC.fieldOf("crop").forGetter(WildCropBiomeModifier::crop),
        PlacedFeature.CODEC.fieldOf("feature").forGetter(WildCropBiomeModifier::feature)
    ).apply(instance, WildCropBiomeModifier::new));

    @Override public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder info) {
        if (phase == Phase.ADD && biome.unwrapKey().filter(key -> crop.matches(key, biome.value().getBaseTemperature(), biome::is)).isPresent()) {
            info.getGenerationSettings().addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, feature);
        }
    }

    @Override public Codec<? extends BiomeModifier> codec() { return CODEC; }
}
