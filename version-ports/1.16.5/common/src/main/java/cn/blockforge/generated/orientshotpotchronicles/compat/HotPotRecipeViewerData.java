// mryt233 改：0.4.3-beta 适配 1.16.5。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.compat;

// mryt233 改（2026-11-11）：限定类名改用 import，逻辑不变。
import cn.blockforge.generated.orientshotpotchronicles.hotpot.Soups;
import java.util.Comparator;
import java.util.Locale;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.Level;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.Config;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.CuttingBoardBlock;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.IngredientTags;
import java.util.HashSet;
import java.util.Set;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPot;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotContent;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotCooking;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotMaterial;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotRecipes;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.PoundingRecipe;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.StoneMillRecipe;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.WoodenVatRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/**
 * 配方查看器（JEI / REI）共用的纯数据源：火锅涮煮、砧板切配、擀面杖拍打、小石磨、开口大木桶，
 * 以及工作台（催化剂）列表（mryt233 改：1.20.1 适配）。
 * 作者：mryt233 */
public final class HotPotRecipeViewerData {
    private HotPotRecipeViewerData() {
    }

    public static final class CookingEntry {
        private final net.minecraft.resources.ResourceLocation id;
        private final net.minecraft.world.item.ItemStack input;
        private final net.minecraft.world.item.ItemStack output;
        private final int cookTicks;
        private final float xp;
        private final net.minecraft.world.item.ItemStack overcookOutput;
        private final int overcookTotalTicks;
        public CookingEntry(net.minecraft.resources.ResourceLocation id, net.minecraft.world.item.ItemStack input, net.minecraft.world.item.ItemStack output, int cookTicks, float xp, net.minecraft.world.item.ItemStack overcookOutput, int overcookTotalTicks) {
            this.id = id;
            this.input = input;
            this.output = output;
            this.cookTicks = cookTicks;
            this.xp = xp;
            this.overcookOutput = overcookOutput;
            this.overcookTotalTicks = overcookTotalTicks;
        }
        public net.minecraft.resources.ResourceLocation id() { return id; }
        public net.minecraft.world.item.ItemStack input() { return input; }
        public net.minecraft.world.item.ItemStack output() { return output; }
        public int cookTicks() { return cookTicks; }
        public float xp() { return xp; }
        public net.minecraft.world.item.ItemStack overcookOutput() { return overcookOutput; }
        public int overcookTotalTicks() { return overcookTotalTicks; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            CookingEntry value = (CookingEntry) other;
            return true && java.util.Objects.equals(id, value.id) && java.util.Objects.equals(input, value.input) && java.util.Objects.equals(output, value.output) && java.util.Objects.equals(cookTicks, value.cookTicks) && java.util.Objects.equals(xp, value.xp) && java.util.Objects.equals(overcookOutput, value.overcookOutput) && java.util.Objects.equals(overcookTotalTicks, value.overcookTotalTicks);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(id);
            hash = 31 * hash + java.util.Objects.hashCode(input);
            hash = 31 * hash + java.util.Objects.hashCode(output);
            hash = 31 * hash + java.util.Objects.hashCode(cookTicks);
            hash = 31 * hash + java.util.Objects.hashCode(xp);
            hash = 31 * hash + java.util.Objects.hashCode(overcookOutput);
            hash = 31 * hash + java.util.Objects.hashCode(overcookTotalTicks);
            return hash;
        }
        @Override public String toString() { return "CookingEntry[" + "id=" + id + ", input=" + input + ", output=" + output + ", cookTicks=" + cookTicks + ", xp=" + xp + ", overcookOutput=" + overcookOutput + ", overcookTotalTicks=" + overcookTotalTicks + "]"; }

    }

