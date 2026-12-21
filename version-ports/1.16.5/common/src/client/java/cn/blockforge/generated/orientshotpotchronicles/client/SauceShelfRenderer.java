// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStationGeometry.Shelf;
import cn.blockforge.orient.framework.client.BakedQuadRemap;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import java.util.Random;
import net.minecraft.client.renderer.block.model.ItemTransforms.TransformType;
import net.minecraft.world.item.ItemStack;

/**
 * 开放式蘸料台下层搁板展示：保留物品真实相对比例（绝不把小件反向拉大填满格子），
 * 肉丸/虾滑按 1～3 颗品字形小簇平铺，薄平面 2D 物品平躺按实际厚度叠放，3D 大件单件稳放。
 * mryt233 改。
 */
final class SauceShelfRenderer {
    static final float BASE_SCALE = 0.28F;
    static final float MAX_EXTENT_PX = 3.5F;
    static final float FLAT_DEPTH_LIMIT = 0.16F;
    static final float GAP_PX = 0.08F;
    static final float CONTACT_PX = 0.002F; // mryt233 改：仅分离共面，不作为视觉留缝。
    private static final float[] FLAT_YAWS = {0F, 11F, -9F};
    private static final float[][] FLAT_OFFSETS = {{0F, 0F}, {0.14F, -0.10F}, {-0.12F, 0.12F}};
    private static final Direction[] FACES = Direction.values();
    private static final Bounds BALL = new Bounds(.5F, .5F, .5F,
        FoodBallRenderer.DIAMETER, FoodBallRenderer.DIAMETER, FoodBallRenderer.DIAMETER);
    private static final Bounds ICON = new Bounds(.5F, .5F, .5F, 1, 1, .0625F);
    private final Random random = new Random(42L);
    private final SpriteBounds<BakedModel, Bounds> bounds = new SpriteBounds<>();
    private final ItemRenderer renderer;

    static final class Placement {
        private final float x;
        private final float y;
        private final float z;
        private final float scale;
        private final boolean layFlat;
        private final float yRotDeg;
        Placement(float x, float y, float z, float scale, boolean layFlat, float yRotDeg) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.scale = scale;
            this.layFlat = layFlat;
            this.yRotDeg = yRotDeg;
        }
        public float x() { return x; }
        public float y() { return y; }
        public float z() { return z; }
        public float scale() { return scale; }
        public boolean layFlat() { return layFlat; }
        public float yRotDeg() { return yRotDeg; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            Placement value = (Placement) other;
            return true && java.util.Objects.equals(x, value.x) && java.util.Objects.equals(y, value.y) && java.util.Objects.equals(z, value.z) && java.util.Objects.equals(scale, value.scale) && java.util.Objects.equals(layFlat, value.layFlat) && java.util.Objects.equals(yRotDeg, value.yRotDeg);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(x);
            hash = 31 * hash + java.util.Objects.hashCode(y);
            hash = 31 * hash + java.util.Objects.hashCode(z);
            hash = 31 * hash + java.util.Objects.hashCode(scale);
            hash = 31 * hash + java.util.Objects.hashCode(layFlat);
            hash = 31 * hash + java.util.Objects.hashCode(yRotDeg);
            return hash;
        }
        @Override public String toString() { return "Placement[" + "x=" + x + ", y=" + y + ", z=" + z + ", scale=" + scale + ", layFlat=" + layFlat + ", yRotDeg=" + yRotDeg + "]"; }

