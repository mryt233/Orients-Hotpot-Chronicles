// 作者：mryt233
package mezz.jei.api.recipe.types;

import net.minecraft.resources.Identifier;

public interface IRecipeType<T> {
    // mryt233 改：JEI 31 的静态工厂在接口；该签名桩禁止装入运行环境。
    static <T> IRecipeType<T> create(String namespace, String path, Class<? extends T> recipeClass) {
        throw new UnsupportedOperationException("compile-only signature");
    }

    Identifier getUid();
    Class<? extends T> getRecipeClass();
}
