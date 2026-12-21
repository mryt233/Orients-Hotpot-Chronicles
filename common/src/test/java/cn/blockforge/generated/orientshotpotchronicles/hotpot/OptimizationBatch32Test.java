// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OptimizationBatch32Test {
    @BeforeAll static void bootstrap() { Opt3AttributesTest.bootstrapMinecraft(); }

    private static SauceStationBlockEntity station(Batch1ALevel world) {
        var be = new SauceStationBlockEntity(BlockEntityType.BARREL, BlockPos.ZERO, Blocks.BARREL.defaultBlockState()) {
            @Override boolean displaysShelf() { return true; }
        };
        be.setLevel(world);
        world.states.put(BlockPos.ZERO, be.getBlockState());
        world.entities.put(BlockPos.ZERO, be);
        return be;
    }

    @Test void visibleCountsAndComponentsChangeEvenWhenInventoryStackMutatesInPlace() {
        var world = new Batch1ALevel(false);
        var station = station(world);
        var inv = station.storageInventory();
        inv.setItem(0, new ItemStack(Items.BREAD, 1));
        inv.setItem(1, new ItemStack(Items.CARROT));
        inv.setItem(2, new ItemStack(Items.POTATO));
        inv.setItem(3, new ItemStack(Items.APPLE));
        int before = world.updates;
        inv.getItem(0).grow(2);
        inv.setChanged();
        assertEquals(++before, world.updates);
        inv.getItem(3).set(DataComponents.CUSTOM_NAME, Component.literal("显示苹果"));
        inv.setChanged();
        assertEquals(++before, world.updates);
        inv.setChanged();
        assertEquals(before, world.updates);
        var clientWorld = new Batch1ALevel(true);
        var client = station(clientWorld);
        client.loadWithComponents(station.getUpdateTag(world.registryAccess()), world.registryAccess());
        assertEquals(3, client.shelfDisplay().getFirst().getCount());
        assertEquals("显示苹果", client.shelfDisplay().getLast().getHoverName().getString());
    }

    @Test void backRowsPromoteUnderHolesAndEditsOutsideProjectionDoNotBroadcast() {
        var world = new Batch1ALevel(false);
        var station = station(world);
        var inv = station.storageInventory();
        for (int i = 0; i < 4; i++) inv.setItem(i, new ItemStack(Items.BREAD, i+1));
        inv.setItem(7, new ItemStack(Items.APPLE, 7));
        int packets = world.updates, dirty = world.dirtyMarks;
        inv.setItem(17, new ItemStack(Items.CARROT, 5));
        inv.removeItem(17, 5);
        assertEquals(packets, world.updates);
        assertEquals(dirty+2, world.dirtyMarks);
        for (int i = 0; i < 4; i++) {
            inv.removeItem(i, i+1);
            assertEquals(++packets, world.updates);
        }
        var restored = station(new Batch1ALevel(false));
        restored.loadWithComponents(station.saveWithoutMetadata(world.registryAccess()), world.registryAccess());
        assertTrue(restored.storageInventory().getItem(0).isEmpty());
        assertEquals(7, restored.storageInventory().getItem(7).getCount());
        assertEquals(1, SauceStationBlockEntity.firstOccupied(restored.storageInventory()).size());
        var client = station(new Batch1ALevel(true));
        client.loadWithComponents(station.getUpdateTag(world.registryAccess()), world.registryAccess());
        assertEquals(7, client.shelfDisplay().getFirst().getCount());
        inv.getItem(7).shrink(1);
        inv.setChanged();
        assertEquals(++packets, world.updates);
    }

    @Test void vatBatchesFrequentWritesWithoutBroadcastingBetweenEdgesAndCorrections() {
        var world = new Batch1ALevel(false);
        var vat = new WoodenVatBlockEntity(BlockEntityType.FURNACE, BlockPos.ZERO, Blocks.FURNACE.defaultBlockState());
        vat.setLevel(world);
        world.states.put(BlockPos.ZERO, vat.getBlockState());
        var tag = new CompoundTag();
        tag.putString("Fluid", "soymilk");
        tag.putInt("FluidUses", 1);
        tag.put("Input", new ItemStack(Items.SUGAR).save(world.registryAccess()));
        vat.loadAdditional(tag, world.registryAccess());
        setVatRecipe(world, 120);
        vatTick(vat, world);
        assertEquals(1, world.updates);
        for (int i = 1; i < WoodenVatBlockEntity.PROGRESS_SYNC_TICKS-1; i++) vatTick(vat, world);
        assertEquals(1, world.updates);
        assertEquals(WoodenVatBlockEntity.PROGRESS_SYNC_TICKS-1, vat.progress());
        var saved = vat.saveWithoutMetadata(world.registryAccess());
        assertEquals(vat.progress(), saved.getInt("Progress"));
        assertFalse(saved.contains("BatchAdvancing"));
        assertTrue(vat.getUpdateTag(world.registryAccess()).getBoolean("BatchAdvancing"));
        vatTick(vat, world);
        assertEquals(2, world.updates);
        world.getRecipeManager().replaceRecipes(List.of());
        vatTick(vat, world);
        assertEquals(3, world.updates);
        assertFalse(vat.getUpdateTag(world.registryAccess()).getBoolean("BatchAdvancing"));
        assertEquals(WoodenVatBlockEntity.PROGRESS_SYNC_TICKS, vat.progress());
        setVatRecipe(world, WoodenVatBlockEntity.PROGRESS_SYNC_TICKS+2);
        vatTick(vat, world);
        assertEquals(4, world.updates);
        assertEquals(WoodenVatBlockEntity.PROGRESS_SYNC_TICKS+1, vat.progress());
        vatTick(vat, world);
        // mryt233 改：即使配方临时删除再恢复，新总时长也只对下一批生效。
        assertEquals(4, world.updates);
        assertEquals(120, vat.totalTicks());
        assertTrue(vat.output().isEmpty());
        for (int i = vat.progress(); i < 119; i++) vatTick(vat, world);
        assertTrue(vat.output().isEmpty());
        int beforeFinish = world.updates;
        vatTick(vat, world);
        assertEquals(beforeFinish + 1, world.updates);
        assertTrue(vat.output().is(Items.APPLE));
        vat.loadAdditional(tag, world.registryAccess());
        vatTick(vat, world);
        assertEquals(WoodenVatBlockEntity.PROGRESS_SYNC_TICKS + 2, vat.totalTicks());
    }

    private static void vatTick(WoodenVatBlockEntity vat, Batch1ALevel world) {
        WoodenVatBlockEntity.serverTick(world, BlockPos.ZERO, vat.getBlockState(), vat);
    }

    private static void setVatRecipe(Batch1ALevel world, int ticks) {
        var r = new WoodenVatRecipe("coagulate", "soymilk", Optional.of(Ingredient.of(Items.SUGAR)), 1, false,
            ticks, new ItemStack(Items.APPLE), WoodenVatRecipe.DEFAULT_COLOR);
        world.getRecipeManager().replaceRecipes(List.of(new RecipeHolder<>(HotPot.id("batch3_long_vat"),r)));
    }
}
