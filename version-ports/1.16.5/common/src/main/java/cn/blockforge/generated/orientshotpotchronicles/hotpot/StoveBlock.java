// mryt233 改：0.4.3-beta 适配 1.16.5。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;
// mryt233 改：批 2B 专属操作音效。

// mryt233 改（2026-11-11）：限定类名改用 import，逻辑不变。
// mryt233 改（2026-11-11）：第三批 3F 合并重复实现，保留各入口原有行为。
// mryt233 改（2026-11-11）：第三批 3G 右键结果改走适配小包（意图 → 原版常量），逻辑不变。
import cn.blockforge.generated.orientshotpotchronicles.hotpot.adapter.Use;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.adapter.UseOutcome;
import cn.blockforge.orient.framework.compat.ItemInteractionBlock;
import cn.blockforge.orient.framework.compat.ItemInteractionResult;
import cn.blockforge.orient.framework.compat.PlayerCompat;
import cn.blockforge.orient.framework.game.PartOutline;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MaterialColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/** 同一方块状态中保存彼此独立的灶台底座与可拆锅体。 */
// mryt233 改（2026-11-11）：第三批 3F 合并重复实现，保留各入口原有行为。
public class StoveBlock extends Block implements PartOutline, EntityBlock, ItemInteractionBlock {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final EnumProperty<StovePot> POT = EnumProperty.create("pot", StovePot.class);
    public static final EnumProperty<SoupVisual> SOUP = EnumProperty.create("soup", SoupVisual.class);
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    /** 灶上锅的耳朵所在的轴（同 {@link HotPotBlock#AXIS}），只在有锅时有意义。 */
    public static final EnumProperty<Direction.Axis> POT_AXIS =
        EnumProperty.create("pot_axis", Direction.Axis.class, Direction.Axis.X, Direction.Axis.Z);

    // 灶台顶面 11/16，中间是 1/16 内沿、7.6/16 深的方形锅槽；锅坐进槽里，
    // 锅底贴槽底、锅沿顶与方块顶齐平（16/16），锅身 13.5/16 宽，接近地上单独锅的大小。
    // 这些数值与锅模型（stove_*_hot_pot_shell）一一对应。
    public static final VoxelShape BASE_SHAPE = Block.box(0, 0, 0, 16, 11, 16);
    private static final VoxelShape POT_BODY = Block.box(1.25, 7.6, 1.25, 14.75, 13.6, 14.75);
    private static final VoxelShape POT_RIM_NORTH = Block.box(0.663, 13.6, 0.663, 15.337, 16, 1.837);
    private static final VoxelShape POT_RIM_SOUTH = Block.box(0.663, 13.6, 14.163, 15.337, 16, 15.337);
    private static final VoxelShape POT_RIM_WEST = Block.box(0.663, 13.6, 1.837, 1.837, 16, 14.163);
    private static final VoxelShape POT_RIM_EAST = Block.box(14.163, 13.6, 1.837, 15.337, 16, 14.163);
    private static final VoxelShape POT_HANDLE_WEST = Block.box(0, 14.08, 6.591, 0.663, 15.28, 9.409);
    private static final VoxelShape POT_HANDLE_EAST = Block.box(15.337, 14.08, 6.591, 16, 15.28, 9.409);
    private static final VoxelShape POT_HANDLE_NORTH = Block.box(6.591, 14.08, 0, 9.409, 15.28, 0.663);
    private static final VoxelShape POT_HANDLE_SOUTH = Block.box(6.591, 14.08, 15.337, 9.409, 15.28, 16);
    /** 台面顶面之上的最低命中高度：锅壁从台面往上这 1/4 像素算灶台，避免点槽口误判。 */
    private static final double POT_HIT_MIN_Y = 11.25 / 16.0;
    /** 灶上锅槽最低高度（锅身 7.6 像素起）：低于此高度只可能是灶身底面/下壁，绝不判成点中锅体（mryt233 改）。 */
    private static final double POT_CAVITY_MIN_Y = 7.5 / 16.0;
    private static final double POT_FOOTPRINT_MIN = 0.663 / 16.0;
    private static final double POT_FOOTPRINT_MAX = 15.337 / 16.0;

