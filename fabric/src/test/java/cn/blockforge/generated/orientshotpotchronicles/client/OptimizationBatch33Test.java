// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.PotLayout;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.SharedConstants;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OptimizationBatch33Test {
    @BeforeAll static void bootstrap() { SharedConstants.tryDetectVersion(); Bootstrap.bootStrap(); }

    @Test void primitiveBubbleCoordinatesClassifyExactlyLikeOldModelCoordinates() {
        float lo = 1.5F / 16, size = 13F / 16;
        for (var layout : PotLayout.values()) for (boolean turned : new boolean[]{false, true}) {
            for (int u = 0; u <= 52; u++) for (int v = 0; v <= 52; v++) {
                double x = lo + size * (u / 52.0), z = lo + size * (v / 52.0);
                var old = PotLayout.toModel((x - lo) / size, (z - lo) / size, turned);
                assertEquals(layout.sideAt(old[0], old[1]), BoilingEffects.bubbleSide(layout, turned, lo, size, x, z));
            }
        }
        assertEquals(PotLayout.NONE, BoilingEffects.bubbleSide(PotLayout.FOUR_GRID, false, lo, size, 0.5, 0.5));
    }

    @Test void cachedTextureIdSurvivesReloadButPositiveAndNegativeSpriteEntriesDoNot() {
        var cache = new SauceStationRenderer.SurfaceSprites<String>();
        var saved = new AtomicReference<ResourceLocation>();
        cache.begin(10);
        assertEquals("old", cache.get("test:msg", false, (id, texture) -> {
            assertEquals("test:block/sauce_msg", texture.toString());
            saved.set(texture);
            return "old";
        }));
        assertNull(cache.get("test:msg", true, (id, texture) -> {
            assertEquals("test:block/msg", texture.toString());
            return null;
        }));
        assertEquals("old", cache.get("test:msg", false, (id, texture) -> fail("二次查图集")));
        assertNull(cache.get("test:msg", true, (id, texture) -> fail("重复查缺图")));
        cache.begin(11);
        assertEquals("new", cache.get("test:msg", false, (id, texture) -> {
            assertSame(saved.get(), texture);
            return "new";
        }));
        assertEquals("available", cache.get("test:msg", true, (id, texture) -> "available"));
    }

    @Test void sauceQuadKeepsLegacyCornerOrderUvsAndPackedLightForEveryTurn() {
        float[][] previousPos = {{2,3},{14,3},{14,12},{2,12}};
        float[][] previousUv = {{1,2},{9,2},{9,15},{1,15}};
        for (int rot = 0; rot < 4; rot++) {
            List<float[]> stream = new ArrayList<>();
            var sink = (VertexConsumer) Proxy.newProxyInstance(VertexConsumer.class.getClassLoader(),
                new Class<?>[]{VertexConsumer.class}, (proxy, m, a) -> {
                    if (m.getName().equals("setLight")) { assertEquals(0x00350058, a[0]); return proxy; }
                    if (m.isDefault()) return InvocationHandler.invokeDefault(proxy,m,a);
                    switch (m.getName()) {
                        case "addVertex" -> stream.add(new float[]{(float)a[0],(float)a[1],(float)a[2],0,0});
                        case "setUv" -> { stream.getLast()[3]=(float)a[0]; stream.getLast()[4]=(float)a[1]; }
                        case "setNormal" -> assertEquals(1F,a[1]);
                        default -> { }
                    }
                    return proxy;
                });
            SauceStationRenderer.quad(sink,new PoseStack().last(),0x00350058,null,2,8,3,14,12,1,2,9,15,rot,0xCABFE1);
            assertEquals(4,stream.size());
            for (int j=0; j<4; j++) {
                int k=3-j;
                float[] uv=previousUv[(k+rot)%4];
                assertArrayEquals(new float[]{previousPos[k][0]/16,.5F,previousPos[k][1]/16,uv[0]/16,uv[1]/16},stream.get(j));
            }
        }
    }

    @Test void boardPhaseZeroUsesOriginalStackAndDoesNotConsultRecipes() {
        var food = new ItemStack(Items.PORKCHOP);
        food.set(DataComponents.CUSTOM_NAME, Component.literal("零阶段"));
        assertSame(food, CuttingBoardRenderer.displayFood(null,food,0));
        assertSame(ItemStack.EMPTY, CuttingBoardRenderer.displayFood(null,ItemStack.EMPTY,3));
        assertSame(food, CuttingBoardRenderer.displayFood(null,food,-1));
    }
}
