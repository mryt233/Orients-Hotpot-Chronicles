// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceMetadata;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class Stage2BFlowUvTest {
    private static final ResourceLocation TEST = ResourceLocation.withDefaultNamespace("stage2b_uv_test");

    private static final class ProbeSprite extends TextureAtlasSprite {
        ProbeSprite(SpriteContents contents) {
            super(TEST, contents, 4096, 4096, 4000, 4000);
        }
    }

    private static SpriteContents pixels() {
        return new SpriteContents(TEST, new FrameSize(16, 16), new NativeImage(16, 16, true), ResourceMetadata.EMPTY);
    }

    private static final class Sink {
        final List<float[]> stream = new ArrayList<>();
        final VertexConsumer consumer = (VertexConsumer) Proxy.newProxyInstance(
            VertexConsumer.class.getClassLoader(), new Class<?>[] {VertexConsumer.class}, (proxy, method, args) -> {
                if (method.isDefault()) return InvocationHandler.invokeDefault(proxy, method, args);
                switch (method.getName()) {
                    case "addVertex" -> stream.add(new float[] {Float.NaN, Float.NaN, Float.NaN});
                    case "setUv" -> {
                        stream.getLast()[0] = (float) args[0];
                        stream.getLast()[1] = (float) args[1];
                    }
                    case "setNormal" -> stream.getLast()[2] = (float) args[1];
                    default -> { }
                }
                return proxy;
            });
    }

    @Test
    void everySubmittedBoxFaceKeepsAreaBeyondXAndZEdges() {
        try (var source = pixels()) {
            var sprite = new ProbeSprite(source);
            for (float[] b : new float[][] {
                {7F, 11.5F, 18.65F, 9F, 14.2F, 19.15F}, // 入桶竖段的实际越界深度
                {18.65F, 11.5F, 7F, 19.15F, 14.2F, 9F},
                {-3.15F, -0.3F, -19.15F, -2.65F, 0.1F, -18.65F},
                {15.875F, 15.5F, 15.9F, 16.125F, 16.25F, 16.2F},
                {1F, 1F, 1F, Math.nextUp(1F), Math.nextUp(1F), Math.nextUp(1F)}
            }) {
                var sink = new Sink();
                RendererBoxes.box(new PoseStack(), sink.consumer, sprite, 0,
                    b[0], b[1], b[2], b[3], b[4], b[5], -1);
                assertFaces(sink.stream, sprite, 6);
            }
        }
    }

    @Test
    void fallingStreamOmitsOnlyItsContactCap() {
        try (var source = pixels()) {
            var sprite = new ProbeSprite(source);
            var sink = new Sink();
            RendererBoxes.fallingBox(new PoseStack(), sink.consumer, sprite, 0, 7, 11, 18.65F, 9, 14.2F, 19.15F, -1);
            assertFaces(sink.stream, sprite, 5);
            assertFalse(sink.stream.stream().anyMatch(v -> v[2] > 0));
            assertTrue(sink.stream.stream().anyMatch(v -> v[2] < 0));
        }
    }

    @Test
    void wrappedRangesPreserveWidthAndKeepInRangeSampling() {
        assertEquals(new RendererBoxes.UvSpan(.25F, .75F), RendererBoxes.uvSpan(4, 12));
        for (float[] b : new float[][] {{18.65F, 19.15F}, {15.8F, 16.3F}, {-16.25F, -15.75F}}) {
            var span = RendererBoxes.uvSpan(b[0], b[1]);
            assertTrue(0F <= span.min() && span.max() <= 1F);
            assertEquals((b[1] - b[0]) / 16F, span.max() - span.min(), 1e-6F);
        }
        assertEquals(new RendererBoxes.UvSpan(0F, 1F), RendererBoxes.uvSpan(-8F, 18F));
    }

    private static void assertFaces(List<float[]> stream, TextureAtlasSprite sprite, int count) {
        assertEquals(count * 4, stream.size());
        for (int j = 0; j < stream.size(); j += 4) {
            var a = stream.get(j); var b = stream.get(j + 1); var c = stream.get(j + 2);
            for (var v : stream.subList(j, j + 4)) {
                assertTrue(v[0] >= sprite.getU0() && v[0] <= sprite.getU1());
                assertTrue(v[1] >= sprite.getV0() && v[1] <= sprite.getV1());
            }
            double area2 = ((double)b[0] - a[0]) * ((double)c[1] - a[1]) - ((double)b[1] - a[1]) * ((double)c[0] - a[0]);
            assertNotEquals(0D, area2, "同一面的前三个提交顶点不应有零 UV 面积");
        }
    }
}
