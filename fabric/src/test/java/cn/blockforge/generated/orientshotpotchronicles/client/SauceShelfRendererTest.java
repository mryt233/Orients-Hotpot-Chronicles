// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStationGeometry;
import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SauceShelfRendererTest {
    @Test
    void reloadInvalidatesBothMeasuredAndUnmeasurableModels() {
        var cache = new SauceShelfRenderer.SpriteBounds<Object, String>();
        var first = new Object();
        var missing = new Object();
        cache.begin(cn.blockforge.orient.framework.client.BakedQuadRemap.spriteGeneration());
        assertEquals("old", cache.get(first, ignored -> "old"));
        assertNull(cache.get(missing, ignored -> null));
        assertEquals("old", cache.get(first, ignored -> "unused"));
        assertNull(cache.get(missing, ignored -> "unused"));
        cn.blockforge.orient.framework.client.BakedQuadRemap.clearSpriteCache();
        cache.begin(cn.blockforge.orient.framework.client.BakedQuadRemap.spriteGeneration());
        assertEquals("new", cache.get(first, ignored -> "new"));
        assertEquals("now available", cache.get(missing, ignored -> "now available"));
    }

    @Test
    void marbleAndProxyCanReceiveAnAbsentParticleSprite() {
        var type = net.minecraft.client.resources.model.BakedModel.class;
        var model = (net.minecraft.client.resources.model.BakedModel) java.lang.reflect.Proxy.newProxyInstance(
            type.getClassLoader(), new Class<?>[] {type}, (proxy, method, args) -> {
                assertEquals("getParticleIcon", method.getName());
                return null;
            });
        assertNull(SauceShelfRenderer.particleSprite(null));
        assertNull(SauceShelfRenderer.particleSprite(model));
    }
    private static final SauceStationGeometry.Shelf SHELF =
        new SauceStationGeometry.Shelf(2.4F, 3.3F, 2.4F, 13.6F, 9.5F, 13.6F);

    @Test
    void meatballsKeepSmallRealisticProportionAndFormNonOverlappingCluster() {
        float d = FoodBallRenderer.DIAMETER;
        var three = SauceShelfRenderer.plan(SHELF, 1, 8, true, d, d, d);
        assertEquals(3, three.size());
        float diam = d * 16F * three.getFirst().scale();
        assertEquals(1.68F, diam, 0.05F);
        assertTrue(diam < 2.0F, "肉丸不应被反向放大成巨球");
        for (int i = 0; i < three.size(); i++) {
            var a = three.get(i);
            assertFalse(a.layFlat());
            assertTrue(a.x() - diam / 2F >= SHELF.x0() && a.x() + diam / 2F <= SHELF.x1());
            assertTrue(a.z() - diam / 2F >= SHELF.z0() && a.z() + diam / 2F <= SHELF.z1());
            assertTrue(a.y() - diam / 2F >= SHELF.floor() && a.y() + diam / 2F < 8.2F);
            for (int j = i + 1; j < three.size(); j++) {
                var b = three.get(j);
                double dist = Math.hypot(a.x() - b.x(), a.z() - b.z());
                assertTrue(dist > diam * 0.99, "品字形肉丸之间不应互相穿模");
            }
        }
    }

    @Test
    void fullBlockStaysSingleCappedAtThreePointFivePixelsBelowApron() {
        var block = SauceShelfRenderer.plan(SHELF, 0, 64, false, 1F, 1F, 1F);
        assertEquals(1, block.size());
        var p = block.getFirst();
        assertFalse(p.layFlat());
        float side = 16F * p.scale();
        assertEquals(SauceShelfRenderer.MAX_EXTENT_PX, side, 0.01F);
        assertTrue(p.y() + side / 2F < 8.2F, "方块顶部应低于围梁底沿留透气缝");
    }

    @Test
    void flatTwoDItemsLieFlatAndStackByRealThickness() {
        var flat = SauceShelfRenderer.plan(SHELF, 2, 16, false, 0.875F, 0.875F, 0.0625F);
        assertEquals(3, flat.size());
        for (int i = 0; i < flat.size(); i++) {
            var p = flat.get(i);
            assertTrue(p.layFlat());
            assertTrue(p.scale() <= SauceShelfRenderer.BASE_SCALE + 1e-5F);
            assertTrue(p.y() < SHELF.floor() + 1.5F);
            if (i > 0) assertTrue(p.y() > flat.get(i - 1).y());
        }
    }

    // mryt233 改：验证真正的矩阵、接触面和偏转后的包围盒，不只检查布尔开关。
    @Test
    void asymmetricThinModelFacesUpAndTouchesShelfAtItsActualThickness() {
        float cx = .21F, cy = .62F, cz = .33F, thickness = .005F;
        var layers = SauceShelfRenderer.plan(SHELF, 2, 2, false, .31F, .65F, thickness);
        float previousTop = SHELF.floor();
        for (var p : layers) {
            PoseStack pose = new PoseStack();
            p.apply(pose, cx, cy, cz);
            var matrix = pose.last().pose();
            var center = matrix.transformPosition(new Vector3f(cx - .5F, cy - .5F, cz - .5F)).mul(16F);
            assertEquals(p.x(), center.x, 1e-5F);
            assertEquals(p.z(), center.z, 1e-5F);
            var normal = pose.last().normal().transform(new Vector3f(0, 0, 1));
            assertEquals(1F, normal.y, 1e-5F);
            float halfHeight = 8F * thickness * p.scale();
            assertEquals(previousTop + SauceShelfRenderer.CONTACT_PX, center.y - halfHeight, 1e-5F);
            previousTop = center.y + halfHeight;
        }
        assertEquals(2, layers.size());
    }

    @Test
    void oversizedFlatAndTallModelsStayInsideRotatedCells() {
        var narrow = new SauceStationGeometry.Shelf(5F, 3.3F, 5F, 11F, 9.5F, 11F);
        for (int slot = 0; slot < 4; slot++) {
            for (boolean flat : new boolean[]{true, false}) {
                float width = 4F, height = 8F, depth = flat ? .0625F : 5F;
                var placements = SauceShelfRenderer.plan(narrow, slot, 64, false, width, height, depth);
                assertEquals(flat ? 3 : 1, placements.size());
                for (var p : placements) {
                    PoseStack pose = new PoseStack();
                    p.apply(pose, .5F, .5F, .5F);
                    for (int x : new int[]{-1, 1}) for (int y : new int[]{-1, 1}) for (int z : new int[]{-1, 1}) {
                        var v = pose.last().pose().transformPosition(new Vector3f(x * width / 2, y * height / 2, z * depth / 2)).mul(16F);
                        assertTrue(v.y >= narrow.floor() && v.y <= narrow.ceiling());
                        for (int facing = 0; facing < 4; facing++) {
                            var rotated = new Vector3f(v.x - 8, 0, v.z - 8).rotateY(facing * (float) Math.PI / 2F);
                            var center = new Vector3f(narrow.centerX(slot) - 8, 0, narrow.centerZ(slot) - 8).rotateY(facing * (float) Math.PI / 2F);
                            assertTrue(Math.abs(rotated.x - center.x) <= narrow.cellWidth() / 2F);
                            assertTrue(Math.abs(rotated.z - center.z) <= narrow.cellDepth() / 2F);
                        }
                    }
                }
            }
        }
    }

    @Test
    void tinyCustomModelsNeverScaleUpAboveBaseScale() {
        var tiny = SauceShelfRenderer.plan(SHELF, 3, 5, false, 0.15F, 0.15F, 0.15F);
        assertFalse(tiny.isEmpty());
        for (var p : tiny) {
            assertTrue(p.scale() <= SauceShelfRenderer.BASE_SCALE + 1e-5F);
        }
    }
}
