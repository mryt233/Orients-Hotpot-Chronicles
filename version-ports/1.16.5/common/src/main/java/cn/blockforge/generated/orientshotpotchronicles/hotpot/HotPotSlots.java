// mryt233 改：0.4.3-beta 适配 1.16.5。
// 作者：mryt233；mryt233 改（2026-11-11）
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import cn.blockforge.orient.framework.compat.PlayerCompat;
import java.util.Arrays;
import java.util.function.IntPredicate;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import static cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotBlockEntity.SLOTS;

/** 81 格并行状态、槽位查找与 Container 规则；不负责存档格式（mryt233 改：1.20.1 适配）。 */
final class HotPotSlots implements Container {
    private final HotPotBlockEntity pot;
    private final SimpleContainer ingredients = new SimpleContainer(SLOTS);
    private final int[] doneness = new int[SLOTS];
    private final double[] fraction = new double[SLOTS];
    private final int[] cookDur = new int[SLOTS];
    // mryt233 改：一份食材的基础时长和久煮总时长不随配置换代；0 仅表示旧档待补。
    private final int[] overcookTotal = new int[SLOTS];
    // mryt233 改（2026-11-10）：只在修订号变化时重算，doneness 始终保留千分比。
    private long cookRevision = -1;
    private final float[] xpValue = new float[SLOTS];
    private final boolean[] cooked = new boolean[SLOTS];
    /**
    * mryt233 改（2026-11-04）：熟了以后还在锅里继续煮的刻数（豆腐煮过头碎成豆腐块用）。
    * 只对登记过 `HotPotCooking.overcook` 的熟食累加；煮熟那一刻清 0，取走 / 换掉时一起重置。存档里是 Overcook 数组。
    */
    private final int[] overcook = new int[SLOTS];
    private final ItemStack[] tracked = new ItemStack[SLOTS];
    private float pendingXp = 0F;
    /**
    * 格子可能被外部动过（界面、漏斗、其他模组走 Container 接口，或原地改了物品数量后 setChanged）。
    * 只有它为 true 时服务端 tick 才逐格比较找变化，不再每刻扫 81 格（mryt233 2026-11-01，代码检查 W4）。
    */
    private boolean slotsTouched = true;
    // mryt233 改：漏斗拒收时紧接着写回原份。熟度、经验仍在原槽，不复制也不存盘。
    private int extractedSlot = -1;
    private long extractedAt;
    // mryt233 改：候选与当前库存、熟旗标同源，不存盘，不绑定某一种锅型。
    private boolean candidatesDirty = true;
    private final long[] rawCandidates = new long[2];
    private final long[] cookedCandidates = new long[2];

    HotPotSlots(HotPotBlockEntity pot) {
        this.pot = pot;
        Arrays.fill(tracked, ItemStack.EMPTY);
        ingredients.addListener(ignored -> touch());
    }

    SimpleContainer ingredients() { return ingredients; }
    int[] doneness() { return doneness; }
    double[] fraction() { return fraction; }

    void advanceCook(int slot, float power, float soup) {
        double delta = (double) HotPotCooking.FULL_DONE * Math.max(.1F, power) * Math.max(.1F, soup)
            / Math.max(1, cookDur[slot]) + fraction[slot];
        int whole = (int) Math.floor(delta + 1.e-10);
        doneness[slot] = Math.min(HotPotCooking.FULL_DONE, doneness[slot] + whole);
        fraction[slot] = doneness[slot] == HotPotCooking.FULL_DONE ? 0 : Math.max(0, delta - whole);
    }

    int[] cookDur() { return cookDur; }
    int[] overcookTotal() { return overcookTotal; }
    float[] xpValue() { return xpValue; }
    boolean[] cooked() { return cooked; }
    int[] overcook() { return overcook; }
    ItemStack[] tracked() { return tracked; }
    long cookRevision() { return cookRevision; }
    void cookRevision(long value) { cookRevision = value; }
    float pendingXp() { return pendingXp; }
    void pendingXp(float value) { pendingXp = value; }

    void touch() {
        // 成功抽取会调用源容器 setChanged；其他写入也会结束这次尝试。
        extractedSlot = -1;
        slotsTouched = true;
        candidatesDirty = true;
    }

    private void collectCandidates() {
        Arrays.fill(rawCandidates, 0L);
        Arrays.fill(cookedCandidates, 0L);
        for (int slot = 0; slot < SLOTS; slot++) {
            long bit = 1L << (slot & 63);
            if (cooked[slot]) cookedCandidates[slot >>> 6] |= bit;
            else if (!ingredients.getItem(slot).isEmpty()) rawCandidates[slot >>> 6] |= bit;
        }
        candidatesDirty = false;
    }

