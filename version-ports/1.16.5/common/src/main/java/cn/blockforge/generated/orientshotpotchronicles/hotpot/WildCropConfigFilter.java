// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.feature.configurations.DecoratorConfiguration;
import net.minecraft.world.level.levelgen.placement.DecorationContext;
import net.minecraft.world.level.levelgen.placement.FeatureDecorator;

import java.util.Random;
import java.util.stream.Stream;

/** 在 1.16.5 的特性装饰阶段读最新配置，而非在群系登记时冻结开关。 */
public final class WildCropConfigFilter implements DecoratorConfiguration {
    public static final ResourceLocation ID = HotPot.id("wild_crop_config");
    private static final Codec<String> CROP = Codec.STRING.flatXmap(
        crop -> Config.WILD_CROP_IDS.contains(crop) ? DataResult.success(crop)
            : DataResult.error("Unknown wild crop: " + crop), DataResult::success);
    // mryt233 改：保留旧装饰器的 crop-only 格式，旧包若自带稀有度不叠第二层抽签。
    public static final Codec<WildCropConfigFilter> CODEC = com.mojang.serialization.codecs.RecordCodecBuilder.create(
        instance -> instance.group(CROP.fieldOf("crop").forGetter(filter -> filter.crop),
            Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("base_chance").forGetter(filter -> filter.baseChance))
            .apply(instance, WildCropConfigFilter::new));
    public static final FeatureDecorator<WildCropConfigFilter> TYPE = new FeatureDecorator<WildCropConfigFilter>(CODEC) {
        @Override public Stream<BlockPos> getPositions(DecorationContext ctx, Random random, WildCropConfigFilter config, BlockPos pos) {
            return config.getPositions(ctx, random, pos);
        }
    };
    private final String crop;
    private final java.util.Optional<Integer> baseChance;

    WildCropConfigFilter(String crop) { this(crop, java.util.Optional.empty()); }
    WildCropConfigFilter(String crop, int baseChance) { this(crop, java.util.Optional.of(baseChance)); }
    private WildCropConfigFilter(String crop, java.util.Optional<Integer> baseChance) {
        this.crop = crop;
        this.baseChance = baseChance;
    }

    Stream<BlockPos> getPositions(DecorationContext ctx, Random random, BlockPos pos) {
        final float multiplier = Config.wildCropMultiplier(crop);
        return passes(random, multiplier) ? Stream.of(pos) : Stream.empty();
    }

    boolean passes(Random random, float multiplier) {
        if (!(multiplier > 0F)) return false;
        if (!baseChance.isPresent()) return true;
        return random.nextFloat() < Math.min(1F, multiplier / baseChance.get());
    }
}
