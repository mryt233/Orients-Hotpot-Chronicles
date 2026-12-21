// 作者：mryt233
package cn.blockforge.orient.framework.compat.mixin;

import net.minecraft.world.item.crafting.ShapelessRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** 1.16.5 的合成分组 getter 只存在客户端；从原对象读取持久字段。 */
@Mixin(ShapelessRecipe.class)
public interface ShapelessRecipeGroupAccessor {
    @Accessor("group") String orient$getGroup();
}
