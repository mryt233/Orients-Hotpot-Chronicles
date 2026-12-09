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
