// 作者：mryt233。仅供指南读取当前字体。
package cn.blockforge.generated.orientshotpotchronicles.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import java.util.List;
import com.mojang.blaze3d.font.GlyphProvider;
import net.minecraft.client.gui.font.FontSet;

@Mixin(FontSet.class)
public interface GuideSetAccessor {
    @Accessor("activeProviders") List<GlyphProvider> hotpot$providers();
}
