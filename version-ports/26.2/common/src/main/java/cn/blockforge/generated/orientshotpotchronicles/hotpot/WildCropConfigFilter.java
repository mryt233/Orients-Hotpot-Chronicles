// mryt233 改：0.4.2-beta 适配 26.2。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementFilter;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;

/** 只在实际放置时检查当前服务端配置；不从群系删特征，也不修改已生成区块。 */
public final class WildCropConfigFilter extends PlacementFilter {
    public static final Identifier ID = HotPot.id("wild_crop_config");
    // mryt233 改：旧数据包缺少 base_chance 时仍只按开关过滤，不改变原来的随机序列。
    public static final MapCodec<WildCropConfigFilter> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        WildCropEcology.CODEC.fieldOf("crop").forGetter(filter -> filter.crop),
        Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("base_chance").forGetter(filter -> filter.baseChance)
    ).apply(instance, WildCropConfigFilter::new));
    public static final PlacementModifierType<WildCropConfigFilter> TYPE = () -> CODEC;
    private final WildCropEcology crop;
    private final Optional<Integer> baseChance;

    private WildCropConfigFilter(WildCropEcology crop, Optional<Integer> baseChance) {
        this.crop = crop;
        this.baseChance = baseChance;
    }

    @Override
    protected boolean shouldPlace(PlacementContext context, RandomSource random, BlockPos pos) {
        float multiplier = Config.wildCropMultiplier(crop.id());
        return multiplier > 0F && (baseChance.isEmpty()
            || random.nextFloat() < Math.min(1F, multiplier / baseChance.get()));
    }

    @Override
    public PlacementModifierType<?> type() { return TYPE; }
}
