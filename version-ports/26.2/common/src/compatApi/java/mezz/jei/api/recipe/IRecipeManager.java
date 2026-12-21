// 作者：mryt233
package mezz.jei.api.recipe;

import java.util.List;
import mezz.jei.api.recipe.types.IRecipeType;

/** 正式接口的最小编译签名；不随运行包分发。 */
public interface IRecipeManager {
    <T> void addRecipes(IRecipeType<T> type, List<T> recipes);
}
