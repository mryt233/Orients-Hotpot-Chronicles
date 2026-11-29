// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementFilter;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;

/** 只在实际放置时检查当前服务端配置；不从群系删特征，也不修改已生成区块。 */
public final class WildCropConfigFilter extends PlacementFilter {
    public static final ResourceLocation ID = HotPot.id("wild_crop_config");
    public static final MapCodec<WildCropConfigFilter> CODEC = Codec.STRING
        .validate(crop -> Config.WILD_CROP_IDS.contains(crop) ? DataResult.success(crop)
            : DataResult.error(() -> "Unknown wild crop: " + crop))
        .fieldOf("crop").xmap(WildCropConfigFilter::new, filter -> filter.crop);
    public static final PlacementModifierType<WildCropConfigFilter> TYPE = () -> CODEC;
    private final String crop;

    WildCropConfigFilter(String crop) { this.crop = crop; }

    @Override
    protected boolean shouldPlace(PlacementContext context, RandomSource random, BlockPos pos) {
        return Config.wildCropEnabled(crop);
    }

    @Override
    public PlacementModifierType<?> type() { return TYPE; }
}
