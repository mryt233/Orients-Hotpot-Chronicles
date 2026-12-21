package cn.blockforge.orient.framework.compat;

import net.minecraft.resources.ResourceLocation;

/** 载荷标识的 1.20.1 兼容契约。作者：mryt233 */
public interface CustomPacketPayload {
    Type<? extends CustomPacketPayload> type();

    final class Type<T extends CustomPacketPayload> {
        private final net.minecraft.resources.ResourceLocation id;
        public Type(net.minecraft.resources.ResourceLocation id) {
            this.id = id;
        }
        public net.minecraft.resources.ResourceLocation id() { return id; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            Type value = (Type) other;
            return true && java.util.Objects.equals(id, value.id);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(id);
            return hash;
        }
        @Override public String toString() { return "Type[" + "id=" + id + "]"; }
 }
}
