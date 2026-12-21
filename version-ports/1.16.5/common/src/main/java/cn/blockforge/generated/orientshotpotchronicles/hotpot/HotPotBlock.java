// mryt233 改：0.4.3-beta 适配 1.16.5。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;
// mryt233 改：批 2B 专属操作音效。

// mryt233 改（2026-11-11）：限定类名改用 import，逻辑不变。
// mryt233 改（2026-11-11）：第三批 3F 合并重复实现，保留各入口原有行为。
// mryt233 改（2026-11-11）：第三批 3G 右键结果改走适配小包（意图 → 原版常量），逻辑不变。
import cn.blockforge.generated.orientshotpotchronicles.hotpot.adapter.Use;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.adapter.UseOutcome;
import cn.blockforge.orient.framework.compat.DataComponents;
import cn.blockforge.orient.framework.compat.ItemContainerContents;
import cn.blockforge.orient.framework.compat.ItemData;
import cn.blockforge.orient.framework.compat.ItemInteractionBlock;
import cn.blockforge.orient.framework.compat.ItemInteractionResult;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/** 独立摆放的九宫格火锅；坐上灶台后由 {@link StoveBlock} 承载。 */
public class HotPotBlock extends Block implements EntityBlock, ItemInteractionBlock {
    private static final VoxelShape BODY = Block.box(1, 0, 1, 15, 5, 15);
    private static final VoxelShape RIM_NORTH = Block.box(0, 5, 0, 16, 7, 1.5);
    private static final VoxelShape RIM_SOUTH = Block.box(0, 5, 14.5, 16, 7, 16);
    private static final VoxelShape RIM_WEST = Block.box(0, 5, 1.5, 1.5, 7, 14.5);
    private static final VoxelShape RIM_EAST = Block.box(14.5, 5, 1.5, 16, 7, 14.5);
    public static final VoxelShape POT_SHAPE = Shapes.or(
        BODY, RIM_NORTH, RIM_SOUTH, RIM_WEST, RIM_EAST).optimize();

    /** 保留旧存档使用的布尔状态，同时以 SOUP 记录具体汤底。 */
    public static final BooleanProperty HAS_SOUP = BooleanProperty.create("has_soup");
    public static final EnumProperty<SoupVisual> SOUP = EnumProperty.create("soup", SoupVisual.class);
    public static final BooleanProperty BOILING = BooleanProperty.create("boiling");
    /** 两只锅耳朵所在的轴：放下时耳朵在玩家左右两侧，不对着玩家。 */
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
    /**
     * 下面是篝火 / 灵魂篝火：整口锅往下沉 {@link #CAMPFIRE_DROP} 像素，锅底坐在篝火顶上（篝火 7 像素高；
     * 0.1.2-alpha 后用户报锅浮在篝火上方，新增）。模型用 tools/gen_pot_on_campfire.py 生成的下沉副本，
     * 汤面 / 菜 / 热气按 StoveBlock.liftOf 一起下沉。
     */
    public static final BooleanProperty ON_CAMPFIRE = BooleanProperty.create("on_campfire");
    // 第一版下沉 9 像素，但原版篝火火苗 17 像素高，会从锅底穿进锅里、锅也不好挖（用户报）；
    // 改成不下沉，模型里加四根铁支架踩到篝火上（tools/gen_pot_on_campfire.py）。保留常量和 liftOf 的分支，要调高度改这里。
    public static final double CAMPFIRE_DROP = 4.0;   // 2026-10-26 用户：篝火上的锅调矮（火苗尖在汤面下面；tools/gen_pot_on_campfire.py 的 DROP 一致）
    private static final VoxelShape POT_SHAPE_LOW = POT_SHAPE.move(0, -CAMPFIRE_DROP / 16.0, 0);

    public static boolean campfireBelow(BlockGetter world, BlockPos pos) {
        return world.getBlockState(pos.below()).is(BlockTags.CAMPFIRES);
    }

    private static VoxelShape shapeOf(BlockState state) {
        return state.getValue(ON_CAMPFIRE) ? POT_SHAPE_LOW : POT_SHAPE;
    }

    private final HotPotMaterial material;

    public HotPotBlock(HotPotMaterial material) {
        super(settingsFor(material));
        this.material = material;
        registerDefaultState(defaultBlockState()
            .setValue(HAS_SOUP, false)
            .setValue(SOUP, SoupVisual.NONE)
            .setValue(BOILING, false)
            .setValue(AXIS, Direction.Axis.X)
            .setValue(ON_CAMPFIRE, false));
    }

    /** 玩家朝向转 90° 就是耳朵的方向：面朝南北时耳朵在东西两侧，面朝东西时在南北两侧。 */
    public static Direction.Axis handleAxisFor(Direction playerFacing) {
        return playerFacing.getClockWise().getAxis();
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(AXIS, handleAxisFor(ctx.getHorizontalDirection()))
            .setValue(ON_CAMPFIRE, campfireBelow(ctx.getLevel(), ctx.getClickedPos()));
    }

