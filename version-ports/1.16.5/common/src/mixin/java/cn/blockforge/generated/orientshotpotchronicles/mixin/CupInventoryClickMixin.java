// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.mixin;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.CupItem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 仅接管鼠标持瓶（桶）右键空杯的操作，其他点击保留原版逻辑。 */
@Mixin(AbstractContainerMenu.class)
abstract class CupInventoryClickMixin {
    @Inject(method = "clicked", at = @At("HEAD"), cancellable = true)
    private void hotpot$pourCup(int index, int button, ClickType click, Player player, CallbackInfoReturnable<ItemStack> result) {
        AbstractContainerMenu menu = (AbstractContainerMenu) (Object) this;
        if (click != ClickType.PICKUP || button != 1 || index < 0 || index >= menu.slots.size()) return;
        Slot target = menu.getSlot(index);
        ItemStack cup = target.getItem();
        if (!CupItem.isEmptyCup(cup)) return;
        ItemStack previous = cup.copy();
        if (CupItem.pourFromCursor(cup, player.inventory.getCarried(), target, player)) {
            result.setReturnValue(previous);
        }
    }
}
