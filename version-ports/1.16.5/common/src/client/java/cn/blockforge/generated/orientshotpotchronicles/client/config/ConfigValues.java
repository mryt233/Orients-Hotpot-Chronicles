// mryt233 改：0.4.3-beta 适配 1.16.5。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import cn.blockforge.generated.orientshotpotchronicles.client.config.ConfigField.Field;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.Config;

/** 作者：mryt233；2026-11-11：设置数值读写、默认值与输入校验。 */
public final class ConfigValues {
    private final java.util.function.Supplier<JsonObject> edited;
    private final java.util.function.Supplier<JsonObject> defaults;
    private final java.util.function.Predicate<String> editableField;
    private JsonObject defaultsCache;
    private final Map<String, Double> defaultValueCache = new HashMap<>();
    public ConfigValues(java.util.function.Supplier<JsonObject> edited, java.util.function.Supplier<JsonObject> defaults) {
        this(edited, defaults, key -> true);
    }
    // mryt233 改：连接外部服务器时，界面可展示但不编辑该服务器同步的倍率。
    public ConfigValues(java.util.function.Supplier<JsonObject> edited, java.util.function.Supplier<JsonObject> defaults,
                        java.util.function.Predicate<String> editableField) {
        this.edited = edited; this.defaults = defaults; this.editableField = editableField;
    }
    public void clearDefaults() {
        defaultValueCache.clear();
        defaultsCache = null;
    }

    /** mryt233 改：以本页正在编辑的容量策略为准，不等待保存或服务器回包。 */
    public boolean enabled(Field field) { return enabled(field.key()); }

    public boolean enabled(String key) {
        if (!editableField.test(key)) return false;
        if (!"rack.override_max_stack".equals(key) && !"rack.rack_default_max_stack".equals(key)) return true;
        JsonElement rack = edited.get().get("rack");
        JsonElement policy = rack != null && rack.isJsonObject() ? rack.getAsJsonObject().get("capacity_policy") : null;
        boolean override = policy != null && policy.isJsonPrimitive() && policy.getAsJsonPrimitive().isString()
            && Config.RACK_OVERRIDE.equals(policy.getAsString());
        return override == "rack.override_max_stack".equals(key);
    }

    public void nudge(Field f, int dir, boolean shift) {
        if (!enabled(f)) return;
        switch (f.kind()) {
            case BOOLEAN : { setBoolValue(f, !boolValue(f)); break; }
            case CHOICE : { {
                String[] opts = f.options();
                if (opts == null || opts.length == 0) {
                    return;
                }
                String cur = choiceValue(f);
                int idx = 0;
                for (int i = 0; i < opts.length; i++) {
                    if (opts[i].equals(cur)) {
                        idx = i;
                        break;
                    }
                }
                int next = Math.floorMod(idx + (dir >= 0 ? 1 : -1), opts.length);
                setChoiceValue(f, opts[next]);
            } break; }
            case NUMBER : { {
                double step = f.step() * (shift ? 10 : 1) * dir;
                setValue(f, value(f) + step);
            } break; }
        }
    }

    public boolean boolValue(Field f) {
        JsonObject parentNode = node(edited.get(), f.path(), f.path().length - 1);
        JsonElement el = parentNode.get(f.path()[f.path().length - 1]);
        return el != null && el.isJsonPrimitive() && el.getAsJsonPrimitive().isBoolean()
            ? el.getAsBoolean() : boolDefaultValue(f);
    }

    public void setBoolValue(Field f, boolean v) {
        if (!enabled(f)) return;
        JsonObject parentNode = node(edited.get(), f.path(), f.path().length - 1);
        parentNode.addProperty(f.path()[f.path().length - 1], v);
    }

    public boolean boolDefaultValue(Field f) {
        ensureDefaultsLoaded();
        JsonObject parentNode = node(defaultsCache, f.path(), f.path().length - 1);
        JsonElement el = parentNode.get(f.path()[f.path().length - 1]);
        return el != null && el.isJsonPrimitive() && el.getAsJsonPrimitive().isBoolean() && el.getAsBoolean();
    }

    public String choiceValue(Field f) {
        JsonObject parentNode = node(edited.get(), f.path(), f.path().length - 1);
        JsonElement el = parentNode.get(f.path()[f.path().length - 1]);
        if (el != null && el.isJsonPrimitive() && el.getAsJsonPrimitive().isString()) {
            String value = el.getAsString();
            if (f.options() != null) {
                for (String opt : f.options()) {
                    if (opt.equals(value)) {
                        return value;
                    }
                }
            }
        }
        return choiceDefaultValue(f);
    }

