// 作者：mryt233
package mezz.jei.api.runtime;

import mezz.jei.api.recipe.IRecipeManager;

/** 正式接口的最小编译签名；不随运行包分发。 */
public interface IJeiRuntime {
    IRecipeManager getRecipeManager();
}
