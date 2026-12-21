// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client.guide;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

import cn.blockforge.generated.orientshotpotchronicles.client.guide.GuideContent.Entry;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.Config;

/** 作者：mryt233；2026-11-11：指南块排版，字体显式传入。 */
public final class GuideLayout {
    private GuideLayout() { }
    public static final int HEADING_STEP = 12;
    private static final int COL_W = 112, COL_H = 144;
    private static final int TEXT = 0xFF2A1A0E, HEADING = 0xFF5A2A10, MUTED = 0xFF7A6040, TIP = 0xFF2E5E1E, WARN = 0xFF8A3A12, NUMBER = 0xFF1E6E78, RULE = 0x40603820;
    private static final int RECIPE_H = 66;

    /** 一排物品图标：每行 6 个，格距 18。 */
    private static final int ICON_STEP = 18, ICON_PER_ROW = 6;

    public enum Kind { HEADER, TEXT, SUB, NOTE, TH, ROW, BUL, NUM, ICONS, RECIPE, CODE, RULE, GAP, READING, CELLS, BREAK }

    /** 排版后的一块：画什么、占多高、点了跳哪。 */
    public static final class Elem {
        public final Kind kind;
        public final int height;
        public List<FormattedCharSequence> lines = cn.blockforge.orient.framework.pure.Java8.list();
        // mryt233 改：排字时记录行位置，渲染帧不再切词、查表或计算字宽。
        public static final class Position {
            private final int x, y;
            Position(int x, int y) { this.x = x; this.y = y; }
            public int x() { return x; }
            public int y() { return y; }
        }
        public List<Position> positions = cn.blockforge.orient.framework.pure.Java8.list();
        public boolean tableHead, minor, fullIcon;
        public ResourceLocation recipeId;
        public String time = "", result = "", sourceText = "";
        public int color = TEXT;
        public ItemStack icon = ItemStack.EMPTY;
        public String number = "";
        public List<ResourceLocation> recipes = cn.blockforge.orient.framework.pure.Java8.list();
        public List<ItemStack> icons = cn.blockforge.orient.framework.pure.Java8.list();
        public int goCat = -1, goEntry = -1, indent;

        public Elem(Kind kind, int height) {
            this.kind = kind;
            this.height = height;
        }

        public Elem lines(List<FormattedCharSequence> v) {
            lines = v;
            return this;
        }

        public Elem color(int v) {
            color = v;
            return this;
        }

        public Elem icon(ItemStack v) {
            icon = v;
            return this;
        }

        public Elem number(String v) {
            number = v;
            return this;
        }

        public Elem recipes(List<ResourceLocation> v) {
            recipes = v;
            return this;
        }

        public Elem icons(List<ItemStack> v) {
            icons = v;
            return this;
        }

        public Elem go(int c, int e) {
            goCat = c;
            goEntry = e;
            return this;
        }

        public Elem indent(int v) {
            indent = v;
            return this;
        }
    }

    /** 一个条目：标题块 + 按源文件顺序排的正文块，从左页流到右页、放不下就翻到下一个跨页。 */
    public static List<List<Elem>> layout(Entry e, net.minecraft.client.gui.Font font) {
        JsonObject j = e.json();
        List<Elem> flow = new ArrayList<>();
        List<FormattedCharSequence> title = heading(font, e.title(), COL_W - 20);
        flow.add(new Elem(Kind.HEADER, Math.max(24, title.size() * HEADING_STEP + 10)).lines(title).icon(e.icon()));
        if (j.has("blocks")) {
            for (JsonElement b : j.getAsJsonArray("blocks")) {
                JsonObject bo = b.getAsJsonObject();
                if (!blockVisible(bo)) {
                    continue;
                }
                block(font, flow, bo);
            }
        } else {
            legacy(font, flow, j);   // 旧版 guide_content.py 写出来的条目照样能看
        }
        return pour(flow);
    }