    public HotPotMaterial material() {
        return material;
    }

    /** mryt233 改：1.20.1 没有 copy_components，在原有锅掉落上保存内容。 */
    @Override
    public List<ItemStack> getDrops(BlockState state, LootContext.Builder builder) {
        List<ItemStack> drops = super.getDrops(state, builder);
        BlockEntity entity = builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (entity instanceof HotPotBlockEntity && ((HotPotBlockEntity) entity).hasPotContents()) {
            for (int i = 0; i < drops.size(); i++) {
                if (cn.blockforge.orient.framework.compat.LegacyGame.is(drops.get(i), asItem())) {
                    drops.set(i, ((HotPotBlockEntity) entity).toPotItem(material));
                }
            }
        }
        return drops;
    }

    public static BlockBehaviour.Properties settingsFor(HotPotMaterial material) {
        // 硬度、工具要求同原版铜块 / 铁块；挖掘工具与石镐要求见 data/minecraft/tags/block/
        return BlockBehaviour.Properties.of(net.minecraft.world.level.material.Material.METAL, material.mapColor())

            .requiresCorrectToolForDrops()
            .strength(material.hardness(), 6.0F)
            .sound(material.sounds())
            .noOcclusion()
            .dynamicShape();
    }

    @Override
    public BlockEntity newBlockEntity(net.minecraft.world.level.BlockGetter world) {
        return new HotPotBlockEntity();
    }

    /** 直接把锅放在灶台上方时，转换为灶台同格的组合状态。 */
    @Override
    public void setPlacedBy(Level world, BlockPos pos, BlockState state,
                            LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(world, pos, state, placer, stack);
        final Object[] orient$subject1 = new Object[1];
if (!world.isClientSide && (orient$subject1[0] = world.getBlockEntity(pos)) instanceof HotPotBlockEntity) {
            ((HotPotBlockEntity) orient$subject1[0]).loadPotContents(stack);
        }
        BlockPos below = pos.below();
        if (!StoveBlock.isStove(world.getBlockState(below)) || !(world.getBlockEntity(below) instanceof StoveBlockEntity)) return;
        StoveBlockEntity stove = (StoveBlockEntity) world.getBlockEntity(below);
        if (world.isClientSide) {
            if (!stove.hasPot()) HotPotBlockItem.mounted(world, pos);
        } else if (stove.mountPot(material, state.getValue(AXIS), stack)) {
            HotPotBlockItem.mounted(world, pos);
            world.removeBlock(pos, false);
        }
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world,
                               BlockPos pos, CollisionContext context) {
        return shapeOf(state);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter world,
                                        BlockPos pos, CollisionContext context) {
        return shapeOf(state);
    }

