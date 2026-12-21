// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

// mryt233 改（2026-11-11）：限定类名改用 import，逻辑不变。
// mryt233 改（2026-11-11）：第三批 3G 右键结果改走适配小包（意图 → 原版常量），逻辑不变。
import cn.blockforge.generated.orientshotpotchronicles.hotpot.adapter.Use;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.adapter.UseOutcome;
import cn.blockforge.orient.framework.compat.ItemInteractionBlock;
import cn.blockforge.orient.framework.compat.ItemInteractionResult;
import cn.blockforge.orient.framework.compat.PlayerCompat;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * 装着饮料的炼药锅（2026-10-27 用户：饮料能倒进炼药锅）。照原版水炼药锅：
 * <ul>
 *   <li>一锅只装一种饮料，最多 {@link #MAX} 口（= 3 满瓶，像原版 3 瓶水装满一锅），每 4 口水面高一档。</li>
 *   <li>倒进去：拿饮料瓶右键（瓶里剩几口倒几口，倒不下的留在瓶里），或拿装满的杯子右键（一口）。空炼药锅也能倒（{@link #registerEmptyCauldron}）。</li>
 *   <li>舀出来：空玻璃杯舀一口；原版玻璃瓶或这种饮料的空瓶舀一瓶（最多 4 口，不够 4 口就是没装满的瓶）。舀空变回原版空炼药锅。</li>
 * </ul>
 * 拆了掉原版炼药锅，饮料没了（同原版水炼药锅）。mryt233 改：酒馆龙头可持容器无限接，直接舀仍消耗。
 * 外观：原版炼药锅模型，水面换成按饮料上色的原版水面（tools/gen_drink_cauldron.py）。
 * 作者：mryt233 */
public class DrinkCauldronBlock extends Block implements ItemInteractionBlock {
    public static final int MAX = 3 * DrinkItem.SIPS;
    public static final EnumProperty<DrinkKind> KIND = EnumProperty.create("kind", DrinkKind.class, DrinkKind::hasBottle);
    public static final IntegerProperty SIPS = IntegerProperty.create("sips", 1, MAX);

    public DrinkCauldronBlock() {
        super(BlockBehaviour.Properties.copy(Blocks.CAULDRON));
        registerDefaultState(defaultBlockState().setValue(KIND, DrinkKind.ORANGE_DRINK).setValue(SIPS, 1));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(KIND, SIPS);
    }

    public boolean isFull(BlockState state) {
        return state.getValue(SIPS) == MAX;
    }

    /** 水面高度同原版：一档 9、二档 12、满 15 像素（每档 4 口）。 */
    public double getContentHeight(BlockState state) {
        return (6.0 + 3.0 * ((state.getValue(SIPS) + DrinkItem.SIPS - 1) / DrinkItem.SIPS)) / 16.0;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level world, BlockPos pos) {
        return state.getValue(SIPS);
    }

    /** mryt233 改（清单 #129）：指示器标出炼药锅当前装的饮料。 */
    @Override
    public MutableComponent getName() {
        Player player = PlateHolderBlock.pickPlayer.get();
        if (player != null && player.level != null) {
            HitResult hit = player.pick(PlayerCompat.blockInteractionRange(player), 1.0F, false);
            if (hit instanceof BlockHitResult && hit.getType() == HitResult.Type.BLOCK) {
                BlockState state = player.level.getBlockState(((BlockHitResult) hit).getBlockPos());
                if (state.getBlock() instanceof DrinkCauldronBlock) {
                    DrinkKind kind = state.getValue(KIND);
                    return Blocks.CAULDRON.getName().append("（")
                        .append(HotPotContent.drinkFor(kind).getDescription()).append("）");
                }
            }
        }
        return super.getName();
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter world, BlockPos pos, BlockState state) {
        return new ItemStack(Items.CAULDRON);
    }

    @Override
    public net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext context) {
        return Blocks.CAULDRON.defaultBlockState().getShape(world,pos,context);
    }

    @Override public boolean hasAnalogOutputSignal(BlockState state) { return true; }

    /** 1.16.5 原版没有炼药锅交互登记表；满杯／瓶的 useOn 仅处理原版空锅。 */
    public static InteractionResult tryPourIntoEmpty(net.minecraft.world.item.context.UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        Player player = context.getPlayer();
        if (player == null || !state.is(Blocks.CAULDRON) || state.getValue(net.minecraft.world.level.block.CauldronBlock.LEVEL) != 0) return InteractionResult.PASS;
        return pourIn(null, level, pos, player, context.getHand(), context.getItemInHand()).result();
    }

    @Override
    public ItemInteractionResult compatUseItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos,
                                                 Player player, InteractionHand hand, BlockHitResult hit) {
        DrinkKind kind = state.getValue(KIND);
        int sips = state.getValue(SIPS);
        final Object[] orient$subject1 = new Object[1];
if (stack.getItem() instanceof DrinkItem || ((orient$subject1[0] = stack.getItem()) instanceof CupItem && ((CupItem) orient$subject1[0]).kind() != null)) {
            return pourIn(state, world, pos, player, hand, stack);
        }
        Item used = stack.getItem();   // 换完手里的东西 stack 可能变空，统计要先记下
        if (CupItem.isEmptyCup(stack)) {
            if (!world.isClientSide) {
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(HotPotContent.cupFor(kind))));
                took(state, world, pos, player, used, 1);
            }
            return Use.blockItem(UseOutcome.SUCCESS_SOFT, world.isClientSide);
        }
        if (cn.blockforge.orient.framework.compat.LegacyGame.is(stack, Items.GLASS_BOTTLE) || cn.blockforge.orient.framework.compat.LegacyGame.is(stack, HotPotContent.emptyBottle(kind))) {
            if (!world.isClientSide) {
                int n = Math.min(DrinkItem.SIPS, sips);
                ItemStack bottle = new ItemStack(HotPotContent.drinkFor(kind));
                bottle.setDamageValue(DrinkItem.SIPS - n);
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, bottle));
                took(state, world, pos, player, used, n);
            }
            return Use.blockItem(UseOutcome.SUCCESS_SOFT, world.isClientSide);
        }
        return Use.blockItem(UseOutcome.PASS_TO_EMPTY, world.isClientSide);
    }

    /** 通过经验证的龙头接饮料：满瓶/一杯，来源的 KIND、SIPS 均不写回。 */
    public static InteractionResult drawThroughTap(Level world, BlockPos source, BlockPos tap, Player player, InteractionHand hand) {
        BlockState state = world.getBlockState(source);
        if (!(state.getBlock() instanceof DrinkCauldronBlock)) return InteractionResult.PASS;
        DrinkKind kind = state.getValue(KIND);
        ItemStack stack = player.getItemInHand(hand);
        ItemStack result = tapFillResult(kind, stack);
        if (result.isEmpty()) return InteractionResult.PASS;
        if (!world.isClientSide) {
            Item used = stack.getItem();
            replaceHeld(player, hand, stack, result);
            player.awardStat(Stats.ITEM_USED.get(used));
            player.awardStat(Stats.USE_CAULDRON);
            sound(world, tap, SoundEvents.BOTTLE_FILL);

            if (world instanceof ServerLevel) {
                int color = cn.blockforge.orient.framework.pure.Java8.evaluate(() -> { switch (kind) {
                    case ORANGE_DRINK : return  0xf69330;
                    case PLANT_PROTEIN_DRINK : return  0xf0e4b8;
                    case ORIENT_COLA : return  0x834826;
                    default : return  0xffffff;
                } });
                ((ServerLevel) world).sendParticles(new DustParticleOptions((color >> 16 & 255) / 255F, (color >> 8 & 255) / 255F, (color & 255) / 255F, .6F), tap.getX() + .5 + .25 * (tap.getX() - source.getX()),
                    tap.getY() + .33, tap.getZ() + .5 + .25 * (tap.getZ() - source.getZ()), 7, .055, .075, .055, 0);
            }
        }
        return InteractionResult.sidedSuccess(world.isClientSide);
    }

    static ItemStack tapFillResult(DrinkKind kind, ItemStack stack) {
        if (!kind.hasBottle() || stack.isEmpty()) return ItemStack.EMPTY;
        if (CupItem.isEmptyCup(stack)) return new ItemStack(HotPotContent.cupFor(kind));
        if (cn.blockforge.orient.framework.compat.LegacyGame.is(stack, Items.GLASS_BOTTLE) || cn.blockforge.orient.framework.compat.LegacyGame.is(stack, HotPotContent.emptyBottle(kind))) {
            return new ItemStack(HotPotContent.drinkFor(kind));
        }
        return ItemStack.EMPTY;
    }

    /** 倒进去。state 为 null 表示原版空炼药锅。 */
    private static ItemInteractionResult pourIn(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand,
                                           ItemStack stack) {
        DrinkKind kind;
        int have;
        final Object[] orient$subject2 = new Object[1];
final Object[] orient$subject3 = new Object[1];
if ((orient$subject2[0] = stack.getItem()) instanceof DrinkItem) {
            kind = ((DrinkItem) orient$subject2[0]).kind();
            have = DrinkItem.sipsLeft(stack);
        } else if ((orient$subject3[0] = stack.getItem()) instanceof CupItem && ((CupItem) orient$subject3[0]).kind() != null && ((CupItem) orient$subject3[0]).kind().hasBottle()) {
            kind = ((CupItem) orient$subject3[0]).kind();
            have = 1;
        } else {
            return Use.blockItem(UseOutcome.PASS_TO_EMPTY, world.isClientSide);
        }
        int sips = state == null ? 0 : state.getValue(SIPS);
        if (state != null && state.getValue(KIND) != kind) {
            if (!world.isClientSide) {
                player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(HotPotBlockEntity.key("msg.cauldron_other_drink")), true);
            }
            return Use.blockItem(UseOutcome.FAIL, world.isClientSide);
        }
        int n = Math.min(MAX - sips, have);
        if (n <= 0) {
            // mryt233 改（2026-11-07）：锅满了就吃掉这次右键。以前回 PASS，原版接着调手里物品的
            // useOn → DrinkItem 会把整瓶饮料摆到锅盖上，玩家看到的是「倒不进去、还白丢一瓶」
            return Use.blockItem(UseOutcome.CONSUME, world.isClientSide);
        }
        if (!world.isClientSide) {
            Item used = stack.getItem();
            // mryt233 改（2026-11-07）：容器增减不再跳过创造模式——倒进去和舀出来必须是同一套
            // 消耗语义，否则「倒—舀」循环在创造模式下能把饮料翻倍
            if (stack.getItem() instanceof CupItem) {
                replaceHeld(player, hand, stack, new ItemStack(HotPotContent.GLASS_CUP));
            } else if (n == have) {
                replaceHeld(player, hand, stack, new ItemStack(HotPotContent.emptyBottle(kind)));
            } else {
                stack.setDamageValue(stack.getDamageValue() + n);   // 没倒完，留在瓶里
            }
            player.awardStat(Stats.ITEM_USED.get(used));
            player.awardStat(Stats.FILL_CAULDRON);
            world.setBlock(pos, HotPotContent.DRINK_CAULDRON.defaultBlockState().setValue(KIND, kind).setValue(SIPS, sips + n), 3);
            sound(world, pos, SoundEvents.BOTTLE_EMPTY);

        }
        return Use.blockItem(UseOutcome.SUCCESS_SOFT, world.isClientSide);
    }

    /**
     * 把手里的这件容器换掉（mryt233 新增，2026-11-07）：数量 1 直接换、成组就减一只、换出来的进背包。
     * 创造模式也照常消耗——倒进去和舀出来必须是同一套语义，否则「倒—舀」循环能把饮料翻倍。
     * 作者：mryt233
     */
    private static void replaceHeld(Player player, InteractionHand hand, ItemStack held, ItemStack result) {
        if (held.getCount() <= 1) {
            player.setItemInHand(hand, result);
        } else {
            held.shrink(1);
            player.inventory.placeItemBackInInventory(player.level, result);
        }
        player.containerMenu.broadcastChanges();
    }

    /** 舀走 n 口：舀空变回原版空炼药锅。 */
    private static void took(BlockState state, Level world, BlockPos pos, Player player, Item used, int n) {
        int left = state.getValue(SIPS) - n;
        world.setBlock(pos, left <= 0 ? Blocks.CAULDRON.defaultBlockState() : state.setValue(SIPS, left), 3);
        player.awardStat(Stats.USE_CAULDRON);
        player.awardStat(Stats.ITEM_USED.get(used));
        sound(world, pos, SoundEvents.BOTTLE_FILL);

    }

    private static void sound(Level world, BlockPos pos, SoundEvent sound) {
        world.playSound((Player) null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    /** mryt233 改：1.20.1 的单回调交互入口。 */
    @Override
    public InteractionResult use(BlockState state, Level world, BlockPos pos,
                                 Player player, InteractionHand hand, BlockHitResult hit) {
        return dispatchUse(state, world, pos, player, hand, hit);
    }
}
