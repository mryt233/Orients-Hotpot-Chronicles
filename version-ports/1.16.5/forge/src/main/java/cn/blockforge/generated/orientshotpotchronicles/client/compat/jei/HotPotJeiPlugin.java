// mryt233 改：0.4.3-beta 适配 1.16.5。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client.compat.jei;

import cn.blockforge.generated.orientshotpotchronicles.client.SauceStationScreen;
import cn.blockforge.generated.orientshotpotchronicles.compat.HotPotRecipeViewerData;
import cn.blockforge.generated.orientshotpotchronicles.compat.HotPotRecipeViewerData.*;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPot;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotContent;
import cn.blockforge.orient.framework.client.LegacyGui;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.IRecipeLayout;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.gui.ingredient.IGuiItemStackGroup;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import static cn.blockforge.generated.orientshotpotchronicles.compat.HotPotRecipeViewerData.*;

/** Forge 36 的正式 JEI 7 插件。分类注册在查看器的原生世界/配方同步生命周期中运行。 */
@JeiPlugin
public final class HotPotJeiPlugin implements IModPlugin {
    public static final ResourceLocation COOKING = HotPot.id("hotpot_cooking");
    private static final ResourceLocation CUTTING = HotPot.id("cutting_board");
    private static final ResourceLocation POUNDING = HotPot.id("pounding");
    private static final ResourceLocation STONE_MILL = HotPot.id("stone_mill");
    private static final ResourceLocation WOODEN_VAT = HotPot.id("wooden_vat");

    @Override public ResourceLocation getPluginUid() { return HotPot.id("jei_plugin"); }