    public static final class CuttingEntry {
        private final net.minecraft.resources.ResourceLocation id;
        private final net.minecraft.world.item.ItemStack input;
        private final net.minecraft.world.item.ItemStack tool;
        private final net.minecraft.world.item.ItemStack output;
        private final boolean pieceByPiece;
        public CuttingEntry(net.minecraft.resources.ResourceLocation id, net.minecraft.world.item.ItemStack input, net.minecraft.world.item.ItemStack tool, net.minecraft.world.item.ItemStack output, boolean pieceByPiece) {
            this.id = id;
            this.input = input;
            this.tool = tool;
            this.output = output;
            this.pieceByPiece = pieceByPiece;
        }
        public net.minecraft.resources.ResourceLocation id() { return id; }
        public net.minecraft.world.item.ItemStack input() { return input; }
        public net.minecraft.world.item.ItemStack tool() { return tool; }
        public net.minecraft.world.item.ItemStack output() { return output; }
        public boolean pieceByPiece() { return pieceByPiece; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            CuttingEntry value = (CuttingEntry) other;
            return true && java.util.Objects.equals(id, value.id) && java.util.Objects.equals(input, value.input) && java.util.Objects.equals(tool, value.tool) && java.util.Objects.equals(output, value.output) && java.util.Objects.equals(pieceByPiece, value.pieceByPiece);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(id);
            hash = 31 * hash + java.util.Objects.hashCode(input);
            hash = 31 * hash + java.util.Objects.hashCode(tool);
            hash = 31 * hash + java.util.Objects.hashCode(output);
            hash = 31 * hash + java.util.Objects.hashCode(pieceByPiece);
            return hash;
        }
        @Override public String toString() { return "CuttingEntry[" + "id=" + id + ", input=" + input + ", tool=" + tool + ", output=" + output + ", pieceByPiece=" + pieceByPiece + "]"; }

    }

    public static final class PoundingEntry {
        private final net.minecraft.resources.ResourceLocation id;
        private final net.minecraft.world.item.ItemStack input;
        private final net.minecraft.world.item.ItemStack tool;
        private final net.minecraft.world.item.ItemStack stage1Display;
        private final net.minecraft.world.item.ItemStack stage2Display;
        private final net.minecraft.world.item.ItemStack output;
        private final int hits;
        public PoundingEntry(net.minecraft.resources.ResourceLocation id, net.minecraft.world.item.ItemStack input, net.minecraft.world.item.ItemStack tool, net.minecraft.world.item.ItemStack stage1Display, net.minecraft.world.item.ItemStack stage2Display, net.minecraft.world.item.ItemStack output, int hits) {
            this.id = id;
            this.input = input;
            this.tool = tool;
            this.stage1Display = stage1Display;
            this.stage2Display = stage2Display;
            this.output = output;
            this.hits = hits;
        }
        public net.minecraft.resources.ResourceLocation id() { return id; }
        public net.minecraft.world.item.ItemStack input() { return input; }
        public net.minecraft.world.item.ItemStack tool() { return tool; }
        public net.minecraft.world.item.ItemStack stage1Display() { return stage1Display; }
        public net.minecraft.world.item.ItemStack stage2Display() { return stage2Display; }
        public net.minecraft.world.item.ItemStack output() { return output; }
        public int hits() { return hits; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            PoundingEntry value = (PoundingEntry) other;
            return true && java.util.Objects.equals(id, value.id) && java.util.Objects.equals(input, value.input) && java.util.Objects.equals(tool, value.tool) && java.util.Objects.equals(stage1Display, value.stage1Display) && java.util.Objects.equals(stage2Display, value.stage2Display) && java.util.Objects.equals(output, value.output) && java.util.Objects.equals(hits, value.hits);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(id);
            hash = 31 * hash + java.util.Objects.hashCode(input);
            hash = 31 * hash + java.util.Objects.hashCode(tool);
            hash = 31 * hash + java.util.Objects.hashCode(stage1Display);
            hash = 31 * hash + java.util.Objects.hashCode(stage2Display);
            hash = 31 * hash + java.util.Objects.hashCode(output);
            hash = 31 * hash + java.util.Objects.hashCode(hits);
            return hash;
        }
        @Override public String toString() { return "PoundingEntry[" + "id=" + id + ", input=" + input + ", tool=" + tool + ", stage1Display=" + stage1Display + ", stage2Display=" + stage2Display + ", output=" + output + ", hits=" + hits + "]"; }

    }

