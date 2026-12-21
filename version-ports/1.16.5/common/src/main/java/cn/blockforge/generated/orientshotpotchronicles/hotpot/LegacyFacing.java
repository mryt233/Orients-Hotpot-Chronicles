// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import java.util.Locale;
import net.minecraft.core.Direction;

final class LegacyFacing {
    private LegacyFacing() {}

    // 1.16.5 的 byName 仅在客户端游戏类中存在；存档必须能在独立服读回。
    static Direction readHorizontal(String name, Direction fallback) {
        if (name != null) {
            String key = name.toLowerCase(Locale.ROOT);
            for (Direction facing : Direction.Plane.HORIZONTAL) {
                if (facing.getSerializedName().equals(key)) return facing;
            }
        }
        return fallback;
    }
}