    void replaceCooked(int slot, ItemStack stored) {
        boolean wasDirty = candidatesDirty;
        ingredients.setItem(slot, stored);
        tracked[slot] = stored.copy();
        cooked[slot] = true;
        if (!wasDirty) {
            int word = slot >>> 6;
            long bit = 1L << (slot & 63);
            rawCandidates[word] &= ~bit;
            cookedCandidates[word] |= bit;
            candidatesDirty = false;
        }
    }

    boolean candidatesDirty() { return candidatesDirty; }

    // mryt233 改：不额外扫描库存。熟食即使在空烧时仍需走久煮判定。
    boolean hasCandidates(boolean canCookRaw) {
        if (candidatesDirty) collectCandidates();
        return (cookedCandidates[0] | cookedCandidates[1]) != 0L
            || canCookRaw && (rawCandidates[0] | rawCandidates[1]) != 0L;
    }

    long cookCandidates(PotLayout layout, int wetSides, int word, boolean canCookRaw) {
        if (candidatesDirty) collectCandidates();
        return cookedCandidates[word] | (canCookRaw ? rawCandidates[word] & layout.wetSlots(wetSides, word) : 0L);
    }

    boolean hasRawIn(PotLayout layout, int wetSides) {
        if (wetSides == 0) return false;
        if (candidatesDirty) collectCandidates();
        for (int word = 0; word < rawCandidates.length; word++) {
            long bits = rawCandidates[word] & layout.wetSlots(wetSides, word);
            while (bits != 0) {
                int slot = (word << 6) + Long.numberOfTrailingZeros(bits);
                // Container 栈可原地耗尽；过期的正命中不能点火。
                if (!cooked[slot] && !ingredients.getItem(slot).isEmpty()) return true;
                bits &= bits - 1;
            }
        }
        return false;
    }
    @Override
    public void setChanged() { pot.setChanged(); }

    void trackSlotChanges() {
        extractedSlot = -1;
        if (!slotsTouched) {
            return;
        }
        slotsTouched = false;
        for (int i = 0; i < SLOTS; i++) {
            ItemStack stack = ingredients.getItem(i);
            ItemStack snapshot = tracked[i];
            if (snapshot == null || !cn.blockforge.orient.framework.compat.LegacyGame.sameItemAndTag(snapshot, stack)) {
                resetSlot(i, stack);
                pot.syncPending = true;
            }
        }
    }

    void recomputeCookTimes() {
        cookRevision = HotPotCooking.cookRevision();
        for (int i = 0; i < SLOTS; i++) {
            ItemStack stack = ingredients.getItem(i);
            if (!stack.isEmpty() && cookDur[i] <= 0) {
                if (!cooked[i]) {
                    cookDur[i] = HotPotCooking.cookTicks(pot.getLevel(), stack);
                } else if (cn.blockforge.orient.framework.compat.LegacyGame.is(stack, HotPotContent.HOT_TOFU)) {
                    cookDur[i] = Config.tofuCookTicks(HotPotContent.TOFU_COOK_TICKS);
                } else {
                    PotBoilingRecipe recipe = HotPotRecipes.overcooking(pot.getLevel(), stack);
                    cookDur[i] = recipe == null ? 1 : recipe.cookTicks().orElse(1);
                }
            }
        }
    }

    void resetSlot(int slot, ItemStack stack) {
        candidatesDirty = true;
        tracked[slot] = stack.copy();
        doneness[slot] = 0;
        fraction[slot] = 0;
        cooked[slot] = false;
        overcook[slot] = 0;
        xpValue[slot] = 0F;
        cookDur[slot] = stack.isEmpty() ? 0 : HotPotCooking.cookTicks(pot.getLevel(), stack);
        overcookTotal[slot] = 0;
        if (!stack.isEmpty()) {
            if (cn.blockforge.orient.framework.compat.LegacyGame.is(stack, HotPotContent.COLD_TOFU)) {
                overcookTotal[slot] = HotPotCooking.overcookTicks(pot.getLevel(), HotPotContent.HOT_TOFU);
            } else {
                PotBoilingRecipe recipe = HotPotRecipes.boiling(pot.getLevel(), stack);
                if (recipe != null && recipe.hasOvercookResult()) {
                    overcookTotal[slot] = recipe.overcookTicks().orElse(HotPotCooking.DEFAULT_OVERCOOK_TICKS);
                }
            }
        }
    }

    void onSlotStackChanged(int slot) {
        if (slot >= 0 && slot < SLOTS) {
            resetSlot(slot, ingredients.getItem(slot));
            pot.markDirtyAndSync();
        }
    }

    void onSlotEmptied(int slot) {
        if (slot >= 0 && slot < SLOTS && ingredients.getItem(slot).isEmpty()) {
            resetSlot(slot, ItemStack.EMPTY);
            pot.markDirtyAndSync();
        }
    }

    int filledSlots() {
        int n = 0;
        for (int i = 0; i < SLOTS; i++) {
            if (!ingredients.getItem(i).isEmpty()) {
                n++;
            }
        }
        return n;
    }

