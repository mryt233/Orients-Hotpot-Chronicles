// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client.compat.rei;

// mryt233 改（2026-11-11）：限定类名改用 import，逻辑不变。
import net.minecraft.client.Minecraft;

import static cn.blockforge.generated.orientshotpotchronicles.compat.HotPotRecipeViewerData.*;

import cn.blockforge.generated.orientshotpotchronicles.compat.HotPotRecipeViewerData;
import cn.blockforge.generated.orientshotpotchronicles.compat.HotPotCompat;
import cn.blockforge.generated.orientshotpotchronicles.client.SauceStationScreen;
import me.shedaniel.rei.api.client.registry.screen.ScreenRegistry;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPot;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotContent;
import me.shedaniel.math.Point;
import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.gui.Renderer;
import me.shedaniel.rei.api.client.gui.widgets.Widget;
import me.shedaniel.rei.api.client.gui.widgets.Widgets;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry;
// mryt233 改（2026-11-22）：修正 DisplayCategory 包路径对齐 REI 12（.registry.display.DisplayCategory）。
import me.shedaniel.rei.api.client.registry.display.DisplayCategory;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.Display;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import me.shedaniel.rei.api.common.util.EntryStacks;
import me.shedaniel.rei.forge.REIPluginClient;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * REI 客户端插件：把火锅涮煮、砧板切配、擀面杖拍打三类玩法配方交给 REI 展示。
 * <p>
 * 配方内容同样来自核心层的 {@link HotPotRecipeViewerData}，展示内容和 JEI 那套完全对等；
 * 没装 REI 时这个类不会被实例化（Fabric 由 {@code rei_client} 入口点、NeoForge 由 {@code @REIPluginClient}
 * 注解扫描发现），模组照常运行、也不会因为缺少 REI 报错。
 * 作者：mryt233 */
@REIPluginClient
// mryt233 改（2026-11-11）：共享配方文字和颜色。
public final class HotPotReiClientPlugin implements REIClientPlugin {
    // mryt233 改（r146f）：已有配方插件同时登记动态原料表占用区。
    @Override
    public void registerScreens(ScreenRegistry registry) {
        if (!HotPotCompat.isModLoaded("roughlyenoughitems")) return;
        registry.exclusionZones().register(SauceStationScreen.class, screen -> cn.blockforge.orient.framework.pure.Java8.toList(screen.guideAreas().stream()
            .map(area -> new Rectangle(area.getX(), area.getY(), area.getWidth(), area.getHeight()))));
    }

    /** 火锅涮煮类别。 */
    public static final CategoryIdentifier<CookingDisplay> COOKING = CategoryIdentifier.of(HotPot.id("hotpot_cooking"));
    /** 砧板切配类别。 */
    public static final CategoryIdentifier<CuttingDisplay> CUTTING = CategoryIdentifier.of(HotPot.id("cutting_board"));
    /** 擀面杖拍打类别。 */
    public static final CategoryIdentifier<PoundingDisplay> POUNDING = CategoryIdentifier.of(HotPot.id("pounding"));
    /** 小石磨研磨类别（0.3.1 Phase 3.1）。 */
    public static final CategoryIdentifier<StoneMillDisplay> STONE_MILL = CategoryIdentifier.of(HotPot.id("stone_mill"));
    /** 开口大木桶压制与泡发类别（0.3.1 Phase 3.2）。 */
    public static final CategoryIdentifier<WoodenVatDisplay> WOODEN_VAT = CategoryIdentifier.of(HotPot.id("wooden_vat"));




    // ------------------------------------------------------------------ 注册

