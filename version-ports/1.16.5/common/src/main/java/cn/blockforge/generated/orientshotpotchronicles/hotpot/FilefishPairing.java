// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** 对真实锅槽完成事件标记；烤制或仅具有红汤颜色的食物不获赠标记。 */
public final class FilefishPairing {
    private FilefishPairing() { }

    static void mark(ItemStack raw, ItemStack result, SoupDef soup) {
        if (!cn.blockforge.orient.framework.compat.LegacyGame.is(result, HotPotContent.COOKED_PEELED_FILEFISH)) return;
        if (qualifies(raw, result, soup, Config.filefishPairingEnabled())) {
            cn.blockforge.orient.framework.compat.ItemData.set(result, HotPotContent.RED_BROTH_FILEFISH, true);
        } else {
            cn.blockforge.orient.framework.compat.ItemData.remove(result, HotPotContent.RED_BROTH_FILEFISH);
        }
    }

    static boolean qualifies(ItemStack raw, ItemStack result, SoupDef soup, boolean enabled) {
        return enabled && cn.blockforge.orient.framework.compat.LegacyGame.is(raw, HotPotContent.PEELED_FILEFISH) && cn.blockforge.orient.framework.compat.LegacyGame.is(result, HotPotContent.COOKED_PEELED_FILEFISH)
            && soup != null && SoupBase.SPICY.def().id().equals(soup.id());
    }

    public static boolean active(ItemStack stack) {
        return cn.blockforge.orient.framework.compat.LegacyGame.is(stack, HotPotContent.COOKED_PEELED_FILEFISH)
            && Boolean.TRUE.equals(cn.blockforge.orient.framework.compat.ItemData.get(stack, HotPotContent.RED_BROTH_FILEFISH)) && Config.filefishPairingEnabled();
    }

    public static void apply(ItemStack stack, LivingEntity diner) {
        if (!active(stack)) return;
        int ticks = Config.filefishPairingTicks();
        if (ticks > 0) {
            diner.addEffect(new MobEffectInstance(MobEffects.REGENERATION, ticks, Config.filefishPairingLevel() - 1));
        }
    }
}
