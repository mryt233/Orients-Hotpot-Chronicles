// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;

/** 供数据包与子模组共用的备菜架规则，不接受仅能在一端执行的回调。 */
public final class RackRuleDef {
        private final net.minecraft.resources.ResourceLocation id;
        private final cn.blockforge.generated.orientshotpotchronicles.hotpot.RackRuleDef.Target target;
        private final java.lang.String match;
        private final int priority;
        private final cn.blockforge.generated.orientshotpotchronicles.hotpot.RackRuleDef.Patch base;
        private final java.util.Map<cn.blockforge.generated.orientshotpotchronicles.hotpot.PrepRackBlock.Kind, cn.blockforge.generated.orientshotpotchronicles.hotpot.RackRuleDef.Patch> overrides;
        public net.minecraft.resources.ResourceLocation id() { return id; }
        public cn.blockforge.generated.orientshotpotchronicles.hotpot.RackRuleDef.Target target() { return target; }
        public java.lang.String match() { return match; }
        public int priority() { return priority; }
        public cn.blockforge.generated.orientshotpotchronicles.hotpot.RackRuleDef.Patch base() { return base; }
        public java.util.Map<cn.blockforge.generated.orientshotpotchronicles.hotpot.PrepRackBlock.Kind, cn.blockforge.generated.orientshotpotchronicles.hotpot.RackRuleDef.Patch> overrides() { return overrides; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            RackRuleDef value = (RackRuleDef) other;
            return true && java.util.Objects.equals(id, value.id) && java.util.Objects.equals(target, value.target) && java.util.Objects.equals(match, value.match) && java.util.Objects.equals(priority, value.priority) && java.util.Objects.equals(base, value.base) && java.util.Objects.equals(overrides, value.overrides);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(id);
            hash = 31 * hash + java.util.Objects.hashCode(target);
            hash = 31 * hash + java.util.Objects.hashCode(match);
            hash = 31 * hash + java.util.Objects.hashCode(priority);
            hash = 31 * hash + java.util.Objects.hashCode(base);
            hash = 31 * hash + java.util.Objects.hashCode(overrides);
            return hash;
        }
        @Override public String toString() { return "RackRuleDef[" + "id=" + id + ", target=" + target + ", match=" + match + ", priority=" + priority + ", base=" + base + ", overrides=" + overrides + "]"; }

    public static final int STACK_LIMIT = 64;
    public static final int VISUAL_LIMIT = 16;
    public enum Target { ITEM, TAG, CATEGORY }
    public enum Layout { ROW_DEPTH, FLAT_PILE, UPRIGHT, SINGLE, HANGING }
    public enum Category { FOOD, BLOCK, OTHER }

    public RackRuleDef (net.minecraft.resources.ResourceLocation id, cn.blockforge.generated.orientshotpotchronicles.hotpot.RackRuleDef.Target target, java.lang.String match, int priority, cn.blockforge.generated.orientshotpotchronicles.hotpot.RackRuleDef.Patch base, java.util.Map<cn.blockforge.generated.orientshotpotchronicles.hotpot.PrepRackBlock.Kind, cn.blockforge.generated.orientshotpotchronicles.hotpot.RackRuleDef.Patch> overrides) {
        Objects.requireNonNull(id);
        Objects.requireNonNull(target);
        Objects.requireNonNull(base);
        Objects.requireNonNull(match);
        if (id.toString().length() > 128 || match.length() > 128 || priority < -1000 || priority > 1000) {
            throw new IllegalArgumentException("rule id, selector or priority out of bounds");
        }
        switch (target) {
            case ITEM:
            case TAG:
                match = requireId(match.startsWith("#") && target == Target.TAG ? match.substring(1) : match).toString();
                break;
            case CATEGORY:
                match = Category.valueOf(match.toUpperCase(Locale.ROOT)).name();
                break;
            default: throw new IllegalArgumentException("Unknown target: " + target);
        }
        overrides = cn.blockforge.orient.framework.pure.Java8.copyMap(overrides);
    
            this.id = id;
            this.target = target;
            this.match = match;
            this.priority = priority;
            this.base = base;
            this.overrides = overrides;
        }

    // mryt233 改：旧版用 tryParse；无效 ID 不进入已编译快照。
    static ResourceLocation requireId(String value) {
        ResourceLocation id = ResourceLocation.tryParse(value);
        if (id == null) throw new IllegalArgumentException("invalid resource id: " + value);
        return id;
    }

    /** null 表示未覆写；数值在入口就验证，运行期只对实际栈与几何做夹取。 */
    public static final class Patch {
        private final java.lang.Integer maxStack;
        private final cn.blockforge.generated.orientshotpotchronicles.hotpot.RackRuleDef.Layout layout;
        private final java.lang.Integer maxVisual;
        private final java.lang.Float scale;
        private final java.lang.Float spacing;
        private final java.lang.Float tilt;
        public java.lang.Integer maxStack() { return maxStack; }
        public cn.blockforge.generated.orientshotpotchronicles.hotpot.RackRuleDef.Layout layout() { return layout; }
        public java.lang.Integer maxVisual() { return maxVisual; }
        public java.lang.Float scale() { return scale; }
        public java.lang.Float spacing() { return spacing; }
        public java.lang.Float tilt() { return tilt; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            Patch value = (Patch) other;
            return true && java.util.Objects.equals(maxStack, value.maxStack) && java.util.Objects.equals(layout, value.layout) && java.util.Objects.equals(maxVisual, value.maxVisual) && java.util.Objects.equals(scale, value.scale) && java.util.Objects.equals(spacing, value.spacing) && java.util.Objects.equals(tilt, value.tilt);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(maxStack);
            hash = 31 * hash + java.util.Objects.hashCode(layout);
            hash = 31 * hash + java.util.Objects.hashCode(maxVisual);
            hash = 31 * hash + java.util.Objects.hashCode(scale);
            hash = 31 * hash + java.util.Objects.hashCode(spacing);
            hash = 31 * hash + java.util.Objects.hashCode(tilt);
            return hash;
        }
        @Override public String toString() { return "Patch[" + "maxStack=" + maxStack + ", layout=" + layout + ", maxVisual=" + maxVisual + ", scale=" + scale + ", spacing=" + spacing + ", tilt=" + tilt + "]"; }

