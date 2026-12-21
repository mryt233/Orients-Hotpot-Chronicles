// 作者：mryt233。以独立的 48×48 展开结果为基准，覆盖汉字点阵边缘与内部。
package cn.blockforge.generated.orientshotpotchronicles.client.guide;

import java.util.Random;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GuideCoverageTest {
    private static void check(int[] rows) {
        byte[] actual = GuideCoverage.alpha(y -> rows[y]);
        int[] sums = new int[24 * 24];
        for (int y = 0; y < 16; y++) for (int x = 0; x < 16; x++) {
            if ((rows[y] & (Integer.MIN_VALUE >>> x)) == 0) continue;
            for (int a = y * 3; a < y * 3 + 3; a++) for (int b = x * 3; b < x * 3 + 3; b++) {
                sums[(a / 2) * 24 + b / 2]++;
            }
        }
        assertEquals(sums.length, actual.length);
        int[] table = {0, 64, 128, 191, 255};
        for (int i = 0; i < sums.length; i++) assertEquals(table[sums[i]], Byte.toUnsignedInt(actual[i]));
    }

    @Test void eachSourceDotKeepsItsArea() {
        for (int i = 0; i < 256; i++) {
            int[] r = new int[16];
            r[i / 16] = Integer.MIN_VALUE >>> (i % 16);
            check(r);
        }
    }

    @Test void combinationsAndUnusedLowerBits() {
        Random rng = new Random(17);
        int[] r = new int[16];
        check(r);
        java.util.Arrays.fill(r, -1);
        check(r);
        for (int j = 0; j < 100; j++) {
            for (int y = 0; y < 16; y++) r[y] = rng.nextInt();
            check(r);
        }
    }

    @Test void allThinHorizontalStrokesKeepSameWeight() {
        for (int row = 0; row < 16; row++) {
            int[] r = new int[16];
            r[row] = 0xffff0000;
            byte[] alpha = GuideCoverage.alpha(y -> r[y]);
            int mass = 0;
            for (int i = 0; i < 24; i++) mass += Byte.toUnsignedInt(alpha[i * 24]);
            assertEquals(255 + 128, mass);
        }
    }

    @Test void onlyFullWidthHan() {
        assertTrue(GuideCoverage.eligible('涮', 0, 15, 16));
        for (int cp : "123.一口ABC，。★".codePoints().toArray()) {
            assertEquals(cp == '一' || cp == '口', GuideCoverage.eligible(cp, 0, 15, 16));
        }
        assertFalse(GuideCoverage.eligible('锅', 1, 15, 16));
        assertFalse(GuideCoverage.eligible('锅', 0, 14, 16));
        assertFalse(GuideCoverage.eligible('锅', 0, 15, 24));
    }
}
