// 作者：mryt233。仅为打开的指南分配纹理，字宽、回退和其他窗口全部由客户端负责。
package cn.blockforge.generated.orientshotpotchronicles.client.guide;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPot;
import cn.blockforge.generated.orientshotpotchronicles.mixin.GuideFontAccessor;
import cn.blockforge.generated.orientshotpotchronicles.mixin.GuideUnihexAccessor;
import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.font.SheetGlyphInfo;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.FontSet;
import net.minecraft.client.gui.font.FontTexture;
import net.minecraft.client.gui.font.GlyphRenderTypes;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.gui.font.providers.UnihexProvider;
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
        }, false);
    }

    @Override public GlyphInfo getGlyphInfo(int codepoint, boolean filter) {
        return original.getGlyphInfo(codepoint, filter);
    }
    @Override public BakedGlyph getRandomGlyph(GlyphInfo info) { return original.getRandomGlyph(info); }
    @Override public BakedGlyph whiteGlyph() { return original.whiteGlyph(); }

    @Override public BakedGlyph getGlyph(int codepoint) {
        GlyphInfo glyph = original.getGlyphInfo(codepoint, false);
        if (!(glyph instanceof GuideUnihexAccessor hex)) return original.getGlyph(codepoint);
        BakedGlyph baked = cache.get(glyph);
        if (baked != null) return baked;
        UnihexProvider.LineData lines = hex.hotpot$lines();
        if (!GuideCoverage.eligible(codepoint, hex.hotpot$left(), hex.hotpot$right(), lines.bitWidth())) {
            return original.getGlyph(codepoint);
        }
        baked = bakeArea(new AreaSheet(lines));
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
        FontTexture page = new FontTexture(GlyphRenderTypes.createForColorTexture(id), true);
        manager.register(id, page);
        pages.add(page);
        return page.add(sheet);
    }

    private void releasePages() {
        for (int i = 0; i < pages.size(); i++) {
            ResourceLocation id = pageId(i);
            if (manager.getTexture(id, null) == pages.get(i)) manager.release(id);
        }
        pages.clear();
        cache.clear();
    }

    @Override public void close() {
        releasePages();
        original = null;
        super.close();
    }

    private record AreaSheet(UnihexProvider.LineData lines) implements SheetGlyphInfo {
        @Override public int getPixelWidth() { return GuideCoverage.SIDE; }
        @Override public int getPixelHeight() { return GuideCoverage.SIDE; }
        @Override public float getOversample() { return 3.0F; }
        @Override public boolean isColored() { return true; }

        @Override public void upload(int x, int y) {
            byte[] alpha = GuideCoverage.alpha(lines::line);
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
