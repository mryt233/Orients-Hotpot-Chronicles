// 作者：mryt233。按当前资源包实际字宽折行，保留在原文中的偏移，供跨行强调使用。
package cn.blockforge.generated.orientshotpotchronicles.client.guide;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class GuideText {
    private GuideText() { }

    static final class Line {
            private final int start, end;
            Line(int start, int end) { this.start = start; this.end = end; }
            public int start() { return start; }
            public int end() { return end; }
        }
    private static final Pattern TOKEN = Pattern.compile(
        "红砖侧面|灶台顶面|任意一格|按住右键|清汤|饥饿|锅内涮煮|什么区别|Shift *右键|(?:第|约)?[0-9]+(?:\\.[0-9]+)?(?:[～~至][0-9]+)? *(?:分钟|[秒点刀圈片份格步颗下层桶块次样个种排%])?|[A-Za-z]+|.");
    private static final String CLOSE = "。、：；，！？）”」】》…％%.,;:!?)]";
    private static final String OPEN = "（“「【《([";

    // mryt233 改：标题先按「，」「：」和成组数量分行，放不下再用正文断行规则。
    static List<String> heading(String text, int width, ToIntFunction<String> measure) {
        if (measure.applyAsInt(text) <= width) return cn.blockforge.orient.framework.pure.Java8.list(text);
        for (int i = text.length() - 1; i > 0; i--) {
            if (text.charAt(i) != '（' && "，：、".indexOf(text.charAt(i - 1)) < 0) continue;
            String first = text.substring(0, i), second = text.substring(i);
            if (CLOSE.indexOf(second.charAt(0)) < 0 && measure.applyAsInt(first) <= width
                    && measure.applyAsInt(second) <= width) return cn.blockforge.orient.framework.pure.Java8.list(first, second);
        }
        return wrap(text, width, measure).stream().map(line -> text.substring(line.start(), line.end())).collect(java.util.stream.Collectors.toList());
    }

    static List<Line> wrap(String text, int width, ToIntFunction<String> measure) {
        List<Line> lines = new ArrayList<>();
        int start = 0;
        while (start < text.length()) {
            int at = text.indexOf('\n', start);
            int end = at < 0 ? text.length() : at;
            paragraph(lines, text, start, end, Math.max(1, width), measure);
            start = end + 1;
        }
        return lines;
    }

    private static void paragraph(List<Line> lines, String text, int start, int end, int width,
                                  ToIntFunction<String> measure) {
        int before = lines.size();
        Matcher token = TOKEN.matcher(text);
        int pos = start;
        while (pos < end) {
            if (pos == start && Character.isWhitespace(text.charAt(pos))) {
                start = ++pos;
                continue;
            }
            int next = pos;
            do {
                token.region(next, end);
                next = token.lookingAt() ? token.end() : text.offsetByCodePoints(next, 1);
            } while (next < end && (CLOSE.indexOf(text.charAt(next)) >= 0 || OPEN.indexOf(text.charAt(next - 1)) >= 0));
            if (measure.applyAsInt(text.substring(start, next)) > width) {
                if (pos > start) {
                    add(lines, text, start, pos);
                    start = pos;
                    continue;
                }
                // 自定义字体或超长单词：至少消费一个完整码点，不能死循环或截断代理对。
                next = text.offsetByCodePoints(pos, 1);
                while (next < end) {
                    int candidate = text.offsetByCodePoints(next, 1);
                    if (measure.applyAsInt(text.substring(start, candidate)) > width) break;
                    next = candidate;
                }
            }
            pos = next;
        }
        add(lines, text, start, end);
        if (lines.size() - before < 2) return;
        Line last = lines.get(lines.size() - 1), prev = lines.get(lines.size() - 2);
        int cut = prev.end - 2;
        if (last.start == prev.end && prev.end - prev.start >= 4 &&
            text.substring(last.start, last.end).matches("[一-龥][。！？]?") &&
            text.substring(prev.end - 4, prev.end).matches("[一-龥]{4}") &&
            measure.applyAsInt(text.substring(cut, last.end)) <= width) {
            lines.set(lines.size() - 2, new Line(prev.start, cut));
            lines.set(lines.size() - 1, new Line(cut, last.end));
        }
    }

    private static void add(List<Line> lines, String text, int start, int end) {
        while (end > start && Character.isWhitespace(text.charAt(end - 1))) end--;
        if (end > start) lines.add(new Line(start, end));
    }
}
