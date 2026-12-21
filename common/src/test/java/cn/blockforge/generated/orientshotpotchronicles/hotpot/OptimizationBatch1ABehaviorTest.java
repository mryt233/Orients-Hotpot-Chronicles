// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import cn.blockforge.generated.orientshotpotchronicles.network.HotPotNetwork;
import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.IntStream;
import net.minecraft.advancements.critereon.BlockPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderSet;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundContainerSetDataPacket;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerSynchronizer;
import net.minecraft.world.item.AdventureModePredicate;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OptimizationBatch1ABehaviorTest {
    @BeforeAll static void bootstrap() { Opt3AttributesTest.bootstrapMinecraft(); }

    @Test void bothPlayersMayExtinguishOrRelightTheSameStoveWithoutTogglingIt() {
        var world = new Batch1ALevel(false);
        var stove = stove(world, PotLayout.NINE_GRID);
        loadFuel(world, stove, 20, 40, false);
        var a = new TestPlayer(world);
        var b = new TestPlayer(world);
        var menuA = new StoveScreenHandler(3, a.getInventory(), stove);
        var menuB = new StoveScreenHandler(8, b.getInventory(), stove);
        a.containerMenu = menuA;
        b.containerMenu = menuB;
        assertFalse(menuA.clickMenuButton(b, StoveScreenHandler.BUTTON_EXTINGUISH));
        assertFalse(menuA.clickMenuButton(a, -1));
        assertTrue(menuA.clickMenuButton(a, StoveScreenHandler.BUTTON_EXTINGUISH));
        assertTrue(menuB.clickMenuButton(b, StoveScreenHandler.BUTTON_EXTINGUISH));
        assertTrue(menuA.clickMenuButton(a, StoveScreenHandler.BUTTON_EXTINGUISH));
        assertTrue(stove.manualOff());
        assertFalse(stove.burning());
        assertEquals(0, stove.burnTicks());
        assertTrue(menuB.clickMenuButton(b, StoveScreenHandler.BUTTON_LIGHT));
        assertTrue(menuA.clickMenuButton(a, StoveScreenHandler.BUTTON_LIGHT));
        assertFalse(stove.manualOff());
        assertFalse(stove.burning());
        assertEquals(4, stove.fuelInventory().getItem(0).getCount());
        world.entities.clear();
        assertFalse(menuA.clickMenuButton(a, StoveScreenHandler.BUTTON_EXTINGUISH));
    }

    @Test void onlyWetKnownRawSlotsStartOrSpendFuelAndAdvance() {
        for (PotLayout layout : List.of(PotLayout.YUANYANG_S, PotLayout.FOUR_GRID)) {
            var world = new Batch1ALevel(false);
            var stove = stove(world, layout);
            loadFuel(world, stove, 0, 0, false);
            int wet = slotFor(layout, 0);
            int dry = slotFor(layout, 1);
            stove.slots.ingredients().setItem(dry, new ItemStack(Items.CARROT));
            stove.serverTick(world);
            assertFalse(stove.burning()); // 无汤锅未点火，排队的燃料不能被拿走。
            assertEquals(4, stove.fuelInventory().getItem(0).getCount());
            stove.setBaseOfSide(0, 0);
            stove.serverTick(world);
            assertTrue(stove.idle());
            assertEquals(4, stove.fuelInventory().getItem(0).getCount());
            assertEquals(0, heat(stove, dry));
            stove.bases[1] = "test:removed_soup";
            stove.serverTick(world);
            assertEquals(SoupIds.UNKNOWN, stove.baseOfSide(1));
            assertTrue(stove.idle());
            assertEquals(0, heat(stove, dry));
            assertEquals(4, stove.fuelInventory().getItem(0).getCount());

            stove.slots.ingredients().setItem(wet, new ItemStack(Items.CARROT));
            stove.serverTick(world);
            assertEquals(3, stove.fuelInventory().getItem(0).getCount());
            assertTrue(stove.burnTicks() > 1);
            assertTrue(heat(stove, wet) > 0);
            assertEquals(0, heat(stove, dry));
            int before = stove.burnTicks();
            stove.serverTick(world);
            assertEquals(before - 1, stove.burnTicks());
            stove.slots.ingredients().setItem(wet, ItemStack.EMPTY);
            int paused = stove.burnTicks();
            stove.serverTick(world);
            assertEquals(paused, stove.burnTicks());
            stove.slots.ingredients().setItem(dry, ItemStack.EMPTY);
            stove.setBaseOfSide(0, SoupIds.EMPTY);
            stove.setBaseOfSide(1, SoupIds.EMPTY);
            int queued = stove.fuelInventory().getItem(0).getCount();
            // mryt233 改：无汤不补燃，已有余燃逐刻耗尽，不会永久保温。
            for (int expected = paused - 1; expected >= 0; expected--) {
                stove.serverTick(world);
                assertEquals(expected, stove.burnTicks());
            }
            stove.serverTick(world);
            assertFalse(stove.burning());
            assertEquals(0, stove.burnTicks());
            assertEquals(queued, stove.fuelInventory().getItem(0).getCount());
        }
    }

    @Test void bothMenusReadRealSignedShortPacketsWithoutConfusingStandbyOrLastTick() {
        var world = new Batch1ALevel(false);
        var clientWorld = new Batch1ALevel(true);
        var stove = stove(world, PotLayout.FOUR_GRID);
        var serverPlayer = new TestPlayer(world);
        var clientPlayer = new TestPlayer(clientWorld);
        var fireServer = new StoveScreenHandler(3, serverPlayer.getInventory(), stove);
        var fireClient = new StoveScreenHandler(3, clientPlayer.getInventory(), BlockPos.ZERO);
        var potServer = new HotPotScreenHandler(8, serverPlayer.getInventory(), stove);
        var potClient = new HotPotScreenHandler(8, clientPlayer.getInventory(), BlockPos.ZERO);
        for (int remaining : new int[]{0, 1, 32767, 32768, 40000, 65537, 100000}) {
            loadFuel(world, stove, remaining, remaining, false);
            stove.slots.ingredients().setItem(0, new ItemStack(Items.CARROT));
            stove.slots.cooked()[80] = true;
            stove.slots.doneness()[0] = 217;
            stove.setBaseOfSide(0, 0);
            stove.bases[3] = "test:unknown";
            sync(fireServer, fireClient);
            sync(potServer, potClient);
            assertEquals(remaining > 0, fireClient.hasBurningFuel());
            assertEquals(remaining > 0, fireClient.hasHearthFlame());
            assertEquals(remaining > 0, potClient.hasHearthFlame());
            assertEquals(remaining > 0 ? 1F : 0F, fireClient.burnRatio());
            assertEquals(fireClient.burnRatio(), potClient.burnRatio());
            assertEquals(remaining > 0, Float.isFinite(potClient.secondsLeft(0)));
            assertEquals(potServer.secondsLeft(0), potClient.secondsLeft(0));
            assertEquals(217, potClient.doneness(0));
            assertTrue(potClient.isCooked(80));
            assertEquals(SoupIds.UNKNOWN, potClient.baseOfSide(3));
        }
        loadFuel(world, stove, 1, 100000, false);
        stove.setBaseOfSide(0, 0);
        stove.slots.ingredients().setItem(0, new ItemStack(Items.CARROT));
        sync(fireServer, fireClient);
        sync(potServer, potClient);
        assertEquals(0F, potClient.burnRatio()); // 显示条可短到零，火焰和预计时间不能灭。
        assertTrue(fireClient.hasBurningFuel());
        assertTrue(potClient.hasHearthFlame());
        assertTrue(Float.isFinite(potClient.secondsLeft(0)));
        loadFuel(world, stove, 0, 0, true);
        sync(fireServer, fireClient);
        sync(potServer, potClient);
        assertTrue(fireClient.hasHearthFlame());
        assertFalse(fireClient.hasBurningFuel());
        assertEquals(0F, fireClient.burnRatio());
        assertEquals(1F, potClient.burnRatio());
        stove.setManualOff(true);
        sync(fireServer, fireClient);
        sync(potServer, potClient);
        assertTrue(fireClient.manualOff());
        assertFalse(potClient.hasHearthFlame());
        assertEquals(0F, potClient.burnRatio());

        var openFire = new HotPotBlockEntity(BlockEntityType.FURNACE, BlockPos.ZERO, Blocks.FURNACE.defaultBlockState()) {
            @Override public boolean heatSourceBelow() { return true; }
        };
        openFire.setBaseOfSide(0, 0);
        openFire.slots.ingredients().setItem(0, new ItemStack(Items.CARROT));
        sync(new HotPotScreenHandler(8, serverPlayer.getInventory(), openFire), potClient);
        assertTrue(potClient.hasHearthFlame());
        assertEquals(1F, potClient.burnRatio());
        assertTrue(Float.isFinite(potClient.secondsLeft(0)));
    }

    @Test void vatHotReloadPausesOnChangedCountMissingRecipeOrChangedResultAndResumes() {
        var world = new Batch1ALevel(false);
        var vat = vat(world);
        var baseline = new CompoundTag();
        baseline.putString("Fluid", WoodenVatRecipe.FLUID_SOYMILK);
        baseline.putInt("FluidUses", 1);
        baseline.put("Input", new ItemStack(Items.SUGAR, 2).save(world.registryAccess()));
        vat.loadAdditional(baseline, world.registryAccess());
        var valid = recipe(2, false, new ItemStack(Items.APPLE));
        replace(world, valid);
        vatTick(world, vat);
        assertEquals(1, vat.progress());
        var client = vat(new Batch1ALevel(true));
        client.loadAdditional(vat.getUpdateTag(world.registryAccess()), world.registryAccess());
        assertFalse(client.hasLid());
        assertTrue(client.progressRatio(.5F) > client.progressRatio());
        WoodenVatBlockEntity.clientTick(client.getLevel(), BlockPos.ZERO, client.getBlockState(), client);
        assertEquals(2, client.progress());

        for (WoodenVatRecipe invalid : new WoodenVatRecipe[]{recipe(3, false, new ItemStack(Items.APPLE)),
                recipe(1, false, new ItemStack(Items.APPLE)), null, recipe(2, false, new ItemStack(Items.BREAD)),
                recipe(2, true, new ItemStack(Items.APPLE))}) {
            int before = vat.progress();
            int updates = world.updates;
            replace(world, invalid);
            vatTick(world, vat);
            assertTrue(world.updates > updates);
            for (int i = 0; i < 10; i++) vatTick(world, vat);
            assertEquals(before, vat.progress());
            assertEquals(2, vat.input().getCount());
            assertEquals(1, vat.fluidUses());
            assertTrue(vat.output().isEmpty());
            client.loadAdditional(vat.getUpdateTag(world.registryAccess()), world.registryAccess());
            WoodenVatBlockEntity.clientTick(client.getLevel(), BlockPos.ZERO, client.getBlockState(), client);
            assertEquals(before, client.progress());
            assertEquals(client.progressRatio(), client.progressRatio(.5F));
            var saved = new CompoundTag();
            vat.saveAdditional(saved, world.registryAccess());
            assertFalse(saved.contains("BatchAdvancing"));
            replace(world, valid);
            vatTick(world, vat);
            assertEquals(before + 1, vat.progress());
        }
        var saved = new CompoundTag();
        vat.saveAdditional(saved, world.registryAccess());
        var reloaded = vat(world);
        reloaded.loadAdditional(saved, world.registryAccess());
        replace(world, recipe(3, false, new ItemStack(Items.APPLE)));
        vatTick(world, reloaded);
        assertEquals(vat.progress(), reloaded.progress());
        assertEquals(2, reloaded.input().getCount());
        replace(world, valid);
        for (int i = 0; i < 50 && reloaded.output().isEmpty(); i++) vatTick(world, reloaded);
        assertTrue(reloaded.output().is(Items.APPLE));
        assertTrue(reloaded.input().isEmpty());
    }

    @Test void benchRedirectUsesActualSupportAndVanillaPlacementAndConsumesOnlyOnSuccess() {
        var world = new Batch1ALevel(false);
        var player = new TestPlayer(world);
        var support = new BlockPos(0, 4, 0);
        var target = support.above();
        var lower = new BlockHitResult(Vec3.ZERO, Direction.NORTH, BlockPos.ZERO, false);
        world.states.put(support, Blocks.OBSIDIAN.defaultBlockState());
        // 原版方块物品用于实际 useOn：避免加载器未在纯单测中注册模组物品。
        for (int mode = 0; mode < 7; mode++) {
            world.states.remove(target);
            var held = new ItemStack(Items.OAK_PLANKS, 2);
            player.getInventory().setItem(0, held);
            player.getAbilities().mayBuild = mode < 2 || mode >= 5;
            player.getAbilities().instabuild = mode == 1;
            world.denied = mode == 5 ? target : null;
            world.acceptPlacement = mode != 6;
            if (mode == 3 || mode == 4) held.set(DataComponents.CAN_PLACE_ON,
                new AdventureModePredicate(List.of(new BlockPredicate(Optional.of(HolderSet.direct(
                    (mode == 3 ? Blocks.STONE : Blocks.OBSIDIAN).builtInRegistryHolder())),
                    Optional.empty(), Optional.empty())), false));
            boolean success = mode == 0 || mode == 1 || mode == 4;
            assertEquals(success, BenchBlock.placeStackedBench(world, player, InteractionHand.MAIN_HAND,
                held, target, lower).consumesAction(), "mode=" + mode);
            assertEquals(success, world.getBlockState(target).is(Blocks.OAK_PLANKS));
            assertEquals(success && mode != 1 ? 1 : 2, held.getCount());
        }
    }

    // mryt233 改：走实际盛菜入口，验证取出的份数和同一口锅的经验余额。
    private static void serveBowl(StoveBlockEntity pot, Player player, float... xp) {
        for (int slot = 0; slot < xp.length; slot++) {
            pot.slots.ingredients().setItem(slot, new ItemStack(Items.CARROT));
            pot.slots.cooked()[slot] = true;
            pot.slots.xpValue()[slot] = xp[slot];
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BOWL));
        assertTrue(pot.serveWithBowl(player, InteractionHand.MAIN_HAND, 0));
        var contents = player.getMainHandItem().get(DataComponents.CONTAINER);
        assertNotNull(contents);
        assertEquals(xp.length, contents.nonEmptyStream().count());
    }

    @Test void bowlsShareFractionalXpWithOtherPlayersTakingFoodFromTheSamePot() {
        var world = new Batch1ALevel(false);
        var pot = stove(world, PotLayout.NINE_GRID);
        var a = new TestPlayer(world);
        var b = new TestPlayer(world);
        serveBowl(pot, a, .15F);
        assertEquals(.15F, pot.slots.pendingXp(), 1e-6F);
        serveBowl(pot, a, .15F, .15F, .15F);
        assertEquals(.60F, pot.slots.pendingXp(), 1e-6F);
        pot.slots.ingredients().setItem(0, new ItemStack(Items.CARROT));
        pot.slots.cooked()[0] = true;
        pot.slots.xpValue()[0] = .15F;
        assertEquals(1, HotPotFoodOps.transferCookedSlot(pot, b, 0));
        assertEquals(.75F, pot.slots.pendingXp(), 1e-6F);
        serveBowl(pot, b, .15F, .15F, 0F);
        assertEquals(.05F, pot.slots.pendingXp(), 1e-6F);
        serveBowl(pot, a, 0F);
        assertEquals(.05F, pot.slots.pendingXp(), 1e-6F);
    }

    @Test void bowlXpSurvivesSavingAndDoesNotLeakToAnotherPot() {
        var world = new Batch1ALevel(false);
        var pot = stove(world, PotLayout.NINE_GRID);
        var player = new TestPlayer(world);
        serveBowl(pot, player, .25F, .5F);
        var tag = new CompoundTag();
        HotPotStorage.write(pot, tag, world.registryAccess());
        var restored = stove(world, PotLayout.NINE_GRID);
        assertEquals(0F, restored.slots.pendingXp());
        HotPotStorage.read(restored, tag, world.registryAccess());
        assertEquals(.75F, restored.slots.pendingXp());
        serveBowl(restored, player, .25F);
        assertEquals(0F, restored.slots.pendingXp());
        assertEquals(.75F, pot.slots.pendingXp());
    }

    @Test void bowlTakesOneFromAnAbnormalCookedStackAndKeepsMetadata() {
        var stove = stove(new Batch1ALevel(false), PotLayout.NINE_GRID);
        var food = new ItemStack(Items.CARROT, 3);
        food.set(DataComponents.CUSTOM_NAME, Component.literal("熟"));
        for (int shown : new int[]{0, -1}) {
            stove.slots.ingredients().setItem(0, food.copy());
            stove.slots.cooked()[0] = true;
            stove.slots.doneness()[0] = HotPotCooking.FULL_DONE;
            stove.slots.overcook()[0] = 9;
            stove.slots.xpValue()[0] = 1.3F;
            var served = HotPotSoupOps.scoopCooked(stove, 0, shown);
            assertEquals(1, served.food().size());
            assertEquals(1, served.food().getFirst().getCount());
            assertEquals(1.3F, served.xp());
            assertEquals(2, stove.getItem(0).getCount());
            assertTrue(ItemStack.isSameItemSameComponents(food, stove.getItem(0)));
            assertTrue(stove.slots.cooked()[0]);
            assertEquals(9, stove.slots.overcook()[0]);
            assertEquals(1.3F, stove.slots.xpValue()[0]);
            assertEquals(HotPotCooking.FULL_DONE, stove.slots.doneness()[0]);
        }
    }

    // mryt233 改：久煮最后一刻才生成独立成品；同管理器删配方时暂停，恢复后按原总时长继续。
    @Test void simmerDefersOutputAndPreservesCountOnReload() {
        var world = new Batch1ALevel(false);
        var stove = stove(world, PotLayout.NINE_GRID);
        loadFuel(world, stove, 120, 120, false);
        stove.setBaseOfSide(0, 0);
        var target = new ItemStack(Items.APPLE);
        target.set(DataComponents.CUSTOM_NAME, Component.literal("久煮结果"));
        var recipe = new RecipeHolder<>(HotPot.id("simmer_fixture"), new PotBoilingRecipe(
            Ingredient.of(Items.BEEF), new ItemStack(Items.COOKED_BEEF), Optional.of(10),
            Optional.empty(), target, Optional.of(13)));
        world.getRecipeManager().replaceRecipes(List.of(recipe));
        stove.slots.replaceCooked(80, new ItemStack(Items.COOKED_BEEF, 3));
        stove.slots.cookDur()[80] = 10;
        stove.slots.overcookTotal()[80] = 13;
        stove.serverTick(world);
        assertEquals(1, stove.slots.overcook()[80]);
        world.getRecipeManager().replaceRecipes(List.of());
        stove.serverTick(world);
        assertEquals(1, stove.slots.overcook()[80]);
        world.getRecipeManager().replaceRecipes(List.of(recipe));
        stove.serverTick(world);
        assertTrue(stove.getItem(80).is(Items.COOKED_BEEF));
        stove.serverTick(world);
        assertEquals(3, stove.getItem(80).getCount());
        assertTrue(ItemStack.isSameItemSameComponents(target, stove.getItem(80)));
        assertEquals(0, stove.slots.overcook()[80]);
        assertTrue(ItemStack.matches(target, recipe.value().overcookResult()));
    }

    // mryt233 改：同种食物跨位段，空结果不能跨刻复用，换代后第一刻就要查新配方。
    @Test void identicalCookedSlotsRecheckEligibilityAfterReload() {
        var world = new Batch1ALevel(false);
        var pot = stove(world, PotLayout.NINE_GRID);
        loadFuel(world, pot, 120, 120, false);
        pot.setBaseOfSide(0, 0);
        for (int i = 0; i < 81; ++i) pot.slots.replaceCooked(i, new ItemStack(Items.COOKED_BEEF));
        pot.serverTick(world);
        assertEquals(0, pot.slots.overcook()[80]);
        var recipe = new RecipeHolder<>(HotPot.id("later"), new PotBoilingRecipe(
            Ingredient.of(Items.BEEF), new ItemStack(Items.COOKED_BEEF), Optional.of(1),
            Optional.empty(), new ItemStack(Items.APPLE), Optional.of(2)));
        world.getRecipeManager().replaceRecipes(List.of(recipe));
        pot.serverTick(world);
        for (int i = 0; i < 81; ++i) {
            assertTrue(pot.getItem(i).is(Items.APPLE));
            assertNotSame(pot.getItem(i), pot.slots.tracked()[i]);
        }
        pot.getItem(63).shrink(1);
        assertFalse(pot.slots.tracked()[63].isEmpty());
        assertFalse(pot.getItem(64).isEmpty());
    }

    // mryt233 改：第一锅原样加热，分堆换锅后更新汤底但不能重复记经验。
    @Test void reheatingVanillaFoodInAnotherPotDoesNotPayTwice() {
        var soup = HotPotContent.COOKED_IN_SOUP;
        var chili = HotPotContent.SPICY_LEVEL;
        try {
            HotPotContent.COOKED_IN_SOUP = net.minecraft.core.component.DataComponentType.<String>builder()
                .persistent(com.mojang.serialization.Codec.STRING).build();
            HotPotContent.SPICY_LEVEL = net.minecraft.core.component.DataComponentType.<Integer>builder()
                .persistent(com.mojang.serialization.Codec.INT).build();
            var world = new Batch1ALevel(false);
            var first = stove(world, PotLayout.NINE_GRID);
            loadFuel(world, first, 400, 400, false);
            first.setBaseOfSide(0, 0);
            var food = new ItemStack(Items.BREAD, 2);
            food.set(DataComponents.CUSTOM_NAME, Component.literal("面包"));
            assertTrue(HotPotCooking.acceptable(world, food));
            float fresh = HotPotCooking.xpFor(world, food);
            assertTrue(fresh > 0);
            first.setItem(0, food.split(1));
            first.setItem(1, food);
            for (int i = 0; i < 300 && !first.getItem(0).has(HotPotContent.COOKED_IN_SOUP); i++) first.serverTick(world);
            assertEquals(fresh, first.slots.xpValue()[0]);
            assertEquals(fresh, first.slots.xpValue()[1]);
            var stack = first.removeItem(0, 1);
            var rest = first.removeItem(1, 1);
            assertEquals("clear", stack.get(HotPotContent.COOKED_IN_SOUP));
            assertTrue(ItemStack.isSameItemSameComponents(stack, rest));
            stack.grow(rest.getCount());
            var portion = stack.split(1);
            assertEquals(1, stack.getCount());
            assertEquals(0F, HotPotCooking.xpFor(world, stack));
            var other = new Batch1ALevel(false);
            var second = stove(other, PotLayout.NINE_GRID);
            loadFuel(other, second, 400, 400, false);
            second.setBaseOfSide(0, 0);
            HotPotCookingRun.applyBroth(portion, SoupBase.SPICY.def(), 2);
            assertTrue(HotPotCooking.acceptable(other, portion));
            second.setItem(0, portion);
            for (int i = 0; i < 300 && second.getItem(0).has(HotPotContent.SPICY_LEVEL); i++) second.serverTick(other);
            assertEquals("clear", second.getItem(0).get(HotPotContent.COOKED_IN_SOUP));
            assertFalse(second.getItem(0).has(HotPotContent.SPICY_LEVEL));
            assertEquals("面包", second.getItem(0).getHoverName().getString());
            assertEquals(0F, second.slots.xpValue()[0]);
            assertEquals(0F, HotPotCooking.xpFor(other, second.getItem(0)));
        } finally {
            HotPotContent.COOKED_IN_SOUP = soup;
            HotPotContent.SPICY_LEVEL = chili;
        }
    }

    @Test void explicitXpOnlyRepeatsWhenBoilingChangesTheItem() {
        var soup = HotPotContent.COOKED_IN_SOUP;
        try {
            HotPotContent.COOKED_IN_SOUP = net.minecraft.core.component.DataComponentType.<String>builder()
                .persistent(com.mojang.serialization.Codec.STRING).build();
            var world = new Batch1ALevel(false);
            var raw = new ItemStack(Items.BREAD);
            var recipe = new PotBoilingRecipe(Ingredient.of(Items.BREAD), raw, Optional.of(1), Optional.of(.25F),
                ItemStack.EMPTY, Optional.empty());
            world.getRecipeManager().replaceRecipes(List.of(new RecipeHolder<>(HotPot.id("bread"), recipe)));
            assertEquals(.25F, HotPotCooking.xpFor(world, raw));
            raw.set(HotPotContent.COOKED_IN_SOUP, "clear");
            assertEquals(0F, HotPotCooking.xpFor(world, raw));
            assertEquals(0F, HotPotCooking.xpFor(world, raw, recipe.result()));
        } finally {
            HotPotContent.COOKED_IN_SOUP = soup;
        }
    }

    @Test void completedRecipeKeepsIndependentInventorySnapshotAndTemplate() {
        var world = new Batch1ALevel(false);
        var pot = stove(world, PotLayout.NINE_GRID);
        loadFuel(world, pot, 120, 120, false);
        pot.setBaseOfSide(0, 0);
        var soup = HotPotContent.COOKED_IN_SOUP;
        var chili = HotPotContent.SPICY_LEVEL;
        try {
            HotPotContent.COOKED_IN_SOUP = net.minecraft.core.component.DataComponentType.<String>builder()
                .persistent(com.mojang.serialization.Codec.STRING).build();
            HotPotContent.SPICY_LEVEL = net.minecraft.core.component.DataComponentType.<Integer>builder()
                .persistent(com.mojang.serialization.Codec.INT).build();
            var target = new ItemStack(Items.COOKED_BEEF);
            target.set(DataComponents.CUSTOM_NAME, Component.literal("组件"));
            var recipe = new RecipeHolder<>(HotPot.id("portions"), new PotBoilingRecipe(
                Ingredient.of(Items.BEEF), target, Optional.of(1), Optional.of(.25F), ItemStack.EMPTY, Optional.empty()));
            world.getRecipeManager().replaceRecipes(List.of(recipe));
            var many = HotPotCooking.finishWithSoup(world, new ItemStack(Items.BEEF, 3), null);
            assertEquals(3, many.getCount());
            for (int slot : List.of(63, 64)) pot.setItem(slot, new ItemStack(Items.BEEF));
            pot.serverTick(world);
            assertTrue(pot.getItem(63).is(Items.COOKED_BEEF));
            assertEquals(.25F, pot.slots.xpValue()[63]);
            pot.getItem(63).remove(DataComponents.CUSTOM_NAME);
            assertTrue(pot.slots.tracked()[63].has(DataComponents.CUSTOM_NAME));
            assertEquals("clear", pot.getItem(64).get(HotPotContent.COOKED_IN_SOUP));
            assertTrue(ItemStack.matches(target, recipe.value().result()));
        } finally {
            HotPotContent.COOKED_IN_SOUP = soup;
            HotPotContent.SPICY_LEVEL = chili;
        }
    }

    @Test void simmerCallbackCannotAdvanceRemovedDryOrUnlitPotOrReenterTick() {
        var previous = HotPotContent.HOT_TOFU_CUBE;
        try {
            HotPotContent.HOT_TOFU_CUBE = Items.APPLE;
            for (String action : List.of("remove", "drain", "off", "replace", "remount", "recursive")) {
                var world = new Batch1ALevel(false);
                var pot = stove(world, PotLayout.NINE_GRID);
                loadFuel(world, pot, 120, 120, false);
                pot.setBaseOfSide(0, 0);
                var recipe = new RecipeHolder<>(HotPot.id("notify"), new PotBoilingRecipe(
                    Ingredient.of(Items.BEEF), new ItemStack(Items.COOKED_BEEF), Optional.of(1),
                    Optional.empty(), new ItemStack(Items.APPLE), Optional.of(2)));
                world.getRecipeManager().replaceRecipes(List.of(recipe));
                for (int i : List.of(63, 64)) pot.slots.replaceCooked(i, new ItemStack(Items.COOKED_BEEF));
                pot.slots.overcookTotal()[64] = 20;
                world.onPlayerQuery = () -> {
                    world.onPlayerQuery = null;
                    switch (action) {
                        case "remove" -> pot.setRemoved();
                        case "drain" -> pot.setBaseOfSide(0, SoupIds.EMPTY);
                        case "off" -> pot.setManualOff(true);
                        case "replace" -> pot.setItem(64, ItemStack.EMPTY);
                        case "remount" -> {
                            try {
                                var generation = StoveBlockEntity.class.getDeclaredField("potGeneration");
                                generation.setAccessible(true);
                                generation.setInt(pot, pot.potGeneration() + 1);
                            } catch (ReflectiveOperationException e) { throw new AssertionError(e); }
                        }
                        case "recursive" -> pot.serverTick(world);
                    }
                };
                pot.serverTick(world);
                assertNull(world.onPlayerQuery, action);
                assertEquals(action.equals("recursive") ? 1 : 0, pot.slots.overcook()[64], action);
            }
        } finally {
            HotPotContent.HOT_TOFU_CUBE = previous;
        }
    }

    @Test void simmerCommitsBeforeNotifyingNearbyPlayers() {
        var world = new Batch1ALevel(false);
        var pot = stove(world, PotLayout.NINE_GRID);
        loadFuel(world, pot, 120, 120, false);
        pot.setBaseOfSide(0, 0);
        var previous = HotPotContent.HOT_TOFU_CUBE;
        try {
            HotPotContent.HOT_TOFU_CUBE = Items.APPLE;
            var recipe = new RecipeHolder<>(HotPot.id("notify"), new PotBoilingRecipe(
                Ingredient.of(Items.BEEF), new ItemStack(Items.COOKED_BEEF), Optional.of(1),
                Optional.empty(), new ItemStack(Items.APPLE), Optional.of(2)));
            world.getRecipeManager().replaceRecipes(List.of(recipe));
            pot.slots.replaceCooked(63, new ItemStack(Items.COOKED_BEEF));
            world.onPlayerQuery = () -> {
                assertTrue(pot.getItem(63).is(Items.APPLE));
                assertEquals(0, pot.slots.overcook()[63]);
                assertTrue(pot.slots.cooked()[63]);
                assertEquals(HotPotCooking.FULL_DONE, pot.slots.doneness()[63]);
                assertNotSame(pot.getItem(63), pot.slots.tracked()[63]);
                pot.setItem(63, new ItemStack(Items.CARROT));
            };
            pot.serverTick(world);
            assertTrue(pot.getItem(63).is(Items.CARROT));
            assertFalse(pot.slots.cooked()[63]);
            assertEquals(0, pot.slots.doneness()[63]);
        } finally {
            HotPotContent.HOT_TOFU_CUBE = previous;
        }
    }

    @Test void broadcastsAreSafeBeforePlayerListInitialization() throws ReflectiveOperationException {
        var field = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
        field.setAccessible(true);
        var server = (DedicatedServer) ((sun.misc.Unsafe) field.get(null)).allocateInstance(DedicatedServer.class);
        assertNull(server.getPlayerList());
        assertDoesNotThrow(() -> HotPotNetwork.broadcast(server));
        assertDoesNotThrow(() -> HotPotNetwork.broadcastTracks(server));
        assertDoesNotThrow(() -> HotPotNetwork.broadcast(null));
        assertDoesNotThrow(() -> HotPotNetwork.broadcastTracks(null));
    }

    private static StoveBlockEntity stove(Batch1ALevel world, PotLayout layout) {
        var stove = new StoveBlockEntity(BlockEntityType.FURNACE, BlockPos.ZERO, Blocks.FURNACE.defaultBlockState()) {
            @Override public boolean hasPot() { return true; }
            @Override public PotLayout layout() { return layout; }
        };
        world.entities.put(BlockPos.ZERO, stove);
        stove.setLevel(world);
        return stove;
    }

    private static WoodenVatBlockEntity vat(Batch1ALevel world) {
        var vat = new WoodenVatBlockEntity(BlockEntityType.FURNACE, BlockPos.ZERO, Blocks.FURNACE.defaultBlockState());
        vat.setLevel(world);
        return vat;
    }

    private static void loadFuel(Batch1ALevel world, StoveBlockEntity stove, int remaining, int total, boolean idle) {
        var tag = new CompoundTag();
        tag.putInt("BurnTicks", remaining);
        tag.putInt("BurnTotal", total);
        tag.putBoolean("IdleFlame", idle);
        tag.putInt("FuelType", remaining > 0 ? HotPotFuel.COAL.ordinal() : -1);
        stove.loadAdditional(tag, world.registryAccess());
        stove.fuelInventory().setItem(0, new ItemStack(Items.COAL, 4));
    }

    private static int slotFor(PotLayout layout, int side) {
        return IntStream.range(0, HotPotBlockEntity.SLOTS).filter(i -> layout.sideOfSlot(i) == side).findFirst().orElseThrow();
    }

    private static double heat(HotPotBlockEntity be, int slot) {
        return be.slots.doneness()[slot] + be.slots.fraction()[slot];
    }

    private static void sync(AbstractContainerMenu server, AbstractContainerMenu client) {
        server.setSynchronizer(new ContainerSynchronizer() {
            @Override public void sendInitialData(AbstractContainerMenu menu, NonNullList<ItemStack> slots, ItemStack held, int[] data) {
                for (int i = 0; i < slots.size(); i++) client.getSlot(i).set(slots.get(i).copy());
                for (int i = 0; i < data.length; i++) sendDataChange(menu, i, data[i]);
            }
            @Override public void sendSlotChange(AbstractContainerMenu menu, int index, ItemStack stack) { }
            @Override public void sendCarriedChange(AbstractContainerMenu menu, ItemStack stack) { }
            @Override public void sendDataChange(AbstractContainerMenu menu, int index, int value) {
                var buf = new FriendlyByteBuf(Unpooled.buffer());
                try {
                    ClientboundContainerSetDataPacket.STREAM_CODEC.encode(buf,
                        new ClientboundContainerSetDataPacket(menu.containerId, index, value));
                    var received = ClientboundContainerSetDataPacket.STREAM_CODEC.decode(buf);
                    assertEquals(client.containerId, received.getContainerId());
                    assertEquals(value, received.getValue(), "DataSlot " + index);
                    client.setData(received.getId(), received.getValue());
                } finally { buf.release(); }
            }
        });
    }

    private static WoodenVatRecipe recipe(int count, boolean lid, ItemStack result) {
        return new WoodenVatRecipe("coagulate", WoodenVatRecipe.FLUID_SOYMILK, Optional.of(Ingredient.of(Items.SUGAR)),
            count, lid, 20, result, WoodenVatRecipe.DEFAULT_COLOR);
    }

    private static void replace(Batch1ALevel world, WoodenVatRecipe recipe) {
        world.getRecipeManager().replaceRecipes(recipe == null ? List.of() : List.of(new RecipeHolder<>(HotPot.id("batch_fixture"), recipe)));
    }

    private static void vatTick(Batch1ALevel world, WoodenVatBlockEntity vat) {
        WoodenVatBlockEntity.serverTick(world, BlockPos.ZERO, vat.getBlockState(), vat);
    }

    private static final class TestPlayer extends Player {
        TestPlayer(Batch1ALevel level) {
            super(level, BlockPos.ZERO, 0F, new GameProfile(UUID.randomUUID(), "fixture"));
        }
        @Override public boolean isSpectator() { return false; }
        @Override public boolean isCreative() { return getAbilities().instabuild; }
        @Override public boolean canInteractWithBlock(BlockPos pos, double range) { return true; }
        @Override public void displayClientMessage(Component message, boolean overlay) { }
    }
}
