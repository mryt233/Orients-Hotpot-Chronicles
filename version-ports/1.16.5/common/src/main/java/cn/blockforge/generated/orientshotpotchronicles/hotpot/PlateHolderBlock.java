// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;
// mryt233 改：批 2B 专属操作音效。

// mryt233 改（2026-11-11）：限定类名改用 import，逻辑不变。
// mryt233 改（2026-11-11）：第三批 3G 右键结果改走适配小包（意图 → 原版常量），逻辑不变。
import cn.blockforge.generated.orientshotpotchronicles.hotpot.adapter.Use;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.adapter.UseOutcome;
import cn.blockforge.orient.framework.compat.ItemInteractionBlock;
import cn.blockforge.orient.framework.compat.ItemInteractionResult;
import cn.blockforge.orient.framework.compat.ItemStackCompat;
import cn.blockforge.orient.framework.compat.PlayerCompat;
import cn.blockforge.orient.framework.game.PartOutline;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.MaterialColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * 摆盘子的那一格（看不见，盘子和菜由 PlateHolderRenderer 画）。下面是火锅桌时整体下移贴着桌面。
 *
 * <ul>
 *   <li>拿盘子右键：在点的位置附近再摆一个（放不下会提示）。</li>
 *   <li>拿食物右键：放进点到的那个盘子。</li>
 *   <li>拿筷子右键：空筷子从点到的盘子夹走最后放的那样；筷子上有菜就放回这个盘子。</li>
 *   <li>空手右键：把点到的那个盘子连菜拿起来；最后一个拿走后这一格变回空气。</li>
 * </ul>
 * 挖掉这一格：所有盘子带着菜掉出来。
 */
public class PlateHolderBlock extends Block implements EntityBlock, PartOutline, ItemInteractionBlock {
    /** 下面是火锅桌（桌面 11/16，盘子下移 5 像素）。 */
    public static final BooleanProperty ON_TABLE = BooleanProperty.create("on_table");
    /** 下面是高火锅桌（桌面 23/16，盘子上移 7 像素）。 */
    public static final BooleanProperty ON_TALL_TABLE = BooleanProperty.create("on_tall_table");

