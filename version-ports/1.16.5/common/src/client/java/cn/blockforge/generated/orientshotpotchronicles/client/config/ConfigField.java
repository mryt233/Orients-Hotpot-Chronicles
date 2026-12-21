// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client.config;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.DrinkKind;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPot;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.Seasoning;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.SoupDef;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.Soups;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** 作者：mryt233；2026-11-11：设置字段规格及文案。 */
public final class ConfigField {
    private ConfigField() { }
    /** 数值单位：决定数值后面的单位字（秒 / 倍 / 点 / 级 / 格 / tick）。 */
    // mryt233 改：新增 BLOCK("block") 单位。
    public enum Unit {
        TICK("tick"), MULTIPLIER("multiplier"), POINTS("point"), LEVEL("level"), BLOCK("block"), PLAIN("");

        private final String key;

        Unit(String key) {
            this.key = key;
        }

        public String langKey() {
            return "text." + HotPot.MOD_ID + ".config.unit." + key;
        }
    }

    /** 字段控件类型：数值、布尔开关、枚举选择。 */
    public enum Kind {
        NUMBER, BOOLEAN, CHOICE
    }

    /** 一个可调的配置项：路径、控件类型、范围/选项、单位、行名、悬停说明键、行图标。 */
    public static final class Field {
        private final java.lang.String[] path;
        private final cn.blockforge.generated.orientshotpotchronicles.client.config.ConfigField.Kind kind;
        private final boolean integer;
        private final double min;
        private final double max;
        private final double step;
        private final cn.blockforge.generated.orientshotpotchronicles.client.config.ConfigField.Unit unit;
        private final java.lang.String[] options;
        private final net.minecraft.network.chat.Component label;
        private final java.lang.String helpKey;
        private final net.minecraft.world.item.ItemStack icon;
        public Field(java.lang.String[] path, cn.blockforge.generated.orientshotpotchronicles.client.config.ConfigField.Kind kind, boolean integer, double min, double max, double step, cn.blockforge.generated.orientshotpotchronicles.client.config.ConfigField.Unit unit, java.lang.String[] options, net.minecraft.network.chat.Component label, java.lang.String helpKey, net.minecraft.world.item.ItemStack icon) {
            this.path = path;
            this.kind = kind;
            this.integer = integer;
            this.min = min;
            this.max = max;
            this.step = step;
            this.unit = unit;
            this.options = options;
            this.label = label;
            this.helpKey = helpKey;
            this.icon = icon;
        }
        public java.lang.String[] path() { return path; }
        public cn.blockforge.generated.orientshotpotchronicles.client.config.ConfigField.Kind kind() { return kind; }
        public boolean integer() { return integer; }
        public double min() { return min; }
        public double max() { return max; }
        public double step() { return step; }
        public cn.blockforge.generated.orientshotpotchronicles.client.config.ConfigField.Unit unit() { return unit; }
        public java.lang.String[] options() { return options; }
        public net.minecraft.network.chat.Component label() { return label; }
        public java.lang.String helpKey() { return helpKey; }
        public net.minecraft.world.item.ItemStack icon() { return icon; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            Field value = (Field) other;
            return true && java.util.Objects.equals(path, value.path) && java.util.Objects.equals(kind, value.kind) && java.util.Objects.equals(integer, value.integer) && java.util.Objects.equals(min, value.min) && java.util.Objects.equals(max, value.max) && java.util.Objects.equals(step, value.step) && java.util.Objects.equals(unit, value.unit) && java.util.Objects.equals(options, value.options) && java.util.Objects.equals(label, value.label) && java.util.Objects.equals(helpKey, value.helpKey) && java.util.Objects.equals(icon, value.icon);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(path);
            hash = 31 * hash + java.util.Objects.hashCode(kind);
            hash = 31 * hash + java.util.Objects.hashCode(integer);
            hash = 31 * hash + java.util.Objects.hashCode(min);
            hash = 31 * hash + java.util.Objects.hashCode(max);
            hash = 31 * hash + java.util.Objects.hashCode(step);
            hash = 31 * hash + java.util.Objects.hashCode(unit);
            hash = 31 * hash + java.util.Objects.hashCode(options);
            hash = 31 * hash + java.util.Objects.hashCode(label);
            hash = 31 * hash + java.util.Objects.hashCode(helpKey);
            hash = 31 * hash + java.util.Objects.hashCode(icon);
            return hash;
        }
        @Override public String toString() { return "Field[" + "path=" + path + ", kind=" + kind + ", integer=" + integer + ", min=" + min + ", max=" + max + ", step=" + step + ", unit=" + unit + ", options=" + options + ", label=" + label + ", helpKey=" + helpKey + ", icon=" + icon + "]"; }

        public Field(String[] path, boolean integer, double min, double max, double step, Unit unit,
                     Component label, String helpKey, ItemStack icon) {
            this(path, Kind.NUMBER, integer, min, max, step, unit, null, label, helpKey, icon);
        }

        public String key() {
            return String.join(".", path);
        }

        public boolean isNumeric() {
            return kind == Kind.NUMBER;
        }
    }