    /** 下面的方块变了（篝火放上 / 拆掉）：跟着沉下去或抬回来。 */
    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                  LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
        if (direction == Direction.DOWN) {
            return state.setValue(ON_CAMPFIRE, neighborState.is(BlockTags.CAMPFIRES));
        }
        return super.updateShape(state, direction, neighborState, world, pos, neighborPos);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HAS_SOUP, SOUP, BOILING, AXIS, ON_CAMPFIRE);
    }

    @Override
    public InteractionResult compatUseWithoutItem(BlockState state, Level world, BlockPos pos, Player player,
                                                    BlockHitResult hit) {
        final Object[] orient$subject3 = new Object[1];
if (!((orient$subject3[0] = world.getBlockEntity(pos)) instanceof HotPotBlockEntity)) {
            return Use.blockEmpty(UseOutcome.PASS, world.isClientSide);
        }
        // 空手潜行右键 = 把锅连汤带食材拿进背包，和灶台上拆锅一样（用户报：篝火上的锅 Shift+右键拿不下来；新增）
        if (player.isShiftKeyDown()) {
            if (!world.isClientSide) {
                ItemStack pot = ((HotPotBlockEntity) orient$subject3[0]).toPotItem(material);
                if (world.getBlockState(pos) != state || ((HotPotBlockEntity) orient$subject3[0]).isRemoved() || world.getBlockEntity(pos) != ((HotPotBlockEntity) orient$subject3[0])
                    || !HotPotPack.removeAndDeliver(() -> world.setBlock(pos, Blocks.AIR.defaultBlockState(), 3), () -> {
                        if (!player.inventory.add(pot)) player.drop(pot, false);
                        HotPotCriterion.fire(player, "carry_pot");
                    })) return InteractionResult.FAIL;
                world.playSound((Player) null, pos, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.25F, 0.75F);
            }
            return Use.blockEmpty(UseOutcome.SUCCESS, world.isClientSide);
        }
        int bigCell = HotPotInteraction.cellFromHit(((HotPotBlockEntity) orient$subject3[0]), player, pos, hit, HotPotInteraction.STANDALONE_INNER_MIN,
            HotPotInteraction.STANDALONE_INNER_SIZE);   // mryt233 改（清单 #107）：多传 player，按视线与汤面交点算格
        if (world.isClientSide) {
            HotPotInteraction.clientChopsticksAim.accept(((HotPotBlockEntity) orient$subject3[0]), bigCell);   // 空手也捞看到的那样（2026-10-26）
        }
        if (!world.isClientSide && !HotPotFoodOps.collectShown(((HotPotBlockEntity) orient$subject3[0]), player, bigCell, HotPotScald::afterDelivery)) {
            player.displayClientMessage(((HotPotBlockEntity) orient$subject3[0]).statusText(), true);
        }
        return Use.blockEmpty(UseOutcome.SUCCESS, world.isClientSide);
    }

    @Override
    public ItemInteractionResult compatUseItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos,
                                                 Player player, InteractionHand hand, BlockHitResult hit) {
        final Object[] orient$subject4 = new Object[1];
if (!((orient$subject4[0] = world.getBlockEntity(pos)) instanceof HotPotBlockEntity)) {
            return Use.blockItem(UseOutcome.PASS_TO_EMPTY, world.isClientSide);
        }
        // 其他模组的东西先处理，比如空碗要先盛汤（见 HotPotHooks）
        ItemInteractionResult hooked = HotPotHooks.blockUse(world, player, hand, stack, pos, state, hit);
        if (hooked != null) {
            return hooked;
        }
        return HotPotInteraction.useItem(((HotPotBlockEntity) orient$subject4[0]), stack, world, pos, player, hand, hit,
            HotPotInteraction.STANDALONE_INNER_MIN, HotPotInteraction.STANDALONE_INNER_SIZE);
    }

    /** 手里拿的是盘子（点锅就是把盘里的菜倒进去）。 */
    public static boolean isPlate(ItemStack stack) {
        if (cn.blockforge.orient.framework.compat.LegacyGame.is(stack, Items.BOWL)) {
            // 装着菜的碗也是整碗倒进锅（r99）；空碗是盛
            return ItemData.getOrDefault(stack, DataComponents.CONTAINER, ItemContainerContents.EMPTY)
                .nonEmptyStream().findAny().isPresent();
        }
        final Object[] orient$subject5 = new Object[1];
return (orient$subject5[0] = stack.getItem()) instanceof BlockItem && ((BlockItem) orient$subject5[0]).getBlock() instanceof PlateBlock;
    }

    /**
     * 鼠标中键：创造模式复制整锅（汤底 + 食材，和 Shift+右键端下来的一样；用户 2026-10-26 报：端下来的锅放地上，中键只复制空锅）。
     * 生存模式照原版在物品栏里找同样的锅（给带内容的锅就对不上普通的空锅）。新增
     */
    @Override
    public ItemStack getCloneItemStack(BlockGetter world, BlockPos pos, BlockState state) {
        Player player = PlateHolderBlock.pickPlayer.get();
        final Object[] orient$subject6 = new Object[1];
if (player != null && player.isCreative() && (orient$subject6[0] = world.getBlockEntity(pos)) instanceof HotPotBlockEntity) {
            return ((HotPotBlockEntity) orient$subject6[0]).toPotItem(material);
        }
        return new ItemStack(this);
    }

    // 以前下面是空气就整锅掉成物品（像脚手架），悬空摆的锅一碰邻居更新就没了；
    // 2026-10-26 用户报 bug，去掉：锅和普通方块一样能悬空放。调整

    /**
     * 正常挖下来时，汤底和食材打包进锅物品，不再散落一地。
     * 只有空手等挖不下锅的情况，锅本身不掉，才把食材撒出来，免得白白消失。
     */
    @Override
    public void playerWillDestroy(Level world, BlockPos pos, BlockState state, Player player) {
        final Object[] orient$subject7 = new Object[1];
if (!world.isClientSide && player != null && !player.isCreative() && !player.hasCorrectToolForDrops(state)
            && (orient$subject7[0] = world.getBlockEntity(pos)) instanceof HotPotBlockEntity) {
            ((HotPotBlockEntity) orient$subject7[0]).dropContents();
        }
        super.playerWillDestroy(world, pos, state, player);
    }

    @Nullable


    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level world, BlockPos pos) {
        final Object[] orient$subject8 = new Object[1];
if ((orient$subject8[0] = world.getBlockEntity(pos)) instanceof HotPotBlockEntity) {
            return ((HotPotBlockEntity) orient$subject8[0]).comparatorLevel();
        }
        return 0;
    }

    /** mryt233 改：1.20.1 的单回调交互入口。 */
    @Override
    public InteractionResult use(BlockState state, Level world, BlockPos pos,
                                 Player player, InteractionHand hand, BlockHitResult hit) {
        return dispatchUse(state, world, pos, player, hand, hit);
    }
}
