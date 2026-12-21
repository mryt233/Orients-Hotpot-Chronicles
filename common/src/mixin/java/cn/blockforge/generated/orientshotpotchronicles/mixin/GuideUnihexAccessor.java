// 作者：mryt233。只读当前字体提供的位图与边界，不拦截原版字形绘制。
package cn.blockforge.generated.orientshotpotchronicles.mixin;

import net.minecraft.client.gui.font.providers.UnihexProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "net.minecraft.client.gui.font.providers.UnihexProvider$Glyph")
public interface GuideUnihexAccessor {
    @Accessor("contents") UnihexProvider.LineData hotpot$lines();
    @Accessor("left") int hotpot$left();
    @Accessor("right") int hotpot$right();
}
