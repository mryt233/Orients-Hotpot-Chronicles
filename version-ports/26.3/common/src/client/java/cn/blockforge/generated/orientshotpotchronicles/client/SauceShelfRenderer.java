// mryt233 改：0.4.2-beta 适配 26.3。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client;

import net.minecraft.world.level.Level;

import net.minecraft.client.renderer.item.ItemStackRenderState;

import cn.blockforge.orient.framework.client.RenderFrame;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStationGeometry.Shelf;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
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
    private static final Bounds BALL = new Bounds(.5F, .5F, .5F,
        FoodBallRenderer.DIAMETER, FoodBallRenderer.DIAMETER, FoodBallRenderer.DIAMETER);
    private static final Bounds ICON = new Bounds(.5F, .5F, .5F, 1, 1, .0625F);

    record Placement(float x, float y, float z, float scale, boolean layFlat, float yRotDeg) {
        void apply(PoseStack pose, float xCenter, float yCenter, float zCenter) {
            pose.translate(x / 16F, y / 16F, z / 16F);
            if (yRotDeg != 0F) pose.rotate(Axis.YP.rotationDegrees(yRotDeg));
            // mryt233 改：原版生成物品的 +Z 正面转向 +Y，中心偏移也跟着旋转。
            if (layFlat) pose.rotate(Axis.XP.rotationDegrees(-90F));
            pose.scale(scale, scale, scale);
            pose.translate(.5F - xCenter, .5F - yCenter, .5F - zCenter);
        }
    }

    void render(List<ItemStack> stacks, Shelf shelf, PoseStack pose, RenderFrame buffers, int light, Level level) {
        for (int i = 0; i < Math.min(stacks.size(), 4); i++) {
            ItemStack stack = stacks.get(i);
            boolean ball = FoodBallRenderer.isBall(stack);
            // mryt233 改：同一份本线物品状态供测量与提交，不重复提取。
            ItemStackRenderState state = new ItemStackRenderState();
            net.minecraft.client.Minecraft.getInstance().getItemModelResolver()
                .updateForTopItem(state, stack, ItemDisplayContext.NONE, level, null, i);
            Bounds measured = ball ? BALL : measured(state);
            boolean icon = measured == null;
            if (icon) measured = ICON;
            TextureAtlasSprite sprite = ball || icon ? particleSprite(state) : null;
            if ((ball || icon) && sprite == null) continue;
            for (Placement p : plan(shelf, i, stack.getCount(), ball, measured.w, measured.h, measured.d)) {
                pose.pushPose();
                try {
                    p.apply(pose, measured.x, measured.y, measured.z);
                    if (ball) {
                        FoodBallRenderer.renderBall(sprite, pose, buffers, light);
                    } else if (icon) {
                        pose.translate(-.5, -.5, -.5);
                        RendererBoxes.box(pose, buffers.getBuffer(RenderTypes.entityCutout(sprite.atlasLocation())),
                            sprite, light, 0, 0, 7.5F, 16, 16, 8.5F, 0xFFFFFFFF);
                    } else {
                        buffers.item(state, light, OverlayTexture.NO_OVERLAY, pose);
                    }
                } finally { pose.popPose(); }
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
        if (cellW <= 0F || cellD <= 0F || cellH <= 0F) return List.of();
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

    private static Bounds measured(ItemStackRenderState model) {
        if (model.isEmpty()) return null;
        try {
            var b = model.getModelBoundingBox();
            double w = b.getXsize(), h = b.getYsize(), d = b.getZsize();
            if (!Double.isFinite(w + h + d) || w <= 0 || h <= 0 || w > 8 || h > 8 || d > 8) return null;
            return new Bounds((float)(.5 + (b.minX + b.maxX) * .5), (float)(.5 + (b.minY + b.maxY) * .5),
                (float)(.5 + (b.minZ + b.maxZ) * .5), (float)w, (float)h, Math.max(.002F, (float)d));
        } catch (RuntimeException failure) { return null; }
    }

    static TextureAtlasSprite particleSprite(ItemStackRenderState model) {
        var material = model == null ? null : model.pickParticleMaterial(RandomSource.create(42));
        return material == null ? null : material.sprite();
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

    private record Bounds(float x, float y, float z, float w, float h, float d) { }
}