    /** 已弃用的旧版字段（仍保留资源包兼容）：说明、对照表、配方、步骤、提示（新版 JSON 用 blocks，这里只做兼容）。 */
    @Deprecated
    private static void legacy(net.minecraft.client.gui.Font font, List<Elem> flow, JsonObject j) {
        if (j.has("get")) {
            para(font, flow, j.get("get").getAsString(), MUTED, 3);
        }
        if (j.has("text")) {
            para(font, flow, j.get("text").getAsString(), TEXT, 5);
        }
        if (j.has("rows")) {
            for (JsonElement r : j.getAsJsonArray("rows")) {
                JsonArray a = r.getAsJsonArray();
                row(font, flow, GuideItems.of(a.get(0).getAsString()), a.get(1).getAsString(), TEXT, 0, -1, -1);
            }
            flow.add(new Elem(Kind.GAP, 3));
        }
        if (j.has("recipes")) {
            flow.add(new Elem(Kind.RECIPE, RECIPE_H).recipes(GuideRecipes.ids(j.getAsJsonArray("recipes"))));
        }
        if (j.has("steps")) {
            int n = 1;
            for (JsonElement s : j.getAsJsonArray("steps")) {
                List<FormattedCharSequence> lines = split(font, new net.minecraft.network.chat.TextComponent(s.getAsString()), COL_W - 11);
                flow.add(new Elem(Kind.NUM, lines.size() * 9 + 3).lines(lines).number(String.valueOf(n++)).color(TEXT));
            }
            flow.add(new Elem(Kind.GAP, 3));
        }
        if (j.has("tip")) {
            note(font, flow, "", cn.blockforge.orient.framework.pure.Java8.list(j.get("tip").getAsString()), "tip");
        }
    }

