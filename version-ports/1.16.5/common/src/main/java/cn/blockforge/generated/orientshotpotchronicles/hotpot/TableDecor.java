// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

// mryt233 改（2026-11-11）：限定类名改用 import，逻辑不变。
import net.minecraft.core.Direction;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Registry;
import net.minecraft.tags.Tag;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;

/**
 * 桌面小摆件贴桌面（用户要求，只挪小摆件）：MC 方块只能放整格，矮桌桌面低于整格 5 像素（摆件浮空）、
 * 高桌桌面高出整格 7 像素（摆件嵌进桌面）。方块标签 {@code table_decorations}（灯笼、花盆、蜡烛、蛋糕……）
 * 里的方块直接放在火锅桌上时，外观和选中框整体挪到桌面上；挂着的灯笼不动。
 * 原版小摆件的碰撞不挪，避免与原版的静态形状缓存冲突。mryt233 改：桌面备菜架是动态形状，
 * 其实体碰撞与陈列坐标也使用本方法的抬升量。
 * 别的模组 / 数据包可以往这个标签里加方块。
 * 作者：mryt233 */
public final class TableDecor {
    public static final Tag.Named<Block> TABLE_DECORATIONS =
        cn.blockforge.orient.framework.compat.LegacyGame.blockTag(HotPot.id("table_decorations"));

    private TableDecor() {
    }

    /** 这个方块该往上（正）/ 下（负）挪多少格；不用挪返回 0。 */
    public static double liftOf(BlockGetter world, BlockPos pos, BlockState state) {
        if (world == null || !state.is(TABLE_DECORATIONS)
            || (state.hasProperty(BlockStateProperties.HANGING) && state.getValue(BlockStateProperties.HANGING))
            || (state.hasProperty(BlockStateProperties.FACING) && state.getValue(BlockStateProperties.FACING) != Direction.UP)) {
            // 挂着的灯笼、横着贴在旁边的末地烛 / 紫水晶不是放在桌面上的，不挪
            return 0;
        }
        Block below = world.getBlockState(pos.below()).getBlock();
        if (below instanceof TallHotPotTableBlock) {
            return (TallHotPotTableBlock.TABLE_TOP - 16) / 16.0;
        }
        if (below instanceof HotPotTableBlock) {
            return (HotPotTableBlock.TABLE_TOP - 16) / 16.0;
        }
        return 0;
    }
}