    @Override
    public void registerCategories(CategoryRegistry registry) {
        registry.add(new CookingCategory(), new CuttingCategory(), new PoundingCategory(),
            new StoneMillCategory(), new WoodenVatCategory());
        for (ItemStack catalyst : HotPotRecipeViewerData.cookingCatalysts()) {
            registry.addWorkstations(COOKING, EntryStacks.of(catalyst));
        }
        for (ItemStack catalyst : HotPotRecipeViewerData.cuttingCatalysts()) {
            registry.addWorkstations(CUTTING, EntryStacks.of(catalyst));
        }
        for (ItemStack catalyst : HotPotRecipeViewerData.poundingCatalysts()) {
            registry.addWorkstations(POUNDING, EntryStacks.of(catalyst));
        }
        for (ItemStack catalyst : HotPotRecipeViewerData.stoneMillCatalysts()) {
            registry.addWorkstations(STONE_MILL, EntryStacks.of(catalyst));
        }
        for (ItemStack catalyst : HotPotRecipeViewerData.woodenVatCatalysts()) {
            registry.addWorkstations(WOODEN_VAT, EntryStacks.of(catalyst));
        }
    }

    @Override
    public void registerDisplays(DisplayRegistry registry) {
        // mryt233 改（2026-11-11）：枚举当前客户端配方与配置，实际界面重建由查看器生命周期负责。
        net.minecraft.client.multiplayer.ClientLevel level = Minecraft.getInstance().level;
        for (HotPotRecipeViewerData.CookingEntry recipe : HotPotRecipeViewerData.cookingRecipes(level)) {
            registry.add(new CookingDisplay(recipe));
        }
        for (HotPotRecipeViewerData.CuttingEntry recipe : HotPotRecipeViewerData.cuttingRecipes(level)) {
            registry.add(new CuttingDisplay(recipe));
        }
        for (HotPotRecipeViewerData.PoundingEntry recipe : HotPotRecipeViewerData.poundingRecipes(level)) {
            registry.add(new PoundingDisplay(recipe));
        }
        for (HotPotRecipeViewerData.StoneMillEntry recipe : HotPotRecipeViewerData.stoneMillRecipes(level)) {
            registry.add(new StoneMillDisplay(recipe));
        }
        for (HotPotRecipeViewerData.WoodenVatEntry recipe : HotPotRecipeViewerData.woodenVatRecipes(level)) {
            registry.add(new WoodenVatDisplay(recipe));
        }
    }

    // ------------------------------------------------------------------ 火锅涮煮

    /** 火锅涮煮的展示数据。 */
    public static final class CookingDisplay implements Display {
        private final cn.blockforge.generated.orientshotpotchronicles.compat.HotPotRecipeViewerData.CookingEntry recipe;
        public CookingDisplay(cn.blockforge.generated.orientshotpotchronicles.compat.HotPotRecipeViewerData.CookingEntry recipe) {
            this.recipe = recipe;
        }
        public cn.blockforge.generated.orientshotpotchronicles.compat.HotPotRecipeViewerData.CookingEntry recipe() { return recipe; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            CookingDisplay value = (CookingDisplay) other;
            return true && java.util.Objects.equals(recipe, value.recipe);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(recipe);
            return hash;
        }
        @Override public String toString() { return "CookingDisplay[" + "recipe=" + recipe + "]"; }

        @Override
        public List<EntryIngredient> getInputEntries() {
            return cn.blockforge.orient.framework.pure.Java8.list(EntryIngredients.of(recipe.input()));
        }

        @Override
        public List<EntryIngredient> getOutputEntries() {
            List<EntryIngredient> outputs = new ArrayList<>(2);
            outputs.add(EntryIngredients.of(recipe.output()));
            if (!recipe.overcookOutput().isEmpty()) {
                outputs.add(EntryIngredients.of(recipe.overcookOutput()));
            }
            return outputs;
        }

        @Override
        public CategoryIdentifier<?> getCategoryIdentifier() {
            return COOKING;
        }
    }

    /** 火锅涮煮类别：左输入 → 箭头 → 熟食；整块冷豆腐额外展示久煮碎成的热豆腐块，并写明时间。 */
    private static final class CookingCategory implements DisplayCategory<CookingDisplay> {
        @Override
        public CategoryIdentifier<? extends CookingDisplay> getCategoryIdentifier() {
            return COOKING;
        }

        @Override
        public Component getTitle() {
            return recipeText("cooking");
        }

