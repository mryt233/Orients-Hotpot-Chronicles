// mryt233 改：0.4.3-beta 适配 1.16.5。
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
import net.minecraft.core.Registry;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.item.crafting.SmokingRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.core.RegistryAccess;

/** 按配方代次构建，不缓存食材栈、世界或配置结果。 */
final class CookingRecipeIndex {
    private final Entries<PotBoilingRecipe> pot;
    private final Entries<SmokingRecipe> smoking;
    private final Entries<CampfireCookingRecipe> campfire;
    private final Entries<SmeltingRecipe> smelting;
    private final Set<Item> potOutputs = Collections.newSetFromMap(new IdentityHashMap<>());
    // 旧集合使用 HashSet 的相等语义；只用于产物识别，不用于原料反查。
    private final Set<Item> vanillaOutputs = new HashSet<>();

    CookingRecipeIndex(RecipeManager manager, List<PotBoilingRecipe> potRecipes, Level level,
                       Predicate<Ingredient> nativeIngredient) {
        pot = new Entries<>();
        int rank = 0;
        for (cn.blockforge.generated.orientshotpotchronicles.hotpot.PotBoilingRecipe recipe : potRecipes) {
            potOutputs.add(recipe.result().getItem());
            net.minecraft.world.item.crafting.Ingredient ingredient = recipe.ingredient();
            pot.add(rank++, recipe, nativeIngredient.test(ingredient) ? ingredient : null);
        }
        smoking = vanilla(manager.getAllRecipesFor(RecipeType.SMOKING), SmokingRecipe.class, level, nativeIngredient);
        campfire = vanilla(manager.getAllRecipesFor(RecipeType.CAMPFIRE_COOKING), CampfireCookingRecipe.class, level, nativeIngredient);
        smelting = vanilla(manager.getAllRecipesFor(RecipeType.SMELTING), SmeltingRecipe.class, level, nativeIngredient);
    }

    private <T extends AbstractCookingRecipe> Entries<T> vanilla(List<T> recipes, Class<T> vanillaClass,
                         Level level, Predicate<Ingredient> nativeIngredient) {
        cn.blockforge.generated.orientshotpotchronicles.hotpot.CookingRecipeIndex.Entries<T> result = new Entries<T>();
        int ordinal = 0;
        for (T recipe : recipes) {
            vanillaOutputs.add(recipe.getResultItem().getItem());
            // 自定义 Recipe 子类可能重写 matches，甚至根本不使用 getIngredients 的内容。
            Ingredient ingredient = recipe.getClass() == vanillaClass ? firstIngredient(recipe.getIngredients()) : null;
            result.add(ordinal++, recipe, ingredient != null && nativeIngredient.test(ingredient) ? ingredient : null);
        }
        return result;
    }

    PotBoilingRecipe boiling(ItemStack input) {
        return pot.first(input.getItem(), recipe -> recipe.ingredient().test(input));
    }
    boolean potOutput(Item item) { return potOutputs.contains(item); }
    boolean vanillaOutput(Item item) { return vanillaOutputs.contains(item); }

    Optional<? extends AbstractCookingRecipe> heating(Level level, ItemStack input, boolean foodOnlyFurnace) {
        net.minecraft.world.item.Item item = input.getItem();
        if (!smoking.mayMatch(item) && !campfire.mayMatch(item) && (!foodOnlyFurnace || !smelting.mayMatch(item))) {
            return Optional.empty();
        }
        net.minecraft.world.SimpleContainer one = new SimpleContainer(cn.blockforge.orient.framework.compat.LegacyGame.copyCount(input, 1));
        AbstractCookingRecipe hit = smoking.first(item, h -> h.matches(one, level));
        if (hit == null) hit = campfire.first(item, h -> h.matches(one, level));
        if (hit == null && foodOnlyFurnace) hit = smelting.first(item, h -> h.matches(one, level));
        return Optional.ofNullable(hit);
    }

    static Ingredient firstIngredient(List<Ingredient> ingredients) {
        return ingredients.isEmpty() ? null : ingredients.get(0);
    }

    List<Item> candidates() { return candidates(Registry.ITEM); }

    List<Item> candidates(Iterable<Item> registry) {
        // mryt233 改：只有不受食物限制的通用配方才需要把全表送去匹配。
        if (!pot.general.isEmpty() || !smoking.general.isEmpty() || !campfire.general.isEmpty())
            return cn.blockforge.orient.framework.pure.Java8.toList(java.util.stream.StreamSupport.stream(registry.spliterator(), false));
        Set<Item> items = Collections.newSetFromMap(new IdentityHashMap<>());
        items.addAll(pot.index.keySet()); items.addAll(smoking.index.keySet()); items.addAll(campfire.index.keySet());
        for (Item item : smelting.general.isEmpty() ? smelting.index.keySet() : registry) {
            if (!items.contains(item) && HotPotCooking.foodFurnaceInput(new ItemStack(item))) items.add(item);
        }
        // 旧展示的 sort 是稳定的；原版与自有 ID 路径恰好相同时保持原注册先后。
        return cn.blockforge.orient.framework.pure.Java8.toList(items.stream().sorted(java.util.Comparator.comparingInt(Registry.ITEM::getId)));
    }

    private static final class Ranked<T> {
        private final int ordinal;
        private final T entry;
        private Ranked(int ordinal, T entry) {
            this.ordinal = ordinal;
            this.entry = entry;
        }
        public int ordinal() { return ordinal; }
        public T entry() { return entry; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            Ranked value = (Ranked) other;
            return true && java.util.Objects.equals(ordinal, value.ordinal) && java.util.Objects.equals(entry, value.entry);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(ordinal);
            hash = 31 * hash + java.util.Objects.hashCode(entry);
            return hash;
        }
        @Override public String toString() { return "Ranked[" + "ordinal=" + ordinal + ", entry=" + entry + "]"; }
}

    static final class Entries<T> {
        private final Map<Item,List<Ranked<T>>> index = new IdentityHashMap<>();
        private final List<Ranked<T>> general = new ArrayList<>();

        void add(int ordinal, T entry, Ingredient ingredient) {
            cn.blockforge.generated.orientshotpotchronicles.hotpot.CookingRecipeIndex.Ranked<T> ranked = new Ranked<>(ordinal, entry);
            if (ingredient == null) {
                general.add(ranked);
                return;
            }
            for (net.minecraft.world.item.ItemStack stack : ingredient.getItems()) {
                if (stack.isEmpty()) continue;
                java.util.List<cn.blockforge.generated.orientshotpotchronicles.hotpot.CookingRecipeIndex.Ranked<T>> bucket = index.computeIfAbsent(stack.getItem(), ignored -> new ArrayList<>());
                if (bucket.isEmpty() || bucket.get(bucket.size() - 1) != ranked) bucket.add(ranked);
            }
        }

        boolean mayMatch(Item item) { return !general.isEmpty() || index.containsKey(item); }

        T first(Item item, Predicate<T> matches) {
            return firstResult(item, entry -> matches.test(entry) ? entry : null);
        }
        <R> R firstResult(Item item, java.util.function.Function<T, R> match) {
            java.util.List<cn.blockforge.generated.orientshotpotchronicles.hotpot.CookingRecipeIndex.Ranked<T>> exact = index.getOrDefault(item, cn.blockforge.orient.framework.pure.Java8.list());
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