    /** 一条小石磨配方（0.3.1 Phase 3.1）。 */
    public static final class StoneMillEntry {
        private final net.minecraft.resources.ResourceLocation id;
        private final net.minecraft.world.item.ItemStack input;
        private final net.minecraft.world.item.ItemStack fluidHint;
        private final net.minecraft.world.item.ItemStack containerHint;
        private final net.minecraft.world.item.ItemStack output;
        private final int turns;
        public StoneMillEntry(net.minecraft.resources.ResourceLocation id, net.minecraft.world.item.ItemStack input, net.minecraft.world.item.ItemStack fluidHint, net.minecraft.world.item.ItemStack containerHint, net.minecraft.world.item.ItemStack output, int turns) {
            this.id = id;
            this.input = input;
            this.fluidHint = fluidHint;
            this.containerHint = containerHint;
            this.output = output;
            this.turns = turns;
        }
        public net.minecraft.resources.ResourceLocation id() { return id; }
        public net.minecraft.world.item.ItemStack input() { return input; }
        public net.minecraft.world.item.ItemStack fluidHint() { return fluidHint; }
        public net.minecraft.world.item.ItemStack containerHint() { return containerHint; }
        public net.minecraft.world.item.ItemStack output() { return output; }
        public int turns() { return turns; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            StoneMillEntry value = (StoneMillEntry) other;
            return true && java.util.Objects.equals(id, value.id) && java.util.Objects.equals(input, value.input) && java.util.Objects.equals(fluidHint, value.fluidHint) && java.util.Objects.equals(containerHint, value.containerHint) && java.util.Objects.equals(output, value.output) && java.util.Objects.equals(turns, value.turns);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(id);
            hash = 31 * hash + java.util.Objects.hashCode(input);
            hash = 31 * hash + java.util.Objects.hashCode(fluidHint);
            hash = 31 * hash + java.util.Objects.hashCode(containerHint);
            hash = 31 * hash + java.util.Objects.hashCode(output);
            hash = 31 * hash + java.util.Objects.hashCode(turns);
            return hash;
        }
        @Override public String toString() { return "StoneMillEntry[" + "id=" + id + ", input=" + input + ", fluidHint=" + fluidHint + ", containerHint=" + containerHint + ", output=" + output + ", turns=" + turns + "]"; }

    }

    /** 一条开口大木桶配方（0.3.1 Phase 3.2）：豆腐点卤压制与干货清水泡发。 */
    public static final class WoodenVatEntry {
        private final net.minecraft.resources.ResourceLocation id;
        private final net.minecraft.world.item.ItemStack fluidInput;
        private final net.minecraft.world.item.ItemStack input;
        private final net.minecraft.world.item.ItemStack lidHint;
        private final net.minecraft.world.item.ItemStack output;
        private final java.lang.String mode;
        private final int ticks;
        public WoodenVatEntry(net.minecraft.resources.ResourceLocation id, net.minecraft.world.item.ItemStack fluidInput, net.minecraft.world.item.ItemStack input, net.minecraft.world.item.ItemStack lidHint, net.minecraft.world.item.ItemStack output, java.lang.String mode, int ticks) {
            this.id = id;
            this.fluidInput = fluidInput;
            this.input = input;
            this.lidHint = lidHint;
            this.output = output;
            this.mode = mode;
            this.ticks = ticks;
        }
        public net.minecraft.resources.ResourceLocation id() { return id; }
        public net.minecraft.world.item.ItemStack fluidInput() { return fluidInput; }
        public net.minecraft.world.item.ItemStack input() { return input; }
        public net.minecraft.world.item.ItemStack lidHint() { return lidHint; }
        public net.minecraft.world.item.ItemStack output() { return output; }
        public java.lang.String mode() { return mode; }
        public int ticks() { return ticks; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            WoodenVatEntry value = (WoodenVatEntry) other;
            return true && java.util.Objects.equals(id, value.id) && java.util.Objects.equals(fluidInput, value.fluidInput) && java.util.Objects.equals(input, value.input) && java.util.Objects.equals(lidHint, value.lidHint) && java.util.Objects.equals(output, value.output) && java.util.Objects.equals(mode, value.mode) && java.util.Objects.equals(ticks, value.ticks);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(id);
            hash = 31 * hash + java.util.Objects.hashCode(fluidInput);
            hash = 31 * hash + java.util.Objects.hashCode(input);
            hash = 31 * hash + java.util.Objects.hashCode(lidHint);
            hash = 31 * hash + java.util.Objects.hashCode(output);
            hash = 31 * hash + java.util.Objects.hashCode(mode);
            hash = 31 * hash + java.util.Objects.hashCode(ticks);
            return hash;
        }
        @Override public String toString() { return "WoodenVatEntry[" + "id=" + id + ", fluidInput=" + fluidInput + ", input=" + input + ", lidHint=" + lidHint + ", output=" + output + ", mode=" + mode + ", ticks=" + ticks + "]"; }

    }

