// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client;

import static cn.blockforge.generated.orientshotpotchronicles.client.RenderSprites.sprite;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPot;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStationBlock;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStationBlockEntity;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStationGeometry;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.SeasoningDef;
import cn.blockforge.orient.framework.client.BakedQuadRemap;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.RenderType;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import cn.blockforge.orient.framework.client.ClientContent.BlockRendererFactory;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import com.mojang.math.Vector3f;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;

/**
 * 蘸料台小碗里的调料面（2026-10-23 用户改成碗不固定后，新增）：每个碗装什么由方块实体决定，方块状态表示不了，
 * 所以台身和空碗是方块模型，碗里的调料面在这里画。
 * mryt233 改：按款式读取与满碗模型共源的碗内坐标；葱花与香菜仍是四层透明碎末。
 * 网页预览 viewer/animations.js 的 sauce_station 场景与本类对应。
 * 作者：mryt233 */
public class SauceStationRenderer extends PartBoundedRenderer<SauceStationBlockEntity> {
    // mryt233 改：只开放式需要拟合储物模型，空九碗不阻断底层展示。
    private final SauceShelfRenderer shelf;
    private final SurfaceSprites<TextureAtlasSprite> surfaceSprites = new SurfaceSprites<>();

    public SauceStationRenderer(net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher ctx) {
        super(ctx);
        shelf = new SauceShelfRenderer(net.minecraft.client.Minecraft.getInstance().getItemRenderer());
    }

    @Override
    public AABB getRenderBoundingBox(SauceStationBlockEntity be) {
        final Object[] orient$subject1 = new Object[1];
if (!((orient$subject1[0] = be.getBlockState().getBlock()) instanceof SauceStationBlock)) return new AABB(be.getBlockPos());
        float top = 16F;
        for (int i = 0; i < SauceStationBlockEntity.BOWLS; i++) {
            cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStationGeometry.Bowl bowl = ((SauceStationBlock) orient$subject1[0]).geometry().bowl(i);
            top = Math.max(top, bowl.surface().y());
            for (cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStationGeometry.Surface layer : bowl.garnish()) top = Math.max(top, layer.y());
        }
        return PartLighting.extended(be.getBlockPos(), 0, top / 16.0, Direction.NORTH, 0);
    }

    @Override
    public void render(SauceStationBlockEntity be, float tickDelta, PoseStack matrices, MultiBufferSource consumers,
                       int light, int overlay) {
        BlockState state = be.getBlockState();
        final Object[] orient$subject2 = new Object[1];
if (!((orient$subject2[0] = state.getBlock()) instanceof SauceStationBlock)) {
            return;
        }
        SauceStationGeometry geometry = ((SauceStationBlock) orient$subject2[0]).geometry();
        Direction facing = state.getValue(SauceStationBlock.FACING);
        SeasoningDef[] kinds = new SeasoningDef[SauceStationBlockEntity.BOWLS];
        TextureAtlasSprite[] sprites = new TextureAtlasSprite[SauceStationBlockEntity.BOWLS];
        boolean hasAtlas = false;
        boolean hasFallback = false;
        surfaceSprites.begin(BakedQuadRemap.spriteGeneration());
        for (int i = 0; i < SauceStationBlockEntity.BOWLS; i++) {
            SeasoningDef s = be.kindDef(i);
            if (s == null || be.available(i) == 0) {
                continue;
            }
            kinds[i] = s;
            sprites[i] = surfaceSprites.get(s.id(), s.garnish(), SauceStationRenderer::surfaceSprite);
            if (sprites[i] != null) {
                hasAtlas = true;
            } else {
                hasFallback = true;
            }
        }
        boolean hasShelf = geometry.shelf() != null && !be.shelfDisplay().isEmpty();
        if (!hasAtlas && !hasFallback && !hasShelf) {
            return;
        }
        matrices.pushPose();
        matrices.translate(0.5, 0, 0.5);
        // 和方块状态一样转：模型正面朝北，facing 东 / 南 / 西 = 绕 y 顺时针 90 / 180 / 270°
        matrices.mulPose(Vector3f.YP.rotationDegrees(-modelRotation(facing)));
        matrices.translate(-0.5, 0, -0.5);
        PoseStack.Pose e = matrices.last();
        // mryt233 改（2026-11-15）：分两批获取缓冲，避免循环中混用图集与兜底贴图刷新共享 BufferBuilder。
        if (hasAtlas) {
            VertexConsumer atlasConsumer = consumers.getBuffer(RenderType.entityCutout(TextureAtlas.LOCATION_BLOCKS));
            for (int i = 0; i < SauceStationBlockEntity.BOWLS; i++) {
                if (kinds[i] != null && sprites[i] != null) {
                    drawBowl(be, facing, atlasConsumer, e, light, sprites[i], geometry.bowl(i), kinds[i].garnish(), 0xFFFFFF);
                }
            }
        }
        if (hasFallback) {
            VertexConsumer fallbackConsumer = consumers.getBuffer(RenderType.entityCutoutNoCull(WHITE));
            for (int i = 0; i < SauceStationBlockEntity.BOWLS; i++) {
                if (kinds[i] != null && sprites[i] == null) {
                    drawBowl(be, facing, fallbackConsumer, e, light, null, geometry.bowl(i), kinds[i].garnish(), kinds[i].color() & 0xFFFFFF);
                }
            }
        }
        if (hasShelf) shelf.render(be.shelfDisplay(), geometry.shelf(), matrices, consumers, light);
        matrices.popPose();
    }

