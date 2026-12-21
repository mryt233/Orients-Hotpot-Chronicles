// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

// mryt233 改（2026-11-11）：限定类名改用 import，逻辑不变。
// mryt233 改（2026-11-11）：第三批 3G 右键结果改走适配小包（意图 → 原版常量），逻辑不变。
import cn.blockforge.generated.orientshotpotchronicles.hotpot.adapter.Use;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.adapter.UseOutcome;
import cn.blockforge.orient.framework.compat.ItemInteractionBlock;
import cn.blockforge.orient.framework.compat.ItemInteractionResult;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 条凳：每种原版木板一种，一格长，有朝向（坐上去面朝 facing，放的时候就是玩家面朝的方向）。
 * 同朝向的条凳左右挨着会连成一条长凳：中间的凳腿去掉，凳面接成一整条。
 *
 * <p>坐：空手（或拿着不是方块的东西）右键。点在某一格中间就坐那一格中间；连成长凳后点在两格交界附近，
 * 就坐在两格之间。两个人之间至少隔一整格：比如三格长凳上有人坐在第 1、2 格之间，别人还能坐第 2、3 格之间
 * 或第 3 格中间，但不能坐第 2 格中间（只隔半格）。潜行起身，站到凳子后面。</p>
 *
 * <p>模型由 tools/gen_benches.py 生成，形状常量必须与它一致（朝北时长边沿 x，left = 西 / right = 东）。</p>
 */
public class BenchBlock extends Block implements EntityBlock, ItemInteractionBlock {
    // mryt233 改：加载器检查原点击与新的承托顶面；实际放置走 ItemStack.useOn。
    private static java.util.function.BiPredicate<UseOnContext, BlockHitResult> stackUseAllowed = (context, hit) -> true;

    public static void installStackUseGate(java.util.function.BiPredicate<UseOnContext, BlockHitResult> gate) {
        stackUseAllowed = java.util.Objects.requireNonNull(gate);
    }
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    /** 坐着的人的左手边 / 右手边是否接着另一张同朝向的条凳。 */
    public static final BooleanProperty LEFT = BooleanProperty.create("left");
    public static final BooleanProperty RIGHT = BooleanProperty.create("right");

    /** 板凳坐面高度（凳面顶），与模型 y 5..7 一致。 */
    public static final double SEAT_Y = 7.0 / 16.0;
    /** 条凳（一格高）上玩家坐的高度。模型凳面顶在 16/16，但用户 r85 坐上去觉得桌子显高：
     *  只把坐的位置抬高 4 像素，凳子外观不变。 */
    public static final double TALL_SEAT_Y = 1.0 + 4.0 / 16.0;
    /** 条凳的腿：上端在凳面下 y=14、z 6.5 / 9.5，到地面各往外岔开 2 像素（≈8°），由 BenchLegsRenderer 画。 */
    public static final float LEG_TOP = 14F;
    public static final float LEG_SPREAD = 2F;
    /** 点在离交界这么近（按一格的比例）就算坐两格中间。 */
    private static final double BETWEEN_ZONE = 0.25;

    private static final Map<Direction, VoxelShape[]> SHAPES = new EnumMap<>(Direction.class);
    private static final Map<Direction, VoxelShape[]> TALL_SHAPES = new EnumMap<>(Direction.class);