    private static void block(net.minecraft.client.gui.Font font, List<Elem> flow, JsonObject o) {
        String k = o.get("k").getAsString();
        String t = o.has("t") ? o.get("t").getAsString() : "";
        switch (k) {
            case "reading": reading(font, flow, o, t); break;
            case "cells": cells(font, flow, o, t); break;
            case "break": flow.add(new Elem(Kind.BREAK, 0)); break;
            case "sub": {
                List<FormattedCharSequence> lines = heading(font, new net.minecraft.network.chat.TextComponent(t), COL_W - 4);
                flow.add(new Elem(Kind.SUB, lines.size() * HEADING_STEP + 5).lines(lines).color(HEADING));
                break;
            }
            case "p": para(font, flow, t, TEXT, 4); break;
            case "note": {
                List<String> body = new ArrayList<>();
                if (o.has("b")) {
                    for (JsonElement b : o.getAsJsonArray("b")) {
                        body.add(b.getAsString());
                    }
                }
                note(font, flow, t, body, o.has("s") ? o.get("s").getAsString() : "tip");
                break;
            }
            case "th": {
                List<FormattedCharSequence> lines = split(font, new net.minecraft.network.chat.TextComponent(t), COL_W);
                flow.add(new Elem(Kind.TH, lines.size() * 9 + 4).lines(lines).color(HEADING));
                break;
            }
            case "tr": {
                ItemStack icon = o.has("icon") ? GuideItems.of(o.get("icon").getAsString()) : ItemStack.EMPTY;
                int gc = -1, ge = -1;
                if (o.has("go") && !o.get("go").isJsonNull()) {
                    JsonArray go = o.getAsJsonArray("go");
                    gc = go.get(0).getAsInt();
                    ge = go.get(1).getAsInt();
                }
                if (o.has("heat") && heat(font, flow, icon, t)) return;
                if (o.has("reading")) {
                    String time = o.has("time") ? o.get("time").getAsString() : "";
                    int available = COL_W - 20 - (time.isEmpty() ? 0 : font.width(time) + 4);
                    if (available < 20) {
                        t += " " + time;
                        time = "";
                        available = COL_W - 20;
                    }
                    List<FormattedCharSequence> lines = new ArrayList<>();
                    for (GuideText.Line line : GuideText.wrap(t, available, font::width)) {
                        lines.add(new net.minecraft.network.chat.TextComponent(t.substring(line.start(), line.end())).getVisualOrderText());
                    }
                    Elem row = new Elem(Kind.ROW, Math.max(16, lines.size() * 11) + 3)
                        .lines(lines).icon(icon).go(gc, ge).color(gc >= 0 ? NUMBER : TEXT);
                    row.sourceText = t;
                    row.time = time;
                    row.result = o.has("result") ? o.get("result").getAsString() : "";
                    row.fullIcon = true;
                    flow.add(row);
                } else {
                    row(font, flow, icon, t, gc >= 0 ? NUMBER : TEXT, 0, gc, ge);
                }
                break;
            }
            case "bul": case "num": {
                int indent = o.has("d") ? Math.max(0, Math.min(3, o.get("d").getAsInt())) : 0;
                String mark = k.equals("bul") ? "•" : (o.has("n") ? String.valueOf(o.get("n").getAsInt()) : "-");
                int x = indent * 4;
                ItemStack icon = o.has("icon") ? GuideItems.of(o.get("icon").getAsString()) : ItemStack.EMPTY;
                int textX = icon.isEmpty() ? (k.equals("bul") ? 8 : 11) : (k.equals("bul") ? 15 : 22);
                List<FormattedCharSequence> lines = split(font, new net.minecraft.network.chat.TextComponent(t), Math.max(40, COL_W - textX - x));
                Elem el = new Elem(k.equals("bul") ? Kind.BUL : Kind.NUM,
                    Math.max(icon.isEmpty() ? 0 : 12, lines.size() * 9 + 3))
                    .lines(lines).number(mark).color(TEXT).indent(indent).icon(icon);
                flow.add(el);
                break;
            }
            case "icons": {
                List<ItemStack> stacks = new ArrayList<>();
                for (JsonElement i : o.getAsJsonArray("ids")) {
                    stacks.add(GuideItems.of(i.getAsString()));
                }
                if (!stacks.isEmpty()) {
                    int rows = (stacks.size() + ICON_PER_ROW - 1) / ICON_PER_ROW;
                    flow.add(new Elem(Kind.ICONS, rows * ICON_STEP + 2).icons(stacks));
                }
                break;
            }
            case "recipes": {
                ResourceLocation id = o.has("recipe_id") ? ResourceLocation.tryParse(o.get("recipe_id").getAsString()) : null;
                int h = o.has("compact") ? GuideRecipes.compactHeight(id, RECIPE_H) : RECIPE_H;
                Elem recipe = new Elem(Kind.RECIPE, h).recipes(GuideRecipes.ids(o.getAsJsonArray("ids")));
                recipe.recipeId = id;
                flow.add(recipe);
                break;
            }
            case "code": {
                List<String> code = new ArrayList<>();
                for (JsonElement l : o.getAsJsonArray("l")) {
                    code.add(l.getAsString());
                }
                List<FormattedCharSequence> lines = new ArrayList<>();
                for (String s : code) {
                    for (FormattedCharSequence f : split(font, new net.minecraft.network.chat.TextComponent(s), COL_W - 6)) {
                        lines.add(f);
                    }
                }
                flow.add(new Elem(Kind.CODE, lines.size() * 9 + 6).lines(lines).color(MUTED));
                break;
            }
            case "rule": flow.add(new Elem(Kind.RULE, 7)); break;
            default: {
                break;
            }
        }
    }

    // mryt233 改：强调范围基于原文偏移，不从行首再次搜索可能重复的词。
    private static FormattedCharSequence styled(String text, GuideText.Line line, JsonArray marks) {
        MutableComponent result = new net.minecraft.network.chat.TextComponent("");
        int cursor = line.start();
        if (marks != null) {
            for (JsonElement item : marks) {
                JsonArray range = item.getAsJsonArray();
                int a = Math.max(cursor, range.get(0).getAsInt());
                int b = Math.min(line.end(), range.get(1).getAsInt());
                if (b <= a) continue;
                result.append(text.substring(cursor, a));
                result.append(new net.minecraft.network.chat.TextComponent(text.substring(a, b)).withStyle(ChatFormatting.UNDERLINE));
                cursor = b;
            }
        }
        return result.append(text.substring(cursor, line.end())).getVisualOrderText();
    }

