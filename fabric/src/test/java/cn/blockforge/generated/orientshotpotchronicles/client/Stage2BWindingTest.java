// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client;

import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

final class Stage2BWindingTest {
    @Test
    void sixBenchAndBambooFacesPointAlongTheirOutwardNormals() {
        assertFaces(2, 9, 1.5F);
        assertFaces(3.825F, .55F, .55F);
        assertFaces(4.675F, .38F, .38F);
    }

    private static void assertFaces(float width, float height, float depth) {
        var count = new AtomicInteger();
        OutwardBoxFaces.emit(0, -height, -depth / 2, width, 0, depth / 2,
            (nx, ny, nz, w, h, ax, ay, az, bx, by, bz, cx, cy, cz, dx, dy, dz) -> {
                Vector3f a = new Vector3f(ax, ay, az), b = new Vector3f(bx, by, bz);
                Vector3f c = new Vector3f(cx, cy, cz), d = new Vector3f(dx, dy, dz);
                Vector3f normal = new Vector3f(nx, ny, nz);
                assertTrue(new Vector3f(b).sub(a).cross(new Vector3f(c).sub(a)).dot(normal) > 0);
                assertTrue(new Vector3f(c).sub(a).cross(new Vector3f(d).sub(a)).dot(normal) > 0);
                assertTrue(w > 0 && h > 0);
                count.incrementAndGet();
            });
        assertEquals(6, count.get());
    }

    @Test
    void bambooHandleAndTipSampleNonzeroRectanglesWithinTheirColourBands() {
        for (float center : new float[] {.25F, .75F}) {
            var uv = PlateHolderRenderer.bambooUv(center);
            assertTrue((uv.u1() - uv.u0()) * (uv.v1() - uv.v0()) > 0);
            assertTrue(uv.u0() > center - .0625F && uv.u1() < center + .0625F);
            assertTrue(uv.v0() > .4375F && uv.v1() < .5625F);
        }
    }
}