        static final Patch EMPTY = new Patch(null, null, null, null, null, null);
        public Patch (java.lang.Integer maxStack, cn.blockforge.generated.orientshotpotchronicles.hotpot.RackRuleDef.Layout layout, java.lang.Integer maxVisual, java.lang.Float scale, java.lang.Float spacing, java.lang.Float tilt) {
            check(maxStack, 1, STACK_LIMIT, "max_stack");
            check(maxVisual, 1, VISUAL_LIMIT, "max_visual");
            check(scale, .05F, .5F, "scale");
            check(spacing, 0, .25F, "spacing");
            check(tilt, -45, 45, "tilt");
        
            this.maxStack = maxStack;
            this.layout = layout;
            this.maxVisual = maxVisual;
            this.scale = scale;
            this.spacing = spacing;
            this.tilt = tilt;
        }

        private static void check(Number number, float min, float max, String key) {
            if (number != null && (!Float.isFinite(number.floatValue()) || number.floatValue() < min || number.floatValue() > max)) {
                throw new IllegalArgumentException(key + " out of bounds");
            }
        }

        private static <T> T pick(T base, T over) { return over == null ? base : over; }
        Patch overlay(Patch p) {
            if (p == null || p.equals(EMPTY)) return this;
            return new Patch(pick(maxStack,p.maxStack), pick(layout,p.layout), pick(maxVisual,p.maxVisual),
                pick(scale,p.scale), pick(spacing,p.spacing), pick(tilt,p.tilt));
        }

        JsonObject toJson() {
            JsonObject j = new JsonObject();
            if (maxStack != null) j.addProperty("max_stack", maxStack);
            if (layout != null) j.addProperty("layout", layout.name().toLowerCase(Locale.ROOT));
            if (maxVisual != null) j.addProperty("max_visual", maxVisual);
            if (scale != null) j.addProperty("scale", scale);
            if (spacing != null) j.addProperty("spacing", spacing);
            if (tilt != null) j.addProperty("tilt", tilt);
            return j;
        }
    }

    private static final Set<String> PATCH = cn.blockforge.orient.framework.pure.Java8.set("max_stack","layout","max_visual","scale","spacing","tilt");
    private static final Set<String> META = cn.blockforge.orient.framework.pure.Java8.set("item","tag","category","priority","overrides");

    static RackRuleDef parse(ResourceLocation id, JsonObject json) {
        Target target = null;
        String match = null;
        for (Target t : Target.values()) {
            String key = t.name().toLowerCase(Locale.ROOT);
            if (json.has(key)) {
                if (target != null) throw new IllegalArgumentException("exactly one selector required");
                target = t;
                match = string(json.get(key));
            }
        }
        if (target == null) throw new IllegalArgumentException("no selector");
        java.util.EnumMap<cn.blockforge.generated.orientshotpotchronicles.hotpot.PrepRackBlock.Kind, cn.blockforge.generated.orientshotpotchronicles.hotpot.RackRuleDef.Patch> overrides = new EnumMap<PrepRackBlock.Kind, Patch>(PrepRackBlock.Kind.class);
        if (json.has("overrides")) for (java.util.Map.Entry<java.lang.String, com.google.gson.JsonElement> e : json.getAsJsonObject("overrides").entrySet()) {
            cn.blockforge.generated.orientshotpotchronicles.hotpot.PrepRackBlock.Kind kind = PrepRackBlock.Kind.valueOf(e.getKey().toUpperCase(Locale.ROOT));
            if (overrides.put(kind,parsePatch(e.getValue().getAsJsonObject(), false)) != null) {
                throw new IllegalArgumentException("duplicate rack override");
            }
        }
        return new RackRuleDef(id, target, match, json.has("priority") ? integer(json.get("priority")) : 0,
            parsePatch(json, true), overrides);
    }

    static Patch parsePatch(JsonObject j, boolean base) {
        for (String key : cn.blockforge.orient.framework.pure.LegacyJson.keys(j)) if (!PATCH.contains(key) && !(base && META.contains(key))) {
            throw new IllegalArgumentException("unknown field: " + key);
        }
        return new Patch(j.has("max_stack") ? integer(j.get("max_stack")) : null,
            j.has("layout") ? Layout.valueOf(string(j.get("layout")).toUpperCase(Locale.ROOT)) : null,
            j.has("max_visual") ? integer(j.get("max_visual")) : null,
            decimal(j,"scale"), decimal(j,"spacing"), decimal(j,"tilt"));
    }

    static int integer(JsonElement v) {
        if (!v.isJsonPrimitive() || !v.getAsJsonPrimitive().isNumber()) throw new IllegalArgumentException("integer required");
        return v.getAsBigDecimal().intValueExact();
    }

    private static String string(JsonElement v) {
        if (!v.isJsonPrimitive() || !v.getAsJsonPrimitive().isString()) throw new IllegalArgumentException("string required");
        return v.getAsString();
    }

    private static Float decimal(JsonObject j, String key) {
        if (!j.has(key)) return null;
        com.google.gson.JsonElement v = j.get(key);
        if (!v.isJsonPrimitive() || !v.getAsJsonPrimitive().isNumber()) throw new IllegalArgumentException(key + " must be a number");
        return v.getAsFloat();
    }
}
