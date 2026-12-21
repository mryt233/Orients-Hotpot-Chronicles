// mryt233 改：0.4.3-beta 适配 1.16.5。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** 原版在 setPlacedBy 之后仍按旧状态播放放块声。仅本次确实落灶时让位给组合音。 */
final class HotPotBlockItem extends BlockItem {
    private static final SoundEvent SILENT = new SoundEvent(HotPot.id("silent_mount"));
    private static final ThreadLocal<Placement> CURRENT = new ThreadLocal<>();

    private static final class Placement {
        final Level level;
        final BlockPos pos;
        boolean mounted;

        Placement(Level level, BlockPos pos) {
            this.level = level;
            this.pos = pos.immutable();
        }
    }

    HotPotBlockItem(HotPotBlock block, Properties properties) {
        super(block, properties);
    }

    @Override public InteractionResult place(BlockPlaceContext context) {
        return duringPlacement(context.getLevel(), context.getClickedPos(), () -> super.place(context));
    }

    // 单机两端分线程，嵌套放置还原外层；失败、异常也不把状态留在物品单例上。
    static InteractionResult duringPlacement(Level level, BlockPos pos, Supplier<InteractionResult> place) {
        Placement previous = CURRENT.get();
        CURRENT.set(new Placement(level, pos));
        try {
            return place.get();
        } finally {
            if (previous == null) CURRENT.remove();
            else CURRENT.set(previous);
        }
    }

    static void mounted(Level level, BlockPos pos) {
        Placement active = CURRENT.get();
        if (active != null && active.level == level && active.pos.equals(pos)) active.mounted = true;
    }

    static boolean suppressPlacementSound() {
        Placement active = CURRENT.get();
        return active != null && active.mounted;
    }

    @Override protected SoundEvent getPlaceSound(BlockState state) {
        return suppressPlacementSound() ? SILENT : super.getPlaceSound(state);
    }

    // Forge 1.16.5 使用此重载；公共原版映射中没有四参方法。独立锅仍用自身材质声。
    protected SoundEvent getPlaceSound(BlockState state, Level level, BlockPos pos, Player player) {
        Placement active = CURRENT.get();
        return active != null && active.mounted && active.level == level && active.pos.equals(pos)
            ? SILENT : super.getPlaceSound(state);
    }
}
