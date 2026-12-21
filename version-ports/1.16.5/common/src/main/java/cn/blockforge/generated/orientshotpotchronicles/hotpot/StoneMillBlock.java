// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.adapter.Use;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.adapter.UseOutcome;
import cn.blockforge.orient.framework.compat.ItemInteractionBlock;
import cn.blockforge.orient.framework.compat.ItemInteractionResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 小石磨方块：无 GUI 实体交互。投入黄豆配水（水桶 / 水瓶）后右键推动上扇石磨转动研磨出豆浆容器，
 * 同时兼容干磨配方（1.20.1 适配）。
 * 作者：mryt233
 */
public class StoneMillBlock extends Block implements EntityBlock, ItemInteractionBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    // mryt233 改：脚架抬高至 1.5 格高对齐开口大木桶沿。
    private static final VoxelShape BASE_SHAPE = Shapes.or(
        Block.box(2, 0, 2, 14, 12, 14),
        Block.box(1, 12, 1, 15, 17, 15),
        Block.box(3, 17, 3, 13, 22, 13)
    );

    public StoneMillBlock(BlockBehaviour.Properties settings) {
        super(settings);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.SOUTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return BASE_SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return BASE_SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(net.minecraft.world.level.BlockGetter world) {
        return new StoneMillBlockEntity();
    }

    @Override
    public ItemInteractionResult compatUseItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos,
                                                 Player player, InteractionHand hand, BlockHitResult hit) {
        final Object[] orient$subject1 = new Object[1];
if (!((orient$subject1[0] = world.getBlockEntity(pos)) instanceof StoneMillBlockEntity)) {
            return Use.blockItem(UseOutcome.PASS_TO_EMPTY, world.isClientSide);
        }
        if (((StoneMillBlockEntity) orient$subject1[0]).tryCollectTrough(player, hand, stack)) {
            return Use.blockItem(UseOutcome.SUCCESS, world.isClientSide);
        }
        if (((StoneMillBlockEntity) orient$subject1[0]).tryAddWater(player, hand, stack)) {
            return Use.blockItem(UseOutcome.SUCCESS, world.isClientSide);
        }
        if (((StoneMillBlockEntity) orient$subject1[0]).tryInsertInput(player, hand, stack)) {
            return Use.blockItem(UseOutcome.SUCCESS, world.isClientSide);
        }
        return Use.blockItem(UseOutcome.PASS_TO_EMPTY, world.isClientSide);
    }

    @Override
    public InteractionResult compatUseWithoutItem(BlockState state, Level world, BlockPos pos,
                                                    Player player, BlockHitResult hit) {
        final Object[] orient$subject2 = new Object[1];
if (!((orient$subject2[0] = world.getBlockEntity(pos)) instanceof StoneMillBlockEntity)) {
            return Use.blockEmpty(UseOutcome.PASS, world.isClientSide);
        }
        if (player.isShiftKeyDown() && ((StoneMillBlockEntity) orient$subject2[0]).tryWithdrawInput(player)) {
            return Use.blockEmpty(UseOutcome.SUCCESS, world.isClientSide);
        }
        if (((StoneMillBlockEntity) orient$subject2[0]).tryGrind(player, state.getValue(FACING))) {
            return Use.blockEmpty(UseOutcome.SUCCESS, world.isClientSide);
        }
        return Use.blockEmpty(UseOutcome.PASS, world.isClientSide);
    }

    /** mryt233 改：1.20.1 的单回调交互入口。 */
    @Override
    public InteractionResult use(BlockState state, Level world, BlockPos pos,
                                 Player player, InteractionHand hand, BlockHitResult hit) {
        return dispatchUse(state, world, pos, player, hand, hit);
    }

    @Override
    public void neighborChanged(BlockState state, Level world, BlockPos pos, Block neighborBlock,
                                BlockPos neighborPos, boolean movedByPiston) {
        super.neighborChanged(state, world, pos, neighborBlock, neighborPos, movedByPiston);
        final Object[] orient$subject3 = new Object[1];
if (!world.isClientSide && (orient$subject3[0] = world.getBlockEntity(pos)) instanceof StoneMillBlockEntity) {
            ((StoneMillBlockEntity) orient$subject3[0]).tryAutoDrainToAdjacentVat();
        }
    }

    @Override
    public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean moved) {
        final Object[] orient$subject4 = new Object[1];
if (!state.is(newState.getBlock()) && (orient$subject4[0] = world.getBlockEntity(pos)) instanceof StoneMillBlockEntity) {
            ((StoneMillBlockEntity) orient$subject4[0]).dropContents();
        }
        super.onRemove(state, world, pos, newState, moved);
    }
}
