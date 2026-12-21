// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.adapter.Use;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.adapter.UseOutcome;
import cn.blockforge.orient.framework.compat.ItemData;
import cn.blockforge.orient.framework.compat.ItemInteractionBlock;
import cn.blockforge.orient.framework.compat.ItemInteractionResult;
import cn.blockforge.orient.framework.compat.PlayerCompat;
import cn.blockforge.orient.framework.game.PartOutline;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * 食材架 / 备菜架统一基类（多层落地菜架 6 格、桌面备菜架 4 格、挂架两态 2 格）。
 * 全面复用火锅桌同款换材质架构、{@link TableMaterials} 规则及无 GUI 准星分格直接放取。作者：mryt233
 */
public class PrepRackBlock extends Block implements EntityBlock, ItemInteractionBlock, PartOutline {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<Mount> MOUNT = EnumProperty.create("mount", Mount.class);

    public static final TagKey<Item> RACK_PLATES_TAG = TagKey.create(Registries.ITEM, HotPot.id("rack_plates"));
    public static final TagKey<Item> RACK_HANGABLES_TAG = TagKey.create(Registries.ITEM, HotPot.id("rack_hangables"));

    public enum Kind {
        MULTI_TIER(6),
        DESKTOP(4),
        HANGING(2);

        private final int slots;

        Kind(int slots) {
            this.slots = slots;
        }

        public int slots() {
            return slots;
        }
    }

    public enum Mount implements StringRepresentable {
        WALL("wall"),
        CEILING("ceiling");

        private final String name;

        Mount(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    private final Kind kind;

    public PrepRackBlock(Kind kind, BlockBehaviour.Properties settings) {
        super(settings);
        this.kind = kind;
        registerDefaultState(defaultBlockState()
            .setValue(FACING, Direction.SOUTH)
            .setValue(MOUNT, Mount.WALL));
    }

    public Kind kind() {
        return kind;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, MOUNT);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Mount mount = ctx.getClickedFace() == Direction.DOWN ? Mount.CEILING : Mount.WALL;
        Direction facing = ctx.getClickedFace().getAxis().isHorizontal() && mount == Mount.WALL
            ? ctx.getClickedFace()
            : ctx.getHorizontalDirection().getOpposite();
        return defaultBlockState().setValue(FACING, facing).setValue(MOUNT, mount);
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
    public boolean propagatesSkylightDown(BlockState state, BlockGetter world, BlockPos pos) {
        return true;
    }

    @Override
    public int getLightBlock(BlockState state, BlockGetter world, BlockPos pos) {
        return 0;
    }

    // mryt233 改：遮挡和分面遮挡不走动态轮廓，也不读取桌面高度。
    @Override
    public VoxelShape getOcclusionShape(BlockState state, BlockGetter world, BlockPos pos) {
        return Shapes.empty();
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        int mask = world.getBlockEntity(pos) instanceof PrepRackBlockEntity rack && !rack.isRemoved()
            ? rack.occupiedSlots() : 0;
        // mryt233 改：只有选中轮廓包含陈列净空；通用选中框逻辑负责唯一一次桌面偏移。
        return outline(kind, mountOf(state), state.getValue(FACING), mask);
    }

    private VoxelShape slotShape(BlockState state, int slot, double lift) {
        return PrepRackGeometry.shape(PrepRackGeometry.cell(kind, state.getValue(MOUNT), slot), state.getValue(FACING), lift);
    }

    private Mount mountOf(BlockState state) {
        return kind == Kind.HANGING ? state.getValue(MOUNT) : Mount.WALL;
    }

    private VoxelShape frameShape(BlockState state) {
        return PrepRackFrames.get(kind, mountOf(state), state.getValue(FACING));
    }

    static VoxelShape outline(Kind kind, Mount mount, Direction facing, int mask) {
        VoxelShape[][] table = switch (kind) {
            case MULTI_TIER -> Outlines.MULTI;
            case DESKTOP -> Outlines.DESKTOP;
            case HANGING -> mount == Mount.CEILING ? Outlines.CEILING : Outlines.WALL;
        };
        return table[facing.get2DDataValue()][mask & ((1 << kind.slots()) - 1)];
    }

    /** 私有数组只在初始化时写入；六格架四向各 64 态，较小的两款只建有效位。 */
    private static final class Outlines {
        private static final VoxelShape[][] MULTI = build(Kind.MULTI_TIER, Mount.WALL);
        private static final VoxelShape[][] DESKTOP = build(Kind.DESKTOP, Mount.WALL);
        private static final VoxelShape[][] WALL = build(Kind.HANGING, Mount.WALL);
        private static final VoxelShape[][] CEILING = build(Kind.HANGING, Mount.CEILING);

        private static VoxelShape[][] build(Kind kind, Mount mount) {
            VoxelShape[][] rows = new VoxelShape[4][1 << kind.slots()];
            for (Direction facing : Direction.Plane.HORIZONTAL) {
                VoxelShape[] row = rows[facing.get2DDataValue()];
                row[0] = PrepRackFrames.get(kind, mount, facing);
                VoxelShape[] slots = new VoxelShape[kind.slots()];
                for (int i = 0; i < slots.length; i++) {
                    slots[i] = PrepRackGeometry.shape(PrepRackGeometry.cell(kind, mount, i), facing, 0);
                }
                for (int mask = 1; mask < row.length; mask++) {
                    int bit = Integer.highestOneBit(mask);
                    row[mask] = Shapes.or(row[mask ^ bit], slots[Integer.numberOfTrailingZeros(bit)]);
                }
            }
            return rows;
        }
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return raisedFrame(state, TableDecor.liftOf(world, pos, state));
    }

    VoxelShape raisedFrame(BlockState state, double lift) {
        var frame = frameShape(state);
        return lift == 0 ? frame : frame.move(0, lift, 0);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PrepRackBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
        if (kind != Kind.HANGING || world.isClientSide || type != HotPotContent.PREP_RACK_BE) return null;
        return (level, pos, current, entity) -> ((PrepRackBlockEntity) entity).recoverLegacySlots();
    }

    /** 将真实命中转到架体局部坐标；挂架左右半边分别对应一个钩。 */
    public int slotAt(BlockState state, BlockPos pos, Vec3 hit, @Nullable BlockGetter world) {
        return PrepRackGeometry.slot(kind, localPoint(state, pos, hit, world));
    }

    Vec3 localPoint(BlockState state, BlockPos pos, Vec3 hit, @Nullable BlockGetter world) {
        double lift = world == null ? 0 : TableDecor.liftOf(world,pos,state);
        return PrepRackGeometry.local(state.getValue(FACING),pos,lift,hit);
    }

    public boolean canPlaceItem(Level world, ItemStack stack) { return !stack.isEmpty(); }

    /** mryt233 改：空主手优先取菜；取不到时，副手照常使用而不被塞上架。 */
    @Override
    public ItemInteractionResult compatUseItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty()) return Use.blockItem(UseOutcome.PASS_TO_EMPTY, world.isClientSide);
        if (player.isSecondaryUseActive()) {
            return isSwapMaterial(stack) && swapMaterial(world,pos,player,stack)
                ? Use.blockItem(UseOutcome.SUCCESS_SOFT,world.isClientSide)
                : ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        }
        if (hand == InteractionHand.OFF_HAND && player.getMainHandItem().isEmpty()) {
            return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        }
        if (world.getBlockEntity(pos) instanceof PrepRackBlockEntity rack && !rack.isRemoved() && !world.isClientSide) {
            int slot = slotAt(state,pos,hit.getLocation(),world);
            if (!rack.tryInsert(player,hand,stack,slot,localPoint(state,pos,hit.getLocation(),world))) {
                player.displayClientMessage(net.minecraft.network.chat.Component.translatableWithFallback(
                    HotPotBlockEntity.key("msg.prep_rack_full"),"No available space on this rack"),true);
            }
        }
        // 始终交由服务端判定，不用可能过期的客户端上限挡住原版使用包。
        return Use.blockItem(UseOutcome.SUCCESS_SOFT,world.isClientSide);
    }

