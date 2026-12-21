// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/** 从实际位点取原版打包光，不用邻格逐通道最大值。 */
final class PartLighting {
    private PartLighting() { }

    static BlockPos local(BlockPos origin, Direction northFacing, double x, double y, double z) {
        double worldX = cn.blockforge.orient.framework.pure.Java8.evaluate(() -> { switch (northFacing) {
            case EAST : return  16.0 - z;
            case SOUTH : return  16.0 - x;
            case WEST : return  z;
            default : return  x;
        } });
        double worldZ = cn.blockforge.orient.framework.pure.Java8.evaluate(() -> { switch (northFacing) {
            case EAST : return  x;
            case SOUTH : return  16.0 - z;
            case WEST : return  16.0 - x;
            default : return  z;
        } });
        return new BlockPos(origin.getX() + worldX / 16, origin.getY() + y / 16, origin.getZ() + worldZ / 16);
    }

    static int at(Level world, BlockPos origin, BlockPos at, int fallback) {
        if (origin.equals(at) || world == null || world.isOutsideBuildHeight(at) || !world.hasChunkAt(at)) return fallback;
        return LevelRenderer.getLightColor(world, at);
    }

    static int between(int near, int far, float t) {
        float mix = Math.max(0F, Math.min(1F, t));
        int sky = Math.round(LightTexture.sky(near) + (LightTexture.sky(far) - LightTexture.sky(near)) * mix);
        int block = Math.round(LightTexture.block(near) + (LightTexture.block(far) - LightTexture.block(near)) * mix);
        return LightTexture.pack(block, sky);
    }

    static AABB extended(BlockPos origin, double minY, double maxY, Direction front, double reach) {
        return new AABB(origin).expandTowards(0, Math.min(0,minY), 0)
            .expandTowards(front.getStepX() * reach, Math.max(0,maxY - 1), front.getStepZ() * reach);
    }
}
