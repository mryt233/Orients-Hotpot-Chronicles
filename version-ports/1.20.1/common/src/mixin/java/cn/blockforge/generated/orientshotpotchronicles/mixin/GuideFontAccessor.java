// 作者：mryt233。只读原版的字体查找函数，不持有重载后失效的字形集。
package cn.blockforge.generated.orientshotpotchronicles.mixin;

import java.util.function.Function;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.FontSet;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Font.class)
public interface GuideFontAccessor {
    @Accessor("fonts")
    Function<ResourceLocation, FontSet> hotpot$fontLookup();
}
