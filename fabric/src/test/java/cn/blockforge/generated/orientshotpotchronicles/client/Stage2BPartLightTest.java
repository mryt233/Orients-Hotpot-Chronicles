// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class Stage2BPartLightTest {
    private static final BlockPos ORIGIN = new BlockPos(-14, 38, -17);

    @Test
    void potBowlAndRotatedMillSampleTheirActualNeighbour() {
        for (Direction face : Direction.Plane.HORIZONTAL) {
            assertEquals(ORIGIN.above(), PartLighting.local(ORIGIN, face, 4, 18.3, 13));
            assertEquals(ORIGIN, PartLighting.local(ORIGIN, face, 4, 14.3, 13));
            assertEquals(ORIGIN, PartLighting.local(ORIGIN, face.getOpposite(), 8, 14.8, 15.85));
            assertEquals(ORIGIN.relative(face), PartLighting.local(ORIGIN, face.getOpposite(), 8, 13, 19.0));
        }
        assertEquals(ORIGIN.above(), PartLighting.local(ORIGIN, Direction.NORTH, 8, 26, 8));
        assertEquals(39, PartLighting.local(ORIGIN, Direction.NORTH, 8, 16, 8).getY());
    }

    @Test
    void flowUsesBothSampledEndpointsWithoutRaisingDarkChannels() {
        int near = LightTexture.pack(1, 14), far = LightTexture.pack(13, 1);
        assertEquals(near, PartLighting.between(near, far, 0));
        assertEquals(far, PartLighting.between(near, far, 1));
        assertEquals(LightTexture.pack(7, 8), PartLighting.between(near, far, .5F));
        assertEquals(near, PartLighting.at(null, ORIGIN, ORIGIN.relative(Direction.NORTH), near));
    }

    @Test
    void limitedBoxesCoverHighAndFacingPartsWithoutLeakingAcrossOtherCells() throws Exception {
        var base = new AABB(ORIGIN);
        for (Direction face : Direction.Plane.HORIZONTAL) {
            assertEquals(base, PartLighting.extended(ORIGIN, 0, .95, face, 0));
            var mill = PartLighting.extended(ORIGIN, 0, 1.5, face, 3.15D/16);
            assertEquals(1.5D, mill.getYsize(), 1e-8);
            assertEquals(1D + (face.getAxis() == Direction.Axis.X ? 3.15D/16 : 0), mill.getXsize(), 1e-8);
            assertEquals(1D + (face.getAxis() == Direction.Axis.Z ? 3.15D/16 : 0), mill.getZsize(), 1e-8);
            assertTrue(Double.isFinite(mill.minX + mill.minY + mill.minZ + mill.maxX + mill.maxY + mill.maxZ));
        }
        assertEquals(ORIGIN.getY() - .008, PartLighting.extended(ORIGIN, -.008, 1, Direction.NORTH, 0).minY, 1e-8);
        for (var type : new Class<?>[] {BenchLegsRenderer.class, HotPotBlockEntityRenderer.class,
                StoneMillRenderer.class, SauceStationRenderer.class}) {
            var method = type.getMethod("getRenderBoundingBox", BlockEntity.class);
            assertEquals(AABB.class, method.getReturnType());
            assertTrue(method.isBridge(), type.getName());
        }
    }
}
