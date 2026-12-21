// mryt233 改：0.4.3-beta 适配 1.16.5。
// 作者：mryt233；mryt233 改（2026-11-11）
package cn.blockforge.generated.orientshotpotchronicles.hotpot;
// mryt233 改：批 2B 专属操作音效。

import cn.blockforge.generated.orientshotpotchronicles.hotpot.api.HotpotScreens;
import cn.blockforge.orient.framework.compat.DataComponents;
import cn.blockforge.orient.framework.compat.ItemContainerContents;
import cn.blockforge.orient.framework.compat.ItemData;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import static cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotBlockEntity.consumeHand;
import static cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotBlockEntity.key;

/** 汤的操作与汤面状态；查询仍由 HotPotSoup 负责（1.20.1 适配）。 */
final class HotPotSoupOps {
    private HotPotSoupOps() { }

    static void clearSoupState(HotPotBlockEntity be) {
        Arrays.fill(be.bases, "");
        Arrays.fill(be.spicyLevels, 0);   // mryt233 改（2026-11-05）：汤底没了，辣度一起归零（r136a）
        be.updateSoupVisual();
        be.markDirtyAndSync();
    }

    static void updateSoupVisual(HotPotBlockEntity be) {
        if (be.getLevel() == null) {
            return;
        }
        SoupVisual visual = be.blockSoupVisual();
        BlockState state = be.getLevel().getBlockState(be.getBlockPos());
        if (StoveBlock.isStove(state)) {
            StovePot pot = state.getValue(StoveBlock.POT);
            BlockState updated = state.setValue(StoveBlock.POT, pot.withSoup(be.hasSoup()))
                .setValue(StoveBlock.SOUP, visual);
            be.getLevel().setBlock(be.getBlockPos(), updated, cn.blockforge.orient.framework.compat.LegacyGame.NOTIFY_CLIENTS);
        } else if (state.getBlock() instanceof HotPotBlock) {
            BlockState updated = state.setValue(HotPotBlock.HAS_SOUP, be.hasSoup())
                .setValue(HotPotBlock.SOUP, visual)
                .setValue(HotPotBlock.BOILING, be.hasFire() && be.hasSoup());
            be.getLevel().setBlock(be.getBlockPos(), updated, cn.blockforge.orient.framework.compat.LegacyGame.NOTIFY_CLIENTS);
        }
    }

    static void useWithChopsticks(HotPotBlockEntity be, Player player) {
        if (be.getLevel() == null || be.getLevel().isClientSide || !be.hasPot()) {
            return;
        }
        if (player instanceof ServerPlayer) {
            HotpotScreens.openPot(((ServerPlayer) player), be);
        }
    }

    static boolean canScoopWith(HotPotBlockEntity be, ItemStack stack) {
        return cn.blockforge.orient.framework.compat.LegacyGame.is(stack, Items.BUCKET);
    }

    static boolean scoopSoup(HotPotBlockEntity be, Player player, InteractionHand hand) {
        return be.scoopSoup(player, hand, PotLayout.SIDE_A);
    }

