// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client.config;

/** 1.16.5 粒子滑条：保留原版贴图两端，水平平铺中段。 */
public final class ParticleSliderTrack {
    private static final int CAP = 4;
    private static final int RIGHT_U = 196;
    private static final int MIDDLE = RIGHT_U - CAP;

    private ParticleSliderTrack() { }

    @FunctionalInterface
    public interface Slice {
        void draw(int x, int u, int width);
    }

    /** 按从左到右的顺序给出目标 X 偏移、贴图 U 偏移及片宽。滑条至少有两端帽的宽度。 */
    public static void draw(int width, Slice slice) {
        slice.draw(0, 0, CAP);
        int right = width - CAP;
        for (int x = CAP; x < right; ) {
            int length = Math.min(MIDDLE, right - x);
            slice.draw(x, CAP, length);
            x += length;
        }
        slice.draw(right, RIGHT_U, CAP);
    }
}