    public PlateHolderBlock() {
        super(BlockBehaviour.Properties.of(net.minecraft.world.level.material.Material.DECORATION, MaterialColor.NONE)
            .strength(0.3F)
            .sound(SoundType.STONE)
            .noOcclusion()
            .noDrops()
            // 形状随方块实体（摆了哪些盘子）变、矮桌上还伸出本格：不让原版提前缓存形状（同潜影盒），
            // 否则缓存的是空世界里的默认小方块，和真实碰撞对不上，站上去会抽搐
            .dynamicShape());
        registerDefaultState(defaultBlockState().setValue(ON_TABLE, false).setValue(ON_TALL_TABLE, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ON_TABLE, ON_TALL_TABLE);
    }

    @Override
    public BlockEntity newBlockEntity(net.minecraft.world.level.BlockGetter world) {
        return new PlateHolderBlockEntity();
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    /** 盘子底面离这一格底面多高（像素）：火锅桌上 -5（桌面 11/16），高火锅桌上 +7（桌面 23/16），地上 0。 */
    public static double lift(BlockState state) {
        if (state.getValue(ON_TALL_TABLE)) {
            return 7.0;
        }
        return state.getValue(ON_TABLE) ? -PlateSize.TABLE_DROP : 0;
    }

    /** 按下面的方块定好 ON_TABLE / ON_TALL_TABLE。 */
    public static BlockState withSurface(BlockState state, BlockGetter world, BlockPos pos) {
        Block below = world.getBlockState(pos.below()).getBlock();
        boolean tall = below instanceof TallHotPotTableBlock;
        return state.setValue(ON_TALL_TABLE, tall).setValue(ON_TABLE, !tall && below instanceof HotPotTableBlock);
    }

    /** 下面是火锅桌，或者顶面能放东西的方块。 */
    public static boolean supported(LevelReader world, BlockPos pos) {
        BlockState below = world.getBlockState(pos.below());
        return below.getBlock() instanceof HotPotTableBlock
            || Block.canSupportCenter(world, pos.below(), Direction.UP);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
        return supported(world, pos);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                  LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
        if (direction == Direction.DOWN) {
            if (!supported(world, pos)) {
                return Blocks.AIR.defaultBlockState();
            }
            return withSurface(state, world, pos);
        }
        return state;
    }

    // mryt233 改：隐形盘格不挡光。原版这三条默认路径会回到动态选中框，不能在光照线程读取盘格实体。
    @Override
    public int getLightBlock(BlockState state, BlockGetter world, BlockPos pos) {
        return 0;
    }

    @Override
    public boolean propagatesSkylightDown(BlockState state, BlockGetter world, BlockPos pos) {
        return true;
    }

    @Override
    public VoxelShape getOcclusionShape(BlockState state, BlockGetter world, BlockPos pos) {
        return net.minecraft.world.phys.shapes.Shapes.empty();
    }

    private static VoxelShape shapeOf(BlockState state, BlockGetter world, BlockPos pos) {
        final Object[] orient$subject1 = new Object[1];
return (orient$subject1[0] = world.getBlockEntity(pos)) instanceof PlateHolderBlockEntity
            ? ((PlateHolderBlockEntity) orient$subject1[0]).shape(lift(state))
            : Block.box(6, 0, 6, 10, 1, 10);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return shapeOf(state, world, pos);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return shapeOf(state, world, pos);
    }

    /** 挖掉或被冲掉时，所有盘子带着菜掉出来（这一格本身不掉东西）。 */
    @Override
    public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean moved) {
        final Object[] orient$subject2 = new Object[1];
if (!state.is(newState.getBlock()) && !world.isClientSide
            && (orient$subject2[0] = world.getBlockEntity(pos)) instanceof PlateHolderBlockEntity) {
            for (PlateHolderBlockEntity.Placed p : ((PlateHolderBlockEntity) orient$subject2[0]).plates()) {
                Block.popResource(world, pos, p.toItem());
                if (!p.chopsticks.isEmpty()) {
                    Block.popResource(world, pos, p.chopsticks);
                }
            }
            ((PlateHolderBlockEntity) orient$subject2[0]).plates().clear();
        }
        super.onRemove(state, world, pos, newState, moved);
    }

    /** 客户端填：当前玩家（鼠标中键选方块时用来找准星对着哪个盘子）；服务端一直是 null。 */
    public static Supplier<Player> pickPlayer = () -> null;

    /**
     * mryt233 改（2026-11-07，清单 #129）：复合方块按准星部位显示名称——指着桌上哪只碗 / 盘子 / 杯子 /
     * 竹筷，指示器就显示那样东西自己的名字，而不是笼统的「盘子格」。
     * 名称通过客户端玩家供应器取准星，专用服务端或未命中时回退静态名。
     */
    @Override
    public MutableComponent getName() {
        Player player = pickPlayer.get();
        if (player != null && player.level != null) {
            HitResult hit = player.pick(PlayerCompat.blockInteractionRange(player), 1.0F, false);
            final Object[] orient$subject3 = new Object[1];
if (hit instanceof BlockHitResult && hit.getType() == HitResult.Type.BLOCK
                && (orient$subject3[0] = player.level.getBlockEntity(((BlockHitResult) hit).getBlockPos())) instanceof PlateHolderBlockEntity) {
                PlateHolderBlockEntity.Placed plate = aimedAt(((BlockHitResult) hit).getBlockPos(), ((BlockHitResult) hit), ((PlateHolderBlockEntity) orient$subject3[0]));
                if (plate != null) {
                    ItemStack item = plate.toItem();
                    if (!item.isEmpty()) {
                        return item.getHoverName().copy();
                    }
                }
            }
        }
        return super.getName();
    }

    /** 鼠标中键：复制准星对着的那个盘子，里面的菜一起带上（r94）。mryt233 改（清单 #129）：与名称共用 aimedAt。 */
    @Override
    public ItemStack getCloneItemStack(BlockGetter world, BlockPos pos, BlockState state) {
        Player player = pickPlayer.get();
        final Object[] orient$subject4 = new Object[1];
if (player != null && (orient$subject4[0] = world.getBlockEntity(pos)) instanceof PlateHolderBlockEntity) {
            PlateHolderBlockEntity.Placed plate = null;
            HitResult hit = player.pick(PlayerCompat.blockInteractionRange(player), 1.0F, false);
            if (hit instanceof BlockHitResult && hit.getType() == HitResult.Type.BLOCK
                && ((BlockHitResult) hit).getBlockPos().equals(pos)) {
                plate = aimedAt(pos, ((BlockHitResult) hit), ((PlateHolderBlockEntity) orient$subject4[0]));
            }
            if (plate == null && !((PlateHolderBlockEntity) orient$subject4[0]).plates().isEmpty()) {
                plate = ((PlateHolderBlockEntity) orient$subject4[0]).plates().get(0);
            }
            if (plate != null) {
                return plate.toItem();
            }
        }
        return ItemStack.EMPTY;
    }

    /** mryt233 改：名称、复制物品与 Jade 共用当前准星命中的餐具。 */
    @Nullable
    public static PlateHolderBlockEntity.Placed aimedAt(BlockPos pos, BlockHitResult hit, PlateHolderBlockEntity be) {
        double[] at = local(pos, hit);
        PlateHolderBlockEntity.Placed plate = be.at(at[0], at[1]);
        if (plate == null && !be.plates().isEmpty()) {
            plate = be.plates().get(0);
        }
        return plate;
    }

    /** 选中框只框准星对着的那个盘子（连盘里的菜 / 那瓶饮料 / 那只碗）。 */
    @Override
    public VoxelShape aimedPart(BlockState state, BlockGetter world, BlockPos pos, Player player) {
        final Object[] orient$subject5 = new Object[1];
if (!((orient$subject5[0] = world.getBlockEntity(pos)) instanceof PlateHolderBlockEntity) || ((PlateHolderBlockEntity) orient$subject5[0]).plates().size() < 2) {
            return null;
        }
        PlateHolderBlockEntity.Placed plate = aimed(player, pos, ((PlateHolderBlockEntity) orient$subject5[0]));
        return plate == null ? null : PlateHolderBlockEntity.partShape(plate, lift(state));
    }

    /**
     * 这个盘子长什么样：盘子按方向；汤碗按汤底、空瓶换空瓶模型（r99）、饮料按种类。渲染和挖掉时的碎屑共用
     * （：以前碎屑用默认状态，植物蛋白饮料挖掉飞出的是橙子饮料的碎屑，用户报）。
     */
    public static BlockState modelState(PlateHolderBlockEntity.Placed p) {
        // mryt233 改（4H）：委托给 TableBlock#modelState
        return p.plate.modelState(p);
    }

    /** 准星对着的是这一格里的哪个盘子（服务端和客户端同一套射线）。 */
    @Nullable
    public static PlateHolderBlockEntity.Placed aimed(Player player, BlockPos pos, PlateHolderBlockEntity be) {
        HitResult hit = player.pick(PlayerCompat.blockInteractionRange(player), 1.0F, false);
        if (!(hit instanceof BlockHitResult) || hit.getType() != HitResult.Type.BLOCK) {
            return null;
        }
        double[] at = local(pos, ((BlockHitResult) hit));
        return be.at(at[0], at[1]);
    }

    /**
     * 挖盘子：只挖准星对着的那一个，带着菜掉出来（创造模式直接拿掉），别的盘子留着；最后一个挖掉后这一格变空气。
     * 准星没对着任何盘子就什么都不做。
     */
    public static void breakOne(Level world, BlockPos pos, PlateHolderBlockEntity be, Player player) {
        PlateHolderBlockEntity.Placed plate = aimed(player, pos, be);
        if (plate == null) {
            return;
        }
        // mryt233 改（4H）：碎屑粒子方块状态委托给 TableBlock#breakParticleState
        BlockState plateState = plate.plate.breakParticleState(plate);
        world.levelEvent(null, cn.blockforge.orient.framework.compat.LegacyGame.BREAK_PARTICLES, pos, Block.getId(plateState));
        if (!player.isCreative()) {
            Block.popResource(world, pos, plate.toItem());
        }
        if (!plate.chopsticks.isEmpty()) {
            Block.popResource(world, pos, plate.chopsticks);   // 架着的筷子创造模式也掉，免得没了
        }
        be.remove(plate);
        if (be.canRemoveWhenEmpty()) {
            world.removeBlock(pos, false);
        }
    }

    // ------------------------------------------------------------------ 交互

    /** 点到的位置在这一格里的 x、z（像素）。 */
    private static double[] local(BlockPos pos, BlockHitResult hit) {
        Vec3 v = hit.getLocation().subtract(Vec3.atLowerCornerOf(pos)).scale(16);
        return new double[]{v.x, v.z};
    }

    /** mryt233 改（1.20.1 适配）：来自 {@link ItemInteractionBlock} 的接口默认方法。 */
    @Override
    public ItemInteractionResult compatUseItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos,
                                                 Player player, InteractionHand hand, BlockHitResult hit) {
        final Object[] orient$subject6 = new Object[1];
if (!((orient$subject6[0] = world.getBlockEntity(pos)) instanceof PlateHolderBlockEntity)) {
            return Use.blockItem(UseOutcome.PASS_TO_EMPTY, world.isClientSide);
        }
        double[] at = local(pos, hit);
        // mryt233 改（4H）：对桌上已摆物件的点按交互（倒饮料/牛奶/水进空杯、满杯碰杯、筷子蘸料等）
        // 统一委托给 TableBlock#useOnPlaced，且必须在自动补摆之前判断，避免拿着饮料右键空杯变成再摆一瓶。
        PlateHolderBlockEntity.Placed target = ((PlateHolderBlockEntity) orient$subject6[0]).at(at[0], at[1]);
        if (target != null) {
            UseOutcome placedOutcome = target.plate.useOnPlaced(target, world, pos, ((PlateHolderBlockEntity) orient$subject6[0]), player, hand, stack);
            if (placedOutcome != UseOutcome.PASS) {
                return Use.blockItem(placedOutcome, world.isClientSide);
            }
        }
        PlateBlock placing = TableObjects.placedFor(stack);
        if (placing != null) {
            // 盘子、碗、汤碗、橙子饮料：在这一格再摆一个（r99 起碗和瓶子也走这里）
            if (!world.isClientSide) {
                if (((PlateHolderBlockEntity) orient$subject6[0]).tryAdd(placing, HotPotBlock.handleAxisFor(player.getDirection()), at[0], at[1], stack,
                    TableObjects.keepsSelf(stack))) {
                    // mryt233 改（r146d）：先按原物品辨认空瓶 / 饮料，再扣除，避免最后一个物品变成空栈。
                    TableObjects.playPlaceSound(world, pos, placing, stack);
                    ItemStackCompat.consume(stack, 1, player);
                } else {
                    player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(HotPotBlockEntity.key("msg.plate_no_room")), true);
                }
            }
            return Use.blockItem(UseOutcome.SUCCESS, world.isClientSide);
        }
        if (target == null) {
            return Use.blockItem(UseOutcome.PASS_TO_EMPTY, world.isClientSide);
        }
        PlateHolderBlockEntity.Placed plate = target;
        if (!plate.holdsFood() && (cn.blockforge.orient.framework.compat.LegacyGame.is(stack, HotPotContent.CHOPSTICKS) || TableObjects.holdsFood(world, stack))) {
            // 汤碗、橙子饮料里放不了菜，也夹不出菜
            if (!world.isClientSide) {
                player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(HotPotBlockEntity.key("msg.cannot_hold_food")), true);
            }
            return Use.blockItem(UseOutcome.SUCCESS, world.isClientSide);
        }
        if (cn.blockforge.orient.framework.compat.LegacyGame.is(stack, HotPotContent.CHOPSTICKS)) {
            // 夹着菜、肚子还吃得下：不放回去，交给筷子吃。以前夹起来以后按住右键会被当成连点，
            // 菜在碗和筷子之间来回放、夹，看着像夹不起来（用户报，2026-10-25 调整）；吃饱了才放回碗盘里
            ItemStack inHand = Chopsticks.held(stack);
            FoodProperties food = ConfiguredFoodItem.food(inHand);
            // 饱食度满了也让他吃（玩家反馈：装了 Always Eat 就吃不了筷子夹的菜）。
            // 想放回碗里就潜行右键——以前是「吃饱了自动放回」，改成随时能吃以后用潜行保留这个功能。
            if (food != null && !player.isShiftKeyDown() && player.canEat(true)) {
                return Use.blockItem(UseOutcome.SKIPPED, world.isClientSide);
            }
            if (!world.isClientSide) {
                ItemStack held = Chopsticks.held(stack);
                if (held.isEmpty()) {
                    ItemStack taken = plate.takeLast();
                    if (taken.isEmpty()) {
                        player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(HotPotBlockEntity.key("msg.plate_empty")), true);
                    } else {
                        Chopsticks.hold(stack, taken);
                        ((PlateHolderBlockEntity) orient$subject6[0]).changed();
                        world.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.35F, 1.5F);
                    }
                } else if (plate.add(held)) {
                    Chopsticks.hold(stack, ItemStack.EMPTY);
                    ((PlateHolderBlockEntity) orient$subject6[0]).changed();
                    world.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.35F, 1.2F);
                } else {
                    player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(HotPotBlockEntity.key("msg.plate_full")), true);
                }
            }
            return Use.blockItem(UseOutcome.SUCCESS, world.isClientSide);
        }
        if (TableObjects.holdsFood(world, stack)) {
            if (!world.isClientSide) {
                if (plate.add(stack)) {
                    ItemStackCompat.consume(stack, 1, player);
                    ((PlateHolderBlockEntity) orient$subject6[0]).changed();
                    world.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.35F, 1.2F);
                } else {
                    player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(HotPotBlockEntity.key("msg.plate_full")), true);
                }
            }
            return Use.blockItem(UseOutcome.SUCCESS, world.isClientSide);
        }
        return Use.blockItem(UseOutcome.PASS_TO_EMPTY, world.isClientSide);
    }

    /** 空手右键：把点到的那个盘子连菜拿起来；潜行时改成取出最后放的那样菜。 */
    /** mryt233 改（1.20.1 适配）：来自 {@link ItemInteractionBlock} 的接口默认方法。 */
    @Override
    public InteractionResult compatUseWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
        final Object[] orient$subject7 = new Object[1];
