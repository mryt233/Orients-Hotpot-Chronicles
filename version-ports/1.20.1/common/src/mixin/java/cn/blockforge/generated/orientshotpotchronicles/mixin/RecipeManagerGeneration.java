// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.mixin;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.RecipeGenerationView;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** 1.20.1 配方管理器在 apply/replaceRecipes 时替换整张表，按引用辨认同代。 */
@Mixin(RecipeManager.class)
public abstract class RecipeManagerGeneration implements RecipeGenerationView {
    @Shadow private Map<RecipeType<?>, Map<ResourceLocation, Recipe<?>>> recipes;
    @Override public Object hotpot$generation() { return recipes; }
}
