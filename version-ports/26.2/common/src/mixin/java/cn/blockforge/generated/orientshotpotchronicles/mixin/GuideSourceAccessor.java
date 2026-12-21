// 作者：mryt233。仅供指南读取当前字体。
package cn.blockforge.generated.orientshotpotchronicles.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import net.minecraft.client.gui.font.FontSet;

@Mixin(targets = "net.minecraft.client.gui.font.FontSet$Source")
public interface GuideSourceAccessor {
    @Accessor("this$0") FontSet hotpot$owner();
}
