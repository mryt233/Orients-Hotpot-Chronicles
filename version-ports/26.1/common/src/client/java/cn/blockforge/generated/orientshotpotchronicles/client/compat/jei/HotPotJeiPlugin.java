// mryt233 改：0.4.3-beta 适配 26.1。
// mryt233 改：26.1.2 正式接口描述符。
package cn.blockforge.generated.orientshotpotchronicles.client.compat.jei;

// mryt233 改（2026-11-11）：限定类名改用 import，逻辑不变。
import java.util.List;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.core.registries.BuiltInRegistries;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.CuttingBoardBlock;

import static cn.blockforge.generated.orientshotpotchronicles.compat.HotPotRecipeViewerData.*;

import cn.blockforge.generated.orientshotpotchronicles.compat.HotPotRecipeViewerData;
import cn.blockforge.generated.orientshotpotchronicles.compat.HotPotCompat;
import cn.blockforge.generated.orientshotpotchronicles.client.SauceStationScreen;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPot;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotContent;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;


/**
 * JEI 插件：把火锅涮煮、砧板切配、擀面杖拍打三类玩法配方交给 JEI 展示。
 * <p>
 * 配方内容来自核心层的 {@link HotPotRecipeViewerData}，本类只负责界面排版，因此 JEI 与 REI 两边展示的内容一致；
 * 没装 JEI 时这个类不会被实例化（Fabric 由 {@code jei_mod_plugin} 入口点、NeoForge 由 {@code @JeiPlugin} 注解扫描发现），
 * 模组照常运行、也不会因为缺少 JEI 报错。
 * 作者：mryt233 */
@JeiPlugin
// mryt233 改（2026-11-11）：共享配方文字和颜色。
public final class HotPotJeiPlugin implements IModPlugin {
    /** 火锅涮煮分类。 */
    public static final RecipeType<HotPotRecipeViewerData.CookingEntry> COOKING =
        RecipeType.create(HotPot.MOD_ID, "hotpot_cooking", HotPotRecipeViewerData.CookingEntry.class);
    /** 砧板切配分类。 */
    public static final RecipeType<HotPotRecipeViewerData.CuttingEntry> CUTTING =
        RecipeType.create(HotPot.MOD_ID, "cutting_board", HotPotRecipeViewerData.CuttingEntry.class);
    /** 擀面杖拍打分类。 */
    public static final RecipeType<HotPotRecipeViewerData.PoundingEntry> POUNDING =
        RecipeType.create(HotPot.MOD_ID, "pounding", HotPotRecipeViewerData.PoundingEntry.class);
    /** 小石磨研磨分类（0.3.1 Phase 3.1）。 */
    public static final RecipeType<HotPotRecipeViewerData.StoneMillEntry> STONE_MILL =
        RecipeType.create(HotPot.MOD_ID, "stone_mill", HotPotRecipeViewerData.StoneMillEntry.class);
    /** 开口大木桶的豆腐压制分类（mryt233 改）。 */
    public static final RecipeType<HotPotRecipeViewerData.WoodenVatEntry> WOODEN_VAT =
        RecipeType.create(HotPot.MOD_ID, "wooden_vat", HotPotRecipeViewerData.WoodenVatEntry.class);

    @Override
    public Identifier getPluginUid() {
        return HotPot.id("jei_plugin");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(
            new CookingCategory(guiHelper),
            new CuttingCategory(guiHelper),
            new PoundingCategory(guiHelper),
            new StoneMillCategory(guiHelper),
            new WoodenVatCategory(guiHelper));
    }