    public static final VoxelShape POT_SHAPE = Shapes.or(
        POT_BODY, POT_RIM_NORTH, POT_RIM_SOUTH, POT_RIM_WEST, POT_RIM_EAST,
        POT_HANDLE_WEST, POT_HANDLE_EAST).optimize();
    private static final VoxelShape POT_SHAPE_Z = Shapes.or(
        POT_BODY, POT_RIM_NORTH, POT_RIM_SOUTH, POT_RIM_WEST, POT_RIM_EAST,
        POT_HANDLE_NORTH, POT_HANDLE_SOUTH).optimize();
    /** 高灶台比矮灶台抬高的像素：灶口、锅、汤整体上移（配高火锅桌，桌面 23/16，灶台砖面比桌面低 2 像素）。
     * r83 是 11，r84 用户说桌子和灶台再低一点，一起降 1。 */
    public static final double TALL_LIFT = 10.0;

    /** 这一种灶台整体抬高多少像素（矮灶台 0，高灶台 {@link #TALL_LIFT}）。 */
    private final double lift;
    private final VoxelShape baseShape;
    private final VoxelShape combinedShape;
    private final VoxelShape combinedShapeZ;

    public StoveBlock() {
        this(0);
    }

    public StoveBlock(double lift) {
        // 破坏、工具、音效同原版砖块（Blocks.BRICKS）；挖掘工具见 data/minecraft/tags/block/mineable/pickaxe.json
        super(BlockBehaviour.Properties.of(net.minecraft.world.level.material.Material.STONE, MaterialColor.COLOR_RED)

            .requiresCorrectToolForDrops()
            .strength(2.0F, 6.0F)
            .sound(SoundType.STONE)
            .noOcclusion()
            .dynamicShape()
            .lightLevel(state -> state.getValue(LIT) ? 13 : 0));
        registerDefaultState(defaultBlockState()
            .setValue(LIT, false)
            .setValue(POT, StovePot.NONE)
            .setValue(SOUP, SoupVisual.NONE)
            .setValue(FACING, Direction.NORTH)
            .setValue(POT_AXIS, Direction.Axis.X));
        this.lift = lift;
        this.baseShape = Block.box(0, 0, 0, 16, 11 + lift, 16);
        this.combinedShape = Shapes.or(baseShape, POT_SHAPE.move(0, lift / 16.0, 0)).optimize();
        this.combinedShapeZ = Shapes.or(baseShape, POT_SHAPE_Z.move(0, lift / 16.0, 0)).optimize();
    }

    /** 选中框只框准星对着的那样：锅（连锅耳朵）或者灶身（PartOutline）。 */
    @Override
    public VoxelShape aimedPart(BlockState state, BlockGetter world, BlockPos pos, Player player) {
        if (!state.getValue(POT).hasPot()) {
            return null;
        }
        if (aimsAtPot(state, pos, player)) {
            VoxelShape pot = state.getValue(POT_AXIS) == Direction.Axis.Z ? POT_SHAPE_Z : POT_SHAPE;
            return pot.move(0, lift / 16.0, 0);
        }
        return baseShape;
    }

    /**
     * 某个高度的灶台在某种锅状态下的形状，和构造器里预算的 baseShape / combinedShape 同一算法。
     * 高灶台「上半截」按自己记下的锅状态取形状用（不能去读世界，见 StoveTopBlock；mryt233 2026-11-01）。
     */
    static VoxelShape shapeFor(double lift, boolean hasPot, Direction.Axis axis) {
        VoxelShape base = Block.box(0, 0, 0, 16, 11 + lift, 16);
        if (!hasPot) {
            return base;
        }
        return Shapes.or(base, (axis == Direction.Axis.Z ? POT_SHAPE_Z : POT_SHAPE).move(0, lift / 16.0, 0)).optimize();
    }