    public void setChoiceValue(Field f, String v) {
        if (!enabled(f)) return;
        JsonObject parentNode = node(edited.get(), f.path(), f.path().length - 1);
        parentNode.addProperty(f.path()[f.path().length - 1], v);
    }

    public String choiceDefaultValue(Field f) {
        ensureDefaultsLoaded();
        JsonObject parentNode = node(defaultsCache, f.path(), f.path().length - 1);
        JsonElement el = parentNode.get(f.path()[f.path().length - 1]);
        if (el != null && el.isJsonPrimitive() && el.getAsJsonPrimitive().isString()) {
            return el.getAsString();
        }
        return f.options() != null && f.options().length > 0 ? f.options()[0] : "";
    }

    private void ensureDefaultsLoaded() {
        if (defaultsCache == null) {
            defaultsCache = defaults.get();
        }
    }
    public double value(Field f) {
        JsonObject parentNode = node(edited.get(), f.path(), f.path().length - 1);
        JsonElement el = parentNode.get(f.path()[f.path().length - 1]);
        return el == null || !el.isJsonPrimitive() || !el.getAsJsonPrimitive().isNumber()
            ? f.min() : el.getAsDouble();
    }

    public void setValue(Field f, double raw) {
        if (!enabled(f)) return;
        double v = Math.max(f.min(), Math.min(f.max(), raw));
        JsonObject parentNode = node(edited.get(), f.path(), f.path().length - 1);
        String key = f.path()[f.path().length - 1];
        if (f.integer()) {
            parentNode.addProperty(key, (int) Math.round(v));
        } else {
            parentNode.addProperty(key, Math.round(v * 100.0) / 100.0);
        }
    }

    /** 默认值从配置模板取（不在这里另写一份，改默认值只要改 rememberXxx 那一处）。 */
    public double defaultValue(Field f) {
        Double cached = defaultValueCache.get(f.key());
        if (cached != null) {
            return cached;
        }
        ensureDefaultsLoaded();
        JsonObject parentNode = node(defaultsCache, f.path(), f.path().length - 1);
        JsonElement el = parentNode.get(f.path()[f.path().length - 1]);
        double v = el != null && el.isJsonPrimitive() && el.getAsJsonPrimitive().isNumber()
            ? el.getAsDouble() : f.min();
        defaultValueCache.put(f.key(), v);
        return v;
    }

    public boolean isDefault(Field f) {
        switch (f.kind()) {
            case BOOLEAN : return  boolValue(f) == boolDefaultValue(f);
            case CHOICE : return  choiceValue(f).equals(choiceDefaultValue(f));
            case NUMBER : return  Math.abs(value(f) - defaultValue(f)) < 0.0005;
        default: throw new IllegalStateException("Unhandled value");
}
    }

    public void resetField(Field f) {
        switch (f.kind()) {
            case BOOLEAN : { setBoolValue(f, boolDefaultValue(f)); break; }
            case CHOICE : { setChoiceValue(f, choiceDefaultValue(f)); break; }
            case NUMBER : { setValue(f, defaultValue(f)); break; }
        }
    }

    /** 取出（必要时创建）配置路径的前 upto 段对象。 */
    public static JsonObject node(JsonObject root, String[] path, int upto) {
        JsonObject cur = root;
        for (int i = 0; i < upto; i++) {
            JsonElement el = cur.get(path[i]);
            if (el == null || !el.isJsonObject()) {
                JsonObject next = new JsonObject();
                cur.add(path[i], next);
                cur = next;
            } else {
                cur = el.getAsJsonObject();
            }
        }
        return cur;
    }

    public static String formatValue(Field f, double v) {
        return f.integer() ? String.valueOf((int) Math.round(v)) : trim(v);
    }

    /** 小数去掉多余的尾零（0.85 保留，5.00 → 5）。 */
    public static String trim(double v) {
        String s = String.format(Locale.ROOT, "%.2f", v);
        while (s.endsWith("0")) {
            s = s.substring(0, s.length() - 1);
        }
        return s.endsWith(".") ? s.substring(0, s.length() - 1) : s;
    }

    /** 不是数字 / 不是整数 / 超出范围都算不合法。 */
    public static Double parse(Field f, String text) {
        if (f == null || text == null) {
            return null;
        }
        String trimmed = text.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        try {
            double v = Double.parseDouble(trimmed);
            if (Double.isNaN(v) || Double.isInfinite(v)) {
                return null;
            }
            if (f.integer() && Math.abs(v - Math.rint(v)) > 1e-6) {
                return null;
            }
            if (v < f.min() - 1e-6 || v > f.max() + 1e-6) {
                return null;
            }
            return v;
        } catch (NumberFormatException error) {
            return null;
        }
    }

}
