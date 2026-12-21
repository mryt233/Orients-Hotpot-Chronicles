// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client.guide;

// mryt233 改（2026-11-11）：图标和排版职责迁出。
import cn.blockforge.generated.orientshotpotchronicles.client.guide.GuideLayout.Elem;
import cn.blockforge.generated.orientshotpotchronicles.client.guide.GuideLayout.Kind;
import cn.blockforge.generated.orientshotpotchronicles.client.guide.GuideContent.Entry;
import cn.blockforge.generated.orientshotpotchronicles.client.guide.GuideContent.Category;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** 作者：mryt233；2026-11-11：指南全文索引、命中与定位。 */
public final class GuideSearch {
    public static final class SearchDocument {
        private final int cat;
        private final int entry;
        private final java.lang.String title;
        private final java.lang.String body;
        public SearchDocument(int cat, int entry, java.lang.String title, java.lang.String body) {
            this.cat = cat;
            this.entry = entry;
            this.title = title;
            this.body = body;
        }
        public int cat() { return cat; }
        public int entry() { return entry; }
        public java.lang.String title() { return title; }
        public java.lang.String body() { return body; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            SearchDocument value = (SearchDocument) other;
            return true && java.util.Objects.equals(cat, value.cat) && java.util.Objects.equals(entry, value.entry) && java.util.Objects.equals(title, value.title) && java.util.Objects.equals(body, value.body);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(cat);
            hash = 31 * hash + java.util.Objects.hashCode(entry);
            hash = 31 * hash + java.util.Objects.hashCode(title);
            hash = 31 * hash + java.util.Objects.hashCode(body);
            return hash;
        }
        @Override public String toString() { return "SearchDocument[" + "cat=" + cat + ", entry=" + entry + ", title=" + title + ", body=" + body + "]"; }

    }

    public static final class SearchHit {
        private final int cat;
        private final int entry;
        private final java.lang.String snippet;
        public SearchHit(int cat, int entry, java.lang.String snippet) {
            this.cat = cat;
            this.entry = entry;
            this.snippet = snippet;
        }
        public int cat() { return cat; }
        public int entry() { return entry; }
        public java.lang.String snippet() { return snippet; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            SearchHit value = (SearchHit) other;
            return true && java.util.Objects.equals(cat, value.cat) && java.util.Objects.equals(entry, value.entry) && java.util.Objects.equals(snippet, value.snippet);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(cat);
            hash = 31 * hash + java.util.Objects.hashCode(entry);
            hash = 31 * hash + java.util.Objects.hashCode(snippet);
            return hash;
        }
        @Override public String toString() { return "SearchHit[" + "cat=" + cat + ", entry=" + entry + ", snippet=" + snippet + "]"; }

    }

    // mryt233 改：摘要和定位统一使用折行前的原句，表格的列分隔符不送去绘字。
    static String plain(String value) {
        return value.replace('\t', ' ').replace('\n', ' ').replace('\r', ' ');
    }

