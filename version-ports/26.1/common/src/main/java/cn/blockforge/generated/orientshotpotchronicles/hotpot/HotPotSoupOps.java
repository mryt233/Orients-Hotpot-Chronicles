// mryt233 改：0.4.2-beta 适配 26.1。
// 作者：mryt233；mryt233 改（2026-11-11）
// mryt233 改：26.1 原版 API。
package cn.blockforge.generated.orientshotpotchronicles.hotpot;
// mryt233 改：批 2B 专属操作音效。

import cn.blockforge.generated.orientshotpotchronicles.hotpot.api.HotpotScreens;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.core.component.DataComponents;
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
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import static cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotBlockEntity.key;
import static cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotBlockEntity.consumeHand;

/** 汤的操作与汤面状态；查询仍由 HotPotSoup 负责。 */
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
            be.getLevel().setBlock(be.getBlockPos(), updated, Block.UPDATE_CLIENTS);
        } else if (state.getBlock() instanceof HotPotBlock) {
            BlockState updated = state.setValue(HotPotBlock.HAS_SOUP, be.hasSoup())
                .setValue(HotPotBlock.SOUP, visual)
                .setValue(HotPotBlock.BOILING, be.hasFire() && be.hasSoup());
            be.getLevel().setBlock(be.getBlockPos(), updated, Block.UPDATE_CLIENTS);
        }
    }

    static void useWithChopsticks(HotPotBlockEntity be, Player player) {
        if (be.getLevel() == null || be.getLevel().isClientSide() || !be.hasPot()) {
            return;
        }
        if (player instanceof ServerPlayer sp) {
            HotpotScreens.openPot(sp, be);
        }
    }

    static boolean canScoopWith(HotPotBlockEntity be, ItemStack stack) {
        return stack.is(Items.BUCKET);
    }

    static boolean scoopSoup(HotPotBlockEntity be, Player player, InteractionHand hand) {
        return be.scoopSoup(player, hand, PotLayout.SIDE_A);
    }

    static boolean scoopSoup(HotPotBlockEntity be, Player player, InteractionHand hand, int side) {
        if (be.getLevel() == null || be.getLevel().isClientSide() || !be.hasPot()) {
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
            player.sendOverlayMessage(Component.translatable(key("msg.no_soup_to_scoop")));
            return false;
        }
        if (!stack.is(soup.remainder())) {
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
        // mryt233 改（2026-11-10，r147）：红汤用岩浆灌桶声，改成读 isSpicy() 属性
        SoundEvent sound = soup.spicy() ? SoundEvents.BUCKET_FILL_LAVA
            : soup.remainder() == Items.BOWL ? SoundEvents.BOTTLE_FILL : SoundEvents.BUCKET_FILL;
        be.getLevel().playSound(null, be.getBlockPos(), sound, SoundSource.BLOCKS, 1.0F, 1.0F);
        be.markDirtyAndSync();
        return true;
    }

    record Serving(List<ItemStack> food, float xp) { }

    static Serving scoopCooked(HotPotBlockEntity be, int bigCell, int shown) {
        List<ItemStack> scooped = new ArrayList<>();
        float xp = 0;
        List<Integer> order = new ArrayList<>();
        // 鸳鸯 / 田字锅只盛和准星那一边同一种汤底里的菜（两边汤底一样就都能盛；用户定）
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
        scooped.add(food.copyWithCount(1));
        if (food.getCount() == 1) {
            be.slots.ingredients().setItem(slot, ItemStack.EMPTY);
            be.resetSlot(slot, ItemStack.EMPTY);
        } else {
            ItemStack remaining = food.copyWithCount(food.getCount() - 1);
            be.slots.ingredients().setItem(slot, remaining);
            be.slots.tracked()[slot] = remaining.copy();
        }
        return xp;
    }

    static boolean serveWithBowl(HotPotBlockEntity be, Player player, InteractionHand hand, int bigCell) {
        if (be.getLevel() == null || be.getLevel().isClientSide() || !be.hasPot()) {
            return false;
        }
        ItemStack held = player.getItemInHand(hand);
        Serving serving = scoopCooked(be, bigCell, be.shownIn(player, bigCell));
        List<ItemStack> scooped = serving.food();
        float xp = serving.xp();
        ItemStack result;
        if (!scooped.isEmpty()) {
            result = new ItemStack(Items.BOWL);
            result.set(DataComponents.CONTAINER,
                ItemContainerContents.fromItems(scooped));
            PlateItem.syncPlateModel(result);
            // mryt233 改：已合计本碗实际盛出的各份经验，只入账一次，余数留在这口锅中。
            if (xp > 0) HotPotCookingRun.grantExperience(be, xp, 1);
            be.getLevel().playSound(null, be.getBlockPos(), SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.35F, 1.2F);
        } else if (Soups.byIndex(be.bowlSoup(bigCell)) != null) {
            // mryt233 改（2026-11-05）：盛出来的红汤碗带着这一边的辣度档位，喝的时候按它给效果（r136a）
            // mryt233 改（2026-11-10，r147）：红汤判断改成读 isSpicy() 属性
            // mryt233 改（2026-11-13，4F-3）：优先专属碗，否则走通用汤碗 + soup 组件
            SoupDef bowl = Soups.byIndex(be.bowlSoup(bigCell));
            ItemStack bowlStack = Soups.bowlStack(bowl);
            if (bowlStack.isEmpty()) {
                player.sendOverlayMessage(Component.translatable(key("msg.bowl_nothing")));
                return false;
            }
            result = bowlStack;
            if (bowl.spicy()) {
                int spicy = be.spicyOfSide(be.soupSideOf(bigCell, be.bowlSoup(bigCell)));
                if (spicy > 0) {
                    result.set(HotPotContent.SPICY_LEVEL, spicy);
                }
            }
            be.getLevel().playSound(null, be.getBlockPos(), SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
        } else {
            player.sendOverlayMessage(Component.translatable(key("msg.bowl_nothing")));
            return false;
        }
        player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, result));
        be.markDirtyAndSync();
        // mryt233 改：奖励函数可换手或拆锅，交付并同步后再通知。
        if (!scooped.isEmpty()) {
            HotPotCriterion.fire(player, "pot_cooked");
            // mryt233 改（2026-11-05，r136a）：碗里盛到的熟虾也算「煮虾」成就。
            // pot_cooked 之外再记一次；豆腐块是煮过头的，盛到碗里不再另记（免得重复触发）
            for (ItemStack food : scooped) {
                if (food.is(HotPotContent.COOKED_SHRIMP) || food.is(HotPotContent.COOKED_PEELED_SHRIMP)
                    || food.is(HotPotContent.COOKED_SHRIMP_PASTE)) {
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
        if (be.getLevel() == null || be.getLevel().isClientSide() || !be.hasPot()) {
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
                player.sendOverlayMessage(Component.translatable(key("msg.base_needs_clear")));
                return false;
            }
            // mryt233 改（2026-11-10）：锅底料只能加进清汤——清汤是唯一允许当底子的汤，这里保留按具体汤底判断
            if (current != Soups.indexOf(Soups.clear())) {
                player.sendOverlayMessage(Component.translatable(key("msg.base_only_clear")));
                return false;
            }
            be.setBaseOfSide(side, Soups.indexOf(soup));
            be.setSpicyOfSide(side, 0);   // mryt233 改（2026-11-05）：换汤底，辣度回到 0 档（r136a）
            consumeHand(player, hand, Items.AIR);
            be.updateSoupVisual();
            be.getLevel().playSound(null, be.getBlockPos(), SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.5F, 1.3F);
            be.markDirtyAndSync();
            return true;
        }
        if (be.baseOfSide(side) != SoupIds.EMPTY) {
            player.sendOverlayMessage(Component.translatable(key("msg.already_soup")));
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
