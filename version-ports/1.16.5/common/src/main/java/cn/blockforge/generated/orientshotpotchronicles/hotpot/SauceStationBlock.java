// mryt233 改：0.4.3-beta 适配 1.16.5。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import net.minecraft.world.phys.shapes.CollisionContext;

// mryt233 改（2026-11-11）：限定类名改用 import，逻辑不变。
// mryt233 改（2026-11-11）：第三批 3G 右键结果改走适配小包（意图 → 原版常量），逻辑不变。
import cn.blockforge.generated.orientshotpotchronicles.hotpot.adapter.Use;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.adapter.UseOutcome;
import cn.blockforge.orient.framework.compat.ItemInteractionBlock;
import cn.blockforge.orient.framework.compat.ItemInteractionResult;
import cn.blockforge.orient.framework.compat.PlayerCompat;
import cn.blockforge.orient.framework.game.PartOutline;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import org.jetbrains.annotations.Nullable;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.api.HotpotScreens;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.LevelReader;

/**
 * 蘸料台（r103，用户定：11 种原版木头各一个 + 铁的）：台面上 3×3 九个白瓷小碗，一个碗一种调料。
 * 拿碗（或一碗没打完的蘸料）右键某个小碗 = 往碗里加一份那种调料；别的情况（空手、拿原料等）右键打开补货界面。
 * 2026-10-23 用户改成阶梯式（照自助调料台照片，调整）：1.5 格高，三层台阶前低后高，每层一横排 3 个碗；
 * 有朝向 FACING（正面朝放的人），row 0 = 最后最高那层，col 0 = 站在正面看最左边。和 tools/gen_sauce_station.py 一致。
 * 2026-10-23 用户又改：9 个碗不固定装哪种，空碗放什么原料就是什么（存货见 SauceStationBlockEntity）；
 * 方块状态只剩朝向，碗里的调料面由 client/SauceStationRenderer 按方块实体画（原来的 FILLED 属性去掉了）。
 * 作者：mryt233
 */