    private static void reading(Font font, List<Elem> flow, JsonObject block, String text) {
        boolean minor = block.has("minor") && block.get("minor").getAsBoolean();
        int top = minor ? 9 : 0;
        List<GuideText.Line> rows = GuideText.wrap(text, COL_W, font::width);
        int limit = (COL_H - top - 3) / 12;
        for (int i = 0; i < rows.size(); i += limit) {
            List<FormattedCharSequence> lines = new ArrayList<>();
            for (int j = i; j < Math.min(i + limit, rows.size()); j++) {
                lines.add(styled(text, rows.get(j), block.getAsJsonArray("marks")));
            }
            Elem el = new Elem(Kind.READING, top + 12 * lines.size() + 3).lines(lines);
            el.sourceText = text.substring(rows.get(i).start(), rows.get(i + lines.size() - 1).end());
            el.minor = minor;
            if (minor) el.color = 0xFF55412C;
            flow.add(el);
        }
    }

    // mryt233 改：烹饪以食物为一组，热源靠左，时间连同单位靠右，整组换页。
    // 字体过宽时回落到按原始文字折行，而不是压缩或剪裁字形。
    private static boolean heat(Font font, List<Elem> flow, ItemStack icon, String text) {
        String[] rows = text.split("\n");
        if (rows.length < 2 || font.width(rows[0]) > COL_W - 20) return false;
        List<FormattedCharSequence> lines = new ArrayList<>();
        List<Elem.Position> positions = new ArrayList<>();
        lines.add(new net.minecraft.network.chat.TextComponent(rows[0]).getVisualOrderText());
        positions.add(new Elem.Position(20, 4));
        int y = 19;
        for (int i = 1; i < rows.length; i++) {
            int split = rows[i].indexOf(' ');
            if (split < 1) return false;
            String label = rows[i].substring(0, split), value = rows[i].substring(split + 1);
            int right = COL_W - font.width(value);
            if (right < 24 + font.width(label)) return false;
            lines.add(new net.minecraft.network.chat.TextComponent(label).getVisualOrderText());
            positions.add(new Elem.Position(20, y));
            lines.add(new net.minecraft.network.chat.TextComponent(value).getVisualOrderText());
            positions.add(new Elem.Position(right, y));
            y += 11;
        }
        if (y + 6 > COL_H) return false;
        Elem el = new Elem(Kind.CELLS, y + 6).icon(icon).lines(lines);
        el.positions = positions;
        el.sourceText = text;
        flow.add(el);
        return true;
    }

    private static void cells(Font font, List<Elem> flow, JsonObject block, String text) {
        String[] values = text.split("\t", -1);
        JsonArray widths = block.getAsJsonArray("widths");
        if (widths == null || widths.size() != values.length) {
            para(font, flow, text.replace('\t', ' '), TEXT, 4);
            return;
        }
        List<FormattedCharSequence> lines = new ArrayList<>();
        List<Elem.Position> positions = new ArrayList<>();
        boolean header = block.has("head") && block.get("head").getAsBoolean();
        int numeric = block.has("numeric_from") ? block.get("numeric_from").getAsInt() : values.length;
        int center = block.has("center") ? block.get("center").getAsInt() : -1;
        int x = 0, height = 0;
        for (int col = 0; col < values.length; col++) {
            int width = widths.get(col).getAsInt();
            if (width <= 1 || x + width > COL_W) {
                para(font, flow, text.replace('\t', ' '), TEXT, 4);
                return;
            }
            String cell = values[col];
            if (col == values.length - 1 && block.has("portion") && font.width(cell) > width - 1) {
                cell = cell.replaceFirst("^(\\d+ [份个片段块])", "$1\n");
            }
            int y = 0;
            for (GuideText.Line line : GuideText.wrap(cell, width - 1, font::width)) {
                String part = cell.substring(line.start(), line.end());
                int spare = Math.max(0, width - 1 - font.width(part));
                int inset = col >= numeric ? spare : col == center ? spare / 2 : 0;
                lines.add(new net.minecraft.network.chat.TextComponent(part).getVisualOrderText());
                positions.add(new Elem.Position(x + inset, y));
                y += 10;
            }
            height = Math.max(height, y);
            x += width;
        }
        if (height + 5 > COL_H) {
            para(font, flow, text.replace('\t', ' '), TEXT, 4);
            return;
        }
        Elem el = new Elem(Kind.CELLS, height + 5).lines(lines).color(header ? TIP : TEXT);
        el.positions = positions;
        el.sourceText = text;
        el.tableHead = header;
        flow.add(el);
    }

