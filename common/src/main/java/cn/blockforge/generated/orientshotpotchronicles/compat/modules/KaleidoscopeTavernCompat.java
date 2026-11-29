// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.compat.modules;

import cn.blockforge.generated.orientshotpotchronicles.compat.HotPotCompat;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.DrinkCauldronBlock;
import cn.blockforge.orient.framework.game.CompatModule;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;

/** 只接管酒馆龙头的手持取饮操作；红石及挂接到其他来源的交互仍交给酒馆。 */
public final class KaleidoscopeTavernCompat implements CompatModule {
    private static final String TAVERN = "kaleidoscope_tavern";
    private static final ResourceLocation TAP = ResourceLocation.fromNamespaceAndPath(TAVERN, "tap");

    @Override public List<String> modIds() { return List.of(TAVERN); }

    @Override public void register() {
        if (BuiltInRegistries.BLOCK.containsKey(TAP)) HotPotCompat.info("酒馆龙头已支持手持容器接取炼药锅饮料。");
    }

    public static InteractionResult onUse(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
        if (player.isSpectator() || player.isSecondaryUseActive() || !HotPotCompat.isModLoaded(TAVERN)) {
            return InteractionResult.PASS;
        }
        var tap = hit.getBlockPos();
        var state = level.getBlockState(tap);
        if (!TAP.equals(BuiltInRegistries.BLOCK.getKey(state.getBlock()))
            || !state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)
            || !level.mayInteract(player, tap)) return InteractionResult.PASS;
        // 两端真实 TapBlock 都从 facing 的背面查来源；下方是酒馆流出物的目标格，不是来源。
        var source = tap.relative(state.getValue(BlockStateProperties.HORIZONTAL_FACING).getOpposite());
        if (!level.mayInteract(player, source)) return InteractionResult.PASS;
        return DrinkCauldronBlock.drawThroughTap(level, source, tap, player, hand);
    }
}