    static {
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            VoxelShape[] tall = new VoxelShape[4];
            for (int i = 0; i < 4; i++) {
                boolean left = (i & 1) != 0;
                boolean right = (i & 2) != 0;
                boolean single = !left && !right;
                VoxelShape shape = rotated(new double[]{left ? 0 : 0.5, 14, 5, right ? 16 : 15.5, 16, 11}, facing);
                // 腿是斜的，碰撞箱用包住两条腿的竖直方块近似。
                // mryt233 改（2026-11-08，r145 补充）：左右腿的 Z 轴范围从 4..12 收窄为 5..11，
                // 与凳面 {5, 14, 5, 16, 16, 11} 的前后宽度完全齐平；斜腿外观与贴图（BenchLegsRenderer）
                // 和矮板凳 SHAPES 都不动，只是碰撞 / 选中范围不再比凳面宽出来。
                if (!left) {
                    double x0 = single ? 1.5 : 4.5;
                    shape = Shapes.or(shape, rotated(new double[]{x0, 0, 5, x0 + 2, 14, 11}, facing));
                }
                if (!right) {
                    double x0 = single ? 12.5 : 9.5;
                    shape = Shapes.or(shape, rotated(new double[]{x0, 0, 5, x0 + 2, 14, 11}, facing));
                }
                tall[i] = shape.optimize();
            }
            TALL_SHAPES.put(facing, tall);
            VoxelShape[] shapes = new VoxelShape[4];
            for (int i = 0; i < 4; i++) {
                boolean left = (i & 1) != 0;
                boolean right = (i & 2) != 0;
                List<double[]> boxes = new ArrayList<>();
                boxes.add(new double[]{left ? 0 : 0.5, 5, 4, right ? 16 : 15.5, 7, 12});
                if (!left) {
                    boxes.add(new double[]{1.5, 0, 4.5, 3.5, 5, 11.5});
                }
                if (!right) {
                    boxes.add(new double[]{12.5, 0, 4.5, 14.5, 5, 11.5});
                }
                VoxelShape shape = Shapes.empty();
                for (double[] b : boxes) {
                    shape = Shapes.or(shape, rotated(b, facing));
                }
                shapes[i] = shape.optimize();
            }
            SHAPES.put(facing, shapes);
        }
    }

    /** 把朝北的盒子按 facing 绕竖轴转过去（和 blockstate 的 y 旋转一致）。 */
    private static VoxelShape rotated(double[] b, Direction facing) {
        double x0 = b[0], y0 = b[1], z0 = b[2], x1 = b[3], y1 = b[4], z1 = b[5];
        switch (facing) {
            case EAST : return  Block.box(16 - z1, y0, x0, 16 - z0, y1, x1);
            case SOUTH : return  Block.box(16 - x1, y0, 16 - z1, 16 - x0, y1, 16 - z0);
            case WEST : return  Block.box(z0, y0, 16 - x1, z1, y1, 16 - x0);
            default : return  Block.box(x0, y0, z0, x1, y1, z1);
        }
    }

    /** true = 一格高的条凳（配 1.5 格高火锅桌），false = 矮板凳。 */
    private final boolean tall;
    /** 用的哪种原版木板（条凳的斜腿按它的贴图画）。 */
    private final Block planks;

    public BenchBlock(Block planks) {
        this(planks, false);
    }

    public BenchBlock(Block planks, boolean tall) {
        super(BlockBehaviour.Properties.of(net.minecraft.world.level.material.Material.WOOD, planks.defaultBlockState().getMaterial().getColor())

            .strength(2.0F, 3.0F)
            .sound(planks.defaultBlockState().getSoundType())
            .noOcclusion());
        registerDefaultState(defaultBlockState()
            .setValue(FACING, Direction.NORTH)
            .setValue(LEFT, false)
            .setValue(RIGHT, false));
        this.tall = tall;
        this.planks = planks;
    }

    public Block planks() {
        return planks;
    }

    public boolean tall() {
        return tall;
    }

    /** 坐面高度（方块单位）。 */
    public double seatY() {
        return tall ? TALL_SEAT_Y : SEAT_Y;
    }

    /** 条凳有方块实体（用来画斜腿）；板凳没有。 */
    @Override
    public BlockEntity newBlockEntity(net.minecraft.world.level.BlockGetter world) {
        return tall ? new BenchBlockEntity() : null;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LEFT, RIGHT);
    }

    /** 坐着的人左手边的方向。 */
    public static Direction leftOf(Direction facing) {
        return facing.getCounterClockWise();
    }

    /** 连成一条最长几格（2026-10-26 用户：条凳最长 3 格，超过就不再吸附）。 */
    public static final int MAX_LENGTH = 3;
    /**
     * mryt233 改（2026-11-05，清单 #120）：手持一格高条凳往上叠，整摞最多几格。
     * 上限按「整摞格数」算，含被点的那一格（和高凳那边统一成 16 格）。
     */
    public static final int MAX_STACK = 16;

    /** 这格方块是不是一格高的条凳（<wood>_bench，tall = true）。 */
    public static boolean isTallBench(BlockState state) {
        final Object[] orient$subject1 = new Object[1];
return (orient$subject1[0] = state.getBlock()) instanceof BenchBlock && ((BenchBlock) orient$subject1[0]).tall;
    }

    /**
     * 这格条凳是不是「已经上下搭起来了」（至少 2 层条凳叠在一起）：
     * 单张放在火锅桌边的条凳不触发爬梯子，免得围桌走动时不小心蹭上去；
     * 一旦上下搭了 2 层及以上，就能当梯子攀爬（清单 #120）。
     */
    // mryt233 改（2026-11-10）：内部已无调用，公开入口保留兼容。
    @Deprecated
    public static boolean isStackedTallBench(BlockGetter world, BlockPos pos) {
        if (!isTallBench(world.getBlockState(pos))) {
            return false;
        }
        return isTallBench(world.getBlockState(pos.above())) || isTallBench(world.getBlockState(pos.below()));
    }

    /**
     * 检查实体是否正贴着一摞已经叠起来的条凳（至少 2 层）：
     * 条凳前后方向（z 5..11）比满格内缩，玩家贴着侧面走时中心会进格；左右两端（0.5..15.5）内缩 0.5 像素，
     * 水平扩 0.06 格即可让四面贴靠都能顺滑像爬梯子一样上下攀爬。
     *
     * <p>① 站在凳面上（脚踩在条凳上）不算攀爬，免得单张凳旁边的叠塔把人黏住；
     * ② 用复用的 MutableBlockPos 探测，先单格判一次「是不是条凳」就跳过绝大多数空气格，命中后再查上下。</p>
     */
    public static BlockPos findClimbableStackedBench(LivingEntity entity) {
        Level world = entity.level;
        AABB box = entity.getBoundingBox();
        // 站在凳面上（脚底下那格是条凳）时不算在爬
        BlockPos feet = new BlockPos(entity.getX(), box.minY - 0.1, entity.getZ());
        if (entity.isOnGround() && isTallBench(world.getBlockState(feet))) {
            return null;
        }
        AABB probeBox = box.inflate(0.06, 0.0, 0.06);
        int y0 = Mth.floor(probeBox.minY + 1.0E-3);
        int y1 = Mth.floor(probeBox.maxY - 1.0E-3);
        BlockPos.MutableBlockPos probe = new BlockPos.MutableBlockPos();
        for (int y = y0; y <= y1; y++) {
            for (int x = Mth.floor(probeBox.minX); x <= Mth.floor(probeBox.maxX); x++) {
                for (int z = Mth.floor(probeBox.minZ); z <= Mth.floor(probeBox.maxZ); z++) {
                    probe.set(x, y, z);
                    if (!isTallBench(world.getBlockState(probe))) {
                        continue;                        // 一次查询跳过绝大多数空气格
                    }
                    probe.move(Direction.UP);
                    boolean stacked = isTallBench(world.getBlockState(probe));
                    probe.move(Direction.DOWN);
                    if (!stacked) {
                        probe.move(Direction.DOWN);
                        stacked = isTallBench(world.getBlockState(probe));
                        probe.move(Direction.UP);
                    }
                    if (stacked) {
                        return probe.immutable();        // 这一格属于一摞 2 层以上的条凳
                    }
                }
            }
        }
        return null;
    }

    /**
     * 放下时决定连哪边：数一数左右两边已经连着的有几张，连上后整条不超过 {@link #MAX_LENGTH} 才连；
     * 两边都能连但加起来超了，就连能凑满的那一边（一样长连左边）。已经连好的凳子不会因为后来放的而改变。调整
     */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return placementStateAt(ctx.getLevel(), ctx.getClickedPos(), ctx.getHorizontalDirection());
    }

    /** 计算在 pos 处按 facing 朝向放这张凳子时的连接状态（正常放置和手持条凳往上叠共用）。mryt233 改（清单 #120） */
    public BlockState placementStateAt(BlockGetter world, BlockPos pos, Direction facing) {
        BlockState state = defaultBlockState().setValue(FACING, facing);
        Direction left = leftOf(state.getValue(FACING));
        int l = runLength(world, pos.relative(left), left, state.getValue(FACING));
        int r = runLength(world, pos.relative(left.getOpposite()), left.getOpposite(), state.getValue(FACING));
        boolean joinL = l > 0, joinR = r > 0;
        if (1 + l + r > MAX_LENGTH) {
            boolean fitL = l > 0 && 1 + l <= MAX_LENGTH, fitR = r > 0 && 1 + r <= MAX_LENGTH;
            joinL = fitL && (!fitR || l >= r);
            joinR = fitR && !joinL;
        }
        return state.setValue(LEFT, joinL).setValue(RIGHT, joinR);
    }

    /**
     * 直接往另一张条凳顶面放条凳时，同样触发「步步高升」成就。
     * mryt233 改（2026-11-05，清单 #120）。
     */
    @Override
    public void setPlacedBy(Level world, BlockPos pos, BlockState state,
                            LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(world, pos, state, placer, stack);
        if (!world.isClientSide && this.tall && placer instanceof Player
                && isTallBench(world.getBlockState(pos.below()))) {
            HotPotCriterion.fire(((Player) placer), "tall_stool");
        }
    }

    /** 邻居变了：一边还连着，要那一边的凳子也说连着我才算（谁连谁在放下时就定了）；那边没凳子了就断开。 */
    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                  LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
        Direction facing = state.getValue(FACING);
        Direction left = leftOf(facing);
        return state
            .setValue(LEFT, joinedTo(world.getBlockState(pos.relative(left)), left.getOpposite(), facing))
            .setValue(RIGHT, joinedTo(world.getBlockState(pos.relative(left.getOpposite())), left, facing));
    }

    /** 这张凳子在 dir 方向上连着别的凳子吗（按它自己的朝向换算成 LEFT / RIGHT）。 */
    private static boolean connected(BlockState state, Direction dir) {
        if (!(state.getBlock() instanceof BenchBlock)) {
            return false;
        }
        Direction left = leftOf(state.getValue(FACING));
        return dir == left ? state.getValue(LEFT) : dir == left.getOpposite() && state.getValue(RIGHT);
    }

    /** 那边的凳子能和我连、而且它在朝我的方向（towardMe）上说连着。 */
    private boolean joinedTo(BlockState neighbor, Direction towardMe, Direction facing) {
        return sameBench(neighbor, facing, tall) && connected(neighbor, towardMe);
    }

    /** 从 start 往 away 方向数：能和我连的、已经一张接一张连着的凳子有几张（start 不是凳子就是 0）。 */
    private int runLength(BlockGetter world, BlockPos start, Direction away, Direction facing) {
        int n = 0;
        BlockPos p = start;
        BlockState s = world.getBlockState(p);
        while (sameBench(s, facing, tall) && n <= MAX_LENGTH) {
            n++;
            if (!connected(s, away)) {
                break;
            }
            p = p.relative(away);
            s = world.getBlockState(p);
        }
        return n;
    }

    /**
     * 顺着同一条线摆、高矮一样的凳子连成一条（不同木头也连）。朝向相反也算（用户报：拆掉一头再放回去
     * 连不上——人站到凳子另一边放，朝向就反了；凳子前后对称，反着连看不出差别）。只有横竖不一样才不连。
     */
    public static boolean sameBench(BlockState state, Direction facing, boolean tall) {
        final Object[] orient$subject2 = new Object[1];
return (orient$subject2[0] = state.getBlock()) instanceof BenchBlock && ((BenchBlock) orient$subject2[0]).tall == tall
            && state.getValue(FACING).getAxis() == facing.getAxis();
    }

    private VoxelShape shapeOf(BlockState state) {
        int i = (state.getValue(LEFT) ? 1 : 0) | (state.getValue(RIGHT) ? 2 : 0);
        return (tall ? TALL_SHAPES : SHAPES).get(state.getValue(FACING))[i];
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return shapeOf(state);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return shapeOf(state);
    }

    // ------------------------------------------------------------------ 坐

    /**
     * 手里拿着一格高条凳右键已放好的一格高条凳（不潜行时）：顺着这一摞往上找，直接叠到最顶上（最多 16 格），
     * 叠好后就能当梯子爬；潜行或拿别的方块时照常按原版放置，空手或拿非方块物品交给 compatUseWithoutItem 去坐。
     * mryt233 改（2026-11-05，清单 #120）。
     */
    @Override
    public ItemInteractionResult compatUseItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos,
                                                 Player player, InteractionHand hand, BlockHitResult hit) {
        final Object[] orient$subject3 = new Object[1];
final Object[] orient$subject4 = new Object[1];
if (this.tall && !player.isShiftKeyDown()
                && (orient$subject3[0] = stack.getItem()) instanceof BlockItem
                && (orient$subject4[0] = ((BlockItem) orient$subject3[0]).getBlock()) instanceof BenchBlock && ((BenchBlock) orient$subject4[0]).tall) {
            BlockPos target = findStackTop(world, pos);
            if (target != null) {
                if (!world.isClientSide) {
                    InteractionResult result = placeStackedBench(world, player, hand, stack, target, hit);
                    if (!result.consumesAction()) return Use.blockItem(UseOutcome.FAIL, world.isClientSide);
                    // ItemStack.useOn 已结算物品使用，不让外层方块交互重复记次数。
                    return Use.blockItem(UseOutcome.SUCCESS, world.isClientSide);
                }
                return Use.blockItem(UseOutcome.SUCCESS_SOFT, world.isClientSide);
            }
        }
        return Use.blockItem(stack.getItem() instanceof BlockItem
                && !(stack.getItem() instanceof ConfigurableFood)
            ? UseOutcome.SKIPPED
            : UseOutcome.PASS_TO_EMPTY, world.isClientSide);
    }

    static InteractionResult placeStackedBench(Level world, Player player, InteractionHand hand, ItemStack stack,
                                                 BlockPos target, BlockHitResult originalHit) {
        BlockPos support = target.below();
        if (player.isSpectator() || stack.isEmpty() || player.getCooldowns().isOnCooldown(stack.getItem())
                || !world.getWorldBorder().isWithinBounds(target)
                || !world.mayInteract(player, target) || !world.mayInteract(player, support)
                || (!player.abilities.mayBuild
                    && !stack.hasAdventureModePlaceTagForBlock(world.getTagManager(), new BlockInWorld(world, support, false)))) {
            return InteractionResult.FAIL;
        }
        if (!stackSpotFree(world, target, player)) {
            player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(HotPotBlockEntity.key("msg.seat_taken")), true);
            return InteractionResult.FAIL;
        }
        // 冒险谓词检查承托凳的顶面，而非要填的空气格；用真实游戏栈保留组件、音效和平台放置回滚。
        BlockHitResult top = new BlockHitResult(Vec3.atBottomCenterOf(target), Direction.UP, support, false);
        UseOnContext context = new UseOnContext(player, hand, top);
        if (!new BlockPlaceContext(context).getClickedPos().equals(target)) return InteractionResult.FAIL;
        if (!stackUseAllowed.test(context, originalHit) || player.getItemInHand(hand) != stack) return InteractionResult.FAIL;
        return stack.useOn(context);
    }

    /**
     * 从被点的这一格往上找，返回这一摞顶上能放新凳的那一格。
     * 被点的 pos 算第 1 层，整摞叠完不允许超过 {@link #MAX_STACK}；出世界高度、顶上放不下都返回 null。
     * 被点的那一格可能在这摞中间或顶上（叠高了以后玩家多半点最上面那张），光从它往上数永远只数到 1 层，
     * 所以先往下走到这一摞的最底下，再从底下往上数满整摞。
     */
    private static BlockPos findStackTop(Level world, BlockPos pos) {
        BlockPos.MutableBlockPos cursor = pos.mutable();
        int steps = 0;                                   // 只用来防死循环，不参与层数
        while (steps++ < MAX_STACK && isTallBench(world.getBlockState(cursor.below()))) {
            cursor.move(Direction.DOWN);
        }
        // 这时 cursor 已经在整摞最底下，从最底下往上数整摞有几层（含它自己）
        int layers = 1;
        while (layers < MAX_STACK && isTallBench(world.getBlockState(cursor.above()))) {
            cursor.move(Direction.UP);
            layers++;
        }
        if (layers >= MAX_STACK) {
            return null;                                 // 已经是一摞 16 格，再叠就超上限
        }
        BlockPos target = cursor.above().immutable();
        if (world.isOutsideBuildHeight(target)) {
            return null;
        }
        return world.getBlockState(target).getMaterial().isReplaceable() ? target : null;
    }

    /**
     * 叠凳子之前先看一眼：目标格会不会卡在生物身上；这一摞最顶上有没有人正坐着
     * （叠上去座位会被迫丢弃，人会从半空摔下来）。条凳和高凳共用同一份判断。
     * mryt233 改（2026-11-05，清单 #120）。
     */
    public static boolean stackSpotFree(Level world, BlockPos target, Player placer) {
        AABB area = new AABB(target).inflate(0.05);
        // 目标格里已经站了别的生物（放凳子的人自己不算，座位实体本身也不算——它们由下面那条判）
        if (!world.getEntitiesOfClass(Entity.class, area,
                e -> e != placer && e.isAlive() && !(e instanceof SeatEntity)).isEmpty()) {
            return false;
        }
        Vec3 top = Vec3.atBottomCenterOf(target);
        for (SeatEntity seat : world.getEntitiesOfClass(SeatEntity.class,
                new AABB(top, top).inflate(1.0, 2.0, 1.0), Entity::isAlive)) {
            if (seat.isVehicle()) {
                return false;                            // 有人正坐在这摞最上面那张，别往人家头上压凳子
            }
        }
        return true;
    }

    /**
     * 条凳被拆、被活塞推走、被炸掉时，把落在这一格上的座位一起清掉（坐着的人当场被放下），
     * 并且「凳塔中间层不坐人」由 {@link #compatUseWithoutItem} 拦。
     * mryt233 改（2026-11-05，清单 #120）。
     */
    @Override
    public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean moved) {
        if (!world.isClientSide && !state.is(newState.getBlock())) {
            clearSeatsAt(world, pos);
        }
        super.onRemove(state, world, pos, newState, moved);
    }

    /** 清掉落在 pos 这一格（含两格交界）上的座位实体。mryt233 改（2026-11-05，清单 #120） */
    public static void clearSeatsAt(Level world, BlockPos pos) {
        Vec3 center = Vec3.atBottomCenterOf(pos);
        AABB area = new AABB(center, center).inflate(1.5, 2.0, 1.5);
        for (SeatEntity seat : world.getEntitiesOfClass(SeatEntity.class, area, Entity::isAlive)) {
            if (seat.sitsOn(pos)) {
                seat.remove();
            }
        }
    }

    @Override
    public InteractionResult compatUseWithoutItem(BlockState state, Level world, BlockPos pos, Player player,
                                                    BlockHitResult hit) {
        if (player.isShiftKeyDown() || player.isPassenger()) {
            return Use.blockEmpty(UseOutcome.PASS, world.isClientSide);
        }
        // mryt233 改（2026-11-05，清单 #120）：凳塔中间那几层（头顶还叠着另一张条凳）不坐人，只坐最顶上或单张条凳
        if (this.tall && isTallBench(world.getBlockState(pos.above()))) {
            return Use.blockEmpty(UseOutcome.PASS, world.isClientSide);
        }
        if (world.isClientSide) {
            return Use.blockEmpty(UseOutcome.SUCCESS, world.isClientSide);
        }
        Direction facing = state.getValue(FACING);
        Direction right = leftOf(facing).getOpposite();
        // 命中点沿凳子长边（往右手边为正）落在这一格的哪里：0 = 左端，1 = 右端
        double along = hit.getLocation().subtract(Vec3.atLowerCornerOf(pos)).dot(Vec3.atLowerCornerOf(right.getNormal()));
        if (right.getAxisDirection() == Direction.AxisDirection.NEGATIVE) {
            along += 1.0;
        }
        List<BlockPos[]> choices = new ArrayList<>();
        if (along > 1 - BETWEEN_ZONE && state.getValue(RIGHT)) {
            choices.add(new BlockPos[]{pos, pos.relative(right)});
        } else if (along < BETWEEN_ZONE && state.getValue(LEFT)) {
            choices.add(new BlockPos[]{pos.relative(right.getOpposite()), pos});
        }
        choices.add(new BlockPos[]{pos});   // 交界那边被占了就退回坐这一格中间
        for (BlockPos[] seat : choices) {
            Vec3 at = seatPos(seat);
            if (!occupied(world, at)) {
                sit(world, player, seat, at, facing);
                return Use.blockEmpty(UseOutcome.SUCCESS, world.isClientSide);
            }
        }
        player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(HotPotBlockEntity.key("msg.seat_taken")), true);
        return Use.blockEmpty(UseOutcome.SUCCESS, world.isClientSide);
    }

    /** 座位点：一格中间，或两格中心的中点（交界处），高度在凳面上。 */
    private Vec3 seatPos(BlockPos[] seat) {
        Vec3 a = Vec3.atBottomCenterOf(seat[0]);
        Vec3 b = Vec3.atBottomCenterOf(seat[seat.length - 1]);
        return a.add(b).scale(0.5).add(0, seatY(), 0);
    }

    /** 离这个座位不到一整格的地方已经有人坐着（同一条凳上的相邻座位相隔半格或一格）。 */
    private static boolean occupied(Level world, Vec3 at) {
        AABB area = new AABB(at, at).inflate(1.0, 0.5, 1.0);
        return !world.getEntitiesOfClass(SeatEntity.class, area,
            e -> e.isAlive() && e.position().distanceToSqr(at) < 0.99 * 0.99).isEmpty();
    }

    private void sit(Level world, Player player, BlockPos[] seat, Vec3 at, Direction facing) {
        SeatEntity entity = SeatEntity.create(world, at, seat[0], seat[seat.length - 1], facing, seatY());
        world.addFreshEntity(entity);
        player.startRiding(entity);
    }

    /** mryt233 改：1.20.1 的单回调交互入口。 */
    @Override
    public InteractionResult use(BlockState state, Level world, BlockPos pos,
                                 Player player, InteractionHand hand, BlockHitResult hit) {
        return dispatchUse(state, world, pos, player, hand, hit);
    }

    /** mryt233 改：旧版 Forge 读取方块扩展；数值与底本的原版火表一致。 */
    public boolean isFlammable(BlockState state, BlockGetter world,
                               BlockPos pos, Direction face) {
        return FireRules.flammable(this);
    }

    public int getFlammability(BlockState state, BlockGetter world,
                               BlockPos pos, Direction face) {
        return isFlammable(state, world, pos, face) ? 20 : 0;
    }

    public int getFireSpreadSpeed(BlockState state, BlockGetter world,
                                   BlockPos pos, Direction face) {
        return isFlammable(state, world, pos, face) ? 5 : 0;
    }
}
