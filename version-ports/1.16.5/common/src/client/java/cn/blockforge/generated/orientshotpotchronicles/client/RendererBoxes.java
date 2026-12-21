// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

/**
 * 方块实体自定义长方体 / 液面绘制公共原语（0..16 像素坐标，统一 UV 与亮度法线）。
 * 作者：mryt233
 */
final class RendererBoxes {
    private RendererBoxes() {
    }

    static void box(PoseStack matrices, VertexConsumer vc, TextureAtlasSprite sprite, int light,
                    float x0, float y0, float z0, float x1, float y1, float z1, int argb) {
        drawBox(matrices, vc, sprite, light, x0, y0, z0, x1, y1, z1, argb, false, null, true);
    }

    /** mryt233 改：落浆与上方流束抵接，接合处不再画内部顶盖。 */
    static void fallingBox(PoseStack matrices, VertexConsumer vc, TextureAtlasSprite sprite, int light,
                           float x0, float y0, float z0, float x1, float y1, float z1, int argb) {
        drawBox(matrices, vc, sprite, light, x0, y0, z0, x1, y1, z1, argb, false, null, false);
    }

    // mryt233 改：复用原版 BlockElement 的默认裁图坐标，让运行时上盘和 JSON 同一格对齐。
    static void modelBox(PoseStack matrices, VertexConsumer vc, TextureAtlasSprite sprite, int light,
                         float x0, float y0, float z0, float x1, float y1, float z1, int argb) {
        drawBox(matrices, vc, sprite, light, x0, y0, z0, x1, y1, z1, argb, true, null, true);
    }

    /** mryt233 改：流束不改盒体与 UV；沿局部流向给顶点两端不同亮度。 */
    static void flowBox(PoseStack matrices, VertexConsumer vc, TextureAtlasSprite sprite, int near, int far,
                        float x0, float y0, float z0, float x1, float y1, float z1, int argb) {
        LightRamp ramp = near == far ? null : new LightRamp(z0 / 16F, z1 / 16F, near, far);
        drawBox(matrices, vc, sprite, near, x0, y0, z0, x1, y1, z1, argb, false, ramp, true);
    }

    private static final class LightRamp {
        private final float begin;
        private final float end;
        private final int near;
        private final int far;
        private LightRamp(float begin, float end, int near, int far) {
            this.begin = begin;
            this.end = end;
            this.near = near;
            this.far = far;
        }
        public float begin() { return begin; }
        public float end() { return end; }
        public int near() { return near; }
        public int far() { return far; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            LightRamp value = (LightRamp) other;
            return true && java.util.Objects.equals(begin, value.begin) && java.util.Objects.equals(end, value.end) && java.util.Objects.equals(near, value.near) && java.util.Objects.equals(far, value.far);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(begin);
            hash = 31 * hash + java.util.Objects.hashCode(end);
            hash = 31 * hash + java.util.Objects.hashCode(near);
            hash = 31 * hash + java.util.Objects.hashCode(far);
            return hash;
        }
        @Override public String toString() { return "LightRamp[" + "begin=" + begin + ", end=" + end + ", near=" + near + ", far=" + far + "]"; }

        int at(float z) { return PartLighting.between(near, far, (z - begin) / (end - begin)); }
    }

    static final class UvSpan {
        private final float min;
        private final float max;
        UvSpan(float min, float max) {
            this.min = min;
            this.max = max;
        }
        public float min() { return min; }
        public float max() { return max; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            UvSpan value = (UvSpan) other;
            return true && java.util.Objects.equals(min, value.min) && java.util.Objects.equals(max, value.max);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(min);
            hash = 31 * hash + java.util.Objects.hashCode(max);
            return hash;
        }
        @Override public String toString() { return "UvSpan[" + "min=" + min + ", max=" + max + "]"; }
 }

    /** mryt233 改：先回绕起点，再把整段放回同一贴图片；不能分别钳位两个端点。 */
    static UvSpan uvSpan(float min, float max) {
        float start = min / 16F;
        float end = max / 16F;
        if (max <= min) {
            float point = Math.max(0F, Math.min(1F, start));
            return new UvSpan(point, point);
        }
        // 保留至少一个可作 1-u 镜像的浮点间隔，避免极窄面归一化后重合。
        float width = Math.min(1F, Math.max(Math.ulp(1F), (max - min) / 16F));
        if (min >= 0F && max <= 16F && end - start >= Math.ulp(1F)) {
            return new UvSpan(start, end);
        }
        float localStart = start % 1F;
        if (localStart < 0F) localStart += 1F;
        localStart = Math.min(localStart, 1F - width);
        return new UvSpan(localStart, localStart + width);
    }

