// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import cn.blockforge.orient.framework.compat.ByteBufCodecs;
import cn.blockforge.orient.framework.compat.StreamCodec;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Objects;

/**
 * 桌子与备菜架的可换材质物品组件载荷：记录桌面（{@code top}）、底座（{@code base}）、
 * 迁移保留高桌中圈（{@code legacyRing}）与旧预设防刷锁（{@code topLegacy} / {@code baseLegacy}）。
 * 未知第三方模组方块 ID 原样持久保存不丢失。作者：mryt233
 */
public final class TableMaterialData {
        private final java.lang.String top;
        private final java.lang.String base;
        private final java.lang.String legacyRing;
        private final boolean topLegacy;
        private final boolean baseLegacy;
        public java.lang.String top() { return top; }
        public java.lang.String base() { return base; }
        public java.lang.String legacyRing() { return legacyRing; }
        public boolean topLegacy() { return topLegacy; }
        public boolean baseLegacy() { return baseLegacy; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            TableMaterialData value = (TableMaterialData) other;
            return true && java.util.Objects.equals(top, value.top) && java.util.Objects.equals(base, value.base) && java.util.Objects.equals(legacyRing, value.legacyRing) && java.util.Objects.equals(topLegacy, value.topLegacy) && java.util.Objects.equals(baseLegacy, value.baseLegacy);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(top);
            hash = 31 * hash + java.util.Objects.hashCode(base);
            hash = 31 * hash + java.util.Objects.hashCode(legacyRing);
            hash = 31 * hash + java.util.Objects.hashCode(topLegacy);
            hash = 31 * hash + java.util.Objects.hashCode(baseLegacy);
            return hash;
        }
        @Override public String toString() { return "TableMaterialData[" + "top=" + top + ", base=" + base + ", legacyRing=" + legacyRing + ", topLegacy=" + topLegacy + ", baseLegacy=" + baseLegacy + "]"; }

    public static final TableMaterialData EMPTY = new TableMaterialData("", "", "", false, false);

    public static final Codec<TableMaterialData> CODEC = RecordCodecBuilder.create(instance ->
        instance.group(
            Codec.STRING.optionalFieldOf("top", "").forGetter(TableMaterialData::top),
            Codec.STRING.optionalFieldOf("base", "").forGetter(TableMaterialData::base),
            Codec.STRING.optionalFieldOf("legacy_ring", "").forGetter(TableMaterialData::legacyRing),
            Codec.BOOL.optionalFieldOf("top_legacy", false).forGetter(TableMaterialData::topLegacy),
            Codec.BOOL.optionalFieldOf("base_legacy", false).forGetter(TableMaterialData::baseLegacy)
        ).apply(instance, TableMaterialData::new));

    public static final StreamCodec<ByteBuf, TableMaterialData> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.STRING_UTF8, TableMaterialData::top,
        ByteBufCodecs.STRING_UTF8, TableMaterialData::base,
        ByteBufCodecs.STRING_UTF8, TableMaterialData::legacyRing,
        ByteBufCodecs.BOOL, TableMaterialData::topLegacy,
        ByteBufCodecs.BOOL, TableMaterialData::baseLegacy,
        TableMaterialData::new);

    public TableMaterialData (java.lang.String top, java.lang.String base, java.lang.String legacyRing, boolean topLegacy, boolean baseLegacy) {
        top = safeId(top);
        base = safeId(base);
        legacyRing = safeId(legacyRing);
    
            this.top = top;
            this.base = base;
            this.legacyRing = legacyRing;
            this.topLegacy = topLegacy;
            this.baseLegacy = baseLegacy;
        }

    private static String safeId(String raw) {
        return raw == null ? "" : raw.trim();
    }

    public boolean hasAny() {
        return !top.isEmpty() || !base.isEmpty() || !legacyRing.isEmpty() || topLegacy || baseLegacy;
    }

    public static TableMaterialData fromLegacyPreset(TableMaterials.Preset preset, boolean tall) {
        Objects.requireNonNull(preset, "preset");
        if (tall) {
            return new TableMaterialData(preset.topId(), preset.tallWallId(), preset.tallRingId(), true, true);
        }
        return new TableMaterialData(preset.topId(), preset.lowBaseId(), "", true, true);
    }

    public TableMaterialData withTop(String topId, boolean legacy) {
        return new TableMaterialData(topId, base, legacyRing, legacy, baseLegacy);
    }

    public TableMaterialData withBase(String baseId, boolean legacy) {
        return new TableMaterialData(top, baseId, "", topLegacy, legacy);
    }
}
