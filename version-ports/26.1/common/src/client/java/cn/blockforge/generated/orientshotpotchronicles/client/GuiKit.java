// mryt233 改：0.4.2-beta 适配 26.1。
// mryt233 改：26.1 原版 API。
package cn.blockforge.generated.orientshotpotchronicles.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

/**
 * 火锅 / 灶膛界面共用的画框、槽位、缓动与随机工具。
 * 网页预览 viewer/screens.js 里有同名的一一对应实现，改这里要同步改那边。
 * 作者：mryt233
 * mryt233 改（2026-11-01，前置检查 W3）：从前置框架挪回火锅本体——黄铜 / 木板配色是火锅专用，前置不放具体内容。
 */
public final class GuiKit {
    public static final int RIM_LINE = 0xFF140A04;
    public static final int BRASS_DARK = 0xFF5A340E;
    public static final int BRASS = 0xFFB47A1C;
    public static final int BRASS_HI = 0xFFF0C459;
    public static final int COPPER_DARK = 0xFF7A3A12;
    public static final int COPPER = 0xFFC97A2A;
    public static final int COPPER_SHADE = 0xFF6E3A12;
    public static final int WOOD = 0xFF3A2310;
    public static final int WOOD_SEAM = 0xFF1B0F05;
    public static final int RIVET = 0xFFFFE39A;
    public static final int INNER_SHADOW = 0xFF120704;
    public static final int SLOT_SHADOW = 0xFF140B05;
    public static final int SLOT_LIGHT = 0xFF6B4524;
    public static final int SLOT_BG = 0xFF2A190C;
    public static final int LABEL = 0xFFE8C88A;
    public static final int TITLE = 0xFFF0D9A8;

    private GuiKit() {
    }

    // mryt233 改（2026-11-11）：共用命中、文字缩放及按钮像素；状态配色由调用方保留。
    public static boolean hit(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    public static void copperButton(GuiGraphicsExtractor g, int x, int y, int w, int h, int bg, int topColor) {
        g.fill(x, y, x + w, y + h, bg);
        g.fill(x, y, x + w, y + 1, topColor);
    }

    public static void valueBox(GuiGraphicsExtractor g, int x, int y, int w, int h, int bg, int topColor) {
        copperButton(g, x, y, w, h, bg, topColor);
    }

    /** 居中画一行字；宽度超过 max 就等比缩小，不截断成看不懂的残字。 */
    public static void fittedText(GuiGraphicsExtractor g, Font font, Component text, int centerX, int y, int max, int color) {
        fittedText(g, font, text, centerX, y, max, color, 0.6F);
    }

    // mryt233 改：宽度固定的控件可关闭缩放下限，完整文字仍由原版悬停提示朗读和显示。
    public static void fittedText(GuiGraphicsExtractor g, Font font, Component text, int centerX, int y, int max, int color,
                                  float minScale) {
        int w = font.width(text);
        if (w <= max) {
            g.centeredText(font, text, centerX, y, color);
            return;
        }
        float scale = Math.max(minScale, max / (float) w);
        g.pose().pushMatrix();
        g.pose().translate(centerX, y + 4);
        g.pose().scale(scale, scale);
        g.centeredText(font, text, 0, -4, color);
        g.pose().popMatrix();
    }

    /** mryt233 改：总览文字按左边界收字；短字保留原位置、字号和阴影。 */
    public static void fittedTextLeft(GuiGraphicsExtractor g, Font font, Component text, int x, int y, int max, int color) {
        int width = font.width(text);
        if (width <= max) {
            g.text(font, text, x, y, color, true);
            return;
        }
        float scale = max / (float) width;
        g.pose().pushMatrix();
        g.pose().translate(x, y + 4);
        g.pose().scale(scale, scale);
        g.text(font, text, 0, -4, color, true);
        g.pose().popMatrix();
    }

    // ------------------------------------------------------------------ 画框

    /** 黄铜包边 + 深色木板面板，左上角为 (0,0)。 */
    public static void frame(GuiGraphicsExtractor c, int w, int h, int seams, boolean bottomRivets) {
        c.fill(0, 0, w, h, RIM_LINE);
        c.fill(1, 1, w - 1, h - 1, BRASS_DARK);
        c.fill(2, 2, w - 2, h - 2, BRASS);
        c.fill(2, 2, w - 2, 5, BRASS_HI);
        c.fill(2, h - 5, w - 2, h - 2, COPPER_SHADE);
        c.fill(3, 3, w - 3, h - 3, WOOD);
        for (int i = 1; i <= seams; i++) {
            int ly = 3 + i * (h - 6) / (seams + 1);
            c.fill(3, ly, w - 3, ly + 1, WOOD_SEAM);
            c.fill(3, ly + 1, w - 3, ly + 2, 0x14FFFFFF);
        }
        rivet(c, 6, 6);
        rivet(c, w - 10, 6);
        if (bottomRivets) {
            rivet(c, 6, h - 10);
            rivet(c, w - 10, h - 10);
        }
    }

    public static void rivet(GuiGraphicsExtractor c, int x, int y) {
        c.fill(x, y, x + 4, y + 4, BRASS_DARK);
        c.fill(x, y, x + 4, y + 1, BRASS_HI);
        c.fill(x + 1, y + 1, x + 3, y + 3, RIVET);
    }

    /** 物品坐标 (x, y) 外围的 18x18 凹槽：左上压暗、右下透亮。 */
    public static void slotFrame(GuiGraphicsExtractor c, int x, int y) {
        c.fill(x - 1, y - 1, x + 17, y + 17, SLOT_LIGHT);
        c.fill(x - 1, y - 1, x + 16, y + 16, SLOT_SHADOW);
        c.fill(x, y, x + 16, y + 16, SLOT_BG);
    }

    public static void inventoryFrames(GuiGraphicsExtractor c, int x, int y, int hotbarY) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                slotFrame(c, x + col * 18, y + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            slotFrame(c, x + col * 18, hotbarY);
        }
    }