        @Override
        public Renderer getIcon() {
            return EntryStacks.of(new ItemStack(HotPotContent.IRON_HOT_POT_ITEM));
        }

        @Override
        public int getDisplayHeight() {
            return 66;
        }

        @Override
        public List<Widget> setupDisplay(CookingDisplay display, Rectangle bounds) {
            HotPotRecipeViewerData.CookingEntry recipe = display.recipe();
            List<Widget> widgets = new ArrayList<>();
            widgets.add(Widgets.createRecipeBase(bounds));
            widgets.add(Widgets.createSlot(new Point(bounds.getX() + 8, bounds.getY() + 20))
                .entries(EntryIngredients.of(recipe.input()))
                .markInput());
            widgets.add(Widgets.createArrow(new Point(bounds.getX() + 33, bounds.getY() + 21)));
            widgets.add(Widgets.createSlot(new Point(bounds.getX() + 61, bounds.getY() + 20))
                .entries(EntryIngredients.of(recipe.output()))
                .markOutput());
            Component time = cookingTime(recipe);
            widgets.add(Widgets.createLabel(new Point(bounds.getX() + 8, bounds.getY() + 5), time)
                .leftAligned().noShadow().color(TEXT, TEXT_DARK));
            if (!recipe.overcookOutput().isEmpty()) {
                // 「久煮」指煮熟之后再继续煮的时间：总刻数减去煮熟那一段
                    widgets.add(Widgets.createSlot(new Point(bounds.getX() + 91, bounds.getY() + 20))
                    .entries(EntryIngredients.of(recipe.overcookOutput()))
                    .markOutput());
                Component overcook = overcookHint(recipe);
                widgets.add(Widgets.createLabel(new Point(bounds.getX() + 8, bounds.getY() + 48), overcook)
                    .leftAligned().noShadow().color(WARN, WARN_DARK));
            }
            return widgets;
        }
    }

    // ------------------------------------------------------------------ 砧板切配

    /** 砧板切配的展示数据：输入食材 + 菜刀 → 产物。 */
    public static final class CuttingDisplay implements Display {
        private final cn.blockforge.generated.orientshotpotchronicles.compat.HotPotRecipeViewerData.CuttingEntry recipe;
        public CuttingDisplay(cn.blockforge.generated.orientshotpotchronicles.compat.HotPotRecipeViewerData.CuttingEntry recipe) {
            this.recipe = recipe;
        }
        public cn.blockforge.generated.orientshotpotchronicles.compat.HotPotRecipeViewerData.CuttingEntry recipe() { return recipe; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            CuttingDisplay value = (CuttingDisplay) other;
            return true && java.util.Objects.equals(recipe, value.recipe);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(recipe);
            return hash;
        }
        @Override public String toString() { return "CuttingDisplay[" + "recipe=" + recipe + "]"; }

        @Override
        public List<EntryIngredient> getInputEntries() {
            return cn.blockforge.orient.framework.pure.Java8.list(EntryIngredients.of(recipe.input()), EntryIngredients.ofItemStacks(HotPotRecipeViewerData.cuttingTools()));
        }

        @Override
        public List<EntryIngredient> getOutputEntries() {
            return cn.blockforge.orient.framework.pure.Java8.list(EntryIngredients.of(recipe.output()));
        }

        @Override
        public CategoryIdentifier<?> getCategoryIdentifier() {
            return CUTTING;
        }
    }

    /** 砧板切配类别：食材 + 菜刀 → 切好的产物，注明一刀切完还是分刀切。 */
    private static final class CuttingCategory implements DisplayCategory<CuttingDisplay> {
        @Override
        public CategoryIdentifier<? extends CuttingDisplay> getCategoryIdentifier() {
            return CUTTING;
        }

        @Override
        public Component getTitle() {
            return recipeText("cutting");
        }

        @Override
        public Renderer getIcon() {
            return EntryStacks.of(new ItemStack(HotPotContent.CUTTING_BOARD_ITEM));
        }