    // ------------------------------------------------------------------ 火锅涮煮

    /** 旧无参数入口保留；客户端插件与开发导出显式传当前世界。 */
    public static List<CookingEntry> cookingRecipes() { return cookingRecipes(HotPotRecipes.currentLevel()); }

    /** mryt233 改（2026-11-11）：展示与实际下锅查询共用配置、产物与经验规则，不再手抄食材表。 */
    public static List<CookingEntry> cookingRecipes(Level level) {
        if (level == null) return cn.blockforge.orient.framework.pure.Java8.list();
        List<CookingEntry> entries = new ArrayList<>();
        for (Item item : HotPotRecipes.cookingCandidates(level)) {
            ItemStack input = new ItemStack(item);
            if (!HotPotCooking.acceptable(level, input)) continue;
            boolean custom = HotPotRecipes.boiling(level, input) != null;
            boolean vanilla = HotPotCooking.smeltingRecipe(level, input).isPresent();
            if (!custom && !vanilla) continue;
            ItemStack output = HotPotCooking.finishWithSoup(level, input, Soups.clear());
            ItemStack over = HotPotCooking.overcookResult(level, output.getItem());
            net.minecraft.resources.ResourceLocation key = Registry.ITEM.getKey(item);
            ResourceLocation id = HotPot.id("hotpot_cooking/" + (key.getNamespace().equals(HotPot.MOD_ID)
                || key.getNamespace().equals("minecraft") ? key.getPath() : key.getNamespace() + "/" + key.getPath()));
            entries.add(new CookingEntry(id, input, output, HotPotCooking.cookTicks(level, input),
                HotPotCooking.xpFor(level, input), over.copy(),
                over.isEmpty() ? 0 : HotPotCooking.overcookTicks(level, output.getItem())));
        }
        entries.sort(Comparator.comparing(e -> e.id().toString()));
        return cn.blockforge.orient.framework.pure.Java8.copyList(entries);
    }

    // ------------------------------------------------------------------ 砧板切配

    /** 原生条目保留；在已加载世界中同时展示标签接入的第三方原料。 */
    public static List<CuttingEntry> cuttingRecipes() {
        return cuttingRecipes(HotPotRecipes.currentLevel());
    }