    // ------------------------------------------------------------------ 颜色

    private static int clamp255(double v) {
        return Math.max(0, Math.min(255, (int) v));
    }

    public static int shade(int color, double f) {
        return (color & 0xFF000000)
            | clamp255(((color >> 16) & 0xFF) * f) << 16
            | clamp255(((color >> 8) & 0xFF) * f) << 8
            | clamp255((color & 0xFF) * f);
    }

    public static int alpha(int color, double f) {
        return clamp255(((color >>> 24) & 0xFF) * f) << 24 | (color & 0xFFFFFF);
    }

    public static int mix(int a, int b, double t) {
        int r = (int) (((a >> 16) & 0xFF) * (1 - t) + ((b >> 16) & 0xFF) * t);
        int g = (int) (((a >> 8) & 0xFF) * (1 - t) + ((b >> 8) & 0xFF) * t);
        int bl = (int) ((a & 0xFF) * (1 - t) + (b & 0xFF) * t);
        return 0xFF000000 | r << 16 | g << 8 | bl;
    }

    // ------------------------------------------------------------------ 动画

    public static double frac(double x) {
        // 取小数部分必须是 x - floor(x)；用 ceil 会得到 0 或负数，气泡相位永远画不出来（2026-10-30）
        return x - Math.floor(x);
    }

    public static double easeOutCubic(double x) {
        return 1 - Math.pow(1 - x, 3);
    }

    public static double easeOutQuad(double x) {
        return 1 - (1 - x) * (1 - x);
    }

    public static double easeInOutSine(double x) {
        return -(Math.cos(Math.PI * x) - 1) / 2;
    }

    public static double easeOutBack(double x) {
        double c1 = 1.70158;
        double c3 = c1 + 1;
        return 1 + c3 * Math.pow(x - 1, 3) + c1 * Math.pow(x - 1, 2);
    }

    /** 整数哈希 → [0,1)。纯函数，动画不需要逐帧状态；与网页预览逐位一致。 */
    public static double hash(int a, int b) {
        int h = a * 374761393 + b * 668265263;
        h = (h ^ (h >>> 13)) * 1274126177;
        h ^= h >>> 16;
        return (h & 0xFFFFFFFFL) / 4294967296.0;
    }
}
