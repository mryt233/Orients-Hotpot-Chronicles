package cn.blockforge.orient.framework.compat;

/** 1.20.1 CustomModelData 仍为单个整数。作者：mryt233 */
public final class CustomModelData {
        private final int value;
        public CustomModelData(int value) {
            this.value = value;
        }
        public int value() { return value; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            CustomModelData value = (CustomModelData) other;
            return true && java.util.Objects.equals(value, value.value);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(value);
            return hash;
        }
        @Override public String toString() { return "CustomModelData[" + "value=" + value + "]"; }
 }