        void apply(PoseStack pose, float xCenter, float yCenter, float zCenter) {
            pose.translate(x / 16F, y / 16F, z / 16F);
            if (yRotDeg != 0F) pose.mulPose(Vector3f.YP.rotationDegrees(yRotDeg));
            // mryt233 改：原版生成物品的 +Z 正面转向 +Y，中心偏移也跟着旋转。
            if (layFlat) pose.mulPose(Vector3f.XP.rotationDegrees(-90F));
            pose.scale(scale, scale, scale);
            pose.translate(.5F - xCenter, .5F - yCenter, .5F - zCenter);
        }
    }

    SauceShelfRenderer(ItemRenderer renderer) { this.renderer = renderer; }

    void render(List<ItemStack> stacks, Shelf shelf, PoseStack pose, MultiBufferSource buffers, int light) {
        bounds.begin(BakedQuadRemap.spriteGeneration());
        for (int i = 0; i < stacks.size(); i++) {
            ItemStack stack = stacks.get(i);
            BakedModel model = renderer.getModel(stack, null, null);
            if (model == null) continue;
            boolean ball = FoodBallRenderer.isBall(stack);
            Bounds measured = ball ? BALL : measured(model);
            boolean icon = measured == null;
            if (icon) measured = ICON;
            // mryt233 改：精灵跟随本次模型，不从旧图集借；不存在时只跳过该格。
            TextureAtlasSprite sprite = ball || icon ? particleSprite(model) : null;
            if ((ball || icon) && sprite == null) continue;
            for (Placement p : plan(shelf, i, stack.getCount(), ball, measured.w, measured.h, measured.d)) {
                pose.pushPose();
                try {
                    p.apply(pose, measured.x, measured.y, measured.z);
                    if (ball) {
                        FoodBallRenderer.renderBall(sprite, pose, buffers, light);
                    } else if (icon) {
                        pose.translate(-.5, -.5, -.5);
                        RendererBoxes.box(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS)),
                            sprite, light, 0, 0, 7.5F, 16, 16, 8.5F, 0xFFFFFFFF);
                    } else {
                        renderer.render(stack, net.minecraft.client.renderer.block.model.ItemTransforms.TransformType.NONE, false, pose, buffers, light, OverlayTexture.NO_OVERLAY, model);
                    }
                } finally {
                    pose.popPose();
                }
            }
        }
    }

    /** 纯几何排布计算（返回方块像素坐标系 0..16 内的摆放点），便于无 GL 单测校验。 */
    static List<Placement> plan(Shelf shelf, int slot, int count, boolean ball, float w, float h, float d) {
        int safeCount = Math.max(1, count);
        float bw = w, bh = h, bd = d;
        float cx = shelf.centerX(slot), cz = shelf.centerZ(slot);
        float cellW = shelf.cellWidth() - 2 * GAP_PX;
        float cellD = shelf.cellDepth() - 2 * GAP_PX;
        float cellH = shelf.ceiling() - shelf.floor() - CONTACT_PX;
        if (cellW <= 0F || cellD <= 0F || cellH <= 0F) return cn.blockforge.orient.framework.pure.Java8.list();
        List<Placement> out = new ArrayList<>(3);

        if (ball) {
            float diam0 = Math.max(bw, Math.max(bh, bd)) * 16F;
            int n = Math.min(3, safeCount);
            // 保持真实小肉丸比例，品字形平铺 1～3 颗不叠罗汉，整体绝不超格。
            float clusterW = n == 1 ? 1F : 2.12F;
            float clusterD = n == 1 ? 1F : (n == 2 ? 1.36F : 1.98F);
            float scale = Math.min(BASE_SCALE, Math.min(MAX_EXTENT_PX / diam0,
                Math.min(cellW / (diam0 * clusterW), Math.min(cellD / (diam0 * clusterD), cellH / diam0))));
            float diam = diam0 * scale;
            float y = shelf.floor() + CONTACT_PX + diam / 2F;
            if (n == 1) {
                out.add(new Placement(cx, y, cz, scale, false, 0F));
            } else if (n == 2) {
                out.add(new Placement(cx - 0.56F * diam, y, cz + 0.18F * diam, scale, false, 0F));
                out.add(new Placement(cx + 0.56F * diam, y, cz - 0.18F * diam, scale, false, 0F));
            } else {
                out.add(new Placement(cx, y, cz - 0.52F * diam, scale, false, 0F));
                out.add(new Placement(cx - 0.56F * diam, y, cz + 0.46F * diam, scale, false, 0F));
                out.add(new Placement(cx + 0.56F * diam, y, cz + 0.46F * diam, scale, false, 0F));
            }
            return out;
        }

        if (bd <= FLAT_DEPTH_LIMIT) {
            // 薄平面 2D 物品平躺在搁板上：水平占 (bw, bh)，竖直厚度为 bd。
            float wPx = bw * 16F, dPx = bh * 16F, tPx = bd * 16F;
            float scale = Math.min(BASE_SCALE, Math.min(MAX_EXTENT_PX / Math.max(wPx, dPx), cellH / tPx));
            int n = Math.min(3, Math.min(safeCount, (int) ((cellH + CONTACT_PX) / (tPx * scale + CONTACT_PX))));
            while (n > 1 && !canOffset(n, cellW, cellD)) n--;
            for (int layer = 0; layer < n; layer++) {
                double angle = Math.toRadians(FLAT_YAWS[layer]);
                double cos = Math.abs(Math.cos(angle)), sin = Math.abs(Math.sin(angle));
                float width = (float) (wPx * cos + dPx * sin), depth = (float) (wPx * sin + dPx * cos);
                scale = Math.min(scale, Math.min((cellW - 2 * Math.abs(FLAT_OFFSETS[layer][0])) / width,
                    (cellD - 2 * Math.abs(FLAT_OFFSETS[layer][1])) / depth));
            }
            float thick = tPx * scale, step = thick + CONTACT_PX;
            for (int layer = 0; layer < n; layer++) {
                out.add(new Placement(cx + FLAT_OFFSETS[layer][0], shelf.floor() + CONTACT_PX + thick / 2F + layer * step,
                    cz + FLAT_OFFSETS[layer][1], scale, true, FLAT_YAWS[layer]));
            }
            return out;
        }

        // 3D 立体物体（方块、餐具、高模型）：保留相对比例，单件稳放不叠罗汉。
        float wPx = bw * 16F, hPx = bh * 16F, dPx = bd * 16F;
        float scale = Math.min(BASE_SCALE, Math.min(MAX_EXTENT_PX / Math.max(wPx, Math.max(hPx, dPx)),
            Math.min(cellW / wPx, Math.min(cellH / hPx, cellD / dPx))));
        out.add(new Placement(cx, shelf.floor() + CONTACT_PX + (hPx * scale) / 2F, cz, scale, false, 0F));
        return out;
    }

    private static boolean canOffset(int layers, float width, float depth) {
        for (int i = 1; i < layers; i++) {
            if (2 * Math.abs(FLAT_OFFSETS[i][0]) >= width || 2 * Math.abs(FLAT_OFFSETS[i][1]) >= depth) return false;
        }
        return true;
    }

    private Bounds measured(BakedModel model) {
        if (model.isCustomRenderer()) return null;
        return bounds.get(model, this::scanSafely);
    }

    private Bounds scanSafely(BakedModel model) {
        try { return scan(model); }
        catch (RuntimeException failure) { return null; }
    }

    static TextureAtlasSprite particleSprite(BakedModel model) {
        return model == null ? null : model.getParticleIcon();
    }

    /** 图集代次也失效未测得范围的条目；保留原容量与按模型标识的比较。 */
    static final class SpriteBounds<K, V> {
        private final Map<K, V> entries = new IdentityHashMap<>();
        private long generation = Long.MIN_VALUE;

        void begin(long current) {
            if (generation != current) {
                entries.clear();
                generation = current;
            }
        }

        V get(K object, Function<K, V> source) {
            if (entries.containsKey(object)) return entries.get(object);
            if (entries.size() >= 128) entries.clear();
            V value = source.apply(object);
            entries.put(object, value);
            return value;
        }
    }

    private Bounds scan(BakedModel model) {
        float x0 = 20, y0 = 20, z0 = 20, x1 = -20, y1 = -20, z1 = -20;
        int stride = DefaultVertexFormat.BLOCK.getVertexSize() / 4, quads = 0;
        for (int face = -1; face < FACES.length; face++) {
            random.setSeed(42);
            for (net.minecraft.client.renderer.block.model.BakedQuad quad : model.getQuads(null, face < 0 ? null : FACES[face], random)) {
                if (++quads > 2048) return null;
                int[] v = quad.getVertices();
                for (int i = 0; i + 2 < v.length; i += stride) {
                    float x = Float.intBitsToFloat(v[i]), y = Float.intBitsToFloat(v[i+1]), z = Float.intBitsToFloat(v[i+2]);
                    if (!Float.isFinite(x + y + z) || Math.max(Math.abs(x), Math.max(Math.abs(y), Math.abs(z))) > 16) return null;
                    x0 = Math.min(x0, x); y0 = Math.min(y0, y); z0 = Math.min(z0, z);
                    x1 = Math.max(x1, x); y1 = Math.max(y1, y); z1 = Math.max(z1, z);
                }
            }
        }
        if (quads == 0 || x1 < x0 || y1 < y0 || z1 < z0) return null;
        return new Bounds((x0+x1)/2, (y0+y1)/2, (z0+z1)/2, x1-x0, y1-y0, z1-z0);
    }

    private static final class Bounds {
        private final float x;
        private final float y;
        private final float z;
        private final float w;
        private final float h;
        private final float d;
        private Bounds(float x, float y, float z, float w, float h, float d) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.w = w;
            this.h = h;
            this.d = d;
        }
        public float x() { return x; }
        public float y() { return y; }
        public float z() { return z; }
        public float w() { return w; }
        public float h() { return h; }
        public float d() { return d; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            Bounds value = (Bounds) other;
            return true && java.util.Objects.equals(x, value.x) && java.util.Objects.equals(y, value.y) && java.util.Objects.equals(z, value.z) && java.util.Objects.equals(w, value.w) && java.util.Objects.equals(h, value.h) && java.util.Objects.equals(d, value.d);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(x);
            hash = 31 * hash + java.util.Objects.hashCode(y);
            hash = 31 * hash + java.util.Objects.hashCode(z);
            hash = 31 * hash + java.util.Objects.hashCode(w);
            hash = 31 * hash + java.util.Objects.hashCode(h);
            hash = 31 * hash + java.util.Objects.hashCode(d);
            return hash;
        }
        @Override public String toString() { return "Bounds[" + "x=" + x + ", y=" + y + ", z=" + z + ", w=" + w + ", h=" + h + ", d=" + d + "]"; }
 }
}