        @Override
        public List<Widget> setupDisplay(CuttingDisplay display, Rectangle bounds) {
            HotPotRecipeViewerData.CuttingEntry recipe = display.recipe();
            List<Widget> widgets = new ArrayList<>();
            widgets.add(Widgets.createRecipeBase(bounds));
            widgets.add(Widgets.createSlot(new Point(bounds.getX() + 8, bounds.getY() + 22))
                .entries(EntryIngredients.of(recipe.input()))
                .markInput());
            widgets.add(Widgets.createSlot(new Point(bounds.getX() + 32, bounds.getY() + 22))
                .entries(EntryIngredients.ofItemStacks(HotPotRecipeViewerData.cuttingTools()))
                .markInput());
            widgets.add(Widgets.createArrow(new Point(bounds.getX() + 57, bounds.getY() + 23)));
            widgets.add(Widgets.createSlot(new Point(bounds.getX() + 85, bounds.getY() + 22))
                .entries(EntryIngredients.of(recipe.output()))
                .markOutput());
            Component hint = cuttingHint(recipe);
            widgets.add(Widgets.createLabel(new Point(bounds.getX() + 8, bounds.getY() + 5), hint)
                .leftAligned().noShadow().color(HINT, HINT_DARK));
            return widgets;
        }
    }

    // ------------------------------------------------------------------ 擀面杖拍打

    /** 擀面杖拍打的展示数据：输入食材 → 成品；中间两下砧板上的样子只用于展示。 */
    public static final class PoundingDisplay implements Display {
        private final cn.blockforge.generated.orientshotpotchronicles.compat.HotPotRecipeViewerData.PoundingEntry recipe;
        public PoundingDisplay(cn.blockforge.generated.orientshotpotchronicles.compat.HotPotRecipeViewerData.PoundingEntry recipe) {
            this.recipe = recipe;
        }
        public cn.blockforge.generated.orientshotpotchronicles.compat.HotPotRecipeViewerData.PoundingEntry recipe() { return recipe; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            PoundingDisplay value = (PoundingDisplay) other;
            return true && java.util.Objects.equals(recipe, value.recipe);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(recipe);
            return hash;
        }
        @Override public String toString() { return "PoundingDisplay[" + "recipe=" + recipe + "]"; }

        @Override
        public List<EntryIngredient> getInputEntries() {
            return cn.blockforge.orient.framework.pure.Java8.list(EntryIngredients.of(recipe.input()), EntryIngredients.of(recipe.tool()));
        }

        @Override
        public List<EntryIngredient> getOutputEntries() {
            return cn.blockforge.orient.framework.pure.Java8.list(EntryIngredients.of(recipe.output()));
        }

        @Override
        public CategoryIdentifier<?> getCategoryIdentifier() {
            return POUNDING;
        }
    }

    /** 擀面杖拍打类别：食材 → 第 1 下 → 第 2 下 → 成品，并标注拍打次数。 */
    private static final class PoundingCategory implements DisplayCategory<PoundingDisplay> {
        @Override
        public CategoryIdentifier<? extends PoundingDisplay> getCategoryIdentifier() {
            return POUNDING;
        }

        @Override
        public Component getTitle() {
            return recipeText("pounding");
        }

        @Override
        public Renderer getIcon() {
            return EntryStacks.of(new ItemStack(HotPotContent.ROLLING_PIN));
        }

        @Override
        public int getDisplayHeight() {
            return 66;
        }

