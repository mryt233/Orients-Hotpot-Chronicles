// mryt233 改：0.4.3-beta 适配 1.16.5。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;

/** 4C / 4F-1 / 4F-2 蘸料登记表；内置 15 种占前 0～14 固定位（mryt233 改：1.20.1 适配无 RecipeHolder）。作者：mryt233 */
public final class Seasonings {
    private static final Registry TABLE = createBuiltins();
    private static final class CachedView {
        private final java.util.List<cn.blockforge.generated.orientshotpotchronicles.hotpot.SeasoningRecipe> recipes;
        private final cn.blockforge.generated.orientshotpotchronicles.hotpot.Seasonings.Registry.View view;
        private CachedView(java.util.List<cn.blockforge.generated.orientshotpotchronicles.hotpot.SeasoningRecipe> recipes, cn.blockforge.generated.orientshotpotchronicles.hotpot.Seasonings.Registry.View view) {
            this.recipes = recipes;
            this.view = view;
        }
        public java.util.List<cn.blockforge.generated.orientshotpotchronicles.hotpot.SeasoningRecipe> recipes() { return recipes; }
        public cn.blockforge.generated.orientshotpotchronicles.hotpot.Seasonings.Registry.View view() { return view; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            CachedView value = (CachedView) other;
            return true && java.util.Objects.equals(recipes, value.recipes) && java.util.Objects.equals(view, value.view);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(recipes);
            hash = 31 * hash + java.util.Objects.hashCode(view);
            return hash;
        }
        @Override public String toString() { return "CachedView[" + "recipes=" + recipes + ", view=" + view + "]"; }
 }
    private static final Map<RecipeManager, CachedView> SNAPSHOTS = new WeakHashMap<>();

    private Seasonings() { }
    private static Registry createBuiltins() {
        Registry registry = new Registry();
        for (Seasoning value : Seasoning.ALL) registry.registerBuiltin(value.def());
        return registry;
    }

    static void clearRuntimeCache() {
        synchronized (SNAPSHOTS) { SNAPSHOTS.clear(); }
    }

    private static Registry.View active() {
        Level level = HotPotRecipes.currentLevel();
        if (level == null) return TABLE.baseView();
        RecipeManager manager = level.getRecipeManager();
        List<SeasoningRecipe> recipes = HotPotRecipes.all(level, SeasoningRecipe.TYPE);
        synchronized (SNAPSHOTS) {
            CachedView cached = SNAPSHOTS.get(manager);
            if (cached != null && cached.recipes() == recipes) return cached.view();
        }
        Registry.View built = recipes.isEmpty()
            ? TABLE.baseView()
            : TABLE.overlay(recipes, HotPot.LOGGER::warn);
        synchronized (SNAPSHOTS) {
            SNAPSHOTS.put(manager, new CachedView(recipes, built));
        }
        return built;
    }

    public static boolean isBuiltin(String id) { return TABLE.isBuiltin(id); }
    public static void register(SeasoningDef def) { TABLE.register(Objects.requireNonNull(def, "def")); }
    public static List<SeasoningDef> all() { return active().all(); }
    public static int size() { return active().size(); }
    public static int indexOf(SeasoningDef def) { return active().indexOf(def); }
    public static SeasoningDef byIndex(int index) { return active().byIndex(index); }
    public static SeasoningDef ofRaw(ItemStack stack) { return stack.isEmpty() ? null : active().raw(stack); }
    public static SeasoningDef get(String id) { return active().byId(id); }
    static void freeze() { TABLE.freeze(); }
    public static boolean isFrozen() { return TABLE.values.isFrozen(); }

    /** 独立实例供登记规则测试使用，不污染进程里的内置表。 */
    static final class Registry {
        static final class View {
            private final List<SeasoningDef> all;
            private final Map<String, SeasoningDef> byId;
            private final Map<String, Integer> indexById;
            private final List<SeasoningDef> tagged;
            private volatile Map<Item, SeasoningDef> raws;

            View(List<SeasoningDef> all, Map<String, SeasoningDef> byId, Map<String, Integer> indexById) {
                this.all = all;
                this.byId = byId;
                this.indexById = indexById;
                this.tagged = cn.blockforge.orient.framework.pure.Java8.toList(all.stream().filter(entry -> !entry.rawTags().isEmpty()));
            }

            List<SeasoningDef> all() { return all; }
            int size() { return all.size(); }
            SeasoningDef byIndex(int index) { return index >= 0 && index < all.size() ? all.get(index) : null; }
            SeasoningDef byId(String id) { return id == null || id.isEmpty() ? null : byId.get(SauceIds.full(id)); }
            int indexOf(SeasoningDef def) {
                if (def == null) return -1;
                Integer idx = indexById.get(SauceIds.full(def.id()));
                return idx == null ? -1 : idx;
            }
            SeasoningDef raw(Item item) {
                Map<Item, SeasoningDef> cached = raws;
                if (cached == null) {
                    synchronized (this) {
                        if (raws == null) {
                            Map<Item, SeasoningDef> built = new HashMap<>();
                            for (SeasoningDef entry : all) {
                                for (Item raw : entry.raws()) built.putIfAbsent(raw, entry);
                            }
                            raws = built;
                        }
                        cached = raws;
                    }
                }
                return cached.get(item);
            }

