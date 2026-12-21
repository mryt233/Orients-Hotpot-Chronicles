// 作者：mryt233。仅为打开的指南分配纹理，字宽、回退和其他窗口全部由客户端负责。
package cn.blockforge.generated.orientshotpotchronicles.client.guide;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPot;
import cn.blockforge.generated.orientshotpotchronicles.mixin.GuideFontAccessor;
import cn.blockforge.generated.orientshotpotchronicles.mixin.GuideBitmapAccessor;
import cn.blockforge.generated.orientshotpotchronicles.mixin.GuideTextureAccessor;
import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.font.RawGlyph;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.FontSet;
import net.minecraft.client.gui.font.FontTexture;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/** 只替换默认字体中实际来自 16 点阵的汉字，不接管其他字体或测量。 */
public final class GuideAreaFont extends FontSet {
    private final TextureManager manager;
    private final Function<ResourceLocation, FontSet> lookup;
    private final Map<GlyphInfo, BakedGlyph> cache = new IdentityHashMap<>();
    private final List<FontTexture> pages = new ArrayList<>();
    private FontSet original;

    public GuideAreaFont(Minecraft mc) {
        super(mc.getTextureManager(), HotPot.id("guide_area"));
        manager = mc.getTextureManager();
        lookup = ((GuideFontAccessor) mc.font).hotpot$fontLookup();
    }

    public Font bookFont() {
        return new Font(id -> {
            FontSet current = lookup.apply(id);
            if (!Style.DEFAULT_FONT.equals(id)) return current;
            if (current != original) {
                // 资源重载可能换掉整个字形集，不跨字形集复用旧页。
                releasePages();
                original = current;
            }
            return this;
        });
    }

    @Override public GlyphInfo getGlyphInfo(int codepoint) {
        return original.getGlyphInfo(codepoint);
    }
    @Override public BakedGlyph getRandomGlyph(GlyphInfo info) { return original.getRandomGlyph(info); }
    @Override public BakedGlyph whiteGlyph() { return original.whiteGlyph(); }

    @Override public BakedGlyph getGlyph(int codepoint) {
        GlyphInfo glyph = original.getGlyphInfo(codepoint);
        if (!(glyph instanceof GuideBitmapAccessor) || !(glyph instanceof RawGlyph)) return original.getGlyph(codepoint);
        RawGlyph raw = (RawGlyph) glyph;
        if (raw.getPixelHeight() != 16 || raw.getOversample() != 2.0F
                || !GuideCoverage.eligible(codepoint, 0, raw.getPixelWidth() - 1, 16)) return original.getGlyph(codepoint);
        BakedGlyph baked = cache.get(glyph);
        if (baked != null) return baked;
        baked = bakeArea(new AreaSheet((GuideBitmapAccessor) glyph, raw.getAdvance()));
        cache.put(glyph, baked);
        return baked;
    }

    private static ResourceLocation pageId(int index) { return HotPot.id("guide_area/" + index); }

    private BakedGlyph bakeArea(AreaSheet sheet) {
        // 全部为 24×24，末页放不下就开下一页。纹理标识随书页复用，不按开书次数增长。
        if (!pages.isEmpty()) {
            BakedGlyph result = pages.get(pages.size() - 1).add(sheet);
            if (result != null) return result;
        }
        ResourceLocation id = pageId(pages.size());
        FontTexture page = new FontTexture(id, true);
        manager.register(id, page);
        pages.add(page);
        return page.add(sheet);
    }

    private void releasePages() {
        for (int i = 0; i < pages.size(); i++) {
            ResourceLocation id = pageId(i);
            // 1.16 的 release 只删除 GL 名称，不会移除映射和重置纹理对象。
            if (((GuideTextureAccessor) manager).hotpot$pages().remove(id, pages.get(i))) pages.get(i).close();
        }
        pages.clear();
        cache.clear();
    }

    @Override public void close() {
        releasePages();
        original = null;
        super.close();
    }

    private static final class AreaSheet implements RawGlyph {
        private final GuideBitmapAccessor glyph;
        private final float advance;
        AreaSheet(GuideBitmapAccessor glyph, float advance) {
            this.glyph = glyph;
            this.advance = advance;
        }
        @Override public float getAdvance() { return advance; }
        @Override public int getPixelWidth() { return GuideCoverage.SIDE; }
        @Override public int getPixelHeight() { return GuideCoverage.SIDE; }
        @Override public float getOversample() { return 3.0F; }
        @Override public boolean isColored() { return true; }

        @Override public void upload(int x, int y) {
            NativeImage source = glyph.hotpot$source();
            int[] rows = new int[16];
            for (int row = 0; row < 16; row++) {
                for (int col = 0; col < 16; col++) {
                    if (source.getLuminanceOrAlpha(glyph.hotpot$x() + col, glyph.hotpot$y() + row) != 0) {
                        rows[row] |= Integer.MIN_VALUE >>> col;
                    }
                }
            }
            byte[] alpha = GuideCoverage.alpha(row -> rows[row]);
            try (NativeImage image = new NativeImage(getPixelWidth(), getPixelHeight(), false)) {
                for (int i = 0; i < alpha.length; i++) {
                    image.setPixelRGBA(i % GuideCoverage.SIDE, i / GuideCoverage.SIDE,
                        (alpha[i] << 24) | 0x00ffffff);
                }
                image.upload(0, x, y, false);
            }
        }
    }
}