public class SauceStationBlock extends Block implements PartOutline, EntityBlock, ItemInteractionBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    // mryt233 改：旧尺寸字段保留给已编译调用方。两款的实际几何均以各自布局为准。
    @Deprecated public static final double[] TIER_TOPS = {11, 15, 19};
    @Deprecated public static final double BOWL = 5, BOWL_H = 2.5, WALL = 0.75;
    private final SauceStationGeometry.Style style;
    private final Block particleMaterial;
    private static final double STORAGE_EDGE = 9.9 / 16.0;

    public SauceStationGeometry.Style style() { return style; }

    public SauceStationGeometry geometry() { return style.layout(); }

    /**
     * 蘸料台的方块属性（mryt233 改，2026-11-05）：以前整份复制原版方块，铁蘸料台照铁块就成了
     * 硬度 5.0 且要求正确工具，空手挖极慢；挖掘工具见 data/minecraft/tags/block/mineable/。
     *
     * <p>现在木头照木板（2.0 / 3.0，木头声音），铁的照石头类（2.0 / 6.0，金属声音），都保留那种材质的
     * 地图颜色和踩上去的声音，也都不强制工具——蘸料台里有玩家存的原料，空手挖也要正常掉出来
     * （掉落见 {@link #onRemove}）。</p>
     */
    public static BlockBehaviour.Properties settingsFor(Block like, boolean iron) {
        return BlockBehaviour.Properties.of(net.minecraft.world.level.material.Material.WOOD, like.defaultBlockState().getMaterial().getColor())

            .strength(2.0F, iron ? 6.0F : 3.0F)
            .sound(like.defaultBlockState().getSoundType())
            .noOcclusion();
    }

    public SauceStationBlock(BlockBehaviour.Properties settings) {
        this(settings, SauceStationGeometry.Style.CABINET);
    }

    SauceStationBlock(BlockBehaviour.Properties settings, SauceStationGeometry.Style style) {
        this(settings, style, Blocks.OAK_PLANKS);
    }

    SauceStationBlock(BlockBehaviour.Properties settings, SauceStationGeometry.Style style, Block particleMaterial) {
        super(settings);
        this.style = style;
        this.particleMaterial = particleMaterial;
        registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockEntity newBlockEntity(net.minecraft.world.level.BlockGetter world) {
        return new SauceStationBlockEntity();
    }

    /** 1.5 格高占两格（用户）：头顶那格要能放下「上半截」SauceStationTopBlock，否则放不下。 */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        if (!ctx.getLevel().getBlockState(ctx.getClickedPos().above()).canBeReplaced(ctx)) {
            return null;
        }
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    public void setPlacedBy(Level world, BlockPos pos, BlockState state, @Nullable LivingEntity placer,
                            ItemStack stack) {
        super.setPlacedBy(world, pos, state, placer, stack);
        placeTop(world, pos);
    }

    /** 上面是空的就补上「上半截」；已有的上半截记的朝向不对就纠正（旧存档没有这个状态，mryt233 2026-11-01）。 */
    static void placeTop(Level world, BlockPos pos) {
        if (world.isClientSide) {
            return;
        }
        BlockState above = world.getBlockState(pos.above());
        BlockState want = SauceStationTopBlock.mirroring(world.getBlockState(pos));
        if (above.is(HotPotContent.SAUCE_STATION_TOP)) {
            if (above != want) {
                world.setBlock(pos.above(), want, cn.blockforge.orient.framework.compat.LegacyGame.NOTIFY_CLIENTS);
            }
        } else if (above.getMaterial().isReplaceable()) {
            world.setBlock(pos.above(), want, cn.blockforge.orient.framework.compat.LegacyGame.UPDATE_ALL);
        }
    }

    /** 服务端每秒检查一次上半截（同高灶台的补顶），旧存档里的上半截靠这里补上朝向。 */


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
        return geometry().outline(state.getValue(FACING), false);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return geometry().collision(state.getValue(FACING), false);
    }

    /** 命中小碗时只框选该碗，命中台身则框台身。头顶代理仍转发给下面的蘸料台。 */
    @Override
    public VoxelShape aimedPart(BlockState state, BlockGetter world, BlockPos pos, Player player) {
        if (state == null || !state.hasProperty(FACING) || player == null) {
            return null;
        }
        HitResult hit = player.pick(PlayerCompat.blockInteractionRange(player), 1.0F, false);
        if (!(hit instanceof BlockHitResult) || hit.getType() != HitResult.Type.BLOCK) {
            return null;
        }
        return geometry().part(state.getValue(FACING), aimed(state, pos, ((BlockHitResult) hit)));
    }

    /** 碗号从最高层起、每层从左向右。点在碗外的护板、台阶或碗缝时不误盛相邻碗。 */
    public static int aimed(BlockState state, BlockPos pos, BlockHitResult hit) {
        final Object[] orient$subject1 = new Object[1];
if (state == null || !((orient$subject1[0] = state.getBlock()) instanceof SauceStationBlock) || !state.hasProperty(FACING)) {
            return -1;
        }
        Vec3 n = Vec3.atLowerCornerOf(hit.getDirection().getNormal());
        Vec3 p = hit.getLocation().subtract(n.scale(0.00001)).subtract(Vec3.atLowerCornerOf(pos)).scale(16);
        return ((SauceStationBlock) orient$subject1[0]).geometry().aimed(state.getValue(FACING), p.x, p.y, p.z);
    }

    /**
     * mryt233 改（2026-11-07，清单 #129）：名称与图标只显示所瞄小碗中仍有存货的调料；
     * 空碗 / 台身退回材质台名。
     */
    private static SeasoningDef aimedSeasoning(BlockState state, BlockGetter world, BlockPos pos, BlockHitResult hit) {
        int bowl = aimed(state, pos, hit);
        final Object[] orient$subject2 = new Object[1];
if (bowl >= 0 && (orient$subject2[0] = world.getBlockEntity(pos)) instanceof SauceStationBlockEntity
            && ((SauceStationBlockEntity) orient$subject2[0]).available(bowl) > 0) {
            return ((SauceStationBlockEntity) orient$subject2[0]).kindDef(bowl);
        }
        return null;
    }

    /** 上下两格共用台名 + 调料名的判定（上半截直接调这里，不再调台子自身 getName 以免递归）。 */
    static MutableComponent aimedName(Player player) {
        if (player != null && player.level != null) {
            HitResult hit = player.pick(PlayerCompat.blockInteractionRange(player), 1.0F, false);
            if (hit instanceof BlockHitResult && hit.getType() == HitResult.Type.BLOCK) {
                BlockPos hitPos = ((BlockHitResult) hit).getBlockPos();
                BlockPos stationPos = player.level.getBlockState(hitPos).is(HotPotContent.SAUCE_STATION_TOP)
                    ? hitPos.below() : hitPos;
                BlockState stationState = player.level.getBlockState(stationPos);
                if (stationState.getBlock() instanceof SauceStationBlock) {
                    MutableComponent name =
                        new net.minecraft.network.chat.TranslatableComponent(stationState.getBlock().getDescriptionId());
                    SeasoningDef seasoning = aimedSeasoning(stationState, player.level, stationPos, ((BlockHitResult) hit));
                    return seasoning == null ? name
                        : name.append(" · ").append(new net.minecraft.network.chat.TranslatableComponent(seasoning.nameKey()));
                }
            }
        }
        return null;
    }

    @Override
    public MutableComponent getName() {
        MutableComponent name = aimedName(PlateHolderBlock.pickPlayer.get());
        return name == null ? super.getName() : name;
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter world, BlockPos pos, BlockState state) {
        Player player = PlateHolderBlock.pickPlayer.get();
        if (player != null) {
            HitResult hit = player.pick(PlayerCompat.blockInteractionRange(player), 1.0F, false);
            if (hit instanceof BlockHitResult && hit.getType() == HitResult.Type.BLOCK) {
                BlockPos hitPos = ((BlockHitResult) hit).getBlockPos();
                if (hitPos.equals(pos)
                    || (hitPos.equals(pos.above()) && world.getBlockState(hitPos).is(HotPotContent.SAUCE_STATION_TOP))) {
                    SeasoningDef seasoning = aimedSeasoning(state, world, pos, ((BlockHitResult) hit));
                    if (seasoning != null && !seasoning.raws().isEmpty()) {
                        return new ItemStack(seasoning.raw());
                    }
                }
            }
        }
        return new ItemStack(state.getBlock());
    }

    /** mryt233 改：只给破坏粒子取整块材质，绝不替换实际方块形状。 */
    public BlockState destroyParticleState() { return particleMaterial.defaultBlockState(); }

    static boolean isStorageHit(BlockPos base, Vec3 hit) {
        return hit.y < base.getY() + STORAGE_EDGE;
    }

    private static void openStorage(Level world, BlockPos pos, Player player) {
        final Object[] orient$subject3 = new Object[1];
if (player instanceof ServerPlayer && (orient$subject3[0] = world.getBlockEntity(pos)) instanceof SauceStationBlockEntity) {
            HotpotScreens.openSauceStorage(((ServerPlayer) player), ((SauceStationBlockEntity) orient$subject3[0]));
        }
    }

    @Override
    public ItemInteractionResult compatUseItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos,
                                             Player player, InteractionHand hand, BlockHitResult hit) {
        if (isStorageHit(pos, hit.getLocation())) {
            if (player.isSecondaryUseActive() && stack.getItem() instanceof BlockItem) {
                return Use.blockItem(UseOutcome.SKIPPED, world.isClientSide);
            }
            openStorage(world, pos, player);
            return Use.blockItem(UseOutcome.SUCCESS_SOFT, world.isClientSide);
        }
        if (!SauceStationBlockEntity.acceptsBowl(stack)) {
            return Use.blockItem(UseOutcome.PASS_TO_EMPTY, world.isClientSide);
        }
        int bowl = aimed(state, pos, hit);
        final Object[] orient$subject4 = new Object[1];
if (bowl < 0 || !((orient$subject4[0] = world.getBlockEntity(pos)) instanceof SauceStationBlockEntity)) {
            return Use.blockItem(UseOutcome.PASS_TO_EMPTY, world.isClientSide);
        }
        if (!world.isClientSide) {
            ((SauceStationBlockEntity) orient$subject4[0]).serve(player, hand, bowl);
        }
        return Use.blockItem(UseOutcome.SUCCESS, world.isClientSide);
    }

    @Override
    public InteractionResult compatUseWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
        // mryt233 改：台面以下打开储物，台面与九碗继续进总览。
        if (isStorageHit(pos, hit.getLocation())) {
            openStorage(world, pos, player);
            return Use.blockEmpty(UseOutcome.SUCCESS_SOFT, world.isClientSide);
        }
        // 2026-10-23 用户：右键先看总览（client/SauceOverviewScreen，3×3 和台上的碗一一对应），点「补充蘸料台」再进补货界面
        if (world.isClientSide && world.getBlockEntity(pos) instanceof SauceStationBlockEntity) {
            openOverview.accept(pos, getName());
        }
        return Use.blockEmpty(UseOutcome.SUCCESS, world.isClientSide);
    }

    /** 客户端打开总览界面（HotPotClient 填上；服务端什么也不做）。 */
    public static BiConsumer<BlockPos, Component> openOverview = (pos, name) -> {
    };

    /** 挖掉时格子里的原料掉出来（已经化开的份数就没了）。 */
    @Override
    public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean moved) {
        final Object[] orient$subject5 = new Object[1];
if (!world.isClientSide && !state.is(newState.getBlock())
            && (orient$subject5[0] = world.getBlockEntity(pos)) instanceof SauceStationBlockEntity) {
            ((SauceStationBlockEntity) orient$subject5[0]).dropInventories(inventory -> Containers.dropContents(world, pos, inventory));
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
