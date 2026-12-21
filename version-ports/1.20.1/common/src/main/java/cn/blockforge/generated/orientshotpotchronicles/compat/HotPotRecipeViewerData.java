package cn.blockforge.generated.orientshotpotchronicles.compat;

// mryt233 改（2026-11-11）：限定类名改用 import，逻辑不变。
import cn.blockforge.generated.orientshotpotchronicles.hotpot.Soups;
import java.util.Comparator;
import java.util.Locale;
import net.minecraft.core.registries.BuiltInRegistries;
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

    public record CookingEntry(
        ResourceLocation id,
        ItemStack input,
        ItemStack output,
        int cookTicks,
        float xp,
        ItemStack overcookOutput,
        int overcookTotalTicks
    ) {
    }

    /**
     * 一条砧板切配配方。
     *
     * @param id            配方标识（{@code orients_hotpot_chronicles:cutting_board/&lt;食材&gt;}）
     * @param input         放上砧板的食材
     * @param tool          切配用的工具（铁菜刀）
     * @param output        切出来的产物（数量就是一刀 / 切完的总份数）
     * @param pieceByPiece  是否分刀切：true 表示切满 {@code output.getCount()} 刀再一次掉出全部产物（mryt233 改）
     */
    public record CuttingEntry(
        ResourceLocation id,
        ItemStack input,
        ItemStack tool,
        ItemStack output,
        boolean pieceByPiece
    ) {
    }

    public record PoundingEntry(
        ResourceLocation id,
        ItemStack input,
        ItemStack tool,
        ItemStack stage1Display,
        ItemStack stage2Display,
        ItemStack output,
        int hits
    ) {
    }

    /** 一条小石磨配方（0.3.1 Phase 3.1）。 */
    public record StoneMillEntry(
        ResourceLocation id,
        ItemStack input,
        ItemStack fluidHint,
        ItemStack containerHint,
        ItemStack output,
        int turns
    ) {
    }

    /** 一条开口大木桶配方（0.3.1 Phase 3.2）：豆腐点卤压制与干货清水泡发。 */
    public record WoodenVatEntry(
        ResourceLocation id,
        ItemStack fluidInput,
        ItemStack input,
        ItemStack lidHint,
        ItemStack output,
        String mode,
        int ticks
    ) {
    }

    // ------------------------------------------------------------------ 火锅涮煮

    /** 旧无参数入口保留；客户端插件与开发导出显式传当前世界。 */
    public static List<CookingEntry> cookingRecipes() { return cookingRecipes(HotPotRecipes.currentLevel()); }

    /** mryt233 改（2026-11-11）：展示与实际下锅查询共用配置、产物与经验规则，不再手抄食材表。 */
    public static List<CookingEntry> cookingRecipes(Level level) {
        if (level == null) return List.of();
        List<CookingEntry> entries = new ArrayList<>();
        for (Item item : HotPotRecipes.cookingCandidates(level)) {
            ItemStack input = new ItemStack(item);
            if (!HotPotCooking.acceptable(level, input)) continue;
            boolean custom = HotPotRecipes.boiling(level, input) != null;
            boolean vanilla = HotPotCooking.smeltingRecipe(level, input).isPresent();
            if (!custom && !vanilla) continue;
            ItemStack output = HotPotCooking.finishWithSoup(level, input, Soups.clear());
            ItemStack over = HotPotCooking.overcookResult(level, output.getItem());
            var key = BuiltInRegistries.ITEM.getKey(item);
            ResourceLocation id = HotPot.id("hotpot_cooking/" + (key.getNamespace().equals(HotPot.MOD_ID)
                || key.getNamespace().equals("minecraft") ? key.getPath() : key.getNamespace() + "/" + key.getPath()));
            entries.add(new CookingEntry(id, input, output, HotPotCooking.cookTicks(level, input),
                HotPotCooking.xpFor(level, input), over.copy(),
                over.isEmpty() ? 0 : HotPotCooking.overcookTicks(level, output.getItem())));
        }
        entries.sort(Comparator.comparing(e -> e.id().toString()));
        return List.copyOf(entries);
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
        // 土豆切三刀才掉出全部切片（物品标签 cut_piece_by_piece）
        recipes.add(cutting("potato", Items.POTATO, HotPotContent.POTATO_SLICE, 3, true));
        recipes.add(cutting("porkchop", Items.PORKCHOP, HotPotContent.MINCED_PORK, 1, false));
        recipes.add(cutting("beef_loin", HotPotContent.BEEF_LOIN, HotPotContent.BEEF_LOIN_SLICE, 3, false));
        recipes.add(cutting("cold_tofu", HotPotContent.COLD_TOFU, HotPotContent.COLD_TOFU_CUBE, 3, false));
        recipes.add(cutting("hot_tofu", HotPotContent.HOT_TOFU, HotPotContent.HOT_TOFU_CUBE, 3, false));
        recipes.add(cutting("shrimp", HotPotContent.SHRIMP, HotPotContent.PEELED_SHRIMP, 1, false));
        recipes.add(cutting("ham_sausage", HotPotContent.HAM_SAUSAGE, HotPotContent.HAM_SAUSAGE_SLICE, 3, false));
        // r137：辣椒一刀出 2 份小米辣；莲藕和土豆一样切 3 刀、末刀出 3 片藕片；生鱿鱼一刀切成 3 份鱿鱼卷。
        recipes.add(cutting("chili_pepper", HotPotContent.CHILI_PEPPER, HotPotContent.MILLET_CHILI, 2, false));
        recipes.add(cutting("lotus_root", HotPotContent.LOTUS_ROOT, HotPotContent.LOTUS_ROOT_SLICE, 3, true));
        recipes.add(cutting("raw_squid", HotPotContent.RAW_SQUID, HotPotContent.SQUID_ROLL, 3, false));
        recipes.add(cutting("zhe_er_gen", HotPotContent.ZHE_ER_GEN, HotPotContent.ZHE_ER_GEN_SLICE, 3, false));
        // 0.3.1-alpha：生鸡爪剔骨切成无骨鸡爪。
        recipes.add(cutting("chicken_feet", HotPotContent.CHICKEN_FEET, HotPotContent.BONELESS_CHICKEN_FEET, 1, false));
        if (level == null) return List.copyOf(recipes);
        var candidates = new HashSet<Item>();
        for (var tag : List.of(IngredientTags.CHILI_PEPPER, IngredientTags.TOFU, IngredientTags.LOTUS_ROOT,
            IngredientTags.SHRIMP, IngredientTags.ZHE_ER_GEN)) {
            BuiltInRegistries.ITEM.getTag(tag).ifPresent(items -> items.forEach(item -> candidates.add(item.value())));
        }
        Set<Item> alreadyShown = new HashSet<>();
        for (var nativeRecipe : recipes) alreadyShown.add(nativeRecipe.input().getItem());
        candidates.stream().filter(item -> !alreadyShown.contains(item)).sorted(Comparator.comparing(BuiltInRegistries.ITEM::getKey))
            .forEach(item -> {
                ItemStack input = new ItemStack(item);
                if (input.is(IngredientTags.CHILI_PEPPER) && !IngredientTags.isChili(input)) return;
                ItemStack output = CuttingBoardBlock.cutResult(level, input);
                if (output.isEmpty()) return;
                var id = BuiltInRegistries.ITEM.getKey(item);
                recipes.add(new CuttingEntry(HotPot.id("cutting_board/" + id.getNamespace() + "/" + id.getPath()), input,
                    new ItemStack(HotPotContent.KITCHEN_KNIFE), output, input.is(CuttingBoardBlock.CUT_PIECE_BY_PIECE)));
            });
        return List.copyOf(recipes);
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
                if (HotPotRecipes.pounding(level, input) != recipe) continue;
                var key = BuiltInRegistries.ITEM.getKey(input.getItem());
                ResourceLocation id = recipe.ingredient().getItems().length == 1 ? recipeId
                    : new ResourceLocation(recipeId.getNamespace(), recipeId.getPath()
                        + "/" + key.getNamespace() + "/" + key.getPath());
                entries.add(new PoundingEntry(id, input.copy(), new ItemStack(HotPotContent.ROLLING_PIN),
                    recipe.display(input, 1), recipe.display(input, 2), recipe.result(), recipe.hits()));
            }
        }
        return List.copyOf(entries);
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
        return List.copyOf(catalysts);
    }

    /** 砧板的代表菜刀排在最前，其余候选以物品 ID 排序。 */
    public static List<ItemStack> cuttingTools() {
        List<ItemStack> tools = new ArrayList<>();
        tools.add(new ItemStack(HotPotContent.KITCHEN_KNIFE));
        BuiltInRegistries.ITEM.getTag(CuttingBoardBlock.KNIVES_TAG).ifPresent(items -> items.stream()
            .map(net.minecraft.core.Holder::value).filter(item -> item != HotPotContent.KITCHEN_KNIFE)
            .sorted(Comparator.comparing(BuiltInRegistries.ITEM::getKey)).map(ItemStack::new).forEach(tools::add));
        return List.copyOf(tools);
    }

    public static List<ItemStack> cuttingCatalysts() {
        List<ItemStack> catalysts = new ArrayList<>();
        catalysts.add(new ItemStack(HotPotContent.CUTTING_BOARD_ITEM));
        catalysts.addAll(cuttingTools());
        return List.copyOf(catalysts);
    }

    public static List<ItemStack> poundingCatalysts() {
        return List.of(new ItemStack(HotPotContent.CUTTING_BOARD_ITEM), new ItemStack(HotPotContent.ROLLING_PIN));
    }

    public static List<StoneMillEntry> stoneMillRecipes(Level level) {
        if (level == null) return List.of();
        List<StoneMillEntry> entries = new ArrayList<>();
        for (StoneMillRecipe recipe : HotPotRecipes.all(level, StoneMillRecipe.TYPE)) {
            ItemStack[] items = recipe.ingredient().getItems();
            ItemStack fluid = recipe.requiresWater() ? new ItemStack(Items.WATER_BUCKET) : ItemStack.EMPTY;
            ItemStack cont = recipe.container().map(ItemStack::new).orElse(ItemStack.EMPTY);
            for (ItemStack item : items) {
                if (HotPotRecipes.stoneMill(level, item) != recipe) continue;
                var key = BuiltInRegistries.ITEM.getKey(item.getItem());
                ResourceLocation id = items.length == 1 ? recipe.getId() : new ResourceLocation(
                    recipe.getId().getNamespace(), recipe.getId().getPath() + "/" + key.getNamespace() + "/" + key.getPath());
                entries.add(new StoneMillEntry(id, item.copyWithCount(recipe.ingredientCount()), fluid.copy(), cont.copy(),
                    recipe.result(), recipe.effectiveTurns()));
            }
        }
        return List.copyOf(entries);
    }

    public static List<WoodenVatEntry> woodenVatRecipes(Level level) {
        if (level == null) return List.of();
        List<WoodenVatEntry> entries = new ArrayList<>();
        for (WoodenVatRecipe recipe : HotPotRecipes.all(level, WoodenVatRecipe.TYPE)) {
            ItemStack fluid = new ItemStack(HotPotContent.SOYMILK_BUCKET);
            ItemStack in = recipe.ingredient().map(ing -> {
                ItemStack[] arr = ing.getItems();
                return arr.length == 0 ? ItemStack.EMPTY : arr[0].copyWithCount(recipe.ingredientCount());
            }).orElse(ItemStack.EMPTY);
            ItemStack lid = recipe.needsLid() ? new ItemStack(HotPotContent.WOODEN_PRESS_LID) : ItemStack.EMPTY;
            entries.add(new WoodenVatEntry(recipe.getId(), fluid, in, lid, recipe.result(), recipe.mode(), recipe.effectiveTicks()));
        }
        return List.copyOf(entries);
    }

    public static List<ItemStack> stoneMillCatalysts() {
        return List.of(new ItemStack(HotPotContent.STONE_MILL_ITEM));
    }

    public static List<ItemStack> woodenVatCatalysts() {
        return List.of(new ItemStack(HotPotContent.WOODEN_VAT_ITEM), new ItemStack(HotPotContent.WOODEN_PRESS_LID));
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
        return Component.translatable("text.orients_hotpot_chronicles.recipe." + suffix, args);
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
