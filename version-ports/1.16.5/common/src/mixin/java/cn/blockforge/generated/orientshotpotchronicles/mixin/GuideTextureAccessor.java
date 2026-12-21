// 作者：mryt233。仅供指南读取当前字体。
package cn.blockforge.generated.orientshotpotchronicles.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import java.util.Map;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;

@Mixin(TextureManager.class)
public interface GuideTextureAccessor {
    @Accessor("byPath") Map<ResourceLocation, AbstractTexture> hotpot$pages();
}