    /** mryt233 改（2026-11-19）：效果与掉落共用真实锅形状，不包含灶身。lift 单位仍为像素。 */
    public static VoxelShape potShapeFor(double lift, Direction.Axis axis) {
        return (axis == Direction.Axis.Z ? POT_SHAPE_Z : POT_SHAPE).move(0, lift / 16.0, 0);
    }

    public static VoxelShape potShape(BlockState state) {
        return potShapeFor(((StoveBlock) state.getBlock()).lift(), state.getValue(POT_AXIS));
    }

    public static VoxelShape baseShape(BlockState state) {
        return ((StoveBlock) state.getBlock()).baseShape;
    }

    /** 掉落点位于锅沿上方，避免生成在仍然存在的灶体/锅体碰撞中。 */
    public static net.minecraft.world.phys.Vec3 potDropPoint(BlockPos pos, BlockState state) {
        return BlockBreakSamples.dropPoint(pos, potShape(state));
    }

    /** 灶台整体抬高的像素（矮灶台 0）。 */
    public double lift() {
        return lift;
    }

    /** 这个方块状态是不是灶台（矮的或高的）。 */
    public static boolean isStove(BlockState state) {
        return state.getBlock() instanceof StoveBlock;
    }

    /** 灶台抬高的方块单位（不是灶台返回 0）。 */
    public static float liftOf(BlockState state) {
        if (state.getBlock() instanceof HotPotBlock && state.getValue(HotPotBlock.ON_CAMPFIRE)) {
            return (float) (-HotPotBlock.CAMPFIRE_DROP / 16.0);   // 坐在篝火上的锅整体下沉
        }
        final Object[] orient$subject1 = new Object[1];
return (orient$subject1[0] = state.getBlock()) instanceof StoveBlock ? (float) (((StoveBlock) orient$subject1[0]).lift / 16.0) : 0F;
    }

    private VoxelShape shapeOf(BlockState state) {
        if (!state.getValue(POT).hasPot()) {
            return baseShape;
        }
        return state.getValue(POT_AXIS) == Direction.Axis.Z ? combinedShapeZ : combinedShape;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT, POT, SOUP, FACING, POT_AXIS);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        // 高灶台伸进上面一格，上面要能放下「上半截」（StoveTopBlock）
        if (lift > 0 && !ctx.getLevel().getBlockState(ctx.getClickedPos().above()).canBeReplaced(ctx)) {
            return null;
        }
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    /** 高灶台放下时在上面那一格放「上半截」，让伸上去的锅也点得到（r84 修 bug）。 */
    @Override
    public void setPlacedBy(Level world, BlockPos pos, BlockState state,
                            @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(world, pos, state, placer, stack);
        placeTop(world, pos);
    }

    /** 上面是空的（或能替换的）就补上「上半截」；已有的上半截记的锅状态不对就纠正（旧存档没有这个状态，mryt233 2026-11-01）。 */
    public void placeTop(Level world, BlockPos pos) {
        if (lift <= 0 || world.isClientSide) {
            return;
        }
        BlockState above = world.getBlockState(pos.above());
        BlockState want = StoveTopBlock.mirroring(world.getBlockState(pos));
        if (above.is(HotPotContent.STOVE_TOP)) {
            if (above != want) {
                world.setBlock(pos.above(), want, cn.blockforge.orient.framework.compat.LegacyGame.NOTIFY_CLIENTS);
            }
        } else if (above.getMaterial().isReplaceable()) {
            world.setBlock(pos.above(), want, cn.blockforge.orient.framework.compat.LegacyGame.UPDATE_ALL);
        }
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world,
                               BlockPos pos, CollisionContext context) {
        // 锅沉进锅槽后整体仍在本方块高度内，不再需要按视线在台面/锅体之间二选一。
        return shapeOf(state);
    }

    @Override
    public VoxelShape getInteractionShape(BlockState state, BlockGetter world, BlockPos pos) {
        return shapeOf(state);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter world,
                                        BlockPos pos, CollisionContext context) {
        return shapeOf(state);
    }

    @Override
    public BlockEntity newBlockEntity(net.minecraft.world.level.BlockGetter world) {
        return new StoveBlockEntity();
    }

    @Nullable