        @Override
        public List<Widget> setupDisplay(PoundingDisplay display, Rectangle bounds) {
            HotPotRecipeViewerData.PoundingEntry recipe = display.recipe();
            List<Widget> widgets = new ArrayList<>();
            widgets.add(Widgets.createRecipeBase(bounds));
            widgets.add(Widgets.createSlot(new Point(bounds.getX() + 8, bounds.getY() + 20))
                .entries(EntryIngredients.of(recipe.input()))
                .markInput());
            // 中间两个阶段只是「砧板上现在长什么样」，所以不加输入 / 输出标记
            widgets.add(Widgets.createSlot(new Point(bounds.getX() + 32, bounds.getY() + 20))
                .entries(EntryIngredients.of(recipe.stage1Display()))
                .disableBackground());
            widgets.add(Widgets.createSlot(new Point(bounds.getX() + 56, bounds.getY() + 20))
                .entries(EntryIngredients.of(recipe.stage2Display()))
                .disableBackground());
            widgets.add(Widgets.createArrow(new Point(bounds.getX() + 79, bounds.getY() + 21)));
            widgets.add(Widgets.createSlot(new Point(bounds.getX() + 101, bounds.getY() + 20))
                .entries(EntryIngredients.of(recipe.output()))
                .markOutput());
            widgets.add(Widgets.createSlot(new Point(bounds.getX() + 8, bounds.getY() + 44))
                .entries(EntryIngredients.of(recipe.tool()))
                .markInput());
            Component hits = poundingHint(recipe);
            widgets.add(Widgets.createLabel(new Point(bounds.getX() + 32, bounds.getY() + 48), hits)
                .leftAligned().noShadow().color(HINT, HINT_DARK));
            return widgets;
        }
    }

    public static final class StoneMillDisplay implements Display {
        private final cn.blockforge.generated.orientshotpotchronicles.compat.HotPotRecipeViewerData.StoneMillEntry recipe;
        public StoneMillDisplay(cn.blockforge.generated.orientshotpotchronicles.compat.HotPotRecipeViewerData.StoneMillEntry recipe) {
            this.recipe = recipe;
        }
        public cn.blockforge.generated.orientshotpotchronicles.compat.HotPotRecipeViewerData.StoneMillEntry recipe() { return recipe; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            StoneMillDisplay value = (StoneMillDisplay) other;
            return true && java.util.Objects.equals(recipe, value.recipe);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(recipe);
            return hash;
        }
        @Override public String toString() { return "StoneMillDisplay[" + "recipe=" + recipe + "]"; }

        @Override
        public List<EntryIngredient> getInputEntries() {
            List<EntryIngredient> list = new ArrayList<>();
            list.add(EntryIngredients.of(recipe.input()));
            if (!recipe.fluidHint().isEmpty()) list.add(EntryIngredients.of(recipe.fluidHint()));
            if (!recipe.containerHint().isEmpty()) list.add(EntryIngredients.of(recipe.containerHint()));
            return list;
        }
        @Override public List<EntryIngredient> getOutputEntries() { return cn.blockforge.orient.framework.pure.Java8.list(EntryIngredients.of(recipe.output())); }
        @Override public CategoryIdentifier<?> getCategoryIdentifier() { return STONE_MILL; }
    }

    private static final class StoneMillCategory implements DisplayCategory<StoneMillDisplay> {
        @Override public CategoryIdentifier<? extends StoneMillDisplay> getCategoryIdentifier() { return STONE_MILL; }
        @Override public Component getTitle() { return recipeText("stone_mill"); }
        @Override public Renderer getIcon() { return EntryStacks.of(new ItemStack(HotPotContent.STONE_MILL_ITEM)); }

        @Override
        public List<Widget> setupDisplay(StoneMillDisplay display, Rectangle bounds) {
            HotPotRecipeViewerData.StoneMillEntry recipe = display.recipe();
            List<Widget> widgets = new ArrayList<>();
            widgets.add(Widgets.createRecipeBase(bounds));
            widgets.add(Widgets.createSlot(new Point(bounds.getX() + 8, bounds.getY() + 22))
                .entries(EntryIngredients.of(recipe.input())).markInput());
            if (!recipe.fluidHint().isEmpty()) {
                widgets.add(Widgets.createSlot(new Point(bounds.getX() + 30, bounds.getY() + 22))
                    .entries(EntryIngredients.of(recipe.fluidHint())).markInput());
            }
            if (!recipe.containerHint().isEmpty()) {
                widgets.add(Widgets.createSlot(new Point(bounds.getX() + 52, bounds.getY() + 22))
                    .entries(EntryIngredients.of(recipe.containerHint())).markInput());
            }
            widgets.add(Widgets.createArrow(new Point(bounds.getX() + 76, bounds.getY() + 23)));
            widgets.add(Widgets.createSlot(new Point(bounds.getX() + 104, bounds.getY() + 22))
                .entries(EntryIngredients.of(recipe.output())).markOutput());
            widgets.add(Widgets.createLabel(new Point(bounds.getX() + 8, bounds.getY() + 5), stoneMillHint(recipe))
                .leftAligned().noShadow().color(HINT, HINT_DARK));
            return widgets;
        }
    }

