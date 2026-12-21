// 作者：mryt233
package cn.blockforge.orient.framework.pure;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.Reader;
import java.util.Map;

/** 原版自带的旧 Gson 可用，不向游戏运行时注入额外版本。 */
public final class LegacyJson {
    private LegacyJson() {}

    public static JsonElement parse(Reader source) { return new JsonParser().parse(source); }
    public static JsonElement parse(String source) { return new JsonParser().parse(source); }
    public static java.util.List<String> keys(JsonObject source) {
        java.util.List<String> keys = new java.util.ArrayList<>(source.entrySet().size());
        for (Map.Entry<String,JsonElement> entry : source.entrySet()) keys.add(entry.getKey());
        return keys;
    }
    public static JsonObject copy(JsonObject source) {
        JsonObject result = new JsonObject();
        for (Map.Entry<String,JsonElement> entry : source.entrySet()) {
            result.add(entry.getKey(), copy(entry.getValue()));
        }
        return result;
    }
    public static JsonArray copy(JsonArray source) {
        JsonArray result = new JsonArray();
        for (JsonElement child : source) result.add(copy(child));
        return result;
    }
    public static JsonElement copy(JsonElement source) {
        if (source.isJsonObject()) return copy(source.getAsJsonObject());
        if (source.isJsonArray()) return copy(source.getAsJsonArray());
        return source;
    }
}