    int firstEmptySlot() {
        PotLayout layout = pot.layout();
        for (int slot = 0; slot < SLOTS; slot++) {
            if (ingredients.getItem(slot).isEmpty() && layout.sideOfSlot(slot) != PotLayout.NONE) {
                return slot;
            }
        }
        return -1;
    }

    boolean hasRawIngredient() {
        for (int i = 0; i < SLOTS; i++) {
            if (!cooked[i] && !ingredients.getItem(i).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    int randomEmptySlot() {
        int[] open = new int[9];
        int n = 0;
        for (int cell = 0; cell < 9; cell++) {
            if (firstEmptySlotInCell(cell) >= 0) {
                open[n++] = cell;
            }
        }
        return n == 0 ? -1 : firstEmptySlotInCell(open[pot.getLevel().random.nextInt(n)]);
    }

    int firstEmptySlotInCell(int bigCell) {
        return firstSlotInCell(bigCell, slot -> ingredients.getItem(slot).isEmpty());
    }

    int firstCookedSlotInCell(int bigCell) {
        return firstSlotInCell(bigCell, slot -> cooked[slot] && !ingredients.getItem(slot).isEmpty());
    }

    int firstSlotInCell(int bigCell, IntPredicate matches) {
        PotLayout layout = pot.layout();
        if (bigCell < 0 || bigCell > 8 || !layout.usesCell(bigCell)) {
            return -1;
        }
        if (layout.multiSoup()) {
            // 鸳鸯 / 田字锅：锅里这个位置轮流显示的是归到它的那些小格（PotLayout.spotOfSlot）
            for (int slot = 0; slot < SLOTS; slot++) {
                if (layout.spotOfSlot(slot) == bigCell && matches.test(slot)) {
                    return slot;
                }
            }
            return -1;
        }
        int baseRow = (bigCell / 3) * 3;
        int baseCol = (bigCell % 3) * 3;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                int slot = (baseRow + row) * 9 + baseCol + col;
                if (matches.test(slot)) {
                    return slot;
                }
            }
        }
        return -1;
    }

    @Override
    public int getContainerSize() {
        return SLOTS;
    }

    @Override
    public boolean isEmpty() {
        return ingredients.isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        return ingredients.getItem(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        extractedSlot = -1;
        ItemStack result = ingredients.removeItem(slot, amount);
        if (!result.isEmpty()) {
            pot.markDirtyAndSync();
            if (cooked[slot] && result.getCount() == 1 && ingredients.getItem(slot).isEmpty()
                    && pot.getLevel() != null) {
                extractedSlot = slot;
                extractedAt = pot.getLevel().getGameTime();
            }
        }
        return result;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack result = ingredients.removeItemNoUpdate(slot);
        if (!result.isEmpty()) {
            pot.markDirtyAndSync();
        }
        return result;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (slot < 0 || slot >= SLOTS) {
            return;
        }
        // 面板的每个格子代表一份食材。无论调用方是普通点击、Shift
        // 快速移动还是旧存档恢复，都不允许把多份物品压进同一个物理槽。
        ItemStack single = stack.isEmpty() ? ItemStack.EMPTY : cn.blockforge.orient.framework.compat.LegacyGame.copyCount(stack, 1);
        boolean returned = slot == extractedSlot && cooked[slot] && ingredients.getItem(slot).isEmpty()
            && pot.getLevel() != null && pot.getLevel().getGameTime() == extractedAt
            && stack.getCount() == 1 && cn.blockforge.orient.framework.compat.LegacyGame.sameItemAndTag(tracked[slot], stack);
        ingredients.setItem(slot, single);
        if (returned) pot.markDirtyAndSync();
        else onSlotStackChanged(slot);
    }

    @Override
    public boolean stillValid(Player player) {
        net.minecraft.world.level.Level level = pot.getLevel();
        return level != null && level == player.level && !pot.isRemoved() && pot.hasPot()
            && PlayerCompat.canInteractWithBlock(player, pot.getBlockPos(), 5.0) && level.hasChunkAt(pot.getBlockPos())
            && level.getBlockEntity(pot.getBlockPos()) == pot;
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return pot.getLevel() != null && slot >= 0 && slot < SLOTS && pot.hasPot()
            && ingredients.getItem(slot).isEmpty() && !cooked[slot]
            && pot.layout().sideOfSlot(slot) != PotLayout.NONE
            && HotPotCooking.acceptable(pot.getLevel(), stack);
    }

    public boolean canTakeItem(Container target, int slot, ItemStack stack) {
        return slot >= 0 && slot < SLOTS && cooked[slot];
    }

    @Override
    public void clearContent() {
        ingredients.clearContent();
        for (int i = 0; i < SLOTS; i++) {
            resetSlot(i, ItemStack.EMPTY);
        }
        pot.markDirtyAndSync();
    }
}
