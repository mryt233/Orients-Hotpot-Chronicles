// mryt233 改：0.4.3-beta 适配 1.16.5。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import net.minecraft.world.food.FoodProperties;
// mryt233 改：批 2B 专属操作音效。

// mryt233 改（2026-11-11）：限定类名改用 import，逻辑不变。
// mryt233 改（2026-11-11）：第三批 3G 右键结果改走适配小包（意图 → 原版常量），逻辑不变。
import cn.blockforge.generated.orientshotpotchronicles.hotpot.adapter.Use;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.adapter.UseOutcome;
import cn.blockforge.orient.framework.compat.ItemData;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.stats.Stats;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;

import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * 玻璃杯（2026-10-25 用户）。空杯一组 16 个；倒满的杯子装一口饮料，喝完变回空杯。
 * 倒饮料：物品栏里拿着饮料瓶右键点空杯，或者拿饮料瓶右键桌上摆着的空杯。杯子能像瓶子一样摆在桌上。
 * 水、牛奶（2026-10-27 用户）：拿水桶 / 奶桶往空杯里倒，桶不会空；空杯对着水源右键也能舀一杯水。
 * 一杯水 / 牛奶不回饥饿值（同原版），牛奶清掉所有效果。
 * <p>碰杯（干杯，清单 #118 / r136b）：拿着装满饮品的玻璃杯，右键另一位持杯玩家、潜行对空气举杯、
 * 或者拿杯右键桌上摆着的满杯，都能碰一次杯；碰过的杯子上记 CHEERED 标记，喝下去多回 1 饥饿值、0.4 饱和度。
 * <p>mryt233 改（0.2.2-alpha，1.20.1 适配）：
 * ① 物品标记走 ItemData（NBT），不是 1.21 的 DataComponentType；
 * ② {@code getUseDuration(ItemStack, LivingEntity)} 在 1.20.1 是 {@code getUseDuration(ItemStack)} 单参；
 * ③ {@code appendHoverText} 1.20.1 签名是 {@code (ItemStack, @Nullable Level, List, TooltipFlag)}；
 * ④ 1.20.1 没有 {@code FoodData#eat(FoodProperties)}，用 {@code eat(int, float)} 两参版。
 * 作者：mryt233
 */
public class CupItem extends Item implements TableItem {
    @Nullable
    private final DrinkKind kind;

    public CupItem(@Nullable DrinkKind kind) {
        super(cupProperties(kind));
        this.kind = kind;
    }

    /** 装的是哪种饮料；空杯是 null。 */
    private static Item.Properties cupProperties(@Nullable DrinkKind kind) {
        Item.Properties properties = new Item.Properties().stacksTo(kind == null ? 16 : 1);
        return kind != null && kind.hasBottle() ? properties.food(DrinkItem.sipFood()) : properties;
    }

    @Override public FoodProperties getFoodProperties() {
        return kind != null && kind.hasBottle() ? DrinkItem.sipFood() : null;
    }

    @Nullable
    public DrinkKind kind() {
        return kind;
    }

    /** 手里的是水桶 / 奶桶：能倒出哪种；别的东西是 null。 */
    @Nullable
    public static DrinkKind bucketKind(ItemStack stack) {
        return cn.blockforge.orient.framework.compat.LegacyGame.is(stack, Items.WATER_BUCKET) ? DrinkKind.WATER
            : cn.blockforge.orient.framework.compat.LegacyGame.is(stack, Items.MILK_BUCKET) ? DrinkKind.MILK : null;
    }

    public static boolean isEmptyCup(ItemStack stack) {
        final Object[] orient$subject1 = new Object[1];
return (orient$subject1[0] = stack.getItem()) instanceof CupItem && ((CupItem) orient$subject1[0]).kind == null;
    }

    @Override
    public PlateBlock tableBlock(ItemStack stack) {
        return HotPotContent.CUP_BLOCK;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        InteractionResult pour = DrinkCauldronBlock.tryPourIntoEmpty(context);
        return pour != InteractionResult.PASS ? pour : Use.item(TableObjects.placeOn(context, this), context.getLevel().isClientSide);
    }

    /** 物品栏里：空杯放在格子里，鼠标拿着饮料瓶右键点它 = 倒一杯（像原版收纳袋那样的点法）。 */
    public static boolean pourFromCursor(ItemStack stack, ItemStack otherStack, Slot slot, Player player) {
        DrinkKind bucket = bucketKind(otherStack);
        if (!isEmptyCup(stack) || !(otherStack.getItem() instanceof DrinkItem || bucket != null)
            || !slot.mayPickup(player) || !slot.mayPlace(stack)) {
            return false;
        }
        // mryt233 改：先确认单杯替换可写，拒绝时不消耗光标上的饮料。
        DrinkItem bottle = otherStack.getItem() instanceof DrinkItem ? (DrinkItem) otherStack.getItem() : null;
        ItemStack full = new ItemStack(HotPotContent.cupFor(bottle != null ? bottle.kind() : bucket));
        if (stack.getCount() == 1 && !slot.mayPlace(full)) return false;
        if (bottle != null) player.inventory.setCarried(DrinkItem.pourOne(otherStack));
        if (stack.getCount() == 1) {
            slot.set(full);
        } else {
            stack.shrink(1);
            slot.setChanged();
            player.inventory.placeItemBackInInventory(player.level, full);
        }
        player.playSound(SoundEvents.BOTTLE_EMPTY, 0.8F, 1.1F);
        return true;
    }

    /**
     * 潜行 + 对空气右键：和身边 4 格内最近的一位持杯玩家碰杯；周围没人也照样给自己举一次杯（单人时也能干杯）。
     * 不潜行时保持原来「举杯就喝」的手感。
     */
    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
        ItemStack stack = user.getItemInHand(hand);
        if (kind != null && user.isShiftKeyDown()) {
            if (!world.isClientSide) {
                Player partner = nearestCupHolder(world, user);
                if (partner != null) {
                    cheers(world, user, stack, partner, heldCup(partner), midPoint(user, partner));
                } else {
                    // 周围没有持杯的人：自己举杯欢呼一下，单人时也能随时干杯
                    cheers(world, user, stack, null, null, user.getEyePosition(1.0F).add(user.getLookAngle().scale(0.4)));
                }
            }
            return Use.itemUse(UseOutcome.SUCCESS_SOFT, stack, world.isClientSide());
        }
        if (kind != null) {
            return ItemUtils.useDrink(world, user, hand);
        }
        // 空杯对着水源：舀一杯水（同原版玻璃瓶）
        BlockHitResult hit = getPlayerPOVHitResult(world, user, ClipContext.Fluid.SOURCE_ONLY);
        if (hit.getType() == HitResult.Type.BLOCK
            && world.mayInteract(user, hit.getBlockPos())
            && world.getFluidState(hit.getBlockPos()).is(FluidTags.WATER)) {
            world.playSound(user, user.getX(), user.getY(), user.getZ(), SoundEvents.BOTTLE_FILL, SoundSource.NEUTRAL, 1.0F, 1.0F);

            user.awardStat(net.minecraft.stats.Stats.ITEM_USED.get(this));
            return Use.itemUse(UseOutcome.SUCCESS_SOFT,
                ItemUtils.createFilledResult(stack, user, new ItemStack(HotPotContent.WATER_CUP)), world.isClientSide());
        }
        return Use.itemUse(UseOutcome.PASS, stack, world.isClientSide());
    }

    /**
     * 右键另一位玩家：两边手里都端着装满饮品的玻璃杯时碰一次杯。
     * 目标玩家主手 / 副手任一只端着满杯就行。
     */
    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (kind == null || !(target instanceof Player) || ((Player) target) == player) {
            return Use.item(UseOutcome.PASS, player.level.isClientSide);
        }
        ItemStack otherCup = heldCup(((Player) target));
        if (otherCup.isEmpty()) {
            return Use.item(UseOutcome.PASS, player.level.isClientSide);
        }
        if (!player.level.isClientSide) {
            cheers(player.level, player, stack, ((Player) target), otherCup, midPoint(player, ((Player) target)));
        }
        return Use.item(UseOutcome.SUCCESS_SOFT, player.level.isClientSide);
    }

    /** 这位玩家主手或副手里端着的满杯；没有返回空。 */
    public static ItemStack heldCup(Player player) {
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = player.getItemInHand(hand);
            final Object[] orient$subject3 = new Object[1];
if ((orient$subject3[0] = stack.getItem()) instanceof CupItem && ((CupItem) orient$subject3[0]).kind() != null) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    /** 以玩家为中心半径 4 格内最近的、主手或副手端着满杯的其他玩家；没有返回 null。 */
    @Nullable
    public static Player nearestCupHolder(Level world, Player player) {
        Player best = null;
        double bestDist = Double.MAX_VALUE;
        for (Player other : world.getEntitiesOfClass(Player.class, player.getBoundingBox().inflate(4.0),
            p -> p != player && p.isAlive() && !p.isSpectator() && !heldCup(p).isEmpty())) {
            double d = player.distanceToSqr(other);
            if (d < bestDist) {
                bestDist = d;
                best = other;
            }
        }
        return best;
    }

    /** 两人视线高度之间的中点：碰杯的声光和粒子都放在这儿。 */
    public static Vec3 midPoint(Player player, Player partner) {
        Vec3 a = player.getEyePosition(1.0F);
        Vec3 b = partner.getEyePosition(1.0F);
        return new Vec3((a.x + b.x) / 2, (a.y + b.y) / 2, (a.z + b.z) / 2);
    }

    /**
     * 碰杯（干杯）：清脆的双层碰杯声 + 一小捧粒子，两支杯子都记上 CHEERED 标记，
     * 双方各得幸运与生命恢复（时长与等级由 Config.cheers* 控制），ActionBar 报「干杯！」，并触发 cheers 进度。
     * partner / partnerCup 为 null 表示一个人举杯（对空气干杯）或者跟桌上摆着的那杯相碰时由调用方传进来。
     * 只在服务端调用：声音、粒子、标记、效果都由服务端决定（r136b，2026-11-05 用户，新增）。
     * mryt233 改（2026-11-07）：加冷却，冷却与加成参数读取 Config.cheers*()。
     */
    public static void cheers(Level world, Player player, ItemStack cupStack,
                              @Nullable Player partner, @Nullable ItemStack partnerCup, Vec3 effectPos) {
        // 冷却中就直接返回：不再续增益、不再发包、不再写标记（三个入口都走这里，加在这里最省事）
        if (player.getCooldowns().isOnCooldown(cupStack.getItem())) {
            return;
        }
        player.getCooldowns().addCooldown(cupStack.getItem(), Math.max(1, Config.cheersCooldownTicks()));
        world.playSound(null, effectPos.x, effectPos.y, effectPos.z, HotPotSounds.CUP_CHEERS,
            SoundSource.PLAYERS, 0.8F, 1.0F);
        if (world instanceof ServerLevel) {
            ((ServerLevel) world).sendParticles(ParticleTypes.HAPPY_VILLAGER, effectPos.x, effectPos.y, effectPos.z, 8, 0.25, 0.25, 0.25, 0.0);
            ((ServerLevel) world).sendParticles(ParticleTypes.NOTE, effectPos.x, effectPos.y, effectPos.z, 4, 0.2, 0.2, 0.2, 0.0);
            ((ServerLevel) world).sendParticles(ParticleTypes.BUBBLE_POP, effectPos.x, effectPos.y, effectPos.z, 6, 0.2, 0.2, 0.2, 0.0);
        }
        ItemData.set(cupStack, HotPotContent.CHEERED, Boolean.TRUE);
        if (partnerCup != null && !partnerCup.isEmpty()) {
            ItemData.set(partnerCup, HotPotContent.CHEERED, Boolean.TRUE);
        }
        applyCheerBuff(player);
        player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(HotPotBlockEntity.key("msg.cheers"))
            .withStyle(ChatFormatting.GOLD), true);
        HotPotCriterion.fire(player, "cheers");
        if (partner != null && partner != player) {
            applyCheerBuff(partner);
            HotPotCriterion.fire(partner, "cheers");
        }
        player.swing(InteractionHand.MAIN_HAND);
    }

    /** 干杯的加成：默认 30 秒幸运 I + 5 秒生命恢复 I，duration <= 0 时跳过对应效果（mryt233 改）。 */
    private static void applyCheerBuff(Player player) {
        int luckDuration = Config.cheersLuckDuration();
        if (luckDuration > 0) {
            player.addEffect(new MobEffectInstance(MobEffects.LUCK, luckDuration, Math.max(0, Config.cheersLuckAmplifier())));
        }
        int regenDuration = Config.cheersRegenDuration();
        if (regenDuration > 0) {
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, regenDuration, Math.max(0, Config.cheersRegenAmplifier())));
        }
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return kind == null ? UseAnim.NONE : UseAnim.DRINK;
    }

    /** mryt233 改（1.20.1 适配）：1.20.1 是单参 {@code getUseDuration(ItemStack)}。 */
    @Override
    public SoundEvent getEatingSound() {
        return getDrinkingSound(); // mryt233 改：标准 eat 的完成声仍是喝，不是咀嚼。
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return kind == null ? 0 : 32;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level world, LivingEntity user) {
        // mryt233 改（2026-11-11）：共用一口结算，保留瓶杯差异。
        return DrinkSip.finish(stack, world, user, kind, this, false);
    }

    /**
     * 碰过杯的杯子上挂一行金色说明。
     * mryt233 改（1.20.1 适配）：1.20.1 签名是 {@code (ItemStack, @Nullable Level, List, TooltipFlag)}。
     */
    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag type) {
        if (Boolean.TRUE.equals(ItemData.get(stack, HotPotContent.CHEERED))) {
            tooltip.add(new net.minecraft.network.chat.TranslatableComponent(HotPotBlockEntity.key("tooltip.cheered")).withStyle(ChatFormatting.GOLD));
        }
    }
}