    public static List<CuttingEntry> cuttingRecipes(Level level) {
        List<CuttingEntry> recipes = new ArrayList<>(14);
        recipes.add(cutting("beef", Items.BEEF, HotPotContent.FATTY_BEEF_ROLL, 3, false));
        recipes.add(cutting("mutton", Items.MUTTON, HotPotContent.MUTTON_ROLL, 3, false));
        recipes.add(cutting("potato", Items.POTATO, HotPotContent.POTATO_SLICE, 3, true));
        recipes.add(cutting("porkchop", Items.PORKCHOP, HotPotContent.MINCED_PORK, 1, false));
        recipes.add(cutting("beef_loin", HotPotContent.BEEF_LOIN, HotPotContent.BEEF_LOIN_SLICE, 3, false));
        recipes.add(cutting("cold_tofu", HotPotContent.COLD_TOFU, HotPotContent.COLD_TOFU_CUBE, 3, false));
        recipes.add(cutting("hot_tofu", HotPotContent.HOT_TOFU, HotPotContent.HOT_TOFU_CUBE, 3, false));
        recipes.add(cutting("shrimp", HotPotContent.SHRIMP, HotPotContent.PEELED_SHRIMP, 1, false));
        recipes.add(cutting("ham_sausage", HotPotContent.HAM_SAUSAGE, HotPotContent.HAM_SAUSAGE_SLICE, 3, false));
        recipes.add(cutting("chili_pepper", HotPotContent.CHILI_PEPPER, HotPotContent.MILLET_CHILI, 2, false));
        recipes.add(cutting("lotus_root", HotPotContent.LOTUS_ROOT, HotPotContent.LOTUS_ROOT_SLICE, 3, true));
        recipes.add(cutting("raw_squid", HotPotContent.RAW_SQUID, HotPotContent.SQUID_ROLL, 3, false));
        recipes.add(cutting("zhe_er_gen", HotPotContent.ZHE_ER_GEN, HotPotContent.ZHE_ER_GEN_SLICE, 3, false));
        // 0.3.1-alpha：生鸡爪剔骨切成无骨鸡爪。
        recipes.add(cutting("chicken_feet", HotPotContent.CHICKEN_FEET, HotPotContent.BONELESS_CHICKEN_FEET, 1, false));
        if (level == null) return cn.blockforge.orient.framework.pure.Java8.copyList(recipes);
        java.util.HashSet<net.minecraft.world.item.Item> candidates = new HashSet<Item>();
        for (net.minecraft.tags.Tag.Named<net.minecraft.world.item.Item> tag : cn.blockforge.orient.framework.pure.Java8.list(IngredientTags.CHILI_PEPPER, IngredientTags.TOFU, IngredientTags.LOTUS_ROOT,
            IngredientTags.SHRIMP, IngredientTags.CRAB, IngredientTags.ZHE_ER_GEN)) {
            candidates.addAll(tag.getValues());
        }
        Set<Item> alreadyShown = new HashSet<>();
        for (cn.blockforge.generated.orientshotpotchronicles.compat.HotPotRecipeViewerData.CuttingEntry nativeRecipe : recipes) alreadyShown.add(nativeRecipe.input().getItem());
        candidates.stream().filter(item -> !alreadyShown.contains(item)).sorted(Comparator.comparing(Registry.ITEM::getKey))
            .forEach(item -> {
                ItemStack input = new ItemStack(item);
                if (cn.blockforge.orient.framework.compat.LegacyGame.is(input, IngredientTags.CHILI_PEPPER) && !IngredientTags.isChili(input)) return;
                ItemStack output = CuttingBoardBlock.cutResult(level, input);
                if (output.isEmpty()) return;
                net.minecraft.resources.ResourceLocation id = Registry.ITEM.getKey(item);
                recipes.add(new CuttingEntry(HotPot.id("cutting_board/" + id.getNamespace() + "/" + id.getPath()), input,
                    new ItemStack(HotPotContent.KITCHEN_KNIFE), output, cn.blockforge.orient.framework.compat.LegacyGame.is(input, CuttingBoardBlock.CUT_PIECE_BY_PIECE)));
            });
        return cn.blockforge.orient.framework.pure.Java8.copyList(recipes);
    }

    private static CuttingEntry cutting(String path, Item raw, Item output, int count, boolean pieceByPiece) {
        return new CuttingEntry(
            HotPot.id("cutting_board/" + path),
            new ItemStack(raw),
            new ItemStack(HotPotContent.KITCHEN_KNIFE),
            new ItemStack(output, count),
            pieceByPiece);
    }

    // ------------------------------------------------------------------ 擀面杖拍打

    public static List<PoundingEntry> poundingRecipes() { return poundingRecipes(HotPotRecipes.currentLevel()); }

