// mryt233 改：0.4.2-beta 适配 26.3。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

/** 灶台和锅菜单共用的火态及余燃协议，不参与服务端计时或存档。 */
final class MenuFire {
    static final int OFF = 0, IDLE = 1, FUEL = 2, MANUAL_OFF = 3, OPEN_FIRE = 4;
    private static final int SCALE = Short.MAX_VALUE;

    private MenuFire() { }

    static boolean lit(int state) {
        return state == IDLE || state == FUEL || state == OPEN_FIRE;
    }

    static int encodeProgress(int remaining, int total) {
        if (remaining <= 0) return 0;
        return (int) Math.round(SCALE * Math.min(1D, remaining / (double) Math.max(1, total)));
    }

    static float decodeProgress(int progress) {
        return Math.clamp(progress, 0, SCALE) / (float) SCALE;
    }
}
