package cn.blockforge.orient.framework.compat;

import com.mojang.serialization.Codec;
import java.util.Objects;

/** 有类型的物品 NBT 键，不占用原版注册表。作者：mryt233 */
public final class ItemDataKey<T> {
        private final java.lang.String name;
        private final com.mojang.serialization.Codec<T> codec;
        public java.lang.String name() { return name; }
        public com.mojang.serialization.Codec<T> codec() { return codec; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            ItemDataKey value = (ItemDataKey) other;
            return true && java.util.Objects.equals(name, value.name) && java.util.Objects.equals(codec, value.codec);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(name);
            hash = 31 * hash + java.util.Objects.hashCode(codec);
            return hash;
        }
        @Override public String toString() { return "ItemDataKey[" + "name=" + name + ", codec=" + codec + "]"; }

    public ItemDataKey (java.lang.String name, com.mojang.serialization.Codec<T> codec) {
        Objects.requireNonNull(name);
        Objects.requireNonNull(codec);
    
            this.name = name;
            this.codec = codec;
        }
}