    /** mryt233 改（2026-11-11）：按同步到客户端的捣制配方枚举，标签原料逐个展开。 */
    public static List<PoundingEntry> poundingRecipes(Level level) {
        List<PoundingEntry> entries = new ArrayList<>();
        for (PoundingRecipe recipe : HotPotRecipes.all(level, PoundingRecipe.TYPE)) {
            ResourceLocation recipeId = recipe.getId();
            for (ItemStack input : recipe.ingredient().getItems()) {
                if (!recipe.matchesItem(input)) continue; // mryt233 改
                if (HotPotRecipes.pounding(level, input) != recipe) continue;
                net.minecraft.resources.ResourceLocation key = Registry.ITEM.getKey(input.getItem());
                ResourceLocation id = recipe.ingredient().getItems().length == 1 ? recipeId
                    : new ResourceLocation(recipeId.getNamespace(), recipeId.getPath()
                        + "/" + key.getNamespace() + "/" + key.getPath());
                entries.add(new PoundingEntry(id, input.copy(), new ItemStack(HotPotContent.ROLLING_PIN),
                    recipe.display(input, 1), recipe.display(input, 2), recipe.result(), recipe.hits()));
            }
        }
        return cn.blockforge.orient.framework.pure.Java8.copyList(entries);
    }

    // ------------------------------------------------------------------ 工作台（催化剂）

    public static List<ItemStack> cookingCatalysts() {
        List<ItemStack> catalysts = new ArrayList<>();
        for (HotPotMaterial material : HotPotMaterial.values()) {
            catalysts.add(new ItemStack(HotPotContent.itemFor(material)));
        }
        catalysts.add(new ItemStack(HotPotContent.STOVE_ITEM));
        catalysts.add(new ItemStack(HotPotContent.TALL_STOVE_ITEM));
        catalysts.add(new ItemStack(HotPotContent.CHOPSTICKS));
        return cn.blockforge.orient.framework.pure.Java8.copyList(catalysts);
    }

    /** 砧板的代表菜刀排在最前，其余候选以物品 ID 排序。 */
    public static List<ItemStack> cuttingTools() {
        List<ItemStack> tools = new ArrayList<>();
        tools.add(new ItemStack(HotPotContent.KITCHEN_KNIFE));
        CuttingBoardBlock.KNIVES_TAG.getValues().stream().filter(item -> item != HotPotContent.KITCHEN_KNIFE)
            .sorted(Comparator.comparing(Registry.ITEM::getKey)).map(ItemStack::new).forEach(tools::add);
        return cn.blockforge.orient.framework.pure.Java8.copyList(tools);
    }

    public static List<ItemStack> cuttingCatalysts() {
        List<ItemStack> catalysts = new ArrayList<>();
        catalysts.add(new ItemStack(HotPotContent.CUTTING_BOARD_ITEM));
        catalysts.addAll(cuttingTools());
        return cn.blockforge.orient.framework.pure.Java8.copyList(catalysts);
    }

    public static List<ItemStack> poundingCatalysts() {
        return cn.blockforge.orient.framework.pure.Java8.list(new ItemStack(HotPotContent.CUTTING_BOARD_ITEM), new ItemStack(HotPotContent.ROLLING_PIN));
    }

    public static List<StoneMillEntry> stoneMillRecipes(Level level) {
        if (level == null) return cn.blockforge.orient.framework.pure.Java8.list();
        List<StoneMillEntry> entries = new ArrayList<>();
        for (StoneMillRecipe recipe : HotPotRecipes.all(level, StoneMillRecipe.TYPE)) {
            ItemStack[] items = recipe.ingredient().getItems();
            ItemStack fluid = recipe.requiresWater() ? new ItemStack(Items.WATER_BUCKET) : ItemStack.EMPTY;
            ItemStack cont = recipe.container().map(ItemStack::new).orElse(ItemStack.EMPTY);
            for (ItemStack item : items) {
                if (HotPotRecipes.stoneMill(level, item) != recipe) continue;
                net.minecraft.resources.ResourceLocation key = Registry.ITEM.getKey(item.getItem());
                ResourceLocation id = items.length == 1 ? recipe.getId() : new ResourceLocation(
                    recipe.getId().getNamespace(), recipe.getId().getPath() + "/" + key.getNamespace() + "/" + key.getPath());
                entries.add(new StoneMillEntry(id, cn.blockforge.orient.framework.compat.LegacyGame.copyCount(item, recipe.ingredientCount()), fluid.copy(), cont.copy(),
                    recipe.result(), recipe.effectiveTurns()));
            }
        }
        return cn.blockforge.orient.framework.pure.Java8.copyList(entries);
    }

