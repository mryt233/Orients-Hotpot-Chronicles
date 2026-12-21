// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot.adapter;

import net.minecraft.world.item.ItemStack;

/**
 * {@code Items} 里的一条：{@code Slot} 字段有没有、值是几、物品是什么。
 */
public final class StoredItem {
        private final boolean hasSlot;
        private final int slot;
        private final net.minecraft.world.item.ItemStack stack;
        public StoredItem(boolean hasSlot, int slot, net.minecraft.world.item.ItemStack stack) {
            this.hasSlot = hasSlot;
            this.slot = slot;
            this.stack = stack;
        }
        public boolean hasSlot() { return hasSlot; }
        public int slot() { return slot; }
        public net.minecraft.world.item.ItemStack stack() { return stack; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            StoredItem value = (StoredItem) other;
            return true && java.util.Objects.equals(hasSlot, value.hasSlot) && java.util.Objects.equals(slot, value.slot) && java.util.Objects.equals(stack, value.stack);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(hasSlot);
            hash = 31 * hash + java.util.Objects.hashCode(slot);
            hash = 31 * hash + java.util.Objects.hashCode(stack);
            return hash;
        }
        @Override public String toString() { return "StoredItem[" + "hasSlot=" + hasSlot + ", slot=" + slot + ", stack=" + stack + "]"; }

}