    private static void para(net.minecraft.client.gui.Font font, List<Elem> flow, String text, int color, int after) {
        if (text == null || text.isEmpty()) {
            return;
        }
        for (FormattedCharSequence line : split(font, new net.minecraft.network.chat.TextComponent(text), COL_W)) {
            flow.add(new Elem(Kind.TEXT, 9).lines(cn.blockforge.orient.framework.pure.Java8.list(line)).color(color));
        }
        flow.add(new Elem(Kind.GAP, after));
    }

    /** 提示框：一条竖色条 + 小标题 + 几行字（和网页教程的 tip / warn / dev 框对应）。 */
    private static void note(net.minecraft.client.gui.Font font, List<Elem> flow, String title, List<String> body, String kind) {
        int color;
        switch (kind) {
            case "warn": color = WARN; break;
            case "dev": color = NUMBER; break;
            case "quote": color = MUTED; break;
            default: color = TIP; break;
        }
        List<FormattedCharSequence> lines = new ArrayList<>();
        if (title != null && !title.isEmpty()) {
            lines.addAll(split(font, new net.minecraft.network.chat.TextComponent(title), COL_W - 10));
        }
        for (String s : body) {
            if (s != null && !s.isEmpty()) {
                lines.addAll(split(font, new net.minecraft.network.chat.TextComponent(s), COL_W - 10));
            }
        }
        if (lines.isEmpty()) {
            return;
        }
        flow.add(new Elem(Kind.NOTE, lines.size() * 9 + 6).lines(lines).color(color));
    }

    /** 一行「图标 + 文字」；go 不是 -1 时点这行会跳过去（本章目录）。 */
    private static void row(net.minecraft.client.gui.Font font, List<Elem> flow, ItemStack icon, String text, int color, int indent, int goCat, int goEntry) {
        int x = 15 + indent * 4;
        List<FormattedCharSequence> lines = split(font, new net.minecraft.network.chat.TextComponent(text == null ? "" : text), COL_W - x);
        Elem el = new Elem(Kind.ROW, lines.size() <= 1 ? 14 : lines.size() * 9 + 5)
            .lines(lines).color(color).icon(icon).indent(indent);
        if (goCat >= 0) {
            el.go(goCat, goEntry);
        }
        flow.add(el);
    }

    /** 装页：一列装满就换下一列（两列 = 一个跨页）；一块比一页还高（英文长段落、长提示框）就切成几块接着排。 */
    private static List<List<Elem>> pour(List<Elem> flow) {
        List<List<Elem>> cols = new ArrayList<>();
        List<Elem> parts = new ArrayList<>();
        for (Elem el : flow) parts.addAll(splitBlock(el));
        List<Elem> cur = new ArrayList<>();
        Elem header = null;
        int used = 0;
        for (int i = 0; i < parts.size(); i++) {
            Elem part = parts.get(i);
            if (part.kind != Kind.CELLS) header = null;
            if (part.tableHead) header = part;
            if (part.kind == Kind.BREAK) {
                if (!cur.isEmpty()) cols.add(cur);
                cur = new ArrayList<>();
                used = 0;
                continue;
            }
            int need = part.height;
            // 标题与首块同行，表头与首行同栏；超长资源包内容以能容纳的块为准。
            for (int j = i; j + 1 < parts.size(); j++) {
                Elem current = parts.get(j);
                if (current.kind != Kind.SUB && current.kind != Kind.TH && !current.tableHead) break;
                if (need + parts.get(j + 1).height > COL_H) break;
                need += parts.get(j + 1).height;
            }
            if (used + need > COL_H && !cur.isEmpty()) {
                cols.add(cur);
                cur = new ArrayList<>();
                used = 0;
                if (header != null && part != header && header.height + part.height <= COL_H) {
                    cur.add(header);
                    used = header.height;
                }
            }
            if (part.kind == Kind.GAP && cur.isEmpty()) continue;
            cur.add(part);
            used += part.height;
        }
        if (!cur.isEmpty()) cols.add(cur);
        return cols;
    }