    private static void appendText(StringBuilder text, JsonElement value) {
        if (value == null || value.isJsonNull()) {
            return;
        }
        if (value.isJsonArray()) {
            for (JsonElement part : value.getAsJsonArray()) {
                appendText(text, part);
            }
        } else if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()) {
            text.append(plain(value.getAsString())).append(' ');
        }
    }

    private static void appendItemNames(StringBuilder text, JsonElement ids) {
        if (ids == null || ids.isJsonNull()) {
            return;
        }
        if (ids.isJsonArray()) {
            for (JsonElement id : ids.getAsJsonArray()) {
                appendItemNames(text, id);
            }
        } else if (ids.isJsonPrimitive()) {
            text.append(GuideItems.of(ids.getAsString()).getHoverName().getString()).append(' ');
        }
    }

    public static List<SearchDocument> build(List<Category> cats) {
        List<SearchDocument> searchIndex = new ArrayList<>();
        for (int ci = 0; ci < cats.size(); ci++) {
            Category category = cats.get(ci);
            for (int ei = 0; ei < category.entries().size(); ei++) {
                Entry item = category.entries().get(ei);
                StringBuilder body = new StringBuilder(item.icon().getHoverName().getString()).append(' ');
                JsonObject json = item.json();
                if (json.has("blocks")) {
                    for (JsonElement block : json.getAsJsonArray("blocks")) {
                        JsonObject b = block.getAsJsonObject();
                        // mryt233 改：搜索结果不指向当前模式折叠的文字。
                        if (!GuideLayout.blockVisible(b)) continue;
                        for (String key : cn.blockforge.orient.framework.pure.Java8.list("t", "b", "l", "result", "time")) {
                            appendText(body, b.get(key));
                        }
                        appendItemNames(body, b.get("icon"));
                        if (b.has("ids")) {
                            appendItemNames(body, b.get("ids"));
                        }
                    }
                } else {
                    for (String key : cn.blockforge.orient.framework.pure.Java8.list("get", "text", "steps", "tip")) {
                        appendText(body, json.get(key));
                    }
                    if (json.has("rows")) {
                        for (JsonElement row : json.getAsJsonArray("rows")) {
                            JsonArray values = row.getAsJsonArray();
                            appendItemNames(body, values.get(0));
                            appendText(body, values.get(1));
                        }
                    }
                    appendItemNames(body, json.get("recipes"));
                }
                searchIndex.add(new SearchDocument(ci, ei, category.title().getString() + " · " + item.title().getString(),
                    body.toString().trim()));
            }
        }
        return searchIndex;
    }

    public static List<SearchHit> run(List<SearchDocument> searchIndex, String searchQuery) {
        List<SearchHit> searchHits = new ArrayList<>();
        String query = searchQuery.trim().toLowerCase(Locale.ROOT);
        if (query.isEmpty()) {
            return searchHits;
        }
        // 标题命中优先，同分保留书中分类、条目的顺序。
        for (int rank = 0; rank < 2; rank++) {
            for (SearchDocument doc : searchIndex) {
                boolean titleHit = doc.title().toLowerCase(Locale.ROOT).contains(query);
                int at = doc.body.toLowerCase(Locale.ROOT).indexOf(query);
                if ((titleHit ? 0 : 1) != rank || (!titleHit && at < 0)) {
                    continue;
                }
                int from = Math.max(0, at - 12);
                String snippet = (from > 0 ? "…" : "") + doc.body.substring(from);
                searchHits.add(new SearchHit(doc.cat, doc.entry, snippet));
            }
        }
        return searchHits;
    }

    private static String elementText(Elem el) {
        StringBuilder text = new StringBuilder();
        if (!el.sourceText.isEmpty()) {
            text.append(plain(el.sourceText));
        } else {
            for (FormattedCharSequence line : el.lines) {
                line.accept((index, style, codePoint) -> {
                    text.appendCodePoint(codePoint);
                    return true;
                });
            }
        }
        if (!el.result.isEmpty()) text.append(' ').append(el.result);
        if (!el.time.isEmpty()) text.append(' ').append(el.time);
        if (!el.icon.isEmpty()) {
            text.append(' ').append(el.icon.getHoverName().getString());
        }
        for (ItemStack icon : el.icons) {
            text.append(' ').append(icon.getHoverName().getString());
        }
        for (ResourceLocation id : el.recipes) {
            text.append(' ').append(GuideItems.of(id.toString()).getHoverName().getString());
        }
        return text.toString();
    }

    public static int locate(List<List<Elem>> columns, String searchQuery, int spread) {
        String query = searchQuery.trim().toLowerCase(Locale.ROOT);
        StringBuilder text = new StringBuilder();
        List<Integer> offsets = new ArrayList<>();
        for (List<Elem> column : columns) {
            offsets.add(text.length());
            for (Elem el : column) {
                text.append(elementText(el));
                if (el.kind != Kind.TEXT) {
                    text.append(' ');
                }
            }
        }
        int at = text.toString().toLowerCase(Locale.ROOT).indexOf(query);
        for (int col = 0; at >= 0 && col < offsets.size(); col++) {
            if (offsets.get(col) <= at) {
                spread = col / 2;
            }
        }
        return spread;
    }
}