    @Override
    public InteractionResult compatUseWithoutItem(BlockState state, Level world, BlockPos pos, Player player,
                                                    BlockHitResult hit) {
        final Object[] orient$subject2 = new Object[1];
if (!((orient$subject2[0] = world.getBlockEntity(pos)) instanceof StoveBlockEntity)) {
            return Use.blockEmpty(UseOutcome.PASS, world.isClientSide);
        }
        boolean potHit = isPotHit(state, pos, hit);
        boolean hasPot = state.getValue(POT).hasPot();
        if (potHit && hasPot && player.isShiftKeyDown()) {
            if (!world.isClientSide) {
                ((StoveBlockEntity) orient$subject2[0]).detachPot(player);
            }
            return Use.blockEmpty(UseOutcome.SUCCESS, world.isClientSide);
        }

        if (world.isClientSide && potHit && hasPot && player.getMainHandItem().isEmpty()) {
            // 空手捞看到的那样（2026-10-26）：先把这一刻浮在准星那格上的是哪样报给服务端
            HotPotInteraction.clientChopsticksAim.accept(((StoveBlockEntity) orient$subject2[0]), HotPotInteraction.cellFromHit(((StoveBlockEntity) orient$subject2[0]), player, pos, hit,
                HotPotInteraction.STOVE_INNER_MIN, HotPotInteraction.STOVE_INNER_SIZE));
        }
        if (!world.isClientSide) {
            if (potHit && hasPot) {
                if (!player.getMainHandItem().isEmpty()) {
                    // 手里拿着燃料/方块等与锅无关的物品时，onUseWithItem 会把它们放行到这里。
                    // 此时直接开灶膛界面，绝不能让锅把燃料入口挡死。
                    player.displayClientMessage(((StoveBlockEntity) orient$subject2[0]).statusText(), true);
                    ((StoveBlockEntity) orient$subject2[0]).openFuelScreen(player);
                } else {
                    // 空手点锅体：先按准星格收取熟食，没有可取的才提示状态。
                    int bigCell = HotPotInteraction.cellFromHit(((StoveBlockEntity) orient$subject2[0]), player, pos, hit,
                        HotPotInteraction.STOVE_INNER_MIN, HotPotInteraction.STOVE_INNER_SIZE);
                    if (!HotPotFoodOps.collectShown(((StoveBlockEntity) orient$subject2[0]), player, bigCell, HotPotScald::afterDelivery)) {
                        player.displayClientMessage(((StoveBlockEntity) orient$subject2[0]).statusText(), true);
                    }
                }
            } else {
                // 像熔炉一样：右键灶台（没锅、或点在砖砌灶身上）打开灶膛，
                // 燃料放进界面里的专用槽位；手里拿着什么都不会挡住这个入口。
                if (!hasPot && potRelated(world, player.getMainHandItem())) {
                    player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(HotPotBlockEntity.key("msg.no_pot")), true);
                }
                ((StoveBlockEntity) orient$subject2[0]).openFuelScreen(player);
            }
        }
        return Use.blockEmpty(UseOutcome.SUCCESS, world.isClientSide);
    }

    @Override
    public ItemInteractionResult compatUseItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos,
                                                 Player player, InteractionHand hand, BlockHitResult hit) {
        final Object[] orient$subject3 = new Object[1];
if (!((orient$subject3[0] = world.getBlockEntity(pos)) instanceof StoveBlockEntity)) {
            return Use.blockItem(UseOutcome.PASS_TO_EMPTY, world.isClientSide);
        }
        // 其他模组（面条物语等）的东西先处理：煮面锅要放到灶台上、空碗要先盛汤（见 HotPotHooks）
        ItemInteractionResult hooked = HotPotHooks.blockUse(world, player, hand, stack, pos, state, hit);
        if (hooked != null) {
            return hooked;
        }

        final Object[] orient$subject4 = new Object[1];
if ((orient$subject4[0] = stack.getItem()) instanceof BlockItem) {
            // mryt233 改：空灶顶面让位给外部厨具的原版放置，不落入默认的灶膛菜单交互。
            if (hit.getDirection() == Direction.UP && !state.getValue(POT).hasPot()
                && ((BlockItem) orient$subject4[0]).getBlock().defaultBlockState().is(StoveBlockEntity.EXTERNAL_COOKWARE)) {
                return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
            }
            HotPotBlock pot = potOf(((BlockItem) orient$subject4[0]));
            if (pot != null) {
                if (!world.isEmptyBlock(pos.above()) && !world.getBlockState(pos.above()).is(HotPotContent.STOVE_TOP)) {
                    if (!world.isClientSide) {
                        player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(HotPotBlockEntity.key("msg.stove_blocked")), true);
                    }
                    return Use.blockItem(UseOutcome.FAIL, world.isClientSide);
                }
                if (state.getValue(POT).hasPot()) {
                    if (!world.isClientSide) {
                        player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(HotPotBlockEntity.key("msg.stove_has_pot")), true);
                    }
                    return Use.blockItem(UseOutcome.FAIL, world.isClientSide);
                }
                if (!world.isClientSide) {
                    // mryt233 改（2026-11-07）：装不上就整件事作废——不读锅内容、不扣锅物品。
                    // 以前 attachPot 是 void，静默失败也照样 loadPotContents + shrink(1)，
                    // 玩家的整锅东西会凭空蒸发。
                    if (!((StoveBlockEntity) orient$subject3[0]).mountPot(pot.material(), HotPotBlock.handleAxisFor(player.getDirection()), stack)) {
                        player.displayClientMessage(
                            new net.minecraft.network.chat.TranslatableComponent(HotPotBlockEntity.key("msg.stove_has_pot")), true);
                        return Use.blockItem(UseOutcome.FAIL, world.isClientSide);
                    }
                    if (!player.abilities.instabuild) {
                        stack.shrink(1);
                    }
                }
                return Use.blockItem(UseOutcome.SUCCESS, world.isClientSide);
            }
        }

        boolean potHit = isPotHit(state, pos, hit);
        boolean hasPot = state.getValue(POT).hasPot();
        boolean servingTool = HotPotInteraction.isServingTool(stack);
        boolean soupSource = Soups.fromStack(stack) != null;
        boolean ingredient = HotPotCooking.acceptable(world, stack);
        boolean scoop = ((StoveBlockEntity) orient$subject3[0]).canScoopWith(stack);
        boolean plate = HotPotBlock.isPlate(stack);
        // mryt233 改（2026-11-05，清单 #116）：辣椒加辣、冰块降辣也算「冲着锅去的」，否则会被放行去开灶膛界面
        boolean spicyModifier = HotPotBlockEntity.isSpicyModifier(stack);

        // 潜行点锅体是拆锅，不能被手里的食材/汤底抢走；交给 onUse 处理。
        if (player.isShiftKeyDown() && potHit && hasPot) {
            return Use.blockItem(UseOutcome.PASS_TO_EMPTY, world.isClientSide);
        }

        // 只有“确实点在锅体上、灶上确实有锅、而且手里拿的是跟锅有关的物品”才走锅交互。
        // 其余情况一律放行给 onUse 打开灶膛界面：以前这里对食材/工具直接 FAIL，
        // 锅装上后又几乎盖满台面，结果就是拿着东西右键打不开灶台、也加不进燃料。
        if (!potHit || !hasPot || !(plate || scoop || servingTool || soupSource || ingredient
            || spicyModifier)) {
            return Use.blockItem(UseOutcome.PASS_TO_EMPTY, world.isClientSide);
        }

        return HotPotInteraction.useItem(((StoveBlockEntity) orient$subject3[0]), stack, world, pos, player, hand, hit,
            HotPotInteraction.STOVE_INNER_MIN, HotPotInteraction.STOVE_INNER_SIZE,
            new boolean[]{plate, scoop, servingTool, soupSource, spicyModifier, ingredient});
    }

    /** 手里这件东西是不是冲着锅去的（捞取工具、汤底、食材）。 */
    private static boolean potRelated(Level world, ItemStack stack) {
        return HotPotInteraction.isServingTool(stack)
            || Soups.fromStack(stack) != null
            || HotPotBlockEntity.isSpicyModifier(stack)   // mryt233 改（2026-11-05，r136a）
            || HotPotCooking.acceptable(world, stack);
    }

    /**
     * 判断这一下点的是锅还是灶台。
     *
     * 锅沉在槽里，锅腔（含空锅的内底）低于台面高度，只看 y 会把锅里的点击误判成灶膛，
     * 所以先看命中点是否落在锅沿投影范围内，再看它是否高过台面。
     */
    public static boolean isPotHit(BlockState state, BlockPos pos, BlockHitResult hit) {
        return isPotHitAt(state.getValue(POT).hasPot(), liftOf(state), pos, hit);
    }

    /** 按是否有锅与台面抬高高度（方块单位）判定点击落在锅体还是灶身上，供交互与单元测试复用。 */
    static boolean isPotHitAt(boolean hasPot, double lift, BlockPos pos, BlockHitResult hit) {
        if (!hasPot) {
            return false;
        }
        double localX = hit.getLocation().x - pos.getX();
        double localY = hit.getLocation().y - pos.getY();
        double localZ = hit.getLocation().z - pos.getZ();
        boolean inFootprint = localX >= POT_FOOTPRINT_MIN && localX <= POT_FOOTPRINT_MAX
            && localZ >= POT_FOOTPRINT_MIN && localZ <= POT_FOOTPRINT_MAX;
        // mryt233 改（2026-11-15）：阴影范围还必须不低于锅槽底，防止点击灶底或高灶台下方砖体被误判成点中锅
        return (inFootprint && localY >= POT_CAVITY_MIN_Y + lift)
            || localY >= POT_HIT_MIN_Y + lift;
    }

    /**
     * 玩家准星是否落在灶上那口锅上（挖掘时用：挖锅只挖锅，挖灶身才挖整个灶台）。
     * 服务端和客户端用同一套射线判断，挖掘速度和最终结果才一致。
     */
    public static boolean aimsAtPot(BlockState state, BlockPos pos, Player player) {
        if (!isStove(state) || !state.getValue(POT).hasPot()) {
            return false;
        }
        HitResult hit = player.pick(PlayerCompat.blockInteractionRange(player), 1.0F, false);
        if (!(hit instanceof BlockHitResult) || hit.getType() != HitResult.Type.BLOCK) {
            return false;
        }
        // 点在高灶台的「上半截」上也算点在这个灶台上（准星位置是一样的）
        BlockPos at = ((BlockHitResult) hit).getBlockPos();
        boolean here = at.equals(pos)
            || (at.equals(pos.above()) && player.level.getBlockState(at).is(HotPotContent.STOVE_TOP));
        return here && isPotHit(state, pos, ((BlockHitResult) hit));
    }

    /** mryt233 改：上下两格共用锅 / 灶身的名称判定，直接取描述键避免递归。 */
    static MutableComponent aimedName(Player player) {
        if (player != null && player.level != null) {
            HitResult hit = player.pick(PlayerCompat.blockInteractionRange(player), 1.0F, false);
            if (hit instanceof BlockHitResult && hit.getType() == HitResult.Type.BLOCK) {
                BlockPos hitPos = ((BlockHitResult) hit).getBlockPos();
                BlockPos stovePos = player.level.getBlockState(hitPos).is(HotPotContent.STOVE_TOP)
                    ? hitPos.below() : hitPos;
                BlockState stoveState = player.level.getBlockState(stovePos);
                if (isStove(stoveState)) {
                    HotPotMaterial material = stoveState.getValue(POT).material();
                    if (material != null && isPotHit(stoveState, stovePos, ((BlockHitResult) hit))) {
                        return HotPotContent.blockFor(material).getName();
                    }
                    return new net.minecraft.network.chat.TranslatableComponent(stoveState.getBlock().getDescriptionId());
                }
            }
        }
        return null;
    }

    @Override
    public MutableComponent getName() {
        MutableComponent name = aimedName(PlateHolderBlock.pickPlayer.get());
        return name == null ? new net.minecraft.network.chat.TranslatableComponent(getDescriptionId()) : name;
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter world, BlockPos pos, BlockState state) {
        Player player = PlateHolderBlock.pickPlayer.get();
        HotPotMaterial material = state.getValue(POT).material();
        if (player != null && material != null && aimsAtPot(state, pos, player)) {
            // 创造模式复制整锅（汤底 + 食材，同 Shift+右键端下来的；用户 2026-10-26 报：中键只复制空锅）；
            // 生存模式照原版在物品栏里找同样的锅，给带内容的锅就对不上普通空锅了
            final Object[] orient$subject5 = new Object[1];
if (player.isCreative() && (orient$subject5[0] = world.getBlockEntity(pos)) instanceof StoveBlockEntity) {
                return ((StoveBlockEntity) orient$subject5[0]).toPotItem(material);
            }
            return new ItemStack(HotPotContent.blockFor(material));
        }
        return new ItemStack(this);
    }

    /** 对着锅挖时，用锅自己的硬度和工具要求（铜锅同铜块、铁锅同铁块）。 */
    @Override
    public float getDestroyProgress(BlockState state, Player player,
                                    BlockGetter world, BlockPos pos) {
        HotPotMaterial material = state.getValue(POT).material();
        if (material != null && aimsAtPot(state, pos, player)) {
            return HotPotContent.blockFor(material).defaultBlockState()
                .getDestroyProgress(player, world, pos);
        }
        return super.getDestroyProgress(state, player, world, pos);
    }

    @Override
    public void playerWillDestroy(Level world, BlockPos pos, BlockState state, Player player) {
        final Object[] orient$subject6 = new Object[1];
if (!world.isClientSide && player != null
            && (orient$subject6[0] = world.getBlockEntity(pos)) instanceof StoveBlockEntity) {
            ((StoveBlockEntity) orient$subject6[0]).markBreakHandled();
            if (!player.isCreative()) {
                ((StoveBlockEntity) orient$subject6[0]).dropAttachedPot(state.getValue(POT).material());
                ((StoveBlockEntity) orient$subject6[0]).dropContents();
                ((StoveBlockEntity) orient$subject6[0]).dropFuel();
            }
        }
        super.playerWillDestroy(world, pos, state, player);
    }

    @Override
    public void onRemove(BlockState state, Level world, BlockPos pos,
                         BlockState newState, boolean moved) {
        final Object[] orient$subject7 = new Object[1];
if (!state.is(newState.getBlock()) && !world.isClientSide
            && (orient$subject7[0] = world.getBlockEntity(pos)) instanceof StoveBlockEntity
            && !((StoveBlockEntity) orient$subject7[0]).consumeBreakHandled()) {
            ((StoveBlockEntity) orient$subject7[0]).dropAttachedPot(state.getValue(POT).material());
            ((StoveBlockEntity) orient$subject7[0]).dropContents();
            ((StoveBlockEntity) orient$subject7[0]).dropFuel();
        }
        super.onRemove(state, world, pos, newState, moved);
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level world, BlockPos pos) {
        final Object[] orient$subject8 = new Object[1];
if ((orient$subject8[0] = world.getBlockEntity(pos)) instanceof StoveBlockEntity) {
            return state.getValue(POT).hasPot() ? ((StoveBlockEntity) orient$subject8[0]).comparatorLevel() : ((StoveBlockEntity) orient$subject8[0]).fuelComparatorLevel();
        }
        return 0;
    }

    private static HotPotBlock potOf(BlockItem item) {
        final Object[] orient$subject9 = new Object[1];
return (orient$subject9[0] = item.getBlock()) instanceof HotPotBlock ? ((HotPotBlock) orient$subject9[0]) : null;
    }

    /** mryt233 改：1.20.1 的单回调交互入口。 */
    @Override
    public InteractionResult use(BlockState state, Level world, BlockPos pos,
                                 Player player, InteractionHand hand, BlockHitResult hit) {
        return dispatchUse(state, world, pos, player, hand, hit);
    }
}
