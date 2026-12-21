// 作者：mryt233。覆盖整词折行、中文禁则和强调原文定位。
package cn.blockforge.generated.orientshotpotchronicles.client.guide;

import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GuideTextTest {
    private static List<String> rows(String text, int width) {
        return GuideText.wrap(text, width, String::length).stream()
            .map(line -> text.substring(line.start(), line.end())).toList();
    }

    @Test void quantitiesAndRepeatedText() {
        assertEquals(List.of("先煮", "7.5 秒，", "再煮 5 秒"), rows("先煮 7.5 秒，再煮 5 秒", 6));
        var spans = GuideText.wrap("熟虾 3 点\n虾仁 3 点", 8, String::length);
        assertEquals(7, spans.getLast().start());
        assertEquals(13, spans.getLast().end());
    }

    @Test void headingBreaksKeepQuestionsAndCountsTogether() {
        for (var pair : List.of(List.of("切了两刀，", "怎么还没出片？"),
                List.of("橙子树与野生植株", "（15 种）"), List.of("不同的汤涮出来有", "什么区别？"))) {
            String text = String.join("", pair);
            assertEquals(pair, GuideText.heading(text, 11, String::length));
            assertEquals(List.of(text), GuideText.heading(text, 24, String::length));
        }
        assertEquals(List.of("看", "「锅内涮煮」。"), rows("看「锅内涮煮」。", 7));
        assertEquals(List.of("回 5 点", "饥饿。"), rows("回 5 点饥饿。", 6));
    }

    @Test void searchUsesUnwrappedCells() {
        assertEquals("火腿肠 1 刀 3 片火腿肠片", GuideSearch.plain("火腿肠\t1 刀\t3 片火腿肠片"));
        assertEquals("圈外 56 圈里 9", GuideSearch.plain("圈外 56\n圈里 9"));
    }

    @Test void punctuationAndLongTokens() {
        assertEquals(List.of("先放", "（虾）", "再煮。"), rows("先放（虾）再煮。", 3));
        String text = "NeoForge🍲";
        assertEquals(text, String.join("", rows(text, 1)));
        assertEquals(List.of("切石机也能拆蟹。", "没锅也能用熔炉、", "烟熏炉或营火烤熟。"),
            rows("切石机也能拆蟹。\n没锅也能用熔炉、\n烟熏炉或营火烤熟。", 12));
    }
}