    /** 平台在原版潜行跳过方块分支前，仅为合格材质接管备菜架交互。 */
    public static InteractionResult onSneakUse(Player player, Level world, InteractionHand hand, BlockHitResult hit) {
        BlockPos pos = hit.getBlockPos();
        ItemStack held = player.getItemInHand(hand);
        if (!player.isSecondaryUseActive() || player.isSpectator()
            || !(world.getBlockState(pos).getBlock() instanceof PrepRackBlock) || !isSwapMaterial(held)) return InteractionResult.PASS;
        if (!world.mayInteract(player,pos)) return InteractionResult.FAIL;
        return swapMaterial(world,pos,player,held) ? InteractionResult.sidedSuccess(world.isClientSide) : InteractionResult.PASS;
    }

    static boolean isSwapMaterial(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof BlockItem item)) return false;
        BlockState candidate = item.getBlock().defaultBlockState();
        return !candidate.is(TableDecor.TABLE_DECORATIONS) && TableMaterials.accepts(candidate);
    }

    private static boolean swapMaterial(Level world, BlockPos pos, Player player, ItemStack stack) {
        if (!(world.getBlockEntity(pos) instanceof PrepRackBlockEntity rack) || rack.isRemoved()) return false;
        return world.isClientSide || rack.applyMaterial(player,stack,((BlockItem) stack.getItem()).getBlock());
    }

    static boolean canUseEmptyHand(boolean sneaking, ItemStack main, ItemStack off) {
        return main.isEmpty() && (!sneaking || off.isEmpty());
    }

    @Override
    public InteractionResult compatUseWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
        boolean sneaking = player.isSecondaryUseActive();
        if (!canUseEmptyHand(sneaking,player.getMainHandItem(),player.getOffhandItem())) return InteractionResult.PASS;
        if (!(world.getBlockEntity(pos) instanceof PrepRackBlockEntity rack) || rack.isRemoved()) return InteractionResult.PASS;
        boolean used;
        if (sneaking) used = rack.tryPopMaterial(player);
        else if (world.isClientSide) used = rack.hasStoredItems();
        else used = rack.tryTake(player,slotAt(state,pos,hit.getLocation(),world),localPoint(state,pos,hit.getLocation(),world));
        return used ? InteractionResult.sidedSuccess(world.isClientSide) : InteractionResult.PASS;
    }

    private int aimedItem(BlockState state, BlockGetter world, BlockPos pos, Player player, PrepRackBlockEntity rack) {
        if (rack.isRemoved()) return -1;
        double reach = PlayerCompat.blockInteractionRange(player);
        if (!(player.pick(reach,1,false) instanceof BlockHitResult hit) || hit.getType()!=HitResult.Type.BLOCK
            || !hit.getBlockPos().equals(pos)) return -1;
        // 取用、中键和分部描边共用实际命中点；不越过挡住射线的架体去选后排。
        Vec3 local = localPoint(state, pos, hit.getLocation(), world);
        int slot = PrepRackGeometry.slot(kind, local);
        var cell = PrepRackGeometry.cell(kind, state.getValue(MOUNT), slot);
        return !rack.itemAt(slot).isEmpty() && cell.box().inflate(1e-6).contains(local) ? slot : -1;
    }

    @Override public VoxelShape aimedPart(BlockState state, BlockGetter world, BlockPos pos, Player player) {
        if (!(world.getBlockEntity(pos) instanceof PrepRackBlockEntity rack)) return null;
        int slot = aimedItem(state, world, pos, player, rack);
        double lift = TableDecor.liftOf(world, pos, state);
        return slot < 0 ? raisedFrame(state, lift) : slotShape(state, slot, lift);
    }

    /** mryt233 改：旧版原版只调用单个 use，由框架按主手/物品顺序分派。 */
    @Override
    public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        return dispatchUse(state, world, pos, player, hand, hit);
    }

    @Override
    public void setPlacedBy(Level world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(world, pos, state, placer, stack);
        if (world.getBlockEntity(pos) instanceof PrepRackBlockEntity rack) {
            // mryt233 改（1.20.1 适配）：从物品 NBT 恢复定制材质。
            TableMaterialData fromItem = HotPotContent.TABLE_MATERIALS == null
                ? null : ItemData.get(stack, HotPotContent.TABLE_MATERIALS);
            if (fromItem != null && !fromItem.top().isEmpty()) {
                rack.setMaterials(fromItem);
            }
            if (!world.isClientSide && !rack.materials().top().isEmpty()) {
                BlockState matState = rack.frameBlockState();
                world.playSound(null, pos, matState.getSoundType().getPlaceSound(),
                    SoundSource.BLOCKS, 1.0F, 1.0F);
            }
        }
    }

    /** mryt233 改（1.20.1 适配）：战利品表已剥离 copy_components，在此保留备菜架的定制材质数据。 */
    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        List<ItemStack> drops = super.getDrops(state, builder);
        BlockEntity entity = builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (entity instanceof PrepRackBlockEntity rack && rack.materials().hasAny()
            && HotPotContent.TABLE_MATERIALS != null) {
            for (ItemStack drop : drops) {
                if (drop.is(asItem())) {
                    ItemData.set(drop, HotPotContent.TABLE_MATERIALS, rack.materials());
                }
            }
        }
        return drops;
    }

    @Override
    public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()) && world.getBlockEntity(pos) instanceof PrepRackBlockEntity rack) {
            rack.dropStoredItems();
        }
        super.onRemove(state, world, pos, newState, moved);
    }

    @Override
    public float getDestroyProgress(BlockState state, Player player, BlockGetter world, BlockPos pos) {
        BlockState mat = world.getBlockEntity(pos) instanceof PrepRackBlockEntity rack
            ? rack.frameBlockState() : Blocks.OAK_PLANKS.defaultBlockState();
        return TableMaterials.destroyProgress(mat, player, world, pos);
    }

    @Override
    public void spawnDestroyParticles(Level level, Player player, BlockPos pos, BlockState state) {
        BlockState mat = level.getBlockEntity(pos) instanceof PrepRackBlockEntity rack
            ? rack.frameBlockState() : Blocks.OAK_PLANKS.defaultBlockState();
        level.levelEvent(player, 2001, pos, Block.getId(mat));
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter world, BlockPos pos, BlockState state) {
        ItemStack stack = new ItemStack(this);
        if (world.getBlockEntity(pos) instanceof PrepRackBlockEntity rack && !rack.isRemoved()) {
            Player player = PlateHolderBlock.pickPlayer.get();
            int slot = player == null ? -1 : aimedItem(state,world,pos,player,rack);
            if (slot >= 0) return rack.itemAt(slot).copyWithCount(1);
            TableMaterialData snapshot = rack.materials();
            if (snapshot.hasAny()) cn.blockforge.orient.framework.compat.ItemData.set(stack, HotPotContent.TABLE_MATERIALS, snapshot);
        }
        return stack;
    }

    /** mryt233 改：食材备菜架与火锅桌保持一致统一不可燃（旧版 Forge 读取方块扩展）。 */
    public boolean isFlammable(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
        return false;
    }

    public int getFlammability(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
        return 0;
    }

    public int getFireSpreadSpeed(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
        return 0;
    }
}