            SeasoningDef raw(ItemStack stack) {
                SeasoningDef exact = raw(stack.getItem());
                if (exact != null) return exact;
                // mryt233 改：表只缓存精确物品，不缓存动态标签成员，重载后立即生效。
                for (SeasoningDef entry : tagged) {
                    for (net.minecraft.tags.Tag.Named<net.minecraft.world.item.Item> tag : entry.rawTags()) {
                        if (tag.equals(IngredientTags.SCALLION) && cn.blockforge.orient.framework.compat.LegacyGame.is(stack, IngredientTags.NOT_SCALLION)) continue;
                        if (cn.blockforge.orient.framework.compat.LegacyGame.is(stack, tag)) return entry;
                    }
                }
                return null;
            }
        }

        private final FrozenRegistry<String, SeasoningDef> values = new FrozenRegistry<>("蘸料登记表", "蘸料只能在启动期登记");
        private final List<SeasoningDef> builtins = new ArrayList<>();
        private final Set<String> builtinIds = new HashSet<>();
        private final List<SeasoningDef> extras = new ArrayList<>();
        private volatile View view = new View(cn.blockforge.orient.framework.pure.Java8.list(), cn.blockforge.orient.framework.pure.Java8.map(), cn.blockforge.orient.framework.pure.Java8.map());

        synchronized void registerBuiltin(SeasoningDef def) {
            String key = SauceIds.full(def.id());
            if (values.containsKey(key)) throw new IllegalArgumentException("蘸料 ID 重复：" + def.id());
            values.put(key, def);
            builtins.add(def);
            builtinIds.add(key);
            view = buildView(builtins, extras);
        }
        synchronized void register(SeasoningDef def) {
            String key = SauceIds.full(def.id());
            if (values.containsKey(key)) throw new IllegalArgumentException("蘸料 ID 重复：" + def.id());
            values.put(key, def);
            extras.add(def);
            extras.sort(Comparator.comparing(d -> SauceIds.full(d.id())));
            view = buildView(builtins, extras);
        }
        private static View buildView(List<SeasoningDef> builtinList, List<SeasoningDef> extraList) {
            List<SeasoningDef> merged = new ArrayList<>(builtinList.size() + extraList.size());
            merged.addAll(builtinList);
            merged.addAll(extraList);
            Map<String, SeasoningDef> byId = new HashMap<>(merged.size() * 2);
            Map<String, Integer> indices = new HashMap<>(merged.size() * 2);
            for (int i = 0; i < merged.size(); i++) {
                SeasoningDef entry = merged.get(i);
                String full = SauceIds.full(entry.id());
                byId.put(full, entry);
                indices.put(full, i);
            }
            return new View(cn.blockforge.orient.framework.pure.Java8.copyList(merged), cn.blockforge.orient.framework.pure.Java8.copyMap(byId), cn.blockforge.orient.framework.pure.Java8.copyMap(indices));
        }

        synchronized View overlay(List<SeasoningRecipe> recipes, Consumer<String> warn) {
            if (recipes == null || recipes.isEmpty()) return view;
            List<SeasoningDef> nextBuiltins = new ArrayList<>(builtins);
            Map<String, Integer> builtinSlots = new HashMap<>(builtins.size() * 2);
            for (int i = 0; i < nextBuiltins.size(); i++) {
                builtinSlots.put(SauceIds.full(nextBuiltins.get(i).id()), i);
            }
            Map<String, SeasoningDef> nextExtras = new LinkedHashMap<>();
            for (SeasoningDef extra : extras) {
                nextExtras.put(SauceIds.full(extra.id()), extra);
            }
            for (SeasoningRecipe recipe : recipes) {
                ResourceLocation target = SeasoningRecipe.targetId(recipe.getId());
                if (target == null) {
                    if (warn != null) {
                        warn.accept("数据包蘸料配方 " + recipe.getId() + " 未放在 recipes/seasoning/ 目录下，已跳过");
                    }
                    continue;
                }
                String full = SauceIds.full(target.toString());
                Integer slot = builtinSlots.get(full);
                if (slot != null) {
                    SeasoningDef merged = recipe.resolve(target, nextBuiltins.get(slot), warn);
                    if (merged != null) nextBuiltins.set(slot, merged);
                } else {
                    SeasoningDef merged = recipe.resolve(target, nextExtras.get(full), warn);
                    if (merged != null) nextExtras.put(full, merged);
                }
            }
            List<SeasoningDef> sortedExtras = new ArrayList<>(nextExtras.values());
            sortedExtras.sort(Comparator.comparing(d -> SauceIds.full(d.id())));
            return buildView(nextBuiltins, sortedExtras);
        }

        View baseView() { return view; }
        synchronized boolean isBuiltin(String id) { return id != null && !id.isEmpty() && builtinIds.contains(SauceIds.full(id)); }
        List<SeasoningDef> all() { return view.all(); }
        SeasoningDef byIndex(int index) { return view.byIndex(index); }
        SeasoningDef byId(String id) { return view.byId(id); }
        SeasoningDef raw(Item item) { return view.raw(item); }
        synchronized void freeze() { values.freeze(); }
    }
}