    /** 「高级」页里的一个可折叠分组。 */
    public static final class Section {
        private final java.lang.String titleKey;
        private final java.util.List<cn.blockforge.generated.orientshotpotchronicles.client.config.ConfigField.Field> fields;
        public Section(java.lang.String titleKey, java.util.List<cn.blockforge.generated.orientshotpotchronicles.client.config.ConfigField.Field> fields) {
            this.titleKey = titleKey;
            this.fields = fields;
        }
        public java.lang.String titleKey() { return titleKey; }
        public java.util.List<cn.blockforge.generated.orientshotpotchronicles.client.config.ConfigField.Field> fields() { return fields; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            Section value = (Section) other;
            return true && java.util.Objects.equals(titleKey, value.titleKey) && java.util.Objects.equals(fields, value.fields);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(titleKey);
            hash = 31 * hash + java.util.Objects.hashCode(fields);
            return hash;
        }
        @Override public String toString() { return "Section[" + "titleKey=" + titleKey + ", fields=" + fields + "]"; }

    }

    /** 列表里的一行（数值项），行高按名字换行后的行数算。 */
    public static final class Row {
        private final cn.blockforge.generated.orientshotpotchronicles.client.config.ConfigField.Field field;
        private final java.util.List<net.minecraft.util.FormattedCharSequence> lines;
        private final int height;
        public Row(cn.blockforge.generated.orientshotpotchronicles.client.config.ConfigField.Field field, java.util.List<net.minecraft.util.FormattedCharSequence> lines, int height) {
            this.field = field;
            this.lines = lines;
            this.height = height;
        }
        public cn.blockforge.generated.orientshotpotchronicles.client.config.ConfigField.Field field() { return field; }
        public java.util.List<net.minecraft.util.FormattedCharSequence> lines() { return lines; }
        public int height() { return height; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            Row value = (Row) other;
            return true && java.util.Objects.equals(field, value.field) && java.util.Objects.equals(lines, value.lines) && java.util.Objects.equals(height, value.height);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(field);
            hash = 31 * hash + java.util.Objects.hashCode(lines);
            hash = 31 * hash + java.util.Objects.hashCode(height);
            return hash;
        }
        @Override public String toString() { return "Row[" + "field=" + field + ", lines=" + lines + ", height=" + height + "]"; }

    }

    /** 列表里的分组标题行。 */
    public static final class Header {
        private final java.lang.String titleKey;
        private final int count;
        private final int height;
        public Header(java.lang.String titleKey, int count, int height) {
            this.titleKey = titleKey;
            this.count = count;
            this.height = height;
        }
        public java.lang.String titleKey() { return titleKey; }
        public int count() { return count; }
        public int height() { return height; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            Header value = (Header) other;
            return true && java.util.Objects.equals(titleKey, value.titleKey) && java.util.Objects.equals(count, value.count) && java.util.Objects.equals(height, value.height);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(titleKey);
            hash = 31 * hash + java.util.Objects.hashCode(count);
            hash = 31 * hash + java.util.Objects.hashCode(height);
            return hash;
        }
        @Override public String toString() { return "Header[" + "titleKey=" + titleKey + ", count=" + count + ", height=" + height + "]"; }

    }

    // ------------------------------------------------------------ 语言键

    public static String k(String suffix) {
        return "text." + HotPot.MOD_ID + ".config." + suffix;
    }

    public static Component prop(String name) {
        return new net.minecraft.network.chat.TranslatableComponent(k("prop." + name));
    }

    public static final Component DOT = new net.minecraft.network.chat.TextComponent(" · ");

    public static Component soupName(SoupDef base) {
        return new net.minecraft.network.chat.TranslatableComponent("text." + HotPot.MOD_ID + ".soup." + base.key());
    }

    public static Component fuelName(String id) {
        return new net.minecraft.network.chat.TranslatableComponent("text." + HotPot.MOD_ID + ".fuel." + id);
    }

    public static Component seasoningName(Seasoning seasoning) {
        return new net.minecraft.network.chat.TranslatableComponent("text." + HotPot.MOD_ID + ".seasoning." + seasoning.id());
    }

    public static Component drinkName(DrinkKind kind) {
        return new net.minecraft.network.chat.TranslatableComponent("item." + HotPot.MOD_ID + "." + kind.id());
    }

    // ------------------------------------------------------------ 数值项

    public static Field field(String path, boolean integer, double min, double max, double step, Unit unit,
                        Component label, String helpProp) {
        return field(path, integer, min, max, step, unit, label, helpProp, ItemStack.EMPTY);
    }

    public static Field field(String path, boolean integer, double min, double max, double step, Unit unit,
                        Component label, String helpProp, ItemStack icon) {
        return new Field(path.split("\\."), Kind.NUMBER, integer, min, max, step, unit, null, label, k("help." + helpProp), icon);
    }

    public static Field toggle(String path, Component label, String helpProp) {
        return new Field(path.split("\\."), Kind.BOOLEAN, true, 0, 1, 1, Unit.PLAIN, null, label, k("help." + helpProp), ItemStack.EMPTY);
    }

    public static Field choice(String path, String[] options, Component label, String helpProp) {
        return new Field(path.split("\\."), Kind.CHOICE, true, 0, Math.max(0, options.length - 1), 1, Unit.PLAIN,
            options, label, k("help." + helpProp), ItemStack.EMPTY);
    }

}
