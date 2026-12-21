// mryt233 改：0.4.3-beta 适配 1.16.5。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

// mryt233 改（2026-11-11）：仅将槽位字段访问转给 HotPotSlots，职责与执行顺序不变。
// mryt233 改（2026-11-11）：限定类名改用 import，逻辑不变。
// mryt233 改（2026-11-11）：第三批 3G 存读档改走适配小包，键名与结构不变。
import cn.blockforge.generated.orientshotpotchronicles.hotpot.adapter.BeIo;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.adapter.StoreReader;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.adapter.StoredItem;
import java.util.Arrays;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

/**
 * 锅的存档读写（从 {@link HotPotBlockEntity} 抽出来）：
 * 汤底、81 格食材、熟度、经验。方块存档和「装着东西的锅」物品共用这一份格式（1.20.1 适配）。
 * 作者：mryt233
 */
public final class HotPotStorage {
    /** 存档里每边汤底的字段名（第 0 边沿用老存档的 Base）。 */
    static final String[] BASE_KEYS = {"Base", "BaseB", "BaseC", "BaseD"};
    /** 存档里每边红汤辣度档位的字段名，第 0 边沿用老式短名 Spicy。 */
    static final String[] SPICY_KEYS = {"Spicy", "SpicyB", "SpicyC", "SpicyD"};
    static final String[] STORAGE_KEYS = {
        "Base", "BaseB", "BaseC", "BaseD",
        "Soup", "SoupB", "SoupC", "SoupD",
        "Spicy", "SpicyB", "SpicyC", "SpicyD",
        "Doneness", "DonenessFraction", "CookDuration", "OvercookTotal", "Cooked", "Overcook", "SlotXp", "PendingXp", "Items"
    };

    private HotPotStorage() {
    }

    /** 写锅里的东西。 */
    static void write(HotPotBlockEntity be, CompoundTag nbt) {
        int slots = HotPotBlockEntity.SLOTS;
        for (String key : BASE_KEYS) {
            nbt.remove(key);
        }
        BeIo.write(nbt, w -> {
            for (int side = 0; side < be.bases.length; side++) {
                SoupIds.write(w, side, be.bases[side]);
                w.putInt(SPICY_KEYS[side], be.spicyLevels[side]);
            }
            w.putIntArray("Doneness", be.slots.doneness().clone());
            // mryt233 改：可选快照，老存档缺项留给首个有世界的服务端刻补齐。
            w.putIntArray("CookDuration", be.slots.cookDur().clone());
            w.putIntArray("OvercookTotal", be.slots.overcookTotal().clone());
            long[] fraction = new long[slots];
            boolean partial = false;
            for (int i = 0; i < slots; i++) {
                fraction[i] = Double.doubleToLongBits(be.slots.fraction()[i]);
                partial |= fraction[i] != 0L;
            }
            if (partial) nbt.putLongArray("DonenessFraction", fraction);
            else nbt.remove("DonenessFraction");
            byte[] cookedBytes = new byte[slots];
            for (int i = 0; i < slots; i++) {
                cookedBytes[i] = (byte) (be.slots.cooked()[i] ? 1 : 0);
            }
            w.putByteArray("Cooked", cookedBytes);
            w.putIntArray("Overcook", be.slots.overcook().clone());
            int[] xp = new int[slots];
            for (int i = 0; i < slots; i++) {
                xp[i] = Math.round(be.slots.xpValue()[i] * 100F);
            }
            w.putIntArray("SlotXp", xp);
            w.putFloat("PendingXp", be.slots.pendingXp());
            NonNullList<ItemStack> list = NonNullList.withSize(slots, ItemStack.EMPTY);
            for (int i = 0; i < slots; i++) {
                list.set(i, be.slots.ingredients().getItem(i));
            }
            w.putItems(list);
        });
    }

    /** 读锅里的东西；读完顺手修复方块状态。 */
    static void read(HotPotBlockEntity be, CompoundTag nbt) {
        int slots = HotPotBlockEntity.SLOTS;
        BeIo.read(nbt, r -> {
            for (int side = 0; side < be.bases.length; side++) {
                be.bases[side] = SoupIds.read(r, side);
                int spicy = r.getInt(SPICY_KEYS[side], 0);
                be.spicyLevels[side] = Math.max(0, Math.min(3, spicy));
            }
            Arrays.fill(be.slots.doneness(), 0);
            int[] loaded = r.getIntArray("Doneness");
            System.arraycopy(loaded, 0, be.slots.doneness(), 0, Math.min(loaded.length, slots));
            long[] fraction = nbt.getLongArray("DonenessFraction");
            for (int i = 0; i < slots; i++) {
                double value = i < fraction.length ? Double.longBitsToDouble(fraction[i]) : 0;
                be.slots.fraction()[i] = value > 0 && value < 1 ? value : 0;
            }
            Arrays.fill(be.slots.cooked(), false);
            byte[] cookedBytes = r.getByteArray("Cooked");
            for (int i = 0; i < slots; i++) {
                be.slots.cooked()[i] = i < cookedBytes.length && cookedBytes[i] != 0;
            }
            Arrays.fill(be.slots.overcook(), 0);
            int[] overdue = r.getIntArray("Overcook");
            System.arraycopy(overdue, 0, be.slots.overcook(), 0, Math.min(overdue.length, slots));
            Arrays.fill(be.slots.xpValue(), 0F);
            int[] xp = r.getIntArray("SlotXp");
            for (int i = 0; i < Math.min(xp.length, slots); i++) {
                be.slots.xpValue()[i] = xp[i] / 100F;
            }
            be.slots.pendingXp(r.getFloat("PendingXp", 0F));
            loadIngredients(be, r);
        });
        int[] durations = nbt.getIntArray("CookDuration");
        int[] totals = nbt.getIntArray("OvercookTotal");
        // 兼容处理：旧版本或异常网络包可能曾把堆叠数量写入锅槽；加载时按物理槽语义截断，
        // 但保留每份物品自身的 NBT / Data Component，避免生熟状态被粗暴合并。
        for (int i = 0; i < slots; i++) {
            ItemStack stack = be.slots.ingredients().getItem(i);
            be.slots.tracked()[i] = stack.copy();
            be.slots.cookDur()[i] = !stack.isEmpty() && i < durations.length ? Math.max(0, durations[i]) : 0;
            be.slots.overcookTotal()[i] = !stack.isEmpty() && i < totals.length ? Math.max(0, totals[i]) : 0;
        }
        be.markNeedsVisualRepair();
        be.repairVisualState();
    }

    private static void loadIngredients(HotPotBlockEntity be, StoreReader reader) {
        int slots = HotPotBlockEntity.SLOTS;
        be.slots.ingredients().clearContent();
        int sequential = 0;
        for (StoredItem entry : reader.items()) {
            int slot = entry.hasSlot() ? entry.slot() : sequential;
            ItemStack stack = entry.stack();
            if (slot >= 0 && slot < slots && !stack.isEmpty()) {
                if (stack.getCount() > 1) {
                    stack = cn.blockforge.orient.framework.compat.LegacyGame.copyCount(stack, 1);
                }
                be.slots.ingredients().setItem(slot, stack);
            }
            sequential++;
        }
    }
}
