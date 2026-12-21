// mryt233 改：0.4.2-beta 适配 26.1。
// mryt233 改：26.1 原版 API；继承 TopProxyBlock 合并重复实现。
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 蘸料台的「上半截」：看不见，占住蘸料台头顶那一格。
 * 作者：mryt233
 */
public class SauceStationTopBlock extends TopProxyBlock<SauceStationTopBlock.Below> {
    public SauceStationTopBlock(BlockBehaviour.Properties properties) {
        super(properties
            .mapColor(MapColor.WOOD)
            .strength(2.0F, 6.0F)
            .sound(SoundType.WOOD)
            .noOcclusion()
            .noLootTable()
            .pushReaction(PushReaction.BLOCK));
        registerDefaultState(stateDefinition.any().setValue(BELOW, Below.NORTH));
    }

    /**
     * 下面蘸料台的朝向，记在自己的方块状态里（mryt233 2026-11-01）。以前形状现读下面方块、还开了 dynamicShape，
     * 光照线程调 getShape 读世界会和主线程互等，整服卡死（同 {@link StoveTopBlock.Below}）。
     */
    // mryt233 改：旧柜式状态值和值序不变；只追加开放式上半截的四个朝向。
    public enum Below implements StringRepresentable {
        NONE("none", null), NORTH("north", Direction.NORTH), EAST("east", Direction.EAST),
        SOUTH("south", Direction.SOUTH), WEST("west", Direction.WEST),
        OPEN_NORTH("open_north", Direction.NORTH, SauceStationGeometry.Style.OPEN),
        OPEN_EAST("open_east", Direction.EAST, SauceStationGeometry.Style.OPEN),
        OPEN_SOUTH("open_south", Direction.SOUTH, SauceStationGeometry.Style.OPEN),
        OPEN_WEST("open_west", Direction.WEST, SauceStationGeometry.Style.OPEN);

        private final String name;
        private final Direction facing;
        private final SauceStationGeometry.Style style;

        Below(String name, Direction facing) {
            this(name, facing, SauceStationGeometry.Style.CABINET);
        }

        Below(String name, Direction facing, SauceStationGeometry.Style style) {
            this.name = name;
            this.facing = facing;
            this.style = style;
        }

        @Override
        public String getSerializedName() {
            return name;
        }

        static Below of(BlockState station) {
            if (!(station.getBlock() instanceof SauceStationBlock block)) {
                return NONE;
            }
            boolean open = block.style() == SauceStationGeometry.Style.OPEN;
            return switch (station.getValue(SauceStationBlock.FACING)) {
                case EAST -> open ? OPEN_EAST : EAST;
                case SOUTH -> open ? OPEN_SOUTH : SOUTH;
                case WEST -> open ? OPEN_WEST : WEST;
                default -> open ? OPEN_NORTH : NORTH;
            };
        }
    }

    public static final EnumProperty<Below> BELOW = EnumProperty.create("below", Below.class);

    public static BlockState mirroring(BlockState station) {
        return HotPotContent.SAUCE_STATION_TOP.defaultBlockState().setValue(BELOW, Below.of(station));
    }

    private static final VoxelShape[] OUTLINES = new VoxelShape[Below.values().length];
    private static final VoxelShape[] COLLISIONS = new VoxelShape[Below.values().length];

    static {
        for (Below b : Below.values()) {
            OUTLINES[b.ordinal()] = b.facing == null ? Shapes.empty() : b.style.layout().outline(b.facing, true);
            COLLISIONS[b.ordinal()] = b.facing == null ? Shapes.empty() : b.style.layout().collision(b.facing, true);
        }
    }

    /** 沿用下方材质名称与同一小碗的调料判定。 */
    @Override
    public MutableComponent getName() {
        MutableComponent name = SauceStationBlock.aimedName(PlateHolderBlock.pickPlayer.get());
        return name == null ? super.getName() : name;
    }

    @Override
    protected EnumProperty<Below> belowProperty() {
        return BELOW;
    }

    @Override
    protected Below belowOf(BlockState state) {
        return Below.of(state);
    }

    @Override
    protected boolean accepts(BlockState state) {
        return state.getBlock() instanceof SauceStationBlock;
    }

    @Override
    protected VoxelShape[] outlines() {
        return OUTLINES;
    }

    @Override
    protected VoxelShape[] collisions() {
        return COLLISIONS;
    }

    @Override
    public VoxelShape aimedPart(BlockState state, BlockGetter world, BlockPos pos, Player player) {
        return super.aimedPart(state, world, pos, player);
    }

    @Override
    public BlockState playerWillDestroy(Level world, BlockPos pos, BlockState state, Player player) {
        return super.playerWillDestroy(world, pos, state, player);
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader world, BlockPos pos, BlockState state, boolean includeData) {
        return super.getCloneItemStack(world, pos, state, includeData);
    }
}