    private static void drawBowl(SauceStationBlockEntity be, Direction facing, VertexConsumer into, PoseStack.Pose e, int light, TextureAtlasSprite sprite,
                                 SauceStationGeometry.Bowl bowl, boolean garnish, int rgb) {
        if (garnish) {
            for (SauceStationGeometry.Surface layer : bowl.garnish()) {
                drawSurface(be, facing, into, e, light, sprite, bowl, layer, rgb);
            }
        } else {
            drawSurface(be, facing, into, e, light, sprite, bowl, bowl.surface(), rgb);
        }
    }

    private static void drawSurface(SauceStationBlockEntity be, Direction facing, VertexConsumer into, PoseStack.Pose e, int light, TextureAtlasSprite sprite,
                                    SauceStationGeometry.Bowl bowl, SauceStationGeometry.Surface layer, int rgb) {
        net.minecraft.core.BlockPos origin = be.getBlockPos();
        net.minecraft.core.BlockPos at = PartLighting.local(origin, facing, (bowl.x0() + bowl.x1()) * .5, layer.y(), (bowl.z0() + bowl.z1()) * .5);
        int actualLight = PartLighting.at(be.getLevel(), origin, at, light);
        quad(into, e, actualLight, sprite, bowl.x0(), layer.y(), bowl.z0(), bowl.x1(), bowl.z1(),
            layer.u0(), layer.v0(), layer.u1(), layer.v1(), layer.turns(), rgb);
    }

    /** 方块状态里 facing 对应的模型 y 旋转（north 0 / east 90 / south 180 / west 270，同 gen_sauce_station.py 的 ROT）。 */
    private static float modelRotation(Direction facing) {
        switch (facing) {
            case EAST : return  90F;
            case SOUTH : return  180F;
            case WEST : return  270F;
            default : return  0F;
        }
    }

    /** 缺图时退回的白贴图：和原版粉黑格子一样是 16×16 纯白，靠顶点色染成调料色。 */
    private static final ResourceLocation WHITE = HotPot.id("textures/misc/white.png");

    /** 缺图已经提醒过一遍的调料（只在渲染线程用；每帧都刷一条日志会把 latest.log 淹掉）。 */
    private static final Set<String> WARNED = new HashSet<>();

