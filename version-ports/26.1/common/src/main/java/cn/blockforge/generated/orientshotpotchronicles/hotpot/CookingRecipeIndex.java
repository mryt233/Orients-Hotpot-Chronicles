// mryt233 改：0.4.2-beta 适配 26.1。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.Recipe;
import java.util.Collection;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.crafting.SmokingRecipe;
import net.minecraft.world.level.Level;

/** 按配方代次构建，不缓存食材栈、世界或配置结果。 */
final class CookingRecipeIndex {
    private final Entries<PotBoilingRecipe> pot;
    private final Entries<RecipeHolder<SmokingRecipe>> smoking;
    private final Entries<RecipeHolder<CampfireCookingRecipe>> campfire;
    private final Entries<RecipeHolder<SmeltingRecipe>> smelting;
    private final Set<Item> potOutputs = Collections.newSetFromMap(new IdentityHashMap<>());
    // 旧集合使用 HashSet 的相等语义；只用于产物识别，不用于原料反查。
    private final Set<Item> vanillaOutputs = new HashSet<>();

    CookingRecipeIndex(Collection<RecipeHolder<?>> recipes, List<RecipeHolder<PotBoilingRecipe>> potRecipes, Level level,
                       Predicate<Ingredient> nativeIngredient) {
        pot = new Entries<>();
        int rank = 0;
        for (var holder : potRecipes) {
            var recipe = holder.value();
            potOutputs.add(recipe.result().getItem());
            var ingredient = recipe.ingredient();
            pot.add(rank++, recipe, nativeIngredient.test(ingredient) ? ingredient : null);
        }
        smoking = vanilla(forType(recipes, RecipeType.SMOKING), SmokingRecipe.class, level, nativeIngredient);
        campfire = vanilla(forType(recipes, RecipeType.CAMPFIRE_COOKING), CampfireCookingRecipe.class, level, nativeIngredient);
        smelting = vanilla(forType(recipes, RecipeType.SMELTING), SmeltingRecipe.class, level, nativeIngredient);
    }

    @SuppressWarnings("unchecked")
    private static <T extends Recipe<?>> List<RecipeHolder<T>> forType(Collection<RecipeHolder<?>> recipes, RecipeType<T> type) {
        List<RecipeHolder<T>> selected = new ArrayList<>();
        for (var h : recipes) if (h.value().getType() == type) selected.add((RecipeHolder<T>) h);
        return selected;
    }

    private <T extends AbstractCookingRecipe> Entries<RecipeHolder<T>> vanilla(List<RecipeHolder<T>> recipes, Class<T> vanillaClass,
                         Level level, Predicate<Ingredient> nativeIngredient) {
        var result = new Entries<RecipeHolder<T>>();
        int ordinal = 0;
        for (var holder : recipes) {
            var recipe = holder.value();
            if (level != null) for (var display : recipe.display()) {
                display.result().resolveForStacks(SlotDisplayContext.fromLevel(level))
                    .forEach(output -> vanillaOutputs.add(output.getItem()));
            }
            // 自定义 Recipe 子类可能重写 matches，甚至根本不使用 getIngredients 的内容。
            Ingredient ingredient = recipe.getClass() == vanillaClass ? recipe.input() : null;
            result.add(ordinal++, holder, ingredient != null && !ingredient.isEmpty() && nativeIngredient.test(ingredient) ? ingredient : null);
        }
        return result;
    }

    PotBoilingRecipe boiling(ItemStack input) {
        return pot.first(input.getItem(), recipe -> recipe.ingredient().test(input));
    }
    boolean potOutput(Item item) { return potOutputs.contains(item); }
    boolean vanillaOutput(Item item) { return vanillaOutputs.contains(item); }

    Optional<RecipeHolder<? extends AbstractCookingRecipe>> heating(Level level, ItemStack input, boolean foodOnlyFurnace) {
        var item = input.getItem();
        if (!smoking.mayMatch(item) && !campfire.mayMatch(item) && (!foodOnlyFurnace || !smelting.mayMatch(item))) {
            return Optional.empty();
        }
        var one = new SingleRecipeInput(input.copyWithCount(1));
        RecipeHolder<? extends AbstractCookingRecipe> hit = smoking.first(item, h -> h.value().matches(one, level));
        if (hit == null) hit = campfire.first(item, h -> h.value().matches(one, level));
        if (hit == null && foodOnlyFurnace) hit = smelting.first(item, h -> h.value().matches(one, level));
        return Optional.ofNullable(hit);
    }

    static Ingredient firstIngredient(List<Ingredient> ingredients) {
        return ingredients.isEmpty() ? null : ingredients.getFirst();
    }

    List<Item> candidates() { return candidates(BuiltInRegistries.ITEM); }

    List<Item> candidates(Iterable<Item> registry) {
        // mryt233 改：只有不受食物限制的通用配方才需要把全表送去匹配。
        if (!pot.general.isEmpty() || !smoking.general.isEmpty() || !campfire.general.isEmpty())
            return java.util.stream.StreamSupport.stream(registry.spliterator(), false).toList();
        Set<Item> items = Collections.newSetFromMap(new IdentityHashMap<>());
        items.addAll(pot.index.keySet()); items.addAll(smoking.index.keySet()); items.addAll(campfire.index.keySet());
        for (Item item : smelting.general.isEmpty() ? smelting.index.keySet() : registry) {
            if (!items.contains(item) && HotPotCooking.foodFurnaceInput(new ItemStack(item))) items.add(item);
        }
        // 旧展示的 sort 是稳定的；原版与自有 ID 路径恰好相同时保持原注册先后。
        return items.stream().sorted(java.util.Comparator.comparingInt(BuiltInRegistries.ITEM::getId)).toList();
    }

    private record Ranked<T>(int ordinal, T entry) {}

    static final class Entries<T> {
        private final Map<Item,List<Ranked<T>>> index = new IdentityHashMap<>();
        private final List<Ranked<T>> general = new ArrayList<>();

        void add(int ordinal, T entry, Ingredient ingredient) {
            var ranked = new Ranked<>(ordinal, entry);
            if (ingredient == null) {
                general.add(ranked);
                return;
            }
            for (var item : (Iterable<net.minecraft.core.Holder<Item>>) ingredient.items()::iterator) {
                var bucket = index.computeIfAbsent(item.value(), ignored -> new ArrayList<>());
                if (bucket.isEmpty() || bucket.getLast() != ranked) bucket.add(ranked);
            }
        }

        boolean mayMatch(Item item) { return !general.isEmpty() || index.containsKey(item); }

        T first(Item item, Predicate<T> matches) {
            return firstResult(item, entry -> matches.test(entry) ? entry : null);
        }

        <R> R firstResult(Item item, java.util.function.Function<T, R> match) {
            var exact = index.getOrDefault(item, List.of());
            int a=0, b=0;
            while (a<exact.size() || b<general.size()) {
                T candidate = (b==general.size() || (a<exact.size() && exact.get(a).ordinal()<general.get(b).ordinal()))
                    ? exact.get(a++).entry() : general.get(b++).entry();
                R result = match.apply(candidate);
                if (result != null) return result;
            }
            return null;
        }
    }
}
