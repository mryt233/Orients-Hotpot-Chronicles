// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OptimizationBatch31Test {
    @BeforeAll static void bootstrap() { Opt3AttributesTest.bootstrapMinecraft(); }

    @Test void overcookIndexUsesFullSortedIdAndRebuildsOnTheSameManager() {
        var world = new Batch1ALevel(false);
        var manager = world.getRecipeManager();
        var empty = recipe("a:earliest", ItemStack.EMPTY);
        ItemStack flavored = new ItemStack(Items.POTATO);
        flavored.set(DataComponents.CUSTOM_NAME, Component.literal("保留"));
        var first = recipe("a:z", flavored);
        var later = recipe("b:a", new ItemStack(Items.APPLE));
        manager.replaceRecipes(List.of(later, first, empty));
        ItemStack query = new ItemStack(Items.COOKED_BEEF, 2);
        query.set(DataComponents.CUSTOM_NAME, Component.literal("不同组件也按物品查询"));
        assertSame(first.value(), HotPotRecipes.overcooking(world, query));
        var result = HotPotCooking.overcookResult(world, query.getItem());
        assertTrue(ItemStack.matches(flavored, result));
        result.setCount(0);
        assertTrue(ItemStack.matches(flavored, HotPotCooking.overcookResult(world, query.getItem())));
        assertNull(HotPotRecipes.overcooking(world, ItemStack.EMPTY));
        assertNull(HotPotRecipes.overcooking(world, new ItemStack(Items.CARROT)));
        manager.replaceRecipes(List.of(later, empty));
        assertSame(later.value(), HotPotRecipes.overcooking(world, query));
        manager.replaceRecipes(List.of(empty));
        assertNull(HotPotRecipes.overcooking(world, query));
    }

    // mryt233 改：空转早退覆盖两个候选位段，熟槽不能跟着停火的生料一起跳过。
    @Test void emptyFastPathTracksBothWordsAndIdleCooking() {
        for (int slot : List.of(0, 63, 64, 80)) {
            var slots = pot().slots;
            assertFalse(slots.hasCandidates(true));
            slots.ingredients().setItem(slot, new ItemStack(Items.CARROT));
            assertTrue(slots.hasCandidates(true));
            assertFalse(slots.hasCandidates(false));
            slots.replaceCooked(slot, new ItemStack(Items.POTATO));
            assertTrue(slots.hasCandidates(false));
            slots.ingredients().setItem(slot, ItemStack.EMPTY);
            slots.resetSlot(slot, ItemStack.EMPTY);
            assertFalse(slots.hasCandidates(true));
        }
    }

    @Test void overcookEligibilityTracksReloadWithoutSharingTheOutput() {
        var world = new Batch1ALevel(false);
        var manager = world.getRecipeManager();
        ItemStack named = new ItemStack(Items.APPLE);
        named.set(DataComponents.CUSTOM_NAME, Component.literal("保留组件"));
        var active = recipe("test:active", named);
        manager.replaceRecipes(List.of(active));
        assertTrue(HotPotCooking.canOvercook(world, Items.COOKED_BEEF));
        var copy = HotPotCooking.overcookResult(world, Items.COOKED_BEEF);
        copy.setCount(4);
        copy.remove(DataComponents.CUSTOM_NAME);
        assertTrue(ItemStack.matches(named, active.value().overcookResult()));
        manager.replaceRecipes(List.of(recipe("test:none", ItemStack.EMPTY)));
        assertFalse(HotPotCooking.canOvercook(world, Items.COOKED_BEEF));
        assertFalse(HotPotCooking.canOvercook(world, null));
    }

    @Test void indexedSlotsAgreeWithLinearOracleAcrossLayoutsAndWetMasks() {
        var pot = pot();
        for (int i = 0; i < 81; i++) {
            if (i % 3 == 0) pot.slots.ingredients().setItem(i, new ItemStack(Items.CARROT));
            if (i % 7 == 0) pot.slots.cooked()[i] = true;
        }
        pot.slots.touch();
        for (PotLayout layout : PotLayout.values()) for (int wet = 0; wet < 16; wet++) {
            boolean shouldHeat = false;
            for (int i = 0; i < 81; i++) {
                int side = layout.sideOfSlot(i);
                boolean cooked = pot.slots.cooked()[i];
                boolean raw = !cooked && !pot.getItem(i).isEmpty();
                boolean inWet = side >= 0 && (wet & (1 << side)) != 0;
                shouldHeat |= inWet && raw;
                long bit = 1L << (i & 63);
                assertEquals(cooked || inWet && raw, (pot.slots.cookCandidates(layout, wet, i >>> 6, true) & bit) != 0);
                assertEquals(cooked, (pot.slots.cookCandidates(layout, wet, i >>> 6, false) & bit) != 0);
            }
            assertEquals(shouldHeat, pot.slots.hasRawIn(layout, wet));
        }
    }

    @Test void stoveQuerySeesCurrentSlotBeforeCookingTickAndAfterReloadedNbt() {
        var pot = pot();
        pot.bases[0] = "clear";
        assertFalse(HotPotCookingRun.hasCookableRaw(pot));
        pot.setItem(80, new ItemStack(Items.CARROT));
        assertTrue(HotPotCookingRun.hasCookableRaw(pot));
        pot.getItem(80).shrink(1);
        assertFalse(HotPotCookingRun.hasCookableRaw(pot));
        pot.slots.ingredients().setItem(80, new ItemStack(Items.CARROT));
        assertTrue(HotPotCookingRun.hasCookableRaw(pot));
        pot.slots.replaceCooked(80, new ItemStack(Items.POTATO));
        assertFalse(HotPotCookingRun.hasCookableRaw(pot));
        pot.setItem(1, new ItemStack(Items.CARROT));
        var world = new Batch1ALevel(false);
        pot.setLevel(world);
        var saved = pot.saveWithoutMetadata(world.registryAccess());
        var restored = pot();
        restored.setLevel(world);
        assertFalse(HotPotCookingRun.hasCookableRaw(restored));
        restored.loadWithComponents(saved, world.registryAccess());
        assertTrue(HotPotCookingRun.hasCookableRaw(restored));
        assertTrue(restored.slots.cooked()[80]);
        restored.bases[0] = "test:unknown_soup";
        assertFalse(HotPotCookingRun.hasCookableRaw(restored));
    }

    private static HotPotBlockEntity pot() {
        return new HotPotBlockEntity(BlockEntityType.CHEST, BlockPos.ZERO, Blocks.CHEST.defaultBlockState());
    }

    private static RecipeHolder<PotBoilingRecipe> recipe(String id, ItemStack overcook) {
        return new RecipeHolder<>(ResourceLocation.parse(id), new PotBoilingRecipe(Ingredient.of(Items.BEEF),
            new ItemStack(Items.COOKED_BEEF), Optional.of(100), Optional.empty(), overcook, Optional.of(200)));
    }
}