if (!player.getMainHandItem().isEmpty() || !((orient$subject7[0] = world.getBlockEntity(pos)) instanceof PlateHolderBlockEntity)) {
            return Use.blockEmpty(UseOutcome.PASS, world.isClientSide);
        }
        double[] at = local(pos, hit);
        PlateHolderBlockEntity.Placed plate = ((PlateHolderBlockEntity) orient$subject7[0]).at(at[0], at[1]);
        if (plate == null) {
            return Use.blockEmpty(UseOutcome.PASS, world.isClientSide);
        }
        // 空手右键架着筷子的碗 / 盘子：先把筷子（连夹着的菜）拿回来（2026-10-27）
        if (!plate.chopsticks.isEmpty() && !player.isShiftKeyDown()) {
            if (!world.isClientSide) {
                player.setItemInHand(InteractionHand.MAIN_HAND, plate.chopsticks);
                plate.chopsticks = ItemStack.EMPTY;
                ((PlateHolderBlockEntity) orient$subject7[0]).changed();
                world.playSound(null, pos, SoundEvents.BAMBOO_HIT, SoundSource.BLOCKS, 0.6F, 1.4F);
            }
            return Use.blockEmpty(UseOutcome.SUCCESS, world.isClientSide);
        }
        // 潜行 + 空手右键：按「最后放进去的先出来」取一样菜进背包，按一下取一个（r96）
        if (player.isShiftKeyDown()) {
            if (!world.isClientSide) {
                ItemStack taken = plate.takeLast();
                if (taken.isEmpty()) {
                    player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(HotPotBlockEntity.key("msg.plate_empty")), true);
                } else {
                    player.inventory.placeItemBackInInventory(player.level, taken);
                    ((PlateHolderBlockEntity) orient$subject7[0]).changed();
                    world.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.35F, 1.5F);
                }
            }
            return Use.blockEmpty(UseOutcome.SUCCESS, world.isClientSide);
        }
        if (!world.isClientSide) {
            ((PlateHolderBlockEntity) orient$subject7[0]).remove(plate);
            player.setItemInHand(InteractionHand.MAIN_HAND, plate.toItem());
            if (plate.plate == HotPotContent.CHOPSTICK_REST_BLOCK) {
                world.playSound(null, pos, SoundEvents.BAMBOO_HIT, SoundSource.BLOCKS, 0.6F, 1.4F);
            } else {
                world.playSound(null, pos, plate.plate.defaultBlockState().getSoundType().getHitSound(),
                    SoundSource.BLOCKS, 0.8F, 1.2F);
            }
            if (((PlateHolderBlockEntity) orient$subject7[0]).canRemoveWhenEmpty()) {
                world.removeBlock(pos, false);
            }
        }
        return Use.blockEmpty(UseOutcome.SUCCESS, world.isClientSide);
    }

    /**
     * mryt233 改（0.2.2-alpha，1.20.1 适配）：1.20.1 只有单个
     * {@code use(BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)} 回调，
     * 没有 1.21.1 分开的 useItemOn / useWithoutItem；这里转给框架的
     * {@link ItemInteractionBlock#dispatchUse}（按物品 → 空手的顺序分派）。
     */
    @Override
    public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        return dispatchUse(state, world, pos, player, hand, hit);
    }
    @Override public PushReaction getPistonPushReaction(BlockState state) { return PushReaction.DESTROY; }
}