    /**
     * 台上小碗的调料面精灵；这张贴图不在图集里时返回 null，由调用方退回白贴图 + 顶点色。
     * mryt233 改：r137 / r139 的新调料当初就没有 sauce_&lt;id&gt;，台上 5 个碗是粉黑格子。
     * 原版图集对缺图统一返回同一个缺失精灵实例（{@code getOrDefault(id, missingSprite)}），用它来判定。
     */
    // mryt233 改：贴图 ID 跨图集稳定，精灵（包括缺失）只在当前图集代次可用。
    static final class SurfaceSprites<T> {
        private static final int MAX = 128;
        private final Map<String, Cached<T>> solids = new HashMap<>();
        private final Map<String, Cached<T>> garnishes = new HashMap<>();
        private long generation = Long.MIN_VALUE;

        private static final class Cached<T> {
            final ResourceLocation id;
            boolean resolved;
            T sprite;
            Cached(ResourceLocation id) { this.id = id; }
            void invalidate() { resolved = false; sprite = null; }
        }

        void begin(long next) {
            if (next == generation) return;
            generation = next;
            solids.values().forEach(Cached::invalidate);
            garnishes.values().forEach(Cached::invalidate);
        }

        T get(String seasoning, boolean garnish, BiFunction<String, ResourceLocation, T> lookup) {
            Map<String, Cached<T>> entries = garnish ? garnishes : solids;
            Cached<T> entry = entries.get(seasoning);
            if (entry == null) {
                if (entries.size() >= MAX) entries.clear();
                entry = new Cached<>(sauceTextureId(seasoning, garnish));
                entries.put(seasoning, entry);
            }
            if (!entry.resolved) {
                entry.sprite = entry.id == null ? null : lookup.apply(seasoning, entry.id);
                entry.resolved = true;
            }
            return entry.sprite;
        }
    }

    private static TextureAtlasSprite surfaceSprite(String seasoning, ResourceLocation texId) {
        TextureAtlasSprite sp = sprite(texId);
        if (sp == null) {
            return null;
        }
        TextureAtlasSprite missing = sprite(MissingTextureAtlasSprite.getLocation());
        if (missing != null && sp.getName().equals(missing.getName())) {
            if (WARNED.add(seasoning)) {
                HotPot.LOGGER.warn("sauce station: no texture for seasoning {}（补跑 tools/gen_sauce_station.py）", seasoning);
            }
            return null;
        }
        return sp;
    }

    private static ResourceLocation sauceTextureId(String id, boolean garnish) {
        if (id == null || id.isEmpty()) {
            return null;
        }
        int colon = id.indexOf(':');
        String namespace = colon > 0 ? id.substring(0, colon) : HotPot.MOD_ID;
        String path = colon >= 0 ? id.substring(colon + 1) : id;
        return ResourceLocation.tryParse(namespace + ":" + (garnish ? "block/" + path : "block/sauce_" + path));
    }

    /**
     * 一张朝上的面（模型像素坐标），贴图取精灵的 [u0,v0]..[u1,v1]（0..16），转 rot 个 90°；rgb 是顶点色。
     * sp 为 null 时按白贴图那条路画：UV 直接取 0..1（整张纯白，取哪块都一样）；1.20.1 的 sprite.getU/V 取 0..16 像素坐标。
     */
    static void quad(VertexConsumer vc, PoseStack.Pose e, int light, TextureAtlasSprite sp, float x0, float y, float z0,
                     float x1, float z1, float u0, float v0, float u1, float v1, int rot, int rgb) {
        // mryt233 改：保留西南→东南→东北→西北和相同贴图角映射；不分配顶点数组。
        for (int k = 3; k >= 0; k--) {
            int uvCorner = (k + rot) & 3;
            float u = ((uvCorner == 1 || uvCorner == 2) ? u1 : u0) / 16F;
            float v = (uvCorner >= 2 ? v1 : v0) / 16F;
            float x = (k == 1 || k == 2) ? x1 : x0;
            float z = k >= 2 ? z1 : z0;
            vc.vertex(e.pose(), x / 16F, y / 16F, z / 16F).color(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, 255)
                .uv(sp == null ? u : sp.getU(u), sp == null ? v : sp.getV(v))
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(e.normal(), 0, 1, 0).endVertex();
        }
    }
}
