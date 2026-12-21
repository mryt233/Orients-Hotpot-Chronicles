// 作者：mryt233。仅供指南读取当前字体。
package cn.blockforge.generated.orientshotpotchronicles.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import com.mojang.blaze3d.platform.NativeImage;

@Mixin(targets = "net.minecraft.client.gui.font.providers.LegacyUnicodeBitmapsProvider$Glyph")
public interface GuideBitmapAccessor {
    @Accessor("source") NativeImage hotpot$source();
    @Accessor("sourceX") int hotpot$x();
    @Accessor("sourceY") int hotpot$y();
}