    static boolean scoopSoup(HotPotBlockEntity be, Player player, InteractionHand hand, int side) {
        if (be.getLevel() == null || be.getLevel().isClientSide || !be.hasPot()) {
            return false;
        }
        if (!be.layout().multiSoup()) {
            side = PotLayout.SIDE_A;
        }
        ItemStack stack = player.getItemInHand(hand);
        SoupDef soup = Soups.byIndex(be.baseOfSide(side));
        if (soup == null && be.baseOfSide(side) == SoupIds.UNKNOWN) {
            be.dropContents(side);
            be.setBaseOfSide(side, SoupIds.EMPTY);
            be.setSpicyOfSide(side, 0);
            be.updateSoupVisual();
            be.getLevel().playSound(null, be.getBlockPos(), SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.6F, 1.0F);
            be.markDirtyAndSync();
            return true;
        }
        if (soup == null) {
            player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(key("msg.no_soup_to_scoop")), true);
            return false;
        }
        if (!cn.blockforge.orient.framework.compat.LegacyGame.is(stack, soup.remainder())) {
            // 菌汤：桶装不了蘑菇煲，就是把汤倒掉，桶还是空桶（r99）
            be.dropContents(side);
            be.setBaseOfSide(side, -1);
            be.setSpicyOfSide(side, 0);   // mryt233 改（2026-11-05）：倒掉汤底，辣度归零（r136a）
            be.updateSoupVisual();
            be.getLevel().playSound(null, be.getBlockPos(), SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.6F, 1.0F);
            be.markDirtyAndSync();
            return true;
        }
        be.dropContents(side);
        be.setBaseOfSide(side, -1);
        be.setSpicyOfSide(side, 0);   // mryt233 改（2026-11-05）：舀走汤底，辣度归零（r136a）
        be.updateSoupVisual();
        player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(soup.source())));
        SoundEvent sound = soup.spicy() ? SoundEvents.BUCKET_FILL_LAVA
            : soup.remainder() == Items.BOWL ? SoundEvents.BOTTLE_FILL : SoundEvents.BUCKET_FILL;
        be.getLevel().playSound(null, be.getBlockPos(), sound, SoundSource.BLOCKS, 1.0F, 1.0F);
        be.markDirtyAndSync();
        return true;
    }

    static final class Serving {
        private final java.util.List<net.minecraft.world.item.ItemStack> food;
        private final float xp;
        Serving(java.util.List<net.minecraft.world.item.ItemStack> food, float xp) {
            this.food = food;
            this.xp = xp;
        }
        public java.util.List<net.minecraft.world.item.ItemStack> food() { return food; }
        public float xp() { return xp; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            Serving value = (Serving) other;
            return true && java.util.Objects.equals(food, value.food) && java.util.Objects.equals(xp, value.xp);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(food);
            hash = 31 * hash + java.util.Objects.hashCode(xp);
            return hash;
        }
        @Override public String toString() { return "Serving[" + "food=" + food + ", xp=" + xp + "]"; }
 }

    static Serving scoopCooked(HotPotBlockEntity be, int bigCell, int shown) {
        List<ItemStack> scooped = new ArrayList<>();
        float xp = 0;
        List<Integer> order = new ArrayList<>();
        int soupSide = be.layout().sideOfCell(Math.max(0, bigCell));
        String soup = soupSide == PotLayout.NONE ? "" : be.bases[soupSide];
        for (int i = 0; i < 9; i++) {
            int cell = (Math.max(0, bigCell) + i) % 9;
            if (be.layout().usesCell(cell) && (!be.layout().multiSoup() || SoupIds.same(be.bases[be.layout().sideOfCell(cell)], soup))) {
                order.add(cell);
            }
        }
        // mryt233 改：每个槽一次只盛一份；异常余栈不能在本次遍历再中选。
        boolean[] taken = new boolean[HotPotBlockEntity.SLOTS];
        if (shown >= 0 && shown < taken.length && be.slots.cooked()[shown]
                && !be.slots.ingredients().getItem(shown).isEmpty()) {
            xp += scoopSlot(be, shown, scooped, taken);
        }
        for (int cell : order) {
            while (scooped.size() < 3) {
                int slot = be.firstSlotInCell(cell, i -> !taken[i] && be.slots.cooked()[i]
                    && !be.slots.ingredients().getItem(i).isEmpty());
                if (slot < 0) break;
                xp += scoopSlot(be, slot, scooped, taken);
            }
            if (scooped.size() == 3) break;
        }
        return new Serving(scooped, xp);
    }

    private static float scoopSlot(HotPotBlockEntity be, int slot, List<ItemStack> scooped, boolean[] taken) {
        ItemStack food = be.slots.ingredients().getItem(slot);
        float xp = be.slots.xpValue()[slot];
        taken[slot] = true;
        scooped.add(cn.blockforge.orient.framework.compat.LegacyGame.copyCount(food, 1));
        if (food.getCount() == 1) {
            be.slots.ingredients().setItem(slot, ItemStack.EMPTY);
            be.resetSlot(slot, ItemStack.EMPTY);
        } else {
            ItemStack remaining = cn.blockforge.orient.framework.compat.LegacyGame.copyCount(food, food.getCount() - 1);
            be.slots.ingredients().setItem(slot, remaining);
            be.slots.tracked()[slot] = remaining.copy();
        }
        return xp;
    }

    static boolean serveWithBowl(HotPotBlockEntity be, Player player, InteractionHand hand, int bigCell) {
        if (be.getLevel() == null || be.getLevel().isClientSide || !be.hasPot()) {
            return false;
        }
        ItemStack held = player.getItemInHand(hand);
        Serving serving = scoopCooked(be, bigCell, be.shownIn(player, bigCell));
        List<ItemStack> scooped = serving.food();
        float xp = serving.xp();
        ItemStack result;
        if (!scooped.isEmpty()) {
            result = new ItemStack(Items.BOWL);
            ItemData.set(result, DataComponents.CONTAINER,
                ItemContainerContents.fromItems(scooped));
            PlateItem.syncPlateModel(result);
            // mryt233 改：已合计本碗实际盛出的各份经验，只入账一次，余数留在这口锅中。
            if (xp > 0) HotPotCookingRun.grantExperience(be, xp, 1);
            be.getLevel().playSound(null, be.getBlockPos(), SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.35F, 1.2F);
        } else if (Soups.byIndex(be.bowlSoup(bigCell)) != null) {
            SoupDef bowl = Soups.byIndex(be.bowlSoup(bigCell));
            ItemStack bowlStack = Soups.bowlStack(bowl);
            if (bowlStack.isEmpty()) {
                player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(key("msg.bowl_nothing")), true);
                return false;
            }
            result = bowlStack;
            if (bowl.spicy()) {
                int spicy = be.spicyOfSide(be.soupSideOf(bigCell, be.bowlSoup(bigCell)));
                if (spicy > 0) {
                    ItemData.set(result, HotPotContent.SPICY_LEVEL, spicy);
                }
            }
            be.getLevel().playSound(null, be.getBlockPos(), SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
        } else {
            player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(key("msg.bowl_nothing")), true);
            return false;
        }
        player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, result));
        be.markDirtyAndSync();
        // mryt233 改：奖励函数可换手或拆锅，交付并同步后再通知。
        if (!scooped.isEmpty()) {
            HotPotCriterion.fire(player, "pot_cooked");
            for (ItemStack food : scooped) {
                if (cn.blockforge.orient.framework.compat.LegacyGame.is(food, HotPotContent.COOKED_SHRIMP) || cn.blockforge.orient.framework.compat.LegacyGame.is(food, HotPotContent.COOKED_PEELED_SHRIMP)
                    || cn.blockforge.orient.framework.compat.LegacyGame.is(food, HotPotContent.COOKED_SHRIMP_PASTE)) {
                    HotPotCriterion.fire(player, "cook_shrimp");
                }
            }
        }
        return true;
    }

    static boolean pourSoup(HotPotBlockEntity be, Player player, InteractionHand hand) {
        return be.pourSoup(player, hand, PotLayout.SIDE_A);
    }

    static boolean pourSoup(HotPotBlockEntity be, Player player, InteractionHand hand, int side) {
        if (be.getLevel() == null || be.getLevel().isClientSide || !be.hasPot()) {
            return false;
        }
        if (!be.layout().multiSoup()) {
            side = PotLayout.SIDE_A;
        }
        ItemStack stack = player.getItemInHand(hand);
        SoupDef soup = Soups.fromStack(stack);
        if (soup == null) {
            return false;
        }
        // mryt233 改：明确登记为直倒的碗装汤不能走「往清汤里加锅底料」的分支。
        Item directRemainder = SoupBase.directSourceRemainder(stack, soup);
        if (directRemainder == null && soup.isAdditive(stack)) {
            // 锅底料（番茄 / 三鲜）：只能加进清汤里，把这边的清汤变成这种汤；没汤先倒清汤，别的汤（含已经加过的）不能再加（用户 2026-10-26）
            int current = be.baseOfSide(side);
            if (current < 0) {
                player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(key("msg.base_needs_clear")), true);
                return false;
            }
            if (current != Soups.indexOf(Soups.clear())) {
                player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(key("msg.base_only_clear")), true);
                return false;
            }
            be.setBaseOfSide(side, Soups.indexOf(soup));
            be.setSpicyOfSide(side, 0);
            consumeHand(player, hand, Items.AIR);
            be.updateSoupVisual();
            be.getLevel().playSound(null, be.getBlockPos(), SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.5F, 1.3F);
            be.markDirtyAndSync();
            return true;
        }
        if (be.baseOfSide(side) != SoupIds.EMPTY) {
            player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent(key("msg.already_soup")), true);
            return false;
        }
        be.setBaseOfSide(side, Soups.indexOf(soup));
        be.setSpicyOfSide(side, 0);   // mryt233 改（2026-11-05）：倒新汤，辣度回到 0 档（微辣）（r136a）
        Item remainder = directRemainder != null ? directRemainder : soup.remainder();
        consumeHand(player, hand, remainder);
        be.updateSoupVisual();
        be.getLevel().playSound(null, be.getBlockPos(), SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.15F);
        be.markDirtyAndSync();
        return true;
    }

    static int soupSideOf(HotPotBlockEntity be, int bigCell, int soupId) {
        PotLayout layout = be.layout();
        int aimed = layout.sideOfCell(Math.max(0, bigCell));
        if (aimed != PotLayout.NONE && be.baseOfSide(aimed) == soupId) {
            return aimed;
        }
        for (int side = 0; side < layout.sides(); side++) {
            if (be.baseOfSide(side) == soupId) {
                return side;
            }
        }
        return aimed;
    }

    static SoupVisual soupVisual(HotPotBlockEntity be) {
        return HotPotSoup.visual(be);
    }

    static int baseOfSide(HotPotBlockEntity be, int side) {
        return HotPotSoup.baseOfSide(be, side);
    }

    static void setBaseOfSide(HotPotBlockEntity be, int side, int id) {
        HotPotSoup.setBaseOfSide(be, side, id);
    }

    static SoupDef soupForSlot(HotPotBlockEntity be, int slot) {
        return HotPotSoup.forSlot(be, slot);
    }

    static int bowlSoup(HotPotBlockEntity be, int bigCell) {
        return HotPotSoup.bowlSoup(be, bigCell);
    }

    static SoupVisual blockSoupVisual(HotPotBlockEntity be) {
        return HotPotSoup.blockVisual(be);
    }
}
