// mryt233 改：0.4.2-beta 适配 26.3。
// 作者：mryt233；mryt233 改（2026-11-11）
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import java.util.ArrayList;

import cn.blockforge.orient.framework.loader.RegistrationApi;

// mryt233 改（2026-11-11）：限定类名改用 import，逻辑不变。
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Supplier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

/**
 * 配方查询统一使用调用方世界；26.1 通过 {@link RecipeSync} 读取服务端与已同步客户端配方。
 *
 * <p>mryt233 改（2026-11-13）：适配 26.1 无 {@code level.getRecipeManager()}，缓存以
 * {@link Level} 为弱键、以 {@link RecipeSync#generation(Level)} 为代次凭证。</p>
 */
public final class HotPotRecipes {
    private static volatile MinecraftServer server;
    private static volatile Supplier<Level> clientLevel = () -> null;
    // mryt233 改：索引和排序表同代、同锁；不跨数据包重载保留产物。
    private static final class Snapshot {
        final Object generation;
        final Map<RecipeType<?>, List<?>> types = new HashMap<>();
        Map<Item, PotBoilingRecipe> overcooking;
        CookingRecipeIndex cooking;
        CookingRecipeIndex.Entries<StonecutterRecipe> cuts;

        Snapshot(Object generation) { this.generation = generation; }

        @SuppressWarnings("unchecked")
        <I extends RecipeInput, T extends Recipe<I>> List<RecipeHolder<T>> sorted(Level level, RecipeType<T> type) {
            return (List<RecipeHolder<T>>) types.computeIfAbsent(type, ignored -> {
                List<RecipeHolder<T>> found = new ArrayList<>();
                for (var holder : RecipeSync.recipes(level)) {
                    if (holder.value().getType() == type) found.add((RecipeHolder<T>) holder);
                }
                found.sort(Comparator.comparing(holder -> holder.id().identifier().toString()));
                return List.copyOf(found);
            });
        }

        PotBoilingRecipe overcooking(Level level, Item cooked) {
            if (overcooking == null) {
                // ItemStack.is(Item) 比较物品身份；第三方 Item 自定义 equals 也不能合并两个配方键。
                Map<Item, PotBoilingRecipe> index = new IdentityHashMap<>();
                for (var holder : sorted(level, PotBoilingRecipe.TYPE)) {
                    var recipe = holder.value();
                    if (recipe.hasOvercookResult()) index.putIfAbsent(recipe.result().getItem(), recipe);
                }
                overcooking = Collections.unmodifiableMap(index);
            }
            return overcooking.get(cooked);
        }
    }
    private static final Map<Level, Snapshot> SNAPSHOTS = new WeakHashMap<>();
    private static Predicate<Ingredient> nativeIngredient = ingredient -> true;

    /** 平台启动时声明哪种原料可按物品穷举；其余原料继续使用真实谓词。 */
    public static void installNativeIngredientCheck(Predicate<Ingredient> check) {
        synchronized (SNAPSHOTS) {
            nativeIngredient = java.util.Objects.requireNonNull(check);
            invalidateCookingIndex();
        }
    }

    static void invalidateCookingIndex() {
        synchronized (SNAPSHOTS) {
            SNAPSHOTS.values().forEach(snapshot -> snapshot.cooking = null);
        }
    }

    static void clearCutCache() {
        synchronized (SNAPSHOTS) {
            SNAPSHOTS.values().forEach(snapshot -> snapshot.cuts = null);
        }
    }

    public static void tagsChanged() {
        synchronized (SNAPSHOTS) { SNAPSHOTS.clear(); }
    }

    // mryt233 改：按管理器和代次索引原版原料；动态配方按原生顺序与普通候选归并，始终用真实栈判定。
    static ItemStack cut(Level world, ItemStack stack) {
        if (world == null) return CuttingBoardBlock.defaultCut(stack);
        CookingRecipeIndex.Entries<StonecutterRecipe> entries;
        synchronized (SNAPSHOTS) {
            var current = snapshot(world);
            if (current.cuts == null) {
                var fresh = new CookingRecipeIndex.Entries<StonecutterRecipe>();
                int ordinal = 0;
                for (var holder : RecipeSync.recipes(world)) {
                    if (holder.value().getType() != RecipeType.STONECUTTING || !(holder.value() instanceof StonecutterRecipe recipe)) continue;
                    var ingredient = recipe.getClass() == StonecutterRecipe.class
                        ? recipe.input() : null;
                    fresh.add(ordinal++, recipe, ingredient != null && nativeIngredient.test(ingredient) ? ingredient : null);
                }
                current.cuts = fresh;
            }
            entries = current.cuts;
        }
        var input = new SingleRecipeInput(stack);
        ItemStack first = entries.firstResult(stack.getItem(), recipe -> {
            if (!recipe.matches(input, world)) return null;
            ItemStack result = recipe.assemble(input);
            if (result.isEmpty() || (result.is(HotPotContent.MILLET_CHILI) && !IngredientTags.isChili(stack))) return null;
            return result.copy();
        });
        return first != null ? first : CuttingBoardBlock.defaultCut(stack);
    }

    static CookingRecipeIndex cooking(Level world) {
        var level = world;
        synchronized (SNAPSHOTS) {
            var current = snapshot(level);
            if (current.cooking == null) {
                current.cooking = new CookingRecipeIndex(RecipeSync.recipes(level), current.sorted(level, PotBoilingRecipe.TYPE), world, nativeIngredient);
            }
            return current.cooking;
        }
    }