    static boolean blockVisible(JsonObject bo) {
        if (bo.has("requires_flag")) {
            boolean expected = !bo.has("expected") || bo.get("expected").getAsBoolean();
            if (!Config.modeCondition(bo.get("requires_flag").getAsString(), expected)) {
                return false;
            }
        }
        return !(bo.has("simple_collapse") && bo.get("simple_collapse").getAsBoolean() && Config.simpleUiCollapse());
    }

    /** 一块比一页高就按行切开（提示框、列表、表格行、标题、代码），一排图标按行切。 */
    private static List<Elem> splitBlock(Elem el) {
        if (el.height <= COL_H) {
            return cn.blockforge.orient.framework.pure.Java8.list(el);
        }
        if (el.kind == Kind.ICONS) {
            List<Elem> out = new ArrayList<>();
            int per = Math.max(1, (COL_H - 2) / ICON_STEP * ICON_PER_ROW);
            for (int i = 0; i < el.icons.size(); i += per) {
                List<ItemStack> part = el.icons.subList(i, Math.min(el.icons.size(), i + per));
                out.add(new Elem(Kind.ICONS, ((part.size() + ICON_PER_ROW - 1) / ICON_PER_ROW) * ICON_STEP + 2).icons(part));
            }
            return out;
        }
        int pad;
        switch (el.kind) {
            case NOTE: pad = 6; break;
            case ROW: pad = 5; break;
            case BUL: case NUM: pad = 3; break;
            case SUB: pad = 5; break;
            case HEADER: pad = 10; break;
            default: pad = 0; break;
        }
        int step = el.kind == Kind.SUB || el.kind == Kind.HEADER ? HEADING_STEP : 9;
        int maxLines = Math.max(1, (COL_H - pad) / step);
        if (el.lines.size() <= maxLines) {
            return cn.blockforge.orient.framework.pure.Java8.list(el);
        }
        List<Elem> out = new ArrayList<>();
        for (int i = 0; i < el.lines.size(); i += maxLines) {
            List<FormattedCharSequence> part = el.lines.subList(i, Math.min(el.lines.size(), i + maxLines));
            Elem e = new Elem(el.kind, Math.max(pad + part.size() * step, el.kind == Kind.ROW ? 9 : 0))
                .lines(part).color(el.color).indent(el.indent);
            if (i == 0) {   // 图标、编号只画在头一块上
                e.icon(el.icon).number(el.number);
            }
            if (el.goCat >= 0 && i == 0) {
                e.go(el.goCat, el.goEntry);
            }
            out.add(e);
        }
        return out;
    }

    private static List<FormattedCharSequence> heading(Font font, Component title, int width) {
        // mryt233 改：标题也用原版字体和原生字宽。
        net.minecraft.network.chat.Style style = title.getStyle();
        String text = title.getString();
        if (!title.getSiblings().isEmpty() || text.contains("\n") || text.codePoints().noneMatch(Character::isIdeographic)) {
            return font.split(title.copy().setStyle(style), width);
        }
        return GuideText.heading(text, width, s -> font.width(new net.minecraft.network.chat.TextComponent(s).setStyle(style))).stream()
            .map(s -> new net.minecraft.network.chat.TextComponent(s).setStyle(style).getVisualOrderText()).collect(java.util.stream.Collectors.toList());
    }

    private static List<FormattedCharSequence> split(net.minecraft.client.gui.Font font, Component text, int width) {
        return font.split(text, width);
    }

    // ------------------------------------------------------------ 画

}
