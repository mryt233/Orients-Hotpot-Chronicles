// mryt233 改：0.4.2-beta 适配 26.3。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client;

import net.minecraft.util.LightCoordsUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/** 从实际位点取原版打包光，不用邻格逐通道最大值。 */
final class PartLighting {
    private PartLighting() { }

    static BlockPos local(BlockPos origin, Direction northFacing, double x, double y, double z) {
        double worldX = switch (northFacing) {
            case EAST -> 16.0 - z;
            case SOUTH -> 16.0 - x;
            case WEST -> z;
            default -> x;
        };
        double worldZ = switch (northFacing) {
            case EAST -> x;
            case SOUTH -> 16.0 - z;
            case WEST -> 16.0 - x;
            default -> z;
        };
        return BlockPos.containing(origin.getX() + worldX / 16, origin.getY() + y / 16, origin.getZ() + worldZ / 16);
    }

    static int at(Level world, BlockPos origin, BlockPos at, int fallback) {
        if (origin.equals(at) || world == null || world.isOutsideBuildHeight(at) || !world.hasChunkAt(at)) return fallback;
        // mryt233 改：26.2 原版把同一位置的取光入口移到 LightCoordsUtil。
        return LightCoordsUtil.getLightCoords(world, at);
    }

    static int between(int near, int far, float t) {
        float mix = Math.max(0F, Math.min(1F, t));
        int sky = Math.round(LightCoordsUtil.sky(near) + (LightCoordsUtil.sky(far) - LightCoordsUtil.sky(near)) * mix);
        int block = Math.round(LightCoordsUtil.block(near) + (LightCoordsUtil.block(far) - LightCoordsUtil.block(near)) * mix);
        return LightCoordsUtil.pack(block, sky);
    }

    static AABB extended(BlockPos origin, double minY, double maxY, Direction front, double reach) {
        return new AABB(origin).expandTowards(0, Math.min(0,minY), 0)
            .expandTowards(front.getStepX() * reach, Math.max(0,maxY - 1), front.getStepZ() * reach);
    }
}
