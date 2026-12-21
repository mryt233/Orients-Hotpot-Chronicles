// 作者：mryt233。指南三倍界面专用：按覆盖面积保留 16×16 汉字点阵的笔画分量。
package cn.blockforge.generated.orientshotpotchronicles.client.guide;

import java.util.function.IntUnaryOperator;

final class GuideCoverage {
    static final int SIDE = 24;

    private GuideCoverage() {}

    static boolean eligible(int codepoint, int left, int right, int bits) {
        return left == 0 && right == 15 && bits == 16
            && Character.UnicodeScript.of(codepoint) == Character.UnicodeScript.HAN;
    }

    // 共用 48 格坐标：源格宽 3，目标格宽 2。每个目标格覆盖四个小格，
    // 直接求和，不先插值再模糊。原版 LineData 每行从 int 的最高位开始。
    static byte[] alpha(IntUnaryOperator line) {
        byte[] alpha = new byte[SIDE * SIDE];
        for (int y = 0; y < SIDE; y++) {
            int above = line.applyAsInt(2 * y / 3);
            int below = line.applyAsInt((2 * y + 1) / 3);
            for (int x = 0; x < SIDE; x++) {
                int left = 31 - 2 * x / 3;
                int right = 31 - (2 * x + 1) / 3;
                int n = ((above >>> left) & 1) + ((above >>> right) & 1)
                      + ((below >>> left) & 1) + ((below >>> right) & 1);
                alpha[y * SIDE + x] = (byte) ((255 * n + 2) / 4);
            }
        }
        return alpha;
    }
}
