// 作者：mryt233
package mezz.jei.api.recipe.types;

import net.minecraft.resources.Identifier;

public interface IRecipeType<T> {
    Identifier getUid();
    Class<? extends T> getRecipeClass();
}
