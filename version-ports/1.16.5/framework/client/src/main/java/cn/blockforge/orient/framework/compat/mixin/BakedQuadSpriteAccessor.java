// 作者：mryt233
package cn.blockforge.orient.framework.compat.mixin;

import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BakedQuad.class)
public interface BakedQuadSpriteAccessor {
    @Accessor("sprite") TextureAtlasSprite orient$getSprite();
}
