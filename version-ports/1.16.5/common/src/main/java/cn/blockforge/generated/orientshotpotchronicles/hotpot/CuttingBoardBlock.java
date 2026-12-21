// mryt233 改：0.4.3-beta 适配 1.16.5。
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
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.function.BiPredicate;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.Tag;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 砧板（2026-10-23 用户定：只做一种；生牛肉 / 生羊肉放上去，拿铁菜刀点一下切成 3 卷）。
 * 切出什么照切石机配方（用户：切石机也能切），所以以后加土豆片、藕片只要加一条切石机配方 + 放进物品标签
 * {@code cuttable}（能放上砧板的东西）。台面上放着的东西由 client/CuttingBoardRenderer 平躺着画出来。
 * 交互：拿能切的东西右键 = 放一个上去；拿菜刀右键 = 切（掉出切好的东西，菜刀掉 1 点耐久）；空手右键 = 拿回来。
 * 标签 {@code cut_piece_by_piece} 里的（土豆）按配方份数分刀切，最后一刀给全量；其他一刀切完。
 * 作者：mryt233 */
public class CuttingBoardBlock extends Block implements EntityBlock, PartOutline, ItemInteractionBlock {
    public static final Tag.Named<Item> CUTTABLE =
        cn.blockforge.orient.framework.compat.LegacyGame.itemTag(HotPot.id("cuttable"));
    public static final Tag.Named<Item> KNIVES_TAG = IngredientTags.KNIVES;
    /** 多刀切配的食材（土豆切三下，末刀出片）；不在这个标签里的一刀切完（肉卷）。 */
    public static final Tag.Named<Item> CUT_PIECE_BY_PIECE =
        cn.blockforge.orient.framework.compat.LegacyGame.itemTag(HotPot.id("cut_piece_by_piece"));
    /** 圆木墩：直径 12、高 3 像素（同 tools/gen_cutting.py 的模型）。 */
    private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 3, 14);
    public static final float TOP = 3F / 16F;

    /** 朝向 = 放的人站的那一边（2026-10-23 用户：砧板要有朝向，板上的东西朝着玩家）。 */
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    public CuttingBoardBlock(BlockBehaviour.Properties settings) {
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
    public BlockEntity newBlockEntity(net.minecraft.world.level.BlockGetter world) {
        return new CuttingBoardBlockEntity();
    }

    /** 板上东西的选中范围：板面中间 8×8、高 1.5 像素（画的时候是半格大的平躺物品）。 */
    public static final VoxelShape ITEM_SHAPE = Block.box(4, 3, 4, 12, 4.5, 12);

    enum Part { BOARD, FOOD, KNIFE }

    private static final class Geometry {
        private final net.minecraft.world.phys.shapes.VoxelShape knife;
        private final net.minecraft.world.phys.shapes.VoxelShape withKnife;
        private final net.minecraft.world.phys.shapes.VoxelShape withBoth;
        private final java.util.List<net.minecraft.world.phys.AABB> boxes;
        private Geometry(net.minecraft.world.phys.shapes.VoxelShape knife, net.minecraft.world.phys.shapes.VoxelShape withKnife, net.minecraft.world.phys.shapes.VoxelShape withBoth, java.util.List<net.minecraft.world.phys.AABB> boxes) {
            this.knife = knife;
            this.withKnife = withKnife;
            this.withBoth = withBoth;
            this.boxes = boxes;
        }
        public net.minecraft.world.phys.shapes.VoxelShape knife() { return knife; }
        public net.minecraft.world.phys.shapes.VoxelShape withKnife() { return withKnife; }
        public net.minecraft.world.phys.shapes.VoxelShape withBoth() { return withBoth; }
        public java.util.List<net.minecraft.world.phys.AABB> boxes() { return boxes; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            Geometry value = (Geometry) other;
            return true && java.util.Objects.equals(knife, value.knife) && java.util.Objects.equals(withKnife, value.withKnife) && java.util.Objects.equals(withBoth, value.withBoth) && java.util.Objects.equals(boxes, value.boxes);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(knife);
            hash = 31 * hash + java.util.Objects.hashCode(withKnife);
            hash = 31 * hash + java.util.Objects.hashCode(withBoth);
            hash = 31 * hash + java.util.Objects.hashCode(boxes);
            return hash;
        }
        @Override public String toString() { return "Geometry[" + "knife=" + knife + ", withKnife=" + withKnife + ", withBoth=" + withBoth + ", boxes=" + boxes + "]"; }
 }
    private static final class Frames {
        static final VoxelShape WITH_FOOD = Shapes.or(SHAPE, ITEM_SHAPE);
        static final Map<Direction, Geometry> BY_FACING = new EnumMap<>(Direction.class);
        static {
            for (Direction facing : Direction.Plane.HORIZONTAL) {
                net.minecraft.world.phys.shapes.VoxelShape knife = BoardKnifePose.hitShape(facing);
                net.minecraft.world.phys.shapes.VoxelShape withKnife = Shapes.or(SHAPE, knife);
                BY_FACING.put(facing, new Geometry(knife, withKnife, Shapes.or(withKnife, ITEM_SHAPE), knife.toAabbs()));
            }
        }
    }

    static VoxelShape outline(Direction facing, boolean food, boolean knife) {
        if (!knife) return food ? Frames.WITH_FOOD : SHAPE;
        cn.blockforge.generated.orientshotpotchronicles.hotpot.CuttingBoardBlock.Geometry shape = Frames.BY_FACING.get(facing);
        return food ? shape.withBoth() : shape.withKnife();
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        final Object[] orient$subject1 = new Object[1];
return (orient$subject1[0] = world.getBlockEntity(pos)) instanceof CuttingBoardBlockEntity && !((CuttingBoardBlockEntity) orient$subject1[0]).isRemoved()
            ? outline(state.getValue(FACING), !((CuttingBoardBlockEntity) orient$subject1[0]).item().isEmpty(), !((CuttingBoardBlockEntity) orient$subject1[0]).storedKnife().isEmpty()) : SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override public VoxelShape getOcclusionShape(BlockState state, BlockGetter world, BlockPos pos) { return SHAPE; }
    @Override public boolean propagatesSkylightDown(BlockState state, BlockGetter world, BlockPos pos) { return true; }
    @Override public int getLightBlock(BlockState state, BlockGetter world, BlockPos pos) { return 0; }

    private static boolean contains(AABB b, Vec3 p) {
        final double epsilon = 1e-6;
        return p.x >= b.minX-epsilon && p.x <= b.maxX+epsilon && p.y >= b.minY-epsilon && p.y <= b.maxY+epsilon
            && p.z >= b.minZ-epsilon && p.z <= b.maxZ+epsilon;
    }

    private static boolean hitsKnife(Direction facing, Vec3 local) {
        for (AABB box : Frames.BY_FACING.get(facing).boxes()) if (contains(box, local)) return true;
        return false;
    }

    public static boolean aimsAtKnife(BlockState state, BlockPos pos, BlockHitResult hit) {
        return hit != null && hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(pos)
            && hitsKnife(state.getValue(FACING), hit.getLocation().subtract(Vec3.atLowerCornerOf(pos)));
    }

    static Part partAt(Direction facing, Vec3 local, boolean food, boolean knife) {
        if (knife && hitsKnife(facing, local)) return Part.KNIFE;
        if (food && local.y > TOP && contains(ITEM_SHAPE.bounds(), local)) return Part.FOOD;
        return Part.BOARD;
    }

    private static Part partAt(BlockState state, BlockPos pos, CuttingBoardBlockEntity board, HitResult ray) {
        if (!(ray instanceof BlockHitResult) || ((BlockHitResult) ray).getType() != HitResult.Type.BLOCK || !((BlockHitResult) ray).getBlockPos().equals(pos)) return Part.BOARD;
        return partAt(state.getValue(FACING), ((BlockHitResult) ray).getLocation().subtract(Vec3.atLowerCornerOf(pos)),
            !board.item().isEmpty(), !board.storedKnife().isEmpty());
    }

    static Part aimed(BlockState state, BlockPos pos, CuttingBoardBlockEntity board, Player player) {
        return partAt(state, pos, board, player.pick(PlayerCompat.blockInteractionRange(player), 1F, false));
    }

    public static boolean aimsAtItem(BlockPos pos, Player player) {
        final Object[] orient$subject2 = new Object[1];
return (orient$subject2[0] = player.level.getBlockEntity(pos)) instanceof CuttingBoardBlockEntity
            && aimed(((CuttingBoardBlockEntity) orient$subject2[0]).getBlockState(), pos, ((CuttingBoardBlockEntity) orient$subject2[0]), player) == Part.FOOD;
    }

    public static boolean aimsAtContents(BlockPos pos, Player player, CuttingBoardBlockEntity board) {
        return (!board.item().isEmpty() || !board.storedKnife().isEmpty()) && aimed(board.getBlockState(), pos, board, player) != Part.BOARD;
    }

    @Override
    public VoxelShape aimedPart(BlockState state, BlockGetter world, BlockPos pos, Player player) {
        final Object[] orient$subject3 = new Object[1];
if (!((orient$subject3[0] = world.getBlockEntity(pos)) instanceof CuttingBoardBlockEntity)) return SHAPE;
        switch (aimed(state, pos, ((CuttingBoardBlockEntity) orient$subject3[0]), player)) {
            case KNIFE : return  Frames.BY_FACING.get(state.getValue(FACING)).knife();
            case FOOD : return  ITEM_SHAPE;
            default : return  SHAPE;
        }
    }

    static ItemStack pickPart(CuttingBoardBlockEntity board, Part part) {
        switch (part) {
            case KNIFE : return  cn.blockforge.orient.framework.compat.LegacyGame.copyCount(board.storedKnife(),1);
            case FOOD : return  cn.blockforge.orient.framework.compat.LegacyGame.copyCount(board.item(),1);
            default : return  ItemStack.EMPTY;
        }
    }

    @Override
    public MutableComponent getName() {
        Player player = PlateHolderBlock.pickPlayer.get();
        final Object[] orient$subject4 = new Object[1];
final Object[] orient$subject5 = new Object[1];
if (player != null && player.level != null && (orient$subject4[0] = player.pick(PlayerCompat.blockInteractionRange(player), 1, false)) instanceof BlockHitResult
            && ((BlockHitResult) orient$subject4[0]).getType() == HitResult.Type.BLOCK && (orient$subject5[0] = player.level.getBlockEntity(((BlockHitResult) orient$subject4[0]).getBlockPos())) instanceof CuttingBoardBlockEntity) {
            ItemStack picked = pickPart(((CuttingBoardBlockEntity) orient$subject5[0]), partAt(((CuttingBoardBlockEntity) orient$subject5[0]).getBlockState(), ((BlockHitResult) orient$subject4[0]).getBlockPos(), ((CuttingBoardBlockEntity) orient$subject5[0]), ((BlockHitResult) orient$subject4[0])));
            if (!picked.isEmpty()) return picked.getHoverName().copy();
        }
        return new net.minecraft.network.chat.TranslatableComponent(getDescriptionId());
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter world, BlockPos pos, BlockState state) {
        Player player = PlateHolderBlock.pickPlayer.get();
        final Object[] orient$subject6 = new Object[1];
if (player != null && (orient$subject6[0] = world.getBlockEntity(pos)) instanceof CuttingBoardBlockEntity) {
            ItemStack picked = pickPart(((CuttingBoardBlockEntity) orient$subject6[0]), aimed(state, pos, ((CuttingBoardBlockEntity) orient$subject6[0]), player));
            if (!picked.isEmpty()) return picked;
        }
        return new ItemStack(this);
    }

    /**
     * 砧板自带的切配表（玩家反馈：数据包里食材的切石机配方被删掉后，砧板就切不了东西了）。
     * 正常情况仍以数据包里的切石机配方为准（整合包想改产物照旧改配方即可），配方查不到时用这张表兜底，
     * 保证砧板本身不依赖任何数据包内容。表里的产物和 tools/gen_sausage.py 等生成器写的切石机配方保持一致。
     * 放在内部类里延迟初始化，避免和 {@link HotPotContent} 的静态注册抢初始化顺序。
     */
    private static final class BuiltinCuts {
        // Map.of 最多 10 对，改用 ofEntries（mryt233 2026-11-01，内容不变）
        static final Map<Item, ItemStack> TABLE = cn.blockforge.orient.framework.pure.Java8.mapEntries(
            cn.blockforge.orient.framework.pure.Java8.entry(Items.BEEF, new ItemStack(HotPotContent.FATTY_BEEF_ROLL, 3)),
            cn.blockforge.orient.framework.pure.Java8.entry(Items.MUTTON, new ItemStack(HotPotContent.MUTTON_ROLL, 3)),
            cn.blockforge.orient.framework.pure.Java8.entry(Items.POTATO, new ItemStack(HotPotContent.POTATO_SLICE, 3)),
            cn.blockforge.orient.framework.pure.Java8.entry(Items.PORKCHOP, new ItemStack(HotPotContent.MINCED_PORK, 1)),
            cn.blockforge.orient.framework.pure.Java8.entry(HotPotContent.BEEF_LOIN, new ItemStack(HotPotContent.BEEF_LOIN_SLICE, 3)),
            // mryt233 改（2026-11-04）：冷 / 热豆腐都能切，各出对应的豆腐块（热豆腐切热豆腐块，和冷豆腐切冷豆腐块一样）。
            cn.blockforge.orient.framework.pure.Java8.entry(HotPotContent.COLD_TOFU, new ItemStack(HotPotContent.COLD_TOFU_CUBE, 3)),
            cn.blockforge.orient.framework.pure.Java8.entry(HotPotContent.HOT_TOFU, new ItemStack(HotPotContent.HOT_TOFU_CUBE, 3)),
            cn.blockforge.orient.framework.pure.Java8.entry(HotPotContent.SHRIMP, new ItemStack(HotPotContent.PEELED_SHRIMP, 1)),
            cn.blockforge.orient.framework.pure.Java8.entry(HotPotContent.FILEFISH, new ItemStack(HotPotContent.PEELED_FILEFISH, 1)), // mryt233 改
            cn.blockforge.orient.framework.pure.Java8.entry(HotPotContent.HAM_SAUSAGE, new ItemStack(HotPotContent.HAM_SAUSAGE_SLICE, 3)),
            // mryt233 改（2026-11-06，r137）：辣椒一刀切成 2 份小米辣；莲藕切 3 刀、每刀 1 片藕片（和土豆一样
            // 记在 cut_piece_by_piece 标签里）；生鱿鱼一刀切成 3 份鱿鱼卷。
            cn.blockforge.orient.framework.pure.Java8.entry(HotPotContent.CHILI_PEPPER, new ItemStack(HotPotContent.MILLET_CHILI, 2)),
            cn.blockforge.orient.framework.pure.Java8.entry(HotPotContent.LOTUS_ROOT, new ItemStack(HotPotContent.LOTUS_ROOT_SLICE, 3)),
            cn.blockforge.orient.framework.pure.Java8.entry(HotPotContent.RAW_SQUID, new ItemStack(HotPotContent.SQUID_ROLL, 3)),
            // mryt233 改（2026-11-06，r139）：折耳根一刀切成 3 段（整根 → 折耳根段，下锅涮的食材）。
            cn.blockforge.orient.framework.pure.Java8.entry(HotPotContent.ZHE_ER_GEN, new ItemStack(HotPotContent.ZHE_ER_GEN_SLICE, 3)),
            // mryt233 改（2026-11-15，0.3.1-alpha）：生鸡爪菜刀剔骨 → 无骨鸡爪。
            cn.blockforge.orient.framework.pure.Java8.entry(HotPotContent.CHICKEN_FEET, new ItemStack(HotPotContent.BONELESS_CHICKEN_FEET, 1))
            // ==== tools/new_item.py：新的砧板切配插在这行上面（别删这行）====
        );

        private BuiltinCuts() {
        }

        static ItemStack of(ItemStack input) {
            ItemStack stack = TABLE.get(input.getItem());
            return stack == null ? taggedFallback(input) : stack.copy();
        }
    }

    private static final class TagCut {
        private final net.minecraft.tags.Tag.Named<net.minecraft.world.item.Item> input;
        private final java.util.function.Supplier<net.minecraft.world.item.Item> output;
        private final int count;
        private TagCut(net.minecraft.tags.Tag.Named<net.minecraft.world.item.Item> input, java.util.function.Supplier<net.minecraft.world.item.Item> output, int count) {
            this.input = input;
            this.output = output;
            this.count = count;
        }
        public net.minecraft.tags.Tag.Named<net.minecraft.world.item.Item> input() { return input; }
        public java.util.function.Supplier<net.minecraft.world.item.Item> output() { return output; }
        public int count() { return count; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            TagCut value = (TagCut) other;
            return true && java.util.Objects.equals(input, value.input) && java.util.Objects.equals(output, value.output) && java.util.Objects.equals(count, value.count);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(input);
            hash = 31 * hash + java.util.Objects.hashCode(output);
            hash = 31 * hash + java.util.Objects.hashCode(count);
            return hash;
        }
        @Override public String toString() { return "TagCut[" + "input=" + input + ", output=" + output + ", count=" + count + "]"; }
 }

    private static final List<TagCut> TAG_CUTS = cn.blockforge.orient.framework.pure.Java8.list(
        new TagCut(IngredientTags.CHILI_PEPPER, () -> HotPotContent.MILLET_CHILI, 2),
        new TagCut(IngredientTags.TOFU, () -> HotPotContent.COLD_TOFU_CUBE, 3),
        new TagCut(IngredientTags.LOTUS_ROOT, () -> HotPotContent.LOTUS_ROOT_SLICE, 3),
        new TagCut(IngredientTags.SHRIMP, () -> HotPotContent.PEELED_SHRIMP, 1),
        new TagCut(IngredientTags.CRAB, () -> HotPotContent.CRAB_MEAT, 1),
        new TagCut(IngredientTags.ZHE_ER_GEN, () -> HotPotContent.ZHE_ER_GEN_SLICE, 3)
    );

    /** mryt233 改：聚合标签兜底只匹配实际原料，不依赖配方或固定第三方 ID。 */
    static ItemStack taggedFallback(ItemStack stack) {
        for (TagCut entry : TAG_CUTS) {
            if (cn.blockforge.orient.framework.compat.LegacyGame.is(stack, entry.input()) && (entry.input() != IngredientTags.CHILI_PEPPER || IngredientTags.isChili(stack))) {
                return new ItemStack(entry.output().get(), entry.count());
            }
        }
        return ItemStack.EMPTY;
    }

    public static void clearCache() { HotPotRecipes.invalidateCookingIndex(); }

    /** mryt233 改：精确刀 ID 由必选标签条目保留，外来刀无需专门登记。 */
    public static boolean isKnife(ItemStack stack) { return cn.blockforge.orient.framework.compat.LegacyGame.is(stack, KNIVES_TAG); }

    /** mryt233 改：同物不同组件不能共用自定义配方的结果。 */
    public static ItemStack cutResult(Level world, ItemStack stack) {
        if (stack.isEmpty() || !cn.blockforge.orient.framework.compat.LegacyGame.is(stack, CUTTABLE)) return ItemStack.EMPTY;
        return HotPotRecipes.cut(world, stack);
    }

    static ItemStack defaultCut(ItemStack stack) { return BuiltinCuts.of(stack); }

    enum KnifeGesture { NONE, STORE, OCCUPIED, TAKE }

    static KnifeGesture knifeGesture(boolean sneaking, boolean holdingKnife, boolean emptyHands,
                                     boolean socket, boolean knifeHit, boolean hasFood, boolean hasKnife) {
        if (!sneaking) return KnifeGesture.NONE;
        if (holdingKnife && (socket || knifeHit)) return hasKnife ? KnifeGesture.OCCUPIED : KnifeGesture.STORE;
        return emptyHands && hasKnife && (knifeHit || !hasFood) ? KnifeGesture.TAKE : KnifeGesture.NONE;
    }

    public static InteractionResult onSneakKnifeUse(Player player, Level world, InteractionHand hand, BlockHitResult hit) {
        if (!player.isSecondaryUseActive() || hit.getType() != HitResult.Type.BLOCK) return InteractionResult.PASS;
        ItemStack held = player.getItemInHand(hand);
        boolean knife = CuttingBoardBlockEntity.acceptsStoredKnife(held);
        boolean emptyHands = player.getMainHandItem().isEmpty() && player.getOffhandItem().isEmpty();
        if (!knife && !emptyHands) return InteractionResult.PASS;
        BlockPos pos = hit.getBlockPos();
        final Object[] orient$subject7 = new Object[1];
if (!world.hasChunkAt(pos) || !((orient$subject7[0] = world.getBlockEntity(pos)) instanceof CuttingBoardBlockEntity) || ((CuttingBoardBlockEntity) orient$subject7[0]).isRemoved()) return InteractionResult.PASS;
        net.minecraft.world.level.block.state.BlockState state = ((CuttingBoardBlockEntity) orient$subject7[0]).getBlockState();
        Vec3 local = hit.getLocation().subtract(Vec3.atLowerCornerOf(pos));
        boolean hasKnife = !((CuttingBoardBlockEntity) orient$subject7[0]).storedKnife().isEmpty();
        KnifeGesture action = knifeGesture(true, knife, emptyHands, BoardKnifePose.atSocket(state.getValue(FACING), local),
            hasKnife && hitsKnife(state.getValue(FACING), local), !((CuttingBoardBlockEntity) orient$subject7[0]).item().isEmpty(), hasKnife);
        if (action == KnifeGesture.NONE) return InteractionResult.PASS;
        if (player.isSpectator() || !player.isAlive() || player.level != world || !PlayerCompat.canInteractWithBlock(player, pos, 1) || !world.mayInteract(player, pos)) return InteractionResult.FAIL;
        if (!world.isClientSide) {
            if (action == KnifeGesture.OCCUPIED) player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(HotPotBlockEntity.key("msg.board_knife_occupied")), true);
            else if (action == KnifeGesture.STORE) ((CuttingBoardBlockEntity) orient$subject7[0]).insertKnife(held);
            else givePart(((CuttingBoardBlockEntity) orient$subject7[0]), player, hand, true);
        }
        return InteractionResult.sidedSuccess(world.isClientSide);
    }

    private static void givePart(CuttingBoardBlockEntity board, Player player, InteractionHand hand, boolean knife) {
        board.releasePart(knife, stack -> {
            if (!player.getItemInHand(hand).isEmpty()) return false;
            player.setItemInHand(hand, stack);
            return true;
        }, stack -> retain((ServerLevel) player.level, board.getBlockPos(), stack));
    }

    @Override
    public ItemInteractionResult compatUseItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos,
                                                 Player player, InteractionHand hand, BlockHitResult hit) {
        final Object[] orient$subject8 = new Object[1];
if (!((orient$subject8[0] = world.getBlockEntity(pos)) instanceof CuttingBoardBlockEntity)) {
            return Use.blockItem(UseOutcome.PASS_TO_EMPTY, world.isClientSide);
        }
        if (player.isSecondaryUseActive()) {
            net.minecraft.world.InteractionResult handled = onSneakKnifeUse(player, world, hand, hit);
            if (handled == InteractionResult.FAIL) return ItemInteractionResult.FAIL;
            if (handled.consumesAction()) return ItemInteractionResult.sidedSuccess(world.isClientSide);
            if (CuttingBoardBlockEntity.acceptsStoredKnife(stack)) return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        }
        CuttingBoardBlockEntity board = (CuttingBoardBlockEntity) orient$subject8[0];
        // mryt233 改：区块回调前或上次掉落被拒时，不能把旧进度接到新版末刀结算。
        if (board.needsCutRefund() && (cn.blockforge.orient.framework.compat.LegacyGame.is(stack, HotPotContent.ROLLING_PIN) || isKnife(stack))) {
            if (world instanceof ServerLevel) refundCut((ServerLevel) world, board);
            return ItemInteractionResult.sidedSuccess(world.isClientSide);
        }
        if (cn.blockforge.orient.framework.compat.LegacyGame.is(stack, HotPotContent.ROLLING_PIN)) {
            return pound(stack, world, pos, player, hand, board);
        }
        if (isKnife(stack)) {
            // mryt233 改（2026-11-07）：捣的进度和切的进度分开记账以后，这里看的是「捣了几下」：
            // 敲一下（pounds = 1）只是捶了一下，折耳根这类还能正常切；捣到第二下起已经捶碎 / 成浆，
            // 就不再当食材切了。以前共用 cuts，敲一下就被当成「切过」，菜刀永远切不动，也不给提示。
            if (Pounding.poundable(world, ((CuttingBoardBlockEntity) orient$subject8[0]).item()) && ((CuttingBoardBlockEntity) orient$subject8[0]).pounds() >= 2) {
                if (!world.isClientSide) {
                    // 带兜底文案：万一语言文件还没补这个键，玩家看到的也是人话而不是键名
                    player.displayClientMessage(
                        cn.blockforge.orient.framework.compat.LegacyGame.translatableWithFallback(HotPotBlockEntity.key("msg.board_pounded"),
                            "这摊东西已经捶成浆了，切不动，换擀面杖把它捶成丸子吧"), true);
                }
                return Use.blockItem(UseOutcome.SUCCESS, world.isClientSide);
            }
            ItemStack result = cutResult(world, ((CuttingBoardBlockEntity) orient$subject8[0]).item());
            if (result.isEmpty()) {
                // mryt233 改（2026-11-07）：切不动时回 SUCCESS 而不是 PASS——PASS 会让原版接着调手里菜刀的
                // useOn，刀照样掉耐久却没有产物，玩家只会觉得「点了没反应、刀还坏了」。
                if (!((CuttingBoardBlockEntity) orient$subject8[0]).item().isEmpty() && !world.isClientSide) {
                    player.displayClientMessage(
                        cn.blockforge.orient.framework.compat.LegacyGame.translatableWithFallback(HotPotBlockEntity.key("msg.board_not_cuttable"),
                            "这样东西在砧板上切不出东西"), true);
                }
                return Use.blockItem(((CuttingBoardBlockEntity) orient$subject8[0]).item().isEmpty()
                    ? UseOutcome.PASS_TO_EMPTY
                    : UseOutcome.SUCCESS, world.isClientSide);
            }
            if (!world.isClientSide) {
                ItemStack cut = board.item();
                // mryt233 改：切完前仍可取回整料，因此中间刀只推进切配进度，不能先掉片。
                boolean finished = !cn.blockforge.orient.framework.compat.LegacyGame.is(cut, CUT_PIECE_BY_PIECE) || board.cuts() >= result.getCount() - 1;
                if (finished) board.setItem(ItemStack.EMPTY);
                else board.setCuts(board.cuts() + 1);
                // mryt233 改：先提交切配，生成被拒时只补成品，不再碰回调可能换过的板和原料。
                try {
                    if (finished) dropOrRetain((ServerLevel) world, pos, result, true);
                } finally {
                    if (stack.isDamageableItem()) stack.hurtAndBreak(1, player, entity -> entity.broadcastBreakEvent(hand));
                }
                world.playSound((Player) null, pos, SoundEvents.AXE_STRIP, SoundSource.BLOCKS, 0.7F, 1.5F);
                ItemParticleOption cutParticle = StoneMillBlockEntity.itemParticle(cut);
                if (cutParticle != null) {
                    ((ServerLevel) world).sendParticles(cutParticle,
                        pos.getX() + 0.5, pos.getY() + TOP + 0.05, pos.getZ() + 0.5, 8, 0.15, 0.05, 0.15, 0.05);
                }
            }
            return Use.blockItem(UseOutcome.SUCCESS, world.isClientSide);
        }
        if (((CuttingBoardBlockEntity) orient$subject8[0]).item().isEmpty() && (cn.blockforge.orient.framework.compat.LegacyGame.is(stack, CUTTABLE) || Pounding.poundable(world, stack))) {
            if (!world.isClientSide) {
                // 食物朝向单独记：放的人站在哪边，食物就朝哪边（和砧板自己的朝向无关，用户要分开）
                ((CuttingBoardBlockEntity) orient$subject8[0]).setItem(cn.blockforge.orient.framework.compat.LegacyGame.copyCount(stack, 1), player.getDirection().getOpposite());
                ItemStackCompat.consume(stack, 1, player);
                world.playSound((Player) null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.6F, 1.2F);
            }
            return Use.blockItem(UseOutcome.SUCCESS, world.isClientSide);
        }
        return Use.blockItem(UseOutcome.PASS_TO_EMPTY, world.isClientSide);
    }

    /** 擀面杖捣一下（Pounding）：前两下砧板上的肉变样（捶碎 → 肉浆），第三下掉出 3 个生丸子；擀面杖掉 1 点耐久。 */
    private static ItemInteractionResult pound(ItemStack stack, Level world, BlockPos pos, Player player, InteractionHand hand,
                                               CuttingBoardBlockEntity board) {
        ItemStack meat = board.item();
        // mryt233 改（2026-11-11）：数量、次数及组件均由配方给出。
        PoundingRecipe recipe = Pounding.recipe(world, meat);
        if (recipe == null) {
            return Use.blockItem(UseOutcome.PASS_TO_EMPTY, world.isClientSide);
        }
        if (!world.isClientSide) {
            // mryt233 改（2026-11-07）：捣的进度用 pounds 单独记，不再借用 cuts（切 / 捣分开记账）
            int hits = board.pounds() + 1;
            if (hits >= recipe.hits()) {
                board.setItem(ItemStack.EMPTY);
                Containers.dropItemStack(world, pos.getX() + 0.5, pos.getY() + TOP + 0.1, pos.getZ() + 0.5,
                    recipe.result());
            } else {
                board.setPounds(hits);
            }
            stack.hurtAndBreak(1, player, entity -> entity.broadcastBreakEvent(hand));
            world.playSound(null, pos, HotPotSounds.BOARD_POUND, SoundSource.BLOCKS,
                0.75F, HotPotSounds.pitch(world, 0.06F));
            ItemParticleOption meatParticle = StoneMillBlockEntity.itemParticle(meat);
            if (meatParticle != null) {
                ((ServerLevel) world).sendParticles(meatParticle,
                    pos.getX() + 0.5, pos.getY() + TOP + 0.05, pos.getZ() + 0.5, 6, 0.15, 0.05, 0.15, 0.04);
            }
        }
        return Use.blockItem(UseOutcome.SUCCESS, world.isClientSide);
    }

    /** 对着板上的东西挖：一下就挖掉（只挖东西，砧板留着，见 HotPotContent 的破坏事件）；否则按砧板自己的硬度。 */
    @Override
    public float getDestroyProgress(BlockState state, Player player, BlockGetter world, BlockPos pos) {
        final Object[] orient$subject9 = new Object[1];
if ((orient$subject9[0] = world.getBlockEntity(pos)) instanceof CuttingBoardBlockEntity && aimsAtContents(pos, player, ((CuttingBoardBlockEntity) orient$subject9[0]))) return 1F;
        return super.getDestroyProgress(state, player, world, pos);
    }

    public static void breakItem(Level world, BlockPos pos, CuttingBoardBlockEntity board, Player player) {
        breakPart(world, pos, board, player, Part.FOOD);
    }

    static void breakPart(Level world, BlockPos pos, CuttingBoardBlockEntity board, Player player, Part part) {
        if (!(world instanceof ServerLevel) || part == Part.BOARD || player.isSpectator() || !player.isAlive()
            || !PlayerCompat.canInteractWithBlock(player, pos, 1) || !world.mayInteract(player, pos) || world.getBlockEntity(pos) != board) return;
        if (board.releasePart(part == Part.KNIFE, stack -> player.isCreative() || spawn(((ServerLevel) world), pos, stack), stack -> retain(((ServerLevel) world), pos, stack))) {
            world.playSound(null, pos, SoundEvents.WOOD_HIT, SoundSource.BLOCKS, 0.6F, 1.2F);
        }
    }

    @Override
    public InteractionResult compatUseWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.isSecondaryUseActive()) return onSneakKnifeUse(player, world, InteractionHand.MAIN_HAND, hit);
        final Object[] orient$subject10 = new Object[1];