    @Override public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper gui = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(new CookingCategory(gui),
            new Category<CuttingEntry>(gui, CUTTING, "cutting", CuttingEntry.class, HotPotContent.CUTTING_BOARD_ITEM, 54) {
                @Override void slots(CuttingEntry r, List<Slot> slots) {
                    boolean compact = compactTools();
                    int y = compact ? 32 : 20;
                    slot(slots, true, 8, y, r.input());
                    slot(slots, false, compact ? 34 : 66, y, r.output());
                    slots.add(new Slot(true, compact ? 60 : 116, y, cuttingTools()));
                }
                @Override public void draw(CuttingEntry r, PoseStack pose, double mx, double my) {
                    Component hint = cuttingHint(r);
                    if (!compactTools()) {
                        line(pose, hint, 4, HINT);
                        return;
                    }
                    // mryt233 改：窄屏多刀最多三行，留出下方槽位。
                    Font font = Minecraft.getInstance().font;
                    List<net.minecraft.util.FormattedCharSequence> lines = font.split(hint, 60);
                    LegacyGui gui = new LegacyGui(pose);
                    for (int i = 0; i < Math.min(3, lines.size()); i++) {
                        gui.drawString(font, lines.get(i), 8, 2 + i * 10, HINT, false);
                    }
                }
            },
            new Category<PoundingEntry>(gui, POUNDING, "pounding", PoundingEntry.class, HotPotContent.ROLLING_PIN, 64) {
                @Override void slots(PoundingEntry r, List<Slot> slots) {
                    slot(slots, true, 8, 20, r.input());
                    slot(slots, false, 112, 20, r.output());
                    slot(slots, true, 8, 44, r.tool());
                }
                @Override public void draw(PoundingEntry r, PoseStack pose, double mx, double my) {
                    line(pose, poundingHint(r), 4, HINT);
                    // 中间阶段只绘图，不进入 JEI 7 原料/产物索引。
                    LegacyGui gui = new LegacyGui(pose);
                    if (!r.stage1Display().isEmpty()) gui.renderItem(r.stage1Display(), 41, 21);
                    if (!r.stage2Display().isEmpty()) gui.renderItem(r.stage2Display(), 73, 21);
                }
            },
            new Category<StoneMillEntry>(gui, STONE_MILL, "stone_mill", StoneMillEntry.class, HotPotContent.STONE_MILL_ITEM, 50) {
                @Override void slots(StoneMillEntry r, List<Slot> slots) {
                    slot(slots, true, 8, 20, r.input());
                    slot(slots, true, 34, 20, r.fluidHint());
                    slot(slots, true, 68, 20, r.containerHint());
                    slot(slots, false, 118, 20, r.output());
                }
                @Override public void draw(StoneMillEntry r, PoseStack pose, double mx, double my) {
                    line(pose, stoneMillHint(r), 4, HINT);
                }
            },
            new Category<WoodenVatEntry>(gui, WOODEN_VAT, "wooden_vat", WoodenVatEntry.class, HotPotContent.WOODEN_VAT_ITEM, 50) {
                @Override void slots(WoodenVatEntry r, List<Slot> slots) {
                    slot(slots, true, 8, 20, r.fluidInput());
                    slot(slots, true, 34, 20, r.input());
                    slot(slots, true, 68, 20, r.lidHint());
                    slot(slots, false, 118, 20, r.output());
                }
                @Override public void draw(WoodenVatEntry r, PoseStack pose, double mx, double my) {
                    line(pose, woodenVatHint(r), 4, HINT);
                }
            });
    }

    @Override public void registerRecipes(IRecipeRegistration registration) {
        Level level = Minecraft.getInstance().level;
        if (level == null) return;
        registration.addRecipes(HotPotRecipeViewerData.cookingRecipes(level), COOKING);
        registration.addRecipes(HotPotRecipeViewerData.cuttingRecipes(level), CUTTING);
        registration.addRecipes(HotPotRecipeViewerData.poundingRecipes(level), POUNDING);
        registration.addRecipes(HotPotRecipeViewerData.stoneMillRecipes(level), STONE_MILL);
        registration.addRecipes(HotPotRecipeViewerData.woodenVatRecipes(level), WOODEN_VAT);
    }

    @Override public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        addCatalysts(registration, COOKING, cookingCatalysts());
        addCatalysts(registration, CUTTING, cuttingCatalysts());
        addCatalysts(registration, POUNDING, poundingCatalysts());
        addCatalysts(registration, STONE_MILL, stoneMillCatalysts());
        addCatalysts(registration, WOODEN_VAT, woodenVatCatalysts());
    }

    private static void addCatalysts(IRecipeCatalystRegistration registration, ResourceLocation id, List<ItemStack> stacks) {
        for (ItemStack stack : stacks) registration.addRecipeCatalyst(stack, id);
    }

    @Override public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGuiContainerHandler(SauceStationScreen.class, new IGuiContainerHandler<SauceStationScreen>() {
            @Override public List<Rect2i> getGuiExtraAreas(SauceStationScreen screen) { return screen.guideAreas(); }
        });
    }

    private static final class CookingCategory extends Category<CookingEntry> {
        CookingCategory(IGuiHelper gui) {
            super(gui, COOKING, "cooking", CookingEntry.class, HotPotContent.IRON_HOT_POT_ITEM, 54);
        }
        @Override void slots(CookingEntry r, List<Slot> slots) {
            slot(slots, true, 8, 18, r.input());
            slot(slots, false, 66, 18, r.output());
            slot(slots, false, 116, 18, r.overcookOutput());
        }
        @Override public void draw(CookingEntry r, PoseStack pose, double mx, double my) {
            line(pose, cookingTime(r), 4, TEXT);
            if (!r.overcookOutput().isEmpty()) line(pose, overcookHint(r), 40, WARN);
        }
    }

    private abstract static class Category<T> implements IRecipeCategory<T> {
        private final ResourceLocation id;
        private final Class<T> type;
        private final String key;
        private final IDrawable background, icon;

        Category(IGuiHelper gui, ResourceLocation id, String key, Class<T> type, Item item, int height) {
            this.id=id; this.key=key; this.type=type;
            background=gui.createBlankDrawable(150, height);
            icon=gui.createDrawableIngredient(new ItemStack(item));
        }
        @Override public ResourceLocation getUid() { return id; }
        @Override public Class<? extends T> getRecipeClass() { return type; }
        @Override public String getTitle() { return recipeText(key).getString(); }
        @Override public Component getTitleAsTextComponent() { return recipeText(key); }
        @Override public IDrawable getBackground() { return background; }
        @Override public IDrawable getIcon() { return icon; }
        abstract void slots(T recipe, List<Slot> slots);

        @Override public void setIngredients(T recipe, IIngredients ing) {
            List<Slot> slots = new ArrayList<>();
            slots(recipe, slots);
            List<List<ItemStack>> inputs = new ArrayList<>(), outputs = new ArrayList<>();
            for (Slot slot : slots) (slot.input ? inputs : outputs).add(slot.items);
            ing.setInputLists(VanillaTypes.ITEM, inputs);
            ing.setOutputLists(VanillaTypes.ITEM, outputs);
        }
        @Override public void setRecipe(IRecipeLayout layout, T recipe, IIngredients ing) {
            List<Slot> slots = new ArrayList<>();
            slots(recipe, slots);
            IGuiItemStackGroup group = layout.getItemStacks();
            for (int i=0;i<slots.size();i++) {
                Slot slot=slots.get(i);
                group.init(i, slot.input, slot.x, slot.y);
                group.set(i, slot.items);
            }
        }
    }

    private static final class Slot {
        final boolean input;
        final int x, y;
        final List<ItemStack> items;
        Slot(boolean input, int x, int y, List<ItemStack> items) {
            this.input=input; this.x=x; this.y=y; this.items=items;
        }
    }

    private static void slot(List<Slot> slots, boolean in, int x, int y, ItemStack stack) {
        if (!stack.isEmpty()) slots.add(new Slot(in,x,y,Collections.singletonList(stack)));
    }

    private static boolean compactTools() {
        return Minecraft.getInstance().getWindow().getGuiScaledWidth() < 540 && cuttingTools().size() > 1;
    }

    private static void line(PoseStack pose, Component text, int y, int color) {
        Font font=Minecraft.getInstance().font;
        new LegacyGui(pose).drawString(font,font.substrByWidth(text,134).getString(),8,y,color,false);
    }
}