    private boolean initialRecipesDeferred;

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        var level = Minecraft.getInstance().level;
        initialRecipesDeferred = !hasSynchronizedRecipes(level);
        if (!initialRecipesDeferred) recipeEntries(level).forEach(entry -> entry.register(registration));
    }

    @Override
    public void onRuntimeAvailable(mezz.jei.api.runtime.IJeiRuntime runtime) {
        if (!initialRecipesDeferred) return;
        // mryt233 改：26.1 的部分启动顺序先到达查看器，真实配方由本模组配置通道随后送达。
        // 只补空的首次登记，不在每次查询或重新打开页面时重复加入同一批。
        cn.blockforge.generated.orientshotpotchronicles.client.HotPotClientContent.deferInitialViewerRegistration(() -> {
            var level = Minecraft.getInstance().level;
            if (!hasSynchronizedRecipes(level)) return false;
            var manager = runtime.getRecipeManager();
            recipeEntries(level).forEach(entry -> entry.register(manager));
            initialRecipesDeferred = false;
            return true;
        });
    }

    @Override
    public void onRuntimeUnavailable() {
        initialRecipesDeferred = false;
        cn.blockforge.generated.orientshotpotchronicles.client.HotPotClientContent.deferInitialViewerRegistration(null);
    }

    private static boolean hasSynchronizedRecipes(net.minecraft.world.level.Level level) {
        return level != null && !cn.blockforge.generated.orientshotpotchronicles.hotpot.RecipeSync.recipes(level).isEmpty();
    }

    private record RecipeBatch<T>(IRecipeType<T> type, List<T> rows) {
        void register(IRecipeRegistration registration) { registration.addRecipes(type, rows); }
        void register(mezz.jei.api.recipe.IRecipeManager manager) { manager.addRecipes(type, rows); }
    }

    private static List<RecipeBatch<?>> recipeEntries(net.minecraft.world.level.Level level) {
        return List.of(new RecipeBatch<>(COOKING, cookingRecipes(level)),
            new RecipeBatch<>(CUTTING, cuttingRecipes(level)), new RecipeBatch<>(POUNDING, poundingRecipes(level)),
            new RecipeBatch<>(STONE_MILL, stoneMillRecipes(level)), new RecipeBatch<>(WOODEN_VAT, woodenVatRecipes(level)));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        for (ItemStack catalyst : HotPotRecipeViewerData.cookingCatalysts()) {
            registration.addRecipeCatalyst(catalyst, COOKING);
        }
        for (ItemStack catalyst : HotPotRecipeViewerData.cuttingCatalysts()) {
            registration.addRecipeCatalyst(catalyst, CUTTING);
        }
        for (ItemStack catalyst : HotPotRecipeViewerData.poundingCatalysts()) {
            registration.addRecipeCatalyst(catalyst, POUNDING);
        }
        for (ItemStack catalyst : HotPotRecipeViewerData.stoneMillCatalysts()) {
            registration.addRecipeCatalyst(catalyst, STONE_MILL);
        }
        for (ItemStack catalyst : HotPotRecipeViewerData.woodenVatCatalysts()) {
            registration.addRecipeCatalyst(catalyst, WOODEN_VAT);
        }
    }

    // mryt233 改（r146f）：实时读取面板边界，关闭原料表后返回空区域。
    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        if (!HotPotCompat.isModLoaded("jei")) return;
        registration.addGuiContainerHandler(SauceStationScreen.class, new IGuiContainerHandler<SauceStationScreen>() {
            @Override
            public List<Rect2i> getGuiExtraAreas(SauceStationScreen screen) {
                return screen.guideAreas();
            }
        });
    }

    /** 在配方区域里画一行文字；超出可用宽度时按宽度截断，避免串到相邻槽位。 */
    private static void drawLine(GuiGraphicsExtractor guiGraphics, Component text, int x, int y, int color, int maxWidth) {
        var font = Minecraft.getInstance().font;
        String line = maxWidth > 0 ? font.substrByWidth(text, maxWidth).getString() : text.getString();
        guiGraphics.text(font, line, x, y, color, false);
    }

    // mryt233 改：旧版 JEI 绘制时必调 getBackground，新版直接读取宽高。两者共用同一块透明底板。
    private abstract static class HotPotCategory<T> implements IRecipeCategory<T> {
        private final IDrawable background;
        private final IDrawable icon;

        HotPotCategory(IGuiHelper guiHelper, ItemStack icon, int height) {
            this.background = guiHelper.createBlankDrawable(150, height);
            this.icon = guiHelper.createDrawableItemStack(icon);
        }

        @Override public final IDrawable getBackground() { return background; }
        @Override public final int getWidth() { return background.getWidth(); }
        @Override public final int getHeight() { return background.getHeight(); }
        @Override public final IDrawable getIcon() { return icon; }
    }

    // ------------------------------------------------------------------ 火锅涮煮

    /** 火锅涮煮分类：生食材 →（煮 N 秒）熟食；整块冷豆腐还会提示久煮碎成热豆腐块。 */
    private static final class CookingCategory extends HotPotCategory<HotPotRecipeViewerData.CookingEntry> {
        private CookingCategory(IGuiHelper guiHelper) {
            super(guiHelper, new ItemStack(HotPotContent.COPPER_HOT_POT_ITEM), 54);
        }

        @Override
        public IRecipeType<HotPotRecipeViewerData.CookingEntry> getRecipeType() {
            return COOKING;
        }

        @Override
        public Component getTitle() {
            return recipeText("cooking");
        }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, HotPotRecipeViewerData.CookingEntry recipe, IFocusGroup focuses) {
            builder.addSlot(RecipeIngredientRole.INPUT, 8, 18).addItemStack(recipe.input());
            builder.addSlot(RecipeIngredientRole.OUTPUT, 66, 18).addItemStack(recipe.output());
            if (!recipe.overcookOutput().isEmpty()) {
                builder.addSlot(RecipeIngredientRole.OUTPUT, 116, 18).addItemStack(recipe.overcookOutput());
            }
        }

        @Override
        public void draw(HotPotRecipeViewerData.CookingEntry recipe, IRecipeSlotsView recipeSlotsView,
                         GuiGraphicsExtractor guiGraphics, double mouseX, double mouseY) {
            Component time = cookingTime(recipe);
            drawLine(guiGraphics, time, 8, 4, TEXT, 134);
            if (!recipe.overcookOutput().isEmpty()) {
                // 「久煮」指煮熟之后再继续煮的时间：总刻数减去煮熟那一段
                Component overcook = overcookHint(recipe);
                drawLine(guiGraphics, overcook, 8, 40, WARN, 134);
            }
        }
    }

    // ------------------------------------------------------------------ 砧板切配

    /** 砧板切配分类：食材 + 菜刀 → 切好的产物，并注明一刀切完还是分刀切。 */
    private static final class CuttingCategory extends HotPotCategory<HotPotRecipeViewerData.CuttingEntry> {
        private CuttingCategory(IGuiHelper guiHelper) {
            super(guiHelper, new ItemStack(HotPotContent.CUTTING_BOARD_ITEM), 54);
        }

        @Override
        public IRecipeType<HotPotRecipeViewerData.CuttingEntry> getRecipeType() {
            return CUTTING;
        }

        @Override
        public Component getTitle() {
            return recipeText("cutting");
        }

        // mryt233 改：六刀候选的完整提示约占 197 像素。预留右侧空间，避免窄屏时提示向左翻到成品上。
        private static boolean compactTools() {
            return Minecraft.getInstance().getWindow().getGuiScaledWidth() < 540
                && BuiltInRegistries.ITEM.get(CuttingBoardBlock.KNIVES_TAG)
                    .map(knives -> knives.size() > 1).orElse(false);
        }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, HotPotRecipeViewerData.CuttingEntry recipe, IFocusGroup focuses) {
            boolean compact = compactTools();
            int y = compact ? 32 : 20;
            builder.addSlot(RecipeIngredientRole.INPUT, 8, y).addItemStack(recipe.input());
            builder.addSlot(RecipeIngredientRole.OUTPUT, compact ? 34 : 66, y).addItemStack(recipe.output());
            builder.addSlot(RecipeIngredientRole.CRAFTING_STATION, compact ? 60 : 116, y).addItemStacks(HotPotRecipeViewerData.cuttingTools());
        }

        @Override
        public void draw(HotPotRecipeViewerData.CuttingEntry recipe, IRecipeSlotsView recipeSlotsView,
                         GuiGraphicsExtractor guiGraphics, double mouseX, double mouseY) {
            Component hint = cuttingHint(recipe);
            if (!compactTools()) {
                drawLine(guiGraphics, hint, 8, 4, HINT, 134);
                return;
            }
            // 说明也留在刀具左边，防止上行的长提示压住下一行文字。
            var font = Minecraft.getInstance().font;
            var lines = font.split(hint, 60);
            for (int i = 0; i < Math.min(3, lines.size()); i++) {
                guiGraphics.text(font, lines.get(i), 8, 2 + i * 10, HINT, false);
            }
        }
    }

    // ------------------------------------------------------------------ 擀面杖拍打

    /** 擀面杖拍打分类：食材 → 第 1 下 → 第 2 下 → 成品，标注拍打次数。 */
    private static final class PoundingCategory extends HotPotCategory<HotPotRecipeViewerData.PoundingEntry> {
        private PoundingCategory(IGuiHelper guiHelper) {
            super(guiHelper, new ItemStack(HotPotContent.ROLLING_PIN), 64);
        }

        @Override
        public IRecipeType<HotPotRecipeViewerData.PoundingEntry> getRecipeType() {
            return POUNDING;
        }

        @Override
        public Component getTitle() {
            return recipeText("pounding");
        }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, HotPotRecipeViewerData.PoundingEntry recipe, IFocusGroup focuses) {
            builder.addSlot(RecipeIngredientRole.INPUT, 8, 20).addItemStack(recipe.input());
            // 中间两个阶段只用来展示「砧板上现在是什么样」，不能当材料用
            builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 40, 20).addItemStack(recipe.stage1Display());
            builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 72, 20).addItemStack(recipe.stage2Display());
            builder.addSlot(RecipeIngredientRole.OUTPUT, 112, 20).addItemStack(recipe.output());
            builder.addSlot(RecipeIngredientRole.CRAFTING_STATION, 8, 44).addItemStack(recipe.tool());
        }

        @Override
        public void draw(HotPotRecipeViewerData.PoundingEntry recipe, IRecipeSlotsView recipeSlotsView,
                         GuiGraphicsExtractor guiGraphics, double mouseX, double mouseY) {
            Component hits = poundingHint(recipe);
            drawLine(guiGraphics, hits, 8, 4, HINT, 134);
        }
    }

    private static final class StoneMillCategory extends HotPotCategory<HotPotRecipeViewerData.StoneMillEntry> {
        private StoneMillCategory(IGuiHelper guiHelper) {
            super(guiHelper, new ItemStack(HotPotContent.STONE_MILL_ITEM), 50);
        }

        @Override public IRecipeType<HotPotRecipeViewerData.StoneMillEntry> getRecipeType() { return STONE_MILL; }
        @Override public Component getTitle() { return recipeText("stone_mill"); }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, HotPotRecipeViewerData.StoneMillEntry recipe, IFocusGroup focuses) {
            builder.addSlot(RecipeIngredientRole.INPUT, 8, 20).addItemStack(recipe.input());
            if (!recipe.fluidHint().isEmpty()) {
                builder.addSlot(RecipeIngredientRole.INPUT, 34, 20).addItemStack(recipe.fluidHint());
            }
            if (!recipe.containerHint().isEmpty()) {
                builder.addSlot(RecipeIngredientRole.CRAFTING_STATION, 68, 20).addItemStack(recipe.containerHint());
            }
            builder.addSlot(RecipeIngredientRole.OUTPUT, 118, 20).addItemStack(recipe.output());
        }

        @Override
        public void draw(HotPotRecipeViewerData.StoneMillEntry recipe, IRecipeSlotsView recipeSlotsView,
                         GuiGraphicsExtractor guiGraphics, double mouseX, double mouseY) {
            drawLine(guiGraphics, stoneMillHint(recipe), 8, 4, HINT, 134);
        }
    }

    private static final class WoodenVatCategory extends HotPotCategory<HotPotRecipeViewerData.WoodenVatEntry> {
        private WoodenVatCategory(IGuiHelper guiHelper) {
            super(guiHelper, new ItemStack(HotPotContent.WOODEN_VAT_ITEM), 50);
        }

        @Override public IRecipeType<HotPotRecipeViewerData.WoodenVatEntry> getRecipeType() { return WOODEN_VAT; }
        @Override public Component getTitle() { return recipeText("wooden_vat"); }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, HotPotRecipeViewerData.WoodenVatEntry recipe, IFocusGroup focuses) {
            builder.addSlot(RecipeIngredientRole.INPUT, 8, 20).addItemStack(recipe.fluidInput());
            if (!recipe.input().isEmpty()) {
                builder.addSlot(RecipeIngredientRole.INPUT, 34, 20).addItemStack(recipe.input());
            }
            if (!recipe.lidHint().isEmpty()) {
                builder.addSlot(RecipeIngredientRole.CRAFTING_STATION, 68, 20).addItemStack(recipe.lidHint());
            }
            builder.addSlot(RecipeIngredientRole.OUTPUT, 118, 20).addItemStack(recipe.output());
        }

        @Override
        public void draw(HotPotRecipeViewerData.WoodenVatEntry recipe, IRecipeSlotsView recipeSlotsView,
                         GuiGraphicsExtractor guiGraphics, double mouseX, double mouseY) {
            drawLine(guiGraphics, woodenVatHint(recipe), 8, 4, HINT, 134);
        }
    }
}
