// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client.guide;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPot;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.network.chat.Component;

import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** 作者：mryt233；2026-11-11：指南目录的数据记录。 */
public final class GuideContent {
    private GuideContent() { }
    public static final class Entry {
        private final net.minecraft.network.chat.Component title;
        private final net.minecraft.world.item.ItemStack icon;
        private final com.google.gson.JsonObject json;
        public Entry(net.minecraft.network.chat.Component title, net.minecraft.world.item.ItemStack icon, com.google.gson.JsonObject json) {
            this.title = title;
            this.icon = icon;
            this.json = json;
        }
        public net.minecraft.network.chat.Component title() { return title; }
        public net.minecraft.world.item.ItemStack icon() { return icon; }
        public com.google.gson.JsonObject json() { return json; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            Entry value = (Entry) other;
            return true && java.util.Objects.equals(title, value.title) && java.util.Objects.equals(icon, value.icon) && java.util.Objects.equals(json, value.json);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(title);
            hash = 31 * hash + java.util.Objects.hashCode(icon);
            hash = 31 * hash + java.util.Objects.hashCode(json);
            return hash;
        }
        @Override public String toString() { return "Entry[" + "title=" + title + ", icon=" + icon + ", json=" + json + "]"; }

    }

    public static final class Category {
        private final net.minecraft.network.chat.Component title;
        private final net.minecraft.world.item.ItemStack icon;
        private final java.util.List<cn.blockforge.generated.orientshotpotchronicles.client.guide.GuideContent.Entry> entries;
        public Category(net.minecraft.network.chat.Component title, net.minecraft.world.item.ItemStack icon, java.util.List<cn.blockforge.generated.orientshotpotchronicles.client.guide.GuideContent.Entry> entries) {
            this.title = title;
            this.icon = icon;
            this.entries = entries;
        }
        public net.minecraft.network.chat.Component title() { return title; }
        public net.minecraft.world.item.ItemStack icon() { return icon; }
        public java.util.List<cn.blockforge.generated.orientshotpotchronicles.client.guide.GuideContent.Entry> entries() { return entries; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            Category value = (Category) other;
            return true && java.util.Objects.equals(title, value.title) && java.util.Objects.equals(icon, value.icon) && java.util.Objects.equals(entries, value.entries);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(title);
            hash = 31 * hash + java.util.Objects.hashCode(icon);
            hash = 31 * hash + java.util.Objects.hashCode(entries);
            return hash;
        }
        @Override public String toString() { return "Category[" + "title=" + title + ", icon=" + icon + ", entries=" + entries + "]"; }

    }

    /** 读过的书（完整教程不小，改窗口大小时 init 会重跑，别每次都解析一遍）。 */
    private static String cachedLang;
    private static JsonObject cachedBook;
    public static JsonObject load() {
        String lang = Minecraft.getInstance().getLanguageManager().getSelected().getCode();
        if (lang.equals(cachedLang) && cachedBook != null) {
            return cachedBook;
        }
        JsonObject book = read(lang);
        if (book != null) {
            cachedLang = lang;
            cachedBook = book;
            return book;
        }
        JsonObject empty = new JsonObject();
        empty.add("categories", new JsonArray());
        return empty;
    }

    private static JsonObject read(String lang) {
        for (String l : new String[]{lang, lang.startsWith("zh") ? "zh_cn" : "en_us", "en_us"}) {
            net.minecraft.server.packs.resources.ResourceManager mgr = Minecraft.getInstance().getResourceManager();
            net.minecraft.resources.ResourceLocation id = HotPot.id("guide/" + l + ".json");
            if (!mgr.hasResource(id)) continue;
            try (Resource resource = mgr.getResource(id);
                 Reader reader = new java.io.InputStreamReader(resource.getInputStream(), java.nio.charset.StandardCharsets.UTF_8)) {
                return cn.blockforge.orient.framework.pure.LegacyJson.parse(reader).getAsJsonObject();
            } catch (Exception error) {
                HotPot.LOGGER.warn("guide book {} unreadable", l, error);
            }
        }
        return null;
    }

    public static List<Category> build() {
        List<Category> cats = new ArrayList<>();
        for (JsonElement c : load().getAsJsonArray("categories")) {
            JsonObject co = c.getAsJsonObject();
            List<Entry> entries = new ArrayList<>();
            for (JsonElement e : co.getAsJsonArray("entries")) {
                JsonObject eo = e.getAsJsonObject();
                ItemStack icon = GuideItems.of(eo.get("icon").getAsString());
                Component t = eo.has("title") ? new net.minecraft.network.chat.TextComponent(eo.get("title").getAsString()) : icon.getHoverName();
                entries.add(new Entry(t, icon, eo));
            }
            cats.add(new Category(new net.minecraft.network.chat.TextComponent(co.get("title").getAsString()), GuideItems.of(co.get("icon").getAsString()), entries));
        }
        return cats;
    }

    public static String ui(String simplified, String traditional, String english) {
        String lang = Minecraft.getInstance().getLanguageManager().getSelected().getCode();
        return lang.equals("zh_tw") || lang.equals("zh_hk") ? traditional : lang.startsWith("zh") ? simplified : english;
    }
}
