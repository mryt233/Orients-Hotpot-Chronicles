// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.StonecutterRecipe;
import net.minecraft.world.level.Level;

/** 26.2 客户端不再接收完整配方，随现有配置通道同步厨具与数据包定义实际使用的配方。 */
public final class RecipeSync {
    private static volatile List<RecipeHolder<?>> clientRecipes = List.of();
    private static volatile int clientGeneration;

    private RecipeSync() {
    }

    public static List<RecipeHolder<?>> snapshot(MinecraftServer server) {
        if (server == null) {
            return List.of();
        }
        return server.overworld().recipeAccess().getRecipes().stream()
            .filter(holder -> {
                Recipe<?> recipe = holder.value();
                return recipe instanceof AbstractCookingRecipe
                    || recipe instanceof StonecutterRecipe
                    || recipe instanceof CraftingRecipe
                    || recipe instanceof PotBoilingRecipe
                    || recipe instanceof PoundingRecipe
                    || recipe instanceof SoupBaseRecipe
                    || recipe instanceof SeasoningRecipe
                    || recipe instanceof StoneMillRecipe
                    || recipe instanceof WoodenVatRecipe;
            })
            .toList();
    }

    /** 平台网络接收器在客户端主线程调用。 */
    public static void accept(List<RecipeHolder<?>> recipes) {
        clientRecipes = List.copyOf(recipes);
        clientGeneration++;
        HotPotRecipes.clearRuntimeCache();
        Soups.clearRuntimeCache();
        Seasonings.clearRuntimeCache();
    }

    public static void clearClient() {
        clientRecipes = List.of();
        clientGeneration++;
        HotPotRecipes.clearRuntimeCache();
        Soups.clearRuntimeCache();
        Seasonings.clearRuntimeCache();
    }

    // mryt233 改：服务端沿用原生配方集合；客户端用整数代次区分每次同步或断线。
    public static Object source(Level level) { return generation(level); }

    static Object generation(Level level) {
        return level != null && !level.isClientSide() && level.recipeAccess() instanceof net.minecraft.world.item.crafting.RecipeManager manager ? manager.getRecipes() : Integer.valueOf(clientGeneration);
    }

    public static Collection<RecipeHolder<?>> recipes(Level level) {
        return level != null && !level.isClientSide() && level.recipeAccess() instanceof net.minecraft.world.item.crafting.RecipeManager manager ? manager.getRecipes() : clientRecipes;
    }

    @SuppressWarnings("unchecked")
    static <T extends Recipe<SingleRecipeInput>> Optional<RecipeHolder<T>> find(
            Level level, RecipeType<T> type, ItemStack stack) {
        if (level == null || stack.isEmpty()) {
            return Optional.empty();
        }
        SingleRecipeInput input = new SingleRecipeInput(stack.copyWithCount(1));
        for (RecipeHolder<?> holder : recipes(level)) {
            if (holder.value().getType() == type) {
                RecipeHolder<T> typed = (RecipeHolder<T>) holder;
                if (typed.value().matches(input, level)) {
                    return Optional.of(typed);
                }
            }
        }
        return Optional.empty();
    }
}