    public static List<Item> cookingCandidates(Level world) { return cooking(world).candidates(); }

    private HotPotRecipes() { }

    public static void register(RegistrationApi registration) {
        registration.recipeTypes().register(HotPot.id("pot_boiling"), PotBoilingRecipe.TYPE);
        registration.recipeSerializers().register(HotPot.id("pot_boiling"), PotBoilingRecipe.SERIALIZER);
        registration.recipeTypes().register(HotPot.id("pounding"), PoundingRecipe.TYPE);
        registration.recipeSerializers().register(HotPot.id("pounding"), PoundingRecipe.SERIALIZER);
        registration.recipeTypes().register(HotPot.id("soup_base"), SoupBaseRecipe.TYPE);
        registration.recipeSerializers().register(HotPot.id("soup_base"), SoupBaseRecipe.SERIALIZER);
        registration.recipeTypes().register(HotPot.id("seasoning"), SeasoningRecipe.TYPE);
        registration.recipeSerializers().register(HotPot.id("seasoning"), SeasoningRecipe.SERIALIZER);
        registration.recipeTypes().register(HotPot.id("stone_mill"), StoneMillRecipe.TYPE);
        registration.recipeSerializers().register(HotPot.id("stone_mill"), StoneMillRecipe.SERIALIZER);
        registration.recipeTypes().register(HotPot.id("wooden_vat"), WoodenVatRecipe.TYPE);
        registration.recipeSerializers().register(HotPot.id("wooden_vat"), WoodenVatRecipe.SERIALIZER);
        ConditionalCraftingRecipe.register(registration);
    }

    /** mryt233 改：保留 26.2 重载回调入口，清除同一批世界索引。 */
    public static void clearCache() {
        clearRuntimeCache();
    }

    static void clearRuntimeCache() {
        synchronized (SNAPSHOTS) { SNAPSHOTS.clear(); }
    }

    public static void setServer(MinecraftServer value) {
        server = value;
        if (value == null) {
            clearRuntimeCache();
            Soups.clearRuntimeCache();
            Seasonings.clearRuntimeCache();
        }
    }

    public static void clientLevel(Supplier<Level> supplier) { clientLevel = supplier; }

    public static Level currentLevel() {
        MinecraftServer active = server;
        if (active != null && active.isSameThread()) return active.overworld();
        Level client = clientLevel.get();
        return client != null ? client : active == null ? null : active.overworld();
    }

    /** 同原料多条配方按完整 ID 排序，避免加载器或重载顺序改变选择结果。 */
    public static <I extends RecipeInput, T extends Recipe<I>> List<RecipeHolder<T>> all(Level level, RecipeType<T> type) {
        if (level == null) return List.of();
        synchronized (SNAPSHOTS) {
            return snapshot(level).sorted(level, type);
        }
    }

    // 调用方持有 SNAPSHOTS；弱键不阻止旧世界和 manager 回收。
    private static Snapshot snapshot(Level level) {
        Snapshot snapshot = SNAPSHOTS.get(level);
        // 客户端按 RecipeSync 整数代次失效；服务端使用 26.2 原生集合。
        Object generation = RecipeSync.generation(level);
        if (snapshot == null || !java.util.Objects.equals(snapshot.generation, generation)) {
            snapshot = new Snapshot(generation);
            SNAPSHOTS.put(level, snapshot);
        }
        return snapshot;
    }

    public static PotBoilingRecipe boiling(Level level, ItemStack input) {
        return input.isEmpty() || level == null ? null : cooking(level).boiling(input);
    }

    public static PotBoilingRecipe overcooking(Level level, ItemStack cooked) {
        return cooked.isEmpty() ? null : overcookingItem(level, cooked.getItem());
    }

    static PotBoilingRecipe overcookingItem(Level level, Item cooked) {
        if (level == null) return null;
        synchronized (SNAPSHOTS) {
            return snapshot(level).overcooking(level, cooked);
        }
    }

    public static PoundingRecipe pounding(Level level, ItemStack input) {
        if (input.isEmpty()) return null;
        return all(level, PoundingRecipe.TYPE).stream().map(RecipeHolder::value)
            .filter(recipe -> recipe.ingredient().test(input)).findFirst().orElse(null);
    }

    public static StoneMillRecipe stoneMill(Level level, ItemStack input) {
        if (input.isEmpty()) return null;
        return all(level, StoneMillRecipe.TYPE).stream().map(RecipeHolder::value)
            .filter(recipe -> recipe.matchesItem(input)).findFirst().orElse(null);
    }

    public static WoodenVatRecipe woodenVat(Level level, String fluid, ItemStack input) {
        if (fluid == null || fluid.isEmpty()) return null;
        return all(level, WoodenVatRecipe.TYPE).stream().map(RecipeHolder::value)
            .filter(recipe -> recipe.matchesState(fluid, input)).findFirst().orElse(null);
    }

    public static boolean woodenVatAcceptsFluid(Level level, String fluid) {
        if (fluid == null || fluid.isEmpty()) return false;
        return all(level, WoodenVatRecipe.TYPE).stream().map(RecipeHolder::value)
            .anyMatch(recipe -> fluid.equals(recipe.fluid()));
    }
}
