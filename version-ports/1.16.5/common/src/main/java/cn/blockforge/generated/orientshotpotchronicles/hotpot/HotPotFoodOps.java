// mryt233 改：0.4.3-beta 适配 1.16.5。
// 作者：mryt233；mryt233 改（2026-11-11）
package cn.blockforge.generated.orientshotpotchronicles.hotpot;
// mryt233 改：批 2B 专属操作音效。

import cn.blockforge.orient.framework.compat.DataComponents;
import cn.blockforge.orient.framework.compat.ItemContainerContents;
import cn.blockforge.orient.framework.compat.ItemData;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import static cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotBlockEntity.SLOTS;
import static cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotBlockEntity.consumeHand;
import static cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotBlockEntity.key;

/** 下锅、取件与经验结算；原实体保留公开入口（1.20.1 适配）。 */
final class HotPotFoodOps {
    private HotPotFoodOps() { }

    static boolean insertHeld(HotPotBlockEntity be, Player player, ItemStack chopsticks, int slot) {
        if (be.getLevel() == null || be.getLevel().isClientSide || !be.hasPot()) {
            return false;
        }
        ItemStack food = Chopsticks.held(chopsticks);
        if (!HotPotCooking.acceptable(be.getLevel(), food)) {
            player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(key("msg.cannot_cook")), true);
            return false;
        }
        if (slot < 0 || slot >= SLOTS) {
            player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(key("msg.cell_full")), true);
            return false;
        }
        if (!be.slots.ingredients().getItem(slot).isEmpty()) {
            player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(key("msg.slot_occupied")), true);
            return false;
        }
        be.slots.ingredients().setItem(slot, cn.blockforge.orient.framework.compat.LegacyGame.copyCount(food, 1));
        Chopsticks.hold(chopsticks, ItemStack.EMPTY);
        be.onSlotStackChanged(slot);
        playSingleDrop(be);
        return true;
    }

    static boolean pourPlate(HotPotBlockEntity be, Player player, InteractionHand hand) {
        if (be.getLevel() == null || be.getLevel().isClientSide || !be.hasPot()) {
            return false;
        }
        ItemStack held = player.getItemInHand(hand);
        // mryt233 改（4H）：统一走 TableObjects 门面判断可自动摆上桌且非整件摆放的容器
        PlateBlock plateBlock = TableObjects.placedFor(held);
        if (plateBlock == null || TableObjects.keepsSelf(held)) {
            return false;
        }
        ItemContainerContents contents = ItemData.getOrDefault(held,
            DataComponents.CONTAINER, ItemContainerContents.EMPTY);
        NonNullList<ItemStack> foods = NonNullList.withSize(plateBlock.size().capacity(), ItemStack.EMPTY);
        contents.copyInto(foods);
        if (foods.stream().allMatch(ItemStack::isEmpty)) {
            player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(key("msg.plate_empty")), true);
            return false;
        }
        int moved = 0;
        for (int i = 0; i < foods.size(); i++) {
            ItemStack food = foods.get(i);
            if (food.isEmpty() || !HotPotCooking.acceptable(be.getLevel(), food)) {
                continue;
            }
            int slot = be.randomEmptySlot();
            if (slot < 0) {
                break;
            }
            be.slots.ingredients().setItem(slot, cn.blockforge.orient.framework.compat.LegacyGame.copyCount(food, 1));
            be.onSlotStackChanged(slot);
            foods.set(i, ItemStack.EMPTY);
            moved++;
        }
        if (moved == 0) {
            player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(key("msg.plate_nothing_to_pour")), true);
            return false;
        }
        ItemStack plate = held.getCount() > 1 ? held.split(1) : held;
        ItemData.set(plate, DataComponents.CONTAINER,
            ItemContainerContents.fromItems(foods));
        PlateItem.syncPlateModel(plate);
        if (plate != held && !player.inventory.add(plate)) {
            player.drop(plate, false);
        }
        be.getLevel().playSound(null, be.getBlockPos(), SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.4F, 1.4F);
        return true;
    }

    static boolean insertIngredient(HotPotBlockEntity be, Player player, InteractionHand hand) {
        int slot = be.firstEmptySlot();
        if (slot < 0) {
            player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(key("msg.pot_full")), true);
            return false;
        }
        return be.insertIngredient(player, hand, slot);
    }

    static boolean insertIngredient(HotPotBlockEntity be, Player player, InteractionHand hand, int slot) {
        if (be.getLevel() == null || be.getLevel().isClientSide || !be.hasPot()) {
            return false;
        }
        ItemStack handStack = player.getItemInHand(hand);
        if (!HotPotCooking.acceptable(be.getLevel(), handStack)) {
            return false;
        }
        if (slot < 0 || slot >= SLOTS) {
            player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(key("msg.cell_full")), true);
            return false;
        }
        if (!be.slots.ingredients().getItem(slot).isEmpty()) {
            player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(key("msg.slot_occupied")), true);
            return false;
        }
        be.slots.ingredients().setItem(slot, cn.blockforge.orient.framework.compat.LegacyGame.copyCount(handStack, 1));
        consumeHand(player, hand, Items.AIR);
        be.onSlotStackChanged(slot);
        playSingleDrop(be);
        return true;
    }

    static boolean collectCookedSlot(HotPotBlockEntity be, Player player, int slot) {
        return collectPortions(be, player, slot) > 0;
    }

    private static int collectPortions(HotPotBlockEntity be, Player player, int slot) {
        // mryt233 改（2026-11-05，r136a）：捞起来的是熟虾 / 热豆腐块，记一条对应的成就
        ItemStack taking = slot >= 0 && slot < SLOTS ? be.slots.ingredients().getItem(slot) : ItemStack.EMPTY;
        int delivered = be.transferCookedSlot(player, slot);
        if (delivered > 0) {
            HotPotCriterion.fire(player, "pot_cooked");
            HotPotCookingRun.fireTakeCriteria(player, taking);
            be.finishCollection();
        }
        return delivered;
    }

    static boolean pickWithChopsticks(HotPotBlockEntity be, Player player, ItemStack chopsticks, int slot) {
        if (be.getLevel() == null || be.getLevel().isClientSide || slot < 0 || slot >= SLOTS || !be.slots.cooked()[slot]
            || chopsticks.isEmpty() || !Chopsticks.held(chopsticks).isEmpty()) {
            return false;
        }
        ItemStack stored = be.slots.ingredients().getItem(slot);
        if (stored.isEmpty()) {
            return false;
        }
        takeOne(be, player, slot, stored, chopsticks);
        return true;
    }

    // mryt233 改：夹菜和挑战共用一次扣槽。奖励可以同步取菜、换料甚至拆锅，通知之后不再写旧槽。
    private static ItemStack takeOne(HotPotBlockEntity be, Player player, int slot, ItemStack stored, ItemStack chopsticks) {
        float slotXp = be.slots.xpValue()[slot];
        ItemStack single = cn.blockforge.orient.framework.compat.LegacyGame.copyCount(stored, 1);
        if (stored.getCount() > 1) {
            ItemStack rest = cn.blockforge.orient.framework.compat.LegacyGame.copyCount(stored, stored.getCount() - 1);
            be.slots.ingredients().setItem(slot, rest);
            be.slots.tracked()[slot] = rest.copy();
        } else {
            be.slots.ingredients().setItem(slot, ItemStack.EMPTY);
            be.resetSlot(slot, ItemStack.EMPTY);
        }
        if (!chopsticks.isEmpty()) Chopsticks.hold(chopsticks, single);
        HotPotCookingRun.grantExperience(be, slotXp, 1);
        if (!be.isRemoved()) {
            if (chopsticks.isEmpty()) be.finishCollection();
            else be.markDirtyAndSync();
        }
        HotPotCookingRun.fireTakeCriteria(player, single);
        HotPotCriterion.fire(player, "pot_cooked");
        return single;
    }

    static boolean pickShown(HotPotBlockEntity be, Player player, ItemStack chopsticks, int bigCell) {
        int shown = be.shownIn(player, bigCell);
        if (shown >= 0) {
            if (!be.slots.cooked()[shown]) {
                player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(key("msg.not_cooked_yet")), true);
                return true;
            }
            return be.pickWithChopsticks(player, chopsticks, shown);
        }
        return be.pickWithChopsticks(player, chopsticks, be.firstCookedSlotInCell(bigCell));
    }

    static int shownIn(HotPotBlockEntity be, Player player, int bigCell) {
        int shown = ChopsticksAim.take(player, be.getBlockPos());
        return shown >= 0 && shown < SLOTS && be.firstSlotInCell(bigCell, slot -> slot == shown) == shown
            && !be.slots.ingredients().getItem(shown).isEmpty() ? shown : -1;
    }

    static boolean collectShown(HotPotBlockEntity be, Player player, int bigCell) {
        return collectShown(be, player, bigCell, null);
    }

    static boolean collectShown(HotPotBlockEntity be, Player player, int bigCell,
                                java.util.function.Consumer<Player> onHotDelivery) {
        int shown = be.shownIn(player, bigCell);
        if (shown >= 0) {
            if (!be.slots.cooked()[shown]) {
                player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(key("msg.not_cooked_yet")), true);
                return true;
            }
        } else shown = be.firstCookedSlotInCell(bigCell);
        if (onHotDelivery == null) return be.collectCookedSlot(player, shown);
        int side = shown < 0 ? PotLayout.NONE : be.layout().sideOfSlot(shown);
        // 发物可能把原本空着的快捷栏填上；在交付前记录实际操作手。
        boolean hotBareHand = player.getMainHandItem().isEmpty() && side >= 0
            && be.baseOfSide(side) != SoupIds.EMPTY && be.isHeated();
        int delivered = collectPortions(be, player, shown);
        if (hotBareHand && delivered > 0) onHotDelivery.accept(player);
        return delivered > 0;
    }

    static int transferCookedSlot(HotPotBlockEntity be, Player player, int slot) {
        if (be.getLevel() == null || be.getLevel().isClientSide || slot < 0 || slot >= SLOTS || !be.slots.cooked()[slot]) {
            return 0;
        }
        ItemStack stored = be.slots.ingredients().getItem(slot);
        if (stored.isEmpty()) {
            be.resetSlot(slot, ItemStack.EMPTY);
            return 0;
        }

        float slotXp = be.slots.xpValue()[slot];
        int duration = be.slots.cookDur()[slot], overcookTotal = be.slots.overcookTotal()[slot];
        int overcook = be.slots.overcook()[slot];
        // 不用 copyAndEmpty()：它会把库存里那个 ItemStack 对象自己清成 0 个。
        // 只要该对象被别处共享（旧存档、第三方配方缓存等），就会连带抹掉其它槽位。
        // 这里只接管一份拷贝，再显式把锅格置空。
        ItemStack moved = stored.copy();
        be.slots.ingredients().setItem(slot, ItemStack.EMPTY);
        be.resetSlot(slot, ItemStack.EMPTY);

        int total = moved.getCount();
        ItemStack remainder = moved.copy();
        player.inventory.add(remainder);
        int delivered = total - remainder.getCount();
        if (!remainder.isEmpty()) {
            ItemEntity dropped = new ItemEntity(be.getLevel(),
                be.getBlockPos().getX() + 0.5, be.getBlockPos().getY() + 1.15, be.getBlockPos().getZ() + 0.5,
                remainder.copy());
            dropped.setDeltaMovement(0.0, 0.16, 0.0);
            dropped.setDefaultPickUpDelay();
            dropped.setThrower(player.getUUID());
            if (be.getLevel().addFreshEntity(dropped)) {
                delivered += remainder.getCount();
            } else {
                be.slots.ingredients().setItem(slot, remainder.copy());
                be.slots.tracked()[slot] = remainder.copy();
                be.slots.cooked()[slot] = true;
                be.slots.doneness()[slot] = HotPotCooking.FULL_DONE;
                be.slots.xpValue()[slot] = slotXp;
                be.slots.cookDur()[slot] = duration;
                be.slots.overcookTotal()[slot] = overcookTotal;
                be.slots.overcook()[slot] = overcook;
            }
        }
        if (delivered > 0) {
            HotPotCookingRun.grantExperience(be, slotXp, delivered);
        }
        return delivered;
    }

    static void finishCollection(HotPotBlockEntity be) {
        be.getLevel().playSound(null, be.getBlockPos(), SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.35F, 1.2F);
        be.markDirtyAndSync();
    }

    static void grantTakeXp(HotPotBlockEntity be, Player player, int slot, int count) {
        HotPotCookingRun.grantTakeXp(be, player, slot, count);
    }

    static int countCooked(HotPotBlockEntity be) {
        if (be == null || !be.hasPot()) {
            return 0;
        }
        int total = 0;
        for (int s = 0; s < SLOTS; s++) {
            if (be.slots.cooked()[s]) {
                ItemStack stack = be.slots.ingredients().getItem(s);
                if (!stack.isEmpty()) {
                    total += stack.getCount();
                }
            }
        }
        return total;
    }

    /** 小游戏实时消耗 1 份锅内熟食：原子取出 1 件并结算出锅经验，避免刷物。 */
    static ItemStack consumeOneCooked(HotPotBlockEntity be, Player player) {
        if (be == null || be.getLevel() == null || be.getLevel().isClientSide || !be.hasPot()) {
            return ItemStack.EMPTY;
        }
        for (int slot = 0; slot < SLOTS; slot++) {
            if (!be.slots.cooked()[slot]) {
                continue;
            }
            ItemStack stored = be.slots.ingredients().getItem(slot);
            if (stored.isEmpty()) {
                be.resetSlot(slot, ItemStack.EMPTY);
                continue;
            }
            return takeOne(be, player, slot, stored, ItemStack.EMPTY);
        }
        return ItemStack.EMPTY;
    }
    // mryt233 改：单件下锅减轻拾取声，夹取本身不播放。
    private static void playSingleDrop(HotPotBlockEntity be) {
        be.getLevel().playSound(null, be.getBlockPos(), SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.35F, 1.35F);
    }
}