if (!player.getMainHandItem().isEmpty() || !((orient$subject10[0] = world.getBlockEntity(pos)) instanceof CuttingBoardBlockEntity) || ((CuttingBoardBlockEntity) orient$subject10[0]).item().isEmpty()) return InteractionResult.PASS;
        if (player.isSpectator() || !world.mayInteract(player, pos)) return InteractionResult.FAIL;
        if (!world.isClientSide) givePart(((CuttingBoardBlockEntity) orient$subject10[0]), player, InteractionHand.MAIN_HAND, false);
        return InteractionResult.sidedSuccess(world.isClientSide);
    }

    @Override
    public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean moved) {
        final Object[] orient$subject11 = new Object[1];
if (!state.is(newState.getBlock()) && world instanceof ServerLevel && (orient$subject11[0] = ((ServerLevel) world).getBlockEntity(pos)) instanceof CuttingBoardBlockEntity) {
            ((CuttingBoardBlockEntity) orient$subject11[0]).removeContents(stack -> {
                boolean accepted = false;
                try { accepted = spawn(((ServerLevel) world), pos, stack); }
                finally { if (!accepted) retain(((ServerLevel) world), pos, stack); }
            });
        }
        super.onRemove(state, world, pos, newState, moved);
    }

    /** mryt233 改：1.20.1 的单回调交互入口。 */
    @Override
    public InteractionResult use(BlockState state, Level world, BlockPos pos,
                                 Player player, InteractionHand hand, BlockHitResult hit) {
        return dispatchUse(state, world, pos, player, hand, hit);
    }

    /** mryt233 改：旧版 Forge 读取方块扩展；数值与底本的原版火表一致。 */
    public boolean isFlammable(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
        return FireRules.flammable(this);
    }

    public int getFlammability(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
        return isFlammable(state, world, pos, face) ? 20 : 0;
    }

    public int getFireSpreadSpeed(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
        return isFlammable(state, world, pos, face) ? 5 : 0;
    }

    // mryt233 改：一个成品栈只提交一个实体。保留独立原件，拒收或抛错后按原区块重试。
    private static void dropOrRetain(ServerLevel level, BlockPos pos, ItemStack stack, boolean cutOutput) {
        boolean accepted = false;
        try {
            accepted = cutOutput ? spawnCut(level, pos, stack) : spawn(level, pos, stack);
        } finally {
            if (!accepted) retain(level, pos, stack);
        }
    }

    // mryt233 改：沿用原版 Containers.dropItemStack 的块内散落范围、抛速和即时拾取。
    // 不用拆板的拾取延迟，也不让原版随机拆栈后丢弃每次生成的返回值。
    private static boolean spawnCut(ServerLevel level, BlockPos pos, ItemStack stack) {
        double width = net.minecraft.world.entity.EntityType.ITEM.getWidth();
        double span = 1.0 - width;
        java.util.Random random = level.random;
        ItemEntity entity = new ItemEntity(level,
            pos.getX() + random.nextDouble() * span + width / 2,
            pos.getY() + random.nextDouble() * span,
            pos.getZ() + random.nextDouble() * span + width / 2, stack.copy());
        double spread = 0.05F * 2.297;
        entity.setDeltaMovement(random.nextGaussian() * spread, 0.2 + random.nextGaussian() * spread, random.nextGaussian() * spread);
        return level.addFreshEntity(entity);
    }

    private static boolean spawn(ServerLevel level, BlockPos pos, ItemStack stack) {
        net.minecraft.world.entity.item.ItemEntity entity = new ItemEntity(level, pos.getX() + .5, pos.getY() + TOP + .1, pos.getZ() + .5, stack.copy());
        entity.setDefaultPickUpDelay();
        return level.addFreshEntity(entity);
    }

    private static void retain(ServerLevel level, BlockPos pos, ItemStack stack) {
        level.getDataStorage().computeIfAbsent(PendingDrops::new, PendingDrops.KEY).keep(pos, stack.save(new CompoundTag()));
    }

    private static void refundCut(ServerLevel level, CuttingBoardBlockEntity board) {
        BlockPos pos = board.getBlockPos();
        board.releasePart(false, stack -> spawn(level, pos, stack), stack -> retain(level, pos, stack));
    }

    public static void recoverDrops(ServerLevel level, LevelChunk chunk) {
        cn.blockforge.generated.orientshotpotchronicles.hotpot.CuttingBoardBlock.PendingDrops pending = level.getDataStorage().get(PendingDrops::new, PendingDrops.KEY);
        if (pending != null) pending.deliver(chunk.getPos().toLong(), (pos, tag) -> java.util.Optional.of(ItemStack.of(tag))
            .filter(stack -> !stack.isEmpty()).map(stack -> spawn(level, pos, stack)).orElse(false));

        // mryt233 改：只遍历本区块的方块实体位置快照（含尚未实例化的存档），掉落回调可能拆板。
        for (BlockPos pos : chunk.getBlockEntitiesPos()) {
            if (chunk.getBlockState(pos).getBlock() instanceof CuttingBoardBlock
                    && chunk.getBlockEntity(pos) instanceof CuttingBoardBlockEntity && ((CuttingBoardBlockEntity) chunk.getBlockEntity(pos)).needsCutRefund()) {
                refundCut(level, (CuttingBoardBlockEntity) chunk.getBlockEntity(pos));
            }
        }
    }

    /** 拆板已提交但物品生成被拒绝时，按原维度与区块保存完整数据；不强加载区块。 */
    static final class PendingDrops extends SavedData {
        static final String KEY = "orients_hotpot_chronicles_board_drops";
        private static final class Entry {
        private final net.minecraft.core.BlockPos pos;
        private final net.minecraft.nbt.CompoundTag stack;
        private Entry(net.minecraft.core.BlockPos pos, net.minecraft.nbt.CompoundTag stack) {
            this.pos = pos;
            this.stack = stack;
        }
        public net.minecraft.core.BlockPos pos() { return pos; }
        public net.minecraft.nbt.CompoundTag stack() { return stack; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            Entry value = (Entry) other;
            return true && java.util.Objects.equals(pos, value.pos) && java.util.Objects.equals(stack, value.stack);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(pos);
            hash = 31 * hash + java.util.Objects.hashCode(stack);
            return hash;
        }
        @Override public String toString() { return "Entry[" + "pos=" + pos + ", stack=" + stack + "]"; }
 }
        private final Map<Long, List<Entry>> byChunk = new HashMap<>();

        void keep(BlockPos pos, CompoundTag tag) {
            byChunk.computeIfAbsent(new ChunkPos(pos).toLong(), key -> new ArrayList<>()).add(new Entry(pos.immutable(), tag));
            setDirty();
        }

        void deliver(long chunk, BiPredicate<BlockPos, CompoundTag> accept) {
            List<Entry> entries = byChunk.remove(chunk);
            if (entries == null) return;
            setDirty();
            int index = 0;
            try {
                for (; index < entries.size(); index++) {
                    Entry e = entries.get(index);
                    if (!accept.test(e.pos(), e.stack())) keep(e.pos(), e.stack());
                }
            } finally {
                for (; index < entries.size(); index++) {
                    Entry e = entries.get(index);
                    keep(e.pos(), e.stack());
                }
            }
        }

        PendingDrops() { super(KEY); }

        @Override public void load(CompoundTag in) {
            byChunk.clear();
            for (net.minecraft.nbt.Tag tag : in.getList("Drops", cn.blockforge.orient.framework.compat.LegacyGame.TAG_COMPOUND)) {
                CompoundTag e = (CompoundTag) tag;
                keep(BlockPos.of(e.getLong("Pos")), e.getCompound("Stack").copy());
            }
            setDirty(false);
        }

        @Override public CompoundTag save(CompoundTag out) {
            ListTag list = new ListTag();
            for (java.util.List<cn.blockforge.generated.orientshotpotchronicles.hotpot.CuttingBoardBlock.PendingDrops.Entry> entries : byChunk.values()) for (cn.blockforge.generated.orientshotpotchronicles.hotpot.CuttingBoardBlock.PendingDrops.Entry entry : entries) {
                CompoundTag e = new CompoundTag();
                e.putLong("Pos", entry.pos().asLong());
                e.put("Stack", entry.stack().copy());
                list.add(e);
            }
            out.put("Drops", list);
            return out;
        }
    }
}
