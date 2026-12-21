// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import cn.blockforge.orient.framework.compat.ItemData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import java.util.function.Supplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** 饮料的一口结算；瓶/杯的效果先后顺序和容器消耗各自保留（mryt233 改：1.20.1 适配 ItemData 与 FoodData.eat）。 */
public final class DrinkSip {
    private DrinkSip() { }

    static ItemStack finish(ItemStack stack, Level world, LivingEntity user, DrinkKind kind, Item item, boolean bottle) {
        if (kind == null) return stack;
        if (world.isClientSide) return stack;
        // mryt233 改：有营养的饮品由原版 eat 播一次饮用完成声；水、牛奶等保留独立饮用声。
        boolean nutritious = kind.hasBottle() && user instanceof Player;
        if (!nutritious) {
            world.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.GENERIC_DRINK,
                SoundSource.PLAYERS, 0.5F, world.random.nextFloat() * 0.1F + 0.9F);
        }
        // 杯先应用效果、瓶后应用；牛奶清除效果等时序不能交换。
        if (!bottle) kind.applySip(user);
        boolean cheered = !bottle && Boolean.TRUE.equals(ItemData.get(stack, HotPotContent.CHEERED));
        if (user instanceof Player) {
            if (bottle || kind.hasBottle()) {
                eatSample(((Player) user), world, stack, DrinkItem.sipFood());
                if (kind == DrinkKind.PLANT_PROTEIN_DRINK) HotPotCriterion.fire(((Player) user), "drink_author");
            } else if (!bottle) {
                ((Player) user).awardStat(Stats.ITEM_USED.get(item));
            }
            // 干杯奖励不是第二次进食，不再消耗物品、发进度或播放声音。
            if (cheered) {
                ((Player) user).getFoodData().eat(Config.cheersBonusHunger(), Config.cheersBonusSaturation());
            }
        }
        if (bottle) kind.applySip(user);
        return afterSip(stack, user instanceof Player && ((Player) user).abilities.instabuild, bottle,
            bottle ? kind::emptyBottle : () -> HotPotContent.GLASS_CUP);
    }

    static ItemStack afterSip(ItemStack stack, boolean creative, boolean bottle, Supplier<Item> emptyContainer) {
        if (creative) return stack;
        if (!bottle || stack.getDamageValue() + 1 >= DrinkItem.SIPS) return new ItemStack(emptyContainer.get());
        stack.setDamageValue(stack.getDamageValue() + 1);
        return stack;
    }

    static void eatSample(Player player, Level world, ItemStack stack, FoodProperties food) {
        // 标准 eat 对这一口触发使用统计及 CriteriaTriggers.CONSUME_ITEM，随后才扣样本。
        // 保留物品与全部原组件，仅在样本上附当口营养；不把拿在手里的瓶/杯/桶吃掉。
        ItemStack sample = cn.blockforge.orient.framework.compat.LegacyGame.copyCount(stack, 1);
        // mryt233 改：Diet Forge 在饮用完成事件读原栈的实际食物属性，不直接调用任何 Diet API。
        player.eat(world, sample);
    }
}
