// mryt233 改：0.4.3-beta 适配 1.16.5。
// 作者：mryt233。收到延迟交互时重查资格，不为请求加载区块。
package cn.blockforge.generated.orientshotpotchronicles.network;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;

final class KitchenAccess {
    private KitchenAccess() { }

    static boolean allowed(Player player, BlockPos pos) {
        if (player == null || pos == null || !player.isAlive() || player.removed || player.isSpectator()) return false;
        net.minecraft.world.level.Level level = player.level;
        return !level.isClientSide && level.isInWorldBounds(pos) && player.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(pos)) <= 64
            && level.hasChunkAt(pos) && level.mayInteract(player, pos);
    }
}