    private static void drawBox(PoseStack matrices, VertexConsumer vc, TextureAtlasSprite sprite, int light,
                                float x0, float y0, float z0, float x1, float y1, float z1, int argb,
                                boolean modelUv, LightRamp ramp, boolean drawTop) {
        PoseStack.Pose e = matrices.last();
        float a = x0 / 16F, b = y0 / 16F, c = z0 / 16F;
        float d = x1 / 16F, f = y1 / 16F, g = z1 / 16F;
        int r = (argb >> 16) & 0xFF;
        int gr = (argb >> 8) & 0xFF;
        int bl = argb & 0xFF;
        int al = (argb >> 24) & 0xFF;
        UvSpan xUv = uvSpan(x0, x1), zUv = uvSpan(z0, z1);
        // 极窄的 Y 面在 16-y 中也可能丢掉宽度；-y 与 16-y 的周期相同。
        UvSpan yUv = y1 > y0 && 16F - y1 == 16F - y0 ? uvSpan(-y1, -y0) : uvSpan(16F - y1, 16F - y0);
        float u0x = xUv.min(), u1x = xUv.max();
        float u0z = zUv.min(), u1z = zUv.max();
        float v0y = yUv.min(), v1y = yUv.max();

        quad(vc, e, sprite, light, ramp, r, gr, bl, al, 0, 0, -1,
            modelUv ? 1F - u1x : u0x, v0y, modelUv ? 1F - u0x : u1x, v1y,
            d, f, c, a, f, c, a, b, c, d, b, c);
        quad(vc, e, sprite, light, ramp, r, gr, bl, al, 0, 0, 1, u0x, v0y, u1x, v1y,
            a, f, g, d, f, g, d, b, g, a, b, g);
        quad(vc, e, sprite, light, ramp, r, gr, bl, al, -1, 0, 0, u0z, v0y, u1z, v1y,
            a, f, c, a, f, g, a, b, g, a, b, c);
        quad(vc, e, sprite, light, ramp, r, gr, bl, al, 1, 0, 0,
            modelUv ? 1F - u1z : u0z, v0y, modelUv ? 1F - u0z : u1z, v1y,
            d, f, g, d, f, c, d, b, c, d, b, g);
        if (drawTop) {
            quad(vc, e, sprite, light, ramp, r, gr, bl, al, 0, 1, 0, u0x, u0z, u1x, u1z,
                a, f, c, d, f, c, d, f, g, a, f, g);
        }
        quad(vc, e, sprite, light, ramp, r, gr, bl, al, 0, -1, 0,
            u0x, modelUv ? 1F - u1z : u0z, u1x, modelUv ? 1F - u0z : u1z,
            a, b, g, d, b, g, d, b, c, a, b, c);
    }

    static void topQuad(PoseStack matrices, VertexConsumer vc, TextureAtlasSprite sprite, int light,
                        float x0, float y, float z0, float x1, float z1, int argb) {
        PoseStack.Pose e = matrices.last();
        int r = (argb >> 16) & 0xFF;
        int gr = (argb >> 8) & 0xFF;
        int bl = argb & 0xFF;
        int al = (argb >> 24) & 0xFF;
        UvSpan xUv = uvSpan(x0, x1), zUv = uvSpan(z0, z1);
        float u0 = xUv.min(), u1 = xUv.max();
        float v0 = zUv.min(), v1 = zUv.max();
        float ax = x0 / 16F, bx = x1 / 16F, fy = y / 16F, cz = z0 / 16F, dz = z1 / 16F;
        quad(vc, e, sprite, light, null, r, gr, bl, al, 0, 1, 0, u0, v0, u1, v1,
            ax, fy, cz, bx, fy, cz, bx, fy, dz, ax, fy, dz);
    }

    private static void quad(VertexConsumer vc, PoseStack.Pose e, TextureAtlasSprite s, int light, LightRamp ramp,
                             int r, int g, int b, int a, float nx, float ny, float nz,
                             float uMin, float vMin, float uMax, float vMax,
                             float x0, float y0, float z0, float x1, float y1, float z1,
                             float x2, float y2, float z2, float x3, float y3, float z3) {
        float u0 = s.getU(16F * uMin);
        float u1 = s.getU(16F * uMax);
        float v0 = s.getV(16F * vMin);
        float v1 = s.getV(16F * vMax);
        // 大图集上的浮点精度也可能把极窄但有效的局部 UV 合并；只在精灵内部留一格浮点间隔。
        if (uMax > uMin && u0 == u1) {
            if (u1 < s.getU1()) u1 = Math.nextUp(u1);
            else if (u0 > s.getU0()) u0 = Math.nextDown(u0);
        }
        if (vMax > vMin && v0 == v1) {
            if (v1 < s.getV1()) v1 = Math.nextUp(v1);
            else if (v0 > s.getV0()) v0 = Math.nextDown(v0);
        }
        // mryt233 改：统一按 OpenGL / 原版 FaceBakery 逆时针正面（CCW）绕序发射顶点，避免光影下法线反相或背面剔除。
        vertex(vc, e, x0, y0, z0, u0, v0, r, g, b, a, ramp == null ? light : ramp.at(z0), nx, ny, nz);
        vertex(vc, e, x3, y3, z3, u0, v1, r, g, b, a, ramp == null ? light : ramp.at(z3), nx, ny, nz);
        vertex(vc, e, x2, y2, z2, u1, v1, r, g, b, a, ramp == null ? light : ramp.at(z2), nx, ny, nz);
        vertex(vc, e, x1, y1, z1, u1, v0, r, g, b, a, ramp == null ? light : ramp.at(z1), nx, ny, nz);
    }

    private static void vertex(VertexConsumer vc, PoseStack.Pose e, float x, float y, float z, float u, float v,
                               int r, int g, int b, int a, int light, float nx, float ny, float nz) {
        vc.vertex(e.pose(), x, y, z).color(r, g, b, a).uv(u, v)
            .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(e.normal(), nx, ny, nz).endVertex();
    }
}