    public static final class WoodenVatDisplay implements Display {
        private final cn.blockforge.generated.orientshotpotchronicles.compat.HotPotRecipeViewerData.WoodenVatEntry recipe;
        public WoodenVatDisplay(cn.blockforge.generated.orientshotpotchronicles.compat.HotPotRecipeViewerData.WoodenVatEntry recipe) {
            this.recipe = recipe;
        }
        public cn.blockforge.generated.orientshotpotchronicles.compat.HotPotRecipeViewerData.WoodenVatEntry recipe() { return recipe; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            WoodenVatDisplay value = (WoodenVatDisplay) other;
            return true && java.util.Objects.equals(recipe, value.recipe);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(recipe);
            return hash;
        }
        @Override public String toString() { return "WoodenVatDisplay[" + "recipe=" + recipe + "]"; }

        @Override
        public List<EntryIngredient> getInputEntries() {
            List<EntryIngredient> list = new ArrayList<>();
            list.add(EntryIngredients.of(recipe.fluidInput()));
            if (!recipe.input().isEmpty()) list.add(EntryIngredients.of(recipe.input()));
            if (!recipe.lidHint().isEmpty()) list.add(EntryIngredients.of(recipe.lidHint()));
            return list;
        }
        @Override public List<EntryIngredient> getOutputEntries() { return cn.blockforge.orient.framework.pure.Java8.list(EntryIngredients.of(recipe.output())); }
        @Override public CategoryIdentifier<?> getCategoryIdentifier() { return WOODEN_VAT; }
    }

    private static final class WoodenVatCategory implements DisplayCategory<WoodenVatDisplay> {
        @Override public CategoryIdentifier<? extends WoodenVatDisplay> getCategoryIdentifier() { return WOODEN_VAT; }
        @Override public Component getTitle() { return recipeText("wooden_vat"); }
        @Override public Renderer getIcon() { return EntryStacks.of(new ItemStack(HotPotContent.WOODEN_VAT_ITEM)); }

        @Override
        public List<Widget> setupDisplay(WoodenVatDisplay display, Rectangle bounds) {
            HotPotRecipeViewerData.WoodenVatEntry recipe = display.recipe();
            List<Widget> widgets = new ArrayList<>();
            widgets.add(Widgets.createRecipeBase(bounds));
            widgets.add(Widgets.createSlot(new Point(bounds.getX() + 8, bounds.getY() + 22))
                .entries(EntryIngredients.of(recipe.fluidInput())).markInput());
            if (!recipe.input().isEmpty()) {
                widgets.add(Widgets.createSlot(new Point(bounds.getX() + 30, bounds.getY() + 22))
                    .entries(EntryIngredients.of(recipe.input())).markInput());
            }
            if (!recipe.lidHint().isEmpty()) {
                widgets.add(Widgets.createSlot(new Point(bounds.getX() + 52, bounds.getY() + 22))
                    .entries(EntryIngredients.of(recipe.lidHint())).markInput());
            }
            widgets.add(Widgets.createArrow(new Point(bounds.getX() + 76, bounds.getY() + 23)));
            widgets.add(Widgets.createSlot(new Point(bounds.getX() + 104, bounds.getY() + 22))
                .entries(EntryIngredients.of(recipe.output())).markOutput());
            widgets.add(Widgets.createLabel(new Point(bounds.getX() + 8, bounds.getY() + 5), woodenVatHint(recipe))
                .leftAligned().noShadow().color(HINT, HINT_DARK));
            return widgets;
        }
    }
}
