// 作者：mryt233。仅为打开的指南分配纹理，字宽、回退和其他窗口全部由客户端负责。
package cn.blockforge.generated.orientshotpotchronicles.client.guide;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPot;
import cn.blockforge.generated.orientshotpotchronicles.mixin.GuideFontAccessor;
import cn.blockforge.generated.orientshotpotchronicles.mixin.GuideUnihexAccessor;
import cn.blockforge.generated.orientshotpotchronicles.mixin.GuideSetAccessor;
import cn.blockforge.generated.orientshotpotchronicles.mixin.GuideSourceAccessor;
import com.mojang.blaze3d.font.GlyphBitmap;
import com.mojang.blaze3d.font.GlyphProvider;
import com.mojang.blaze3d.font.UnbakedGlyph;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GlyphSource;
import net.minecraft.client.gui.font.GlyphStitcher;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.gui.font.glyphs.EffectGlyph;
import net.minecraft.client.gui.font.providers.UnihexProvider;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.util.RandomSource;
import org.lwjgl.system.MemoryStack;

import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 指南独用一个图集。默认字库或活动提供者换代后立即放弃旧页。 */
public final class GuideAreaFont implements Font.Provider, GlyphSource, AutoCloseable {
    private final Font.Provider provider;
    private final GlyphStitcher stitcher;
    private final Map<Integer, BakedGlyph> cache = new HashMap<>();
    private GlyphSource source;
    private List<GlyphProvider> providers;

    public GuideAreaFont(Minecraft mc) {
        provider = ((GuideFontAccessor) mc.font).hotpot$provider();
        stitcher = new GlyphStitcher(mc.getTextureManager(), HotPot.id("guide_area"));
    }

    public Font bookFont() { return new Font(this); }

    @Override public GlyphSource glyphs(FontDescription description) {
        GlyphSource current = provider.glyphs(description);
        if (!FontDescription.DEFAULT.equals(description) || !(current instanceof GuideSourceAccessor src)) return current;
        List<GlyphProvider> active = ((GuideSetAccessor) src.hotpot$owner()).hotpot$providers();
        if (current != source || active != providers) {
            cache.clear();
            stitcher.reset();
            source = current;
            providers = active;
        }
        return this;
    }

    @Override public EffectGlyph effect() { return provider.effect(); }
    @Override public BakedGlyph getRandomGlyph(RandomSource random, int width) {
        return source.getRandomGlyph(random, width);
    }

    @Override public BakedGlyph getGlyph(int codepoint) {
        if (Character.UnicodeScript.of(codepoint) != Character.UnicodeScript.HAN) return source.getGlyph(codepoint);
        return cache.computeIfAbsent(codepoint, this::bake);
    }

    private BakedGlyph bake(int codepoint) {
        for (GlyphProvider p : providers) {
            UnbakedGlyph glyph = p.getGlyph(codepoint);
            if (glyph == null) continue;
            if (glyph instanceof GuideUnihexAccessor hex && GuideCoverage.eligible(codepoint,
                    hex.hotpot$left(), hex.hotpot$right(), hex.hotpot$lines().bitWidth())) {
                return stitcher.stitch(glyph.info(), new AreaSheet(hex.hotpot$lines()));
            }
            break;
        }
        return source.getGlyph(codepoint);
    }

    @Override public void close() {
        stitcher.close();
        cache.clear();
        providers = null;
        source = null;
    }

    private record AreaSheet(UnihexProvider.LineData lines) implements GlyphBitmap {
        @Override public int getPixelWidth() { return GuideCoverage.SIDE; }
        @Override public int getPixelHeight() { return GuideCoverage.SIDE; }
        @Override public float getOversample() { return 3.0F; }
        @Override public boolean isColored() { return true; }

        @Override public void upload(int x, int y, GpuTexture texture) {
            byte[] alpha = GuideCoverage.alpha(lines::line);
            try (MemoryStack stack = MemoryStack.stackPush()) {
                ByteBuffer data = stack.malloc(alpha.length * 4);
                for (byte a : alpha) data.put((byte) -1).put((byte) -1).put((byte) -1).put(a);
                data.flip();
                RenderSystem.getDevice().createCommandEncoder().writeToTexture(texture, data,
                    com.mojang.blaze3d.platform.NativeImage.Format.RGBA, 0, 0, x, y, getPixelWidth(), getPixelHeight());
            }
        }
    }
}