    public static List<WoodenVatEntry> woodenVatRecipes(Level level) {
        if (level == null) return cn.blockforge.orient.framework.pure.Java8.list();
        List<WoodenVatEntry> entries = new ArrayList<>();
        for (WoodenVatRecipe recipe : HotPotRecipes.all(level, WoodenVatRecipe.TYPE)) {
            ItemStack fluid = new ItemStack(HotPotContent.SOYMILK_BUCKET);
            ItemStack in = recipe.ingredient().map(ing -> {
                ItemStack[] arr = ing.getItems();
                return arr.length == 0 ? ItemStack.EMPTY : cn.blockforge.orient.framework.compat.LegacyGame.copyCount(arr[0], recipe.ingredientCount());
            }).orElse(ItemStack.EMPTY);
            ItemStack lid = recipe.needsLid() ? new ItemStack(HotPotContent.WOODEN_PRESS_LID) : ItemStack.EMPTY;
            entries.add(new WoodenVatEntry(recipe.getId(), fluid, in, lid, recipe.result(), recipe.mode(), recipe.effectiveTicks()));
        }
        return cn.blockforge.orient.framework.pure.Java8.copyList(entries);
    }

    public static List<ItemStack> stoneMillCatalysts() {
        return cn.blockforge.orient.framework.pure.Java8.list(new ItemStack(HotPotContent.STONE_MILL_ITEM));
    }

    public static List<ItemStack> woodenVatCatalysts() {
        return cn.blockforge.orient.framework.pure.Java8.list(new ItemStack(HotPotContent.WOODEN_VAT_ITEM), new ItemStack(HotPotContent.WOODEN_PRESS_LID));
    }

    // mryt233 改（2026-11-11）：两种查看器只共享文案与配色，布局仍各自负责。
    public static final int TEXT = 0xFF404040;
    public static final int TEXT_DARK = 0xFF303030;
    public static final int HINT = 0xFF8A5524;
    public static final int HINT_DARK = 0xFF6E421B;
    public static final int WARN = 0xFFA63D2A;
    public static final int WARN_DARK = 0xFF7C2A1C;

    public static String seconds(int ticks) {
        return String.format(Locale.ROOT, "%.1f", ticks / 20F);
    }

    public static MutableComponent recipeText(String suffix, Object... args) {
        return new net.minecraft.network.chat.TranslatableComponent("text.orients_hotpot_chronicles.recipe." + suffix, args);
    }

    public static Component cookingTime(CookingEntry recipe) {
        return recipeText("cooking.time", seconds(recipe.cookTicks()), String.valueOf(recipe.cookTicks()));
    }

    public static Component overcookHint(CookingEntry recipe) {
        int extra = Math.max(0, recipe.overcookTotalTicks() - recipe.cookTicks());
        return recipeText("cooking.overcook", seconds(extra), recipe.overcookOutput().getHoverName());
    }

    public static Component cuttingHint(CuttingEntry recipe) {
        return recipe.pieceByPiece() ? recipeText("cutting.multi", String.valueOf(recipe.output().getCount()))
            : recipeText("cutting.single");
    }

    public static Component poundingHint(PoundingEntry recipe) {
        return recipeText("pounding.hits", String.valueOf(recipe.hits()));
    }

    public static Component stoneMillHint(StoneMillEntry recipe) {
        return recipeText(recipe.fluidHint().isEmpty() ? "stone_mill.dry" : "stone_mill.wet",
            String.valueOf(recipe.turns()));
    }

    public static Component woodenVatHint(WoodenVatEntry recipe) {
        return recipeText("wooden_vat.coagulate", seconds(recipe.ticks()));
    }
}
