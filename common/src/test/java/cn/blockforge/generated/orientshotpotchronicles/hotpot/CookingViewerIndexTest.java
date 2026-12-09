// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import cn.blockforge.generated.orientshotpotchronicles.compat.HotPotRecipeViewerData;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CookingViewerIndexTest {
    @BeforeAll static void boot() { Opt3AttributesTest.bootstrapMinecraft(); }

    private static <T extends Recipe<?>> RecipeHolder<T> entry(String id, T recipe) {
        return new RecipeHolder<>(HotPot.id(id), recipe);
    }

    @Test void firstNativeMatchIsExactAndUnrelatedSmeltingCannotCreateViewerCandidates() {
        var level = new Batch1ALevel(false);
        var p = Ingredient.of(Items.POTATO);
        var one = entry("z_first", new SmokingRecipe("", CookingBookCategory.FOOD, p, new ItemStack(Items.BAKED_POTATO), .35F, 87));
        var two = entry("a_later", new SmokingRecipe("", CookingBookCategory.FOOD, p, new ItemStack(Items.BREAD), .75F, 99));
        var camp = entry("camp", new CampfireCookingRecipe("", CookingBookCategory.FOOD, p, new ItemStack(Items.COOKIE), 1, 22));
        var smelt = entry("smelt_edible", new SmeltingRecipe("", CookingBookCategory.FOOD, Ingredient.of(Items.COD), new ItemStack(Items.COOKED_COD), 1, 112));
        var recipes = new ArrayList<RecipeHolder<?>>(List.of(one, two, camp, smelt));
        for (int i=0; i<4800; i++) {
            recipes.add(entry("irrelevant_"+i, new SmeltingRecipe("", CookingBookCategory.BLOCKS,
                Ingredient.of(Items.END_STONE), new ItemStack(Items.STONE), 0, 200)));
        }
        var manager = level.getRecipeManager();
        manager.replaceRecipes(recipes);
        var potato = new ItemStack(Items.POTATO);
        var original = manager.getRecipeFor(RecipeType.SMOKING, new SingleRecipeInput(potato), level).orElseThrow();
        assertSame(original, HotPotCooking.smeltingRecipe(level, potato).orElseThrow());
        assertEquals(2, HotPotRecipes.cookingCandidates(level).size());
        assertFalse(HotPotCooking.acceptable(level, new ItemStack(Items.END_STONE)));
        assertTrue(HotPotCooking.isCookedFood(level, new ItemStack(Items.BREAD)));
        var view = HotPotRecipeViewerData.cookingRecipes(level);
        assertEquals(List.of(Items.COD, Items.POTATO), view.stream().map(e -> e.input().getItem()).toList());
        assertTrue(ItemStack.matches(view.get(1).output(), original.value().getResultItem(level.registryAccess())));
        assertEquals(original.value().getCookingTime(), view.get(1).cookTicks());
        manager.replaceRecipes(List.of(camp));
        assertEquals(List.of(Items.POTATO), HotPotRecipes.cookingCandidates(level));
        assertSame(camp, HotPotCooking.smeltingRecipe(level, potato).orElseThrow());
        assertFalse(HotPotCooking.isCookedFood(level, new ItemStack(Items.BREAD)));
    }

    @Test void smeltingFallbackDoesNotPromoteNonFoods() {
        var level = new Batch1ALevel(false);
        var matched = new ArrayList<net.minecraft.world.item.Item>();
        var dynamic = entry("dynamic_smelting", new SmeltingRecipe("", CookingBookCategory.FOOD,
            Ingredient.EMPTY, new ItemStack(Items.COOKED_SALMON), .6F, 145) {
            @Override public boolean matches(SingleRecipeInput input, net.minecraft.world.level.Level world) {
                matched.add(input.item().getItem());
                return input.item().is(Items.SALMON);
            }
        });
        var manager = level.getRecipeManager();
        manager.replaceRecipes(List.of(dynamic));
        var index = new CookingRecipeIndex(manager, List.of(), level, ingredient -> true);
        var sample = new ArrayList<>(java.util.Collections.nCopies(20_000, Items.END_STONE.asItem()));
        sample.add(Items.SALMON);
        assertEquals(List.of(Items.SALMON), index.candidates(sample));
        assertFalse(HotPotRecipes.cookingCandidates(level).contains(Items.END_STONE));
        assertTrue(HotPotRecipeViewerData.cookingRecipes(level).stream().anyMatch(row -> row.input().is(Items.SALMON)));
        assertTrue(matched.contains(Items.SALMON));
        assertFalse(matched.contains(Items.END_STONE));
        var smoker = entry("unrestricted_input", new SmokingRecipe("", CookingBookCategory.FOOD,
            Ingredient.of(Items.END_STONE), new ItemStack(Items.BREAD), 0, 50));
        manager.replaceRecipes(List.of(dynamic, smoker));
        assertTrue(HotPotRecipes.cookingCandidates(level).contains(Items.END_STONE));
    }

    @Test void emptyOriginalIngredientListFallsBackWithoutThrowing() {
        assertNull(CookingRecipeIndex.firstIngredient(List.of()));
        var declared = Ingredient.of(Items.COD);
        assertSame(declared, CookingRecipeIndex.firstIngredient(List.of(declared)));
    }

    @Test void runtimeMatchesWinsOverIncompleteDisplayedIngredientsAndKeepsPriority() {
        var level = new Batch1ALevel(false);
        var dynamic = entry("dynamic", new SmokingRecipe("", CookingBookCategory.FOOD, Ingredient.of(Items.COAL),
            new ItemStack(Items.COOKED_SALMON), .6F, 145) {
            @Override public boolean matches(SingleRecipeInput input, net.minecraft.world.level.Level world) {
                return input.item().is(Items.SALMON);
            }
        });
        var normal = entry("ordinary", new SmokingRecipe("", CookingBookCategory.FOOD, Ingredient.of(Items.SALMON),
            new ItemStack(Items.COOKED_COD), .7F, 91));
        for (var recipes : List.<List<RecipeHolder<?>>>of(List.of(dynamic,normal), List.of(normal,dynamic))) {
            var manager = level.getRecipeManager(); manager.replaceRecipes(recipes);
            var stack = new ItemStack(Items.SALMON);
            assertEquals(manager.getRecipeFor(RecipeType.SMOKING,new SingleRecipeInput(stack),level), HotPotCooking.smeltingRecipe(level,stack));
            assertTrue(HotPotRecipeViewerData.cookingRecipes(level).stream().anyMatch(row -> row.input().is(Items.SALMON)));
        }
    }
}
