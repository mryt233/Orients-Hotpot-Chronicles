// 作者：mryt233。用原版容器与隔离世界检查旧菜单、余料和重载边界。
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import com.mojang.authlib.GameProfile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.FutureTask;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class KitchenLifecycleTest {
    @BeforeAll static void bootstrap() { Opt3AttributesTest.bootstrapMinecraft(); }

    private static Player player(Batch1ALevel level) {
        return new Player(level, BlockPos.ZERO, 0F, new GameProfile(UUID.randomUUID(), "cook")) {
            @Override public boolean isSpectator() { return false; }
            @Override public boolean isCreative() { return false; }
            @Override public boolean canInteractWithBlock(BlockPos pos, double range) { return true; }
        };
    }

    private static final class Stove extends StoveBlockEntity {
        int generation;
        @Override int potGeneration() { return generation; }
        HotPotMaterial material = HotPotMaterial.COPPER;
        Stove(Batch1ALevel world) {
            super(BlockEntityType.FURNACE, BlockPos.ZERO, Blocks.FURNACE.defaultBlockState());
            setLevel(world);
            world.entities.put(BlockPos.ZERO, this);
        }
        @Override public boolean hasPot() { return material != null; }
        @Override public HotPotMaterial potMaterial() { return material; }
    }

    @Test void staleRequestsCannotAccessBlockedOrDeadPlayer() throws Exception {
        var world = new Batch1ALevel(false);
        var p = player(world);
        var check = Class.forName("cn.blockforge.generated.orientshotpotchronicles.network.KitchenAccess")
            .getDeclaredMethod("allowed", Player.class, BlockPos.class);
        check.setAccessible(true);
        assertEquals(true, check.invoke(null, p, BlockPos.ZERO));
        assertEquals(false, check.invoke(null, p, BlockPos.ZERO.above(20)));
        world.denied = BlockPos.ZERO;
        assertEquals(false, check.invoke(null, p, BlockPos.ZERO));
        world.denied = null;
        p.setHealth(0);
        assertEquals(false, check.invoke(null, p, BlockPos.ZERO));
    }

    @Test void stoppingResetsTracksWithoutMixingClientRevisions() throws Exception {
        var field = HotPotTracks.class.getDeclaredField("serverTracks");
        field.setAccessible(true);
        var builtins = HotPotTracks.all(false);
        assertEquals(3, builtins.size());
        try {
            HotPotTracks.acceptClientJson(HotPotTracks.toNetworkJson());
            assertFalse(HotPotTracks.reloadChanged(null));
            field.set(null, java.util.Map.of(builtins.getFirst().id(), builtins.getFirst()));
            assertEquals(1, HotPotTracks.all(false).size());
            assertEquals(3, HotPotTracks.all(true).size());
        } finally {
            HotPotTracks.stop();
            HotPotTracks.clearClient();
        }
        assertEquals(builtins, HotPotTracks.all(true));
        assertEquals(builtins, HotPotTracks.all(false));
    }

    // mryt233 改：调用原版 Slot.tryRemove / SWAP，不能直接调 grantTakeXp 代替玩家操作。
    private static void checkMenuXp(net.minecraft.world.inventory.ClickType action, int button) {
        var world = new Batch1ALevel(false);
        var p = player(world);
        var stove = new Stove(world);
        var menu = new HotPotScreenHandler(2, p.getInventory(), stove);
        stove.slots.replaceCooked(0, new ItemStack(Items.COOKIE));
        stove.slots.xpValue()[0] = .15F;
        menu.clicked(0, button, action, p);
        assertTrue(stove.getItem(0).isEmpty());
        assertEquals(.15F, stove.slots.pendingXp(), .00001F);
        assertFalse(stove.slots.cooked()[0]);
        assertEquals(0F, stove.slots.xpValue()[0]);
        assertEquals(1, p.getInventory().countItem(Items.COOKIE) + menu.getCarried().getCount());
        menu.getSlot(0).onTake(p, new ItemStack(Items.COOKIE));
        assertEquals(.15F, stove.slots.pendingXp(), .00001F);
    }

    @Test void pickupPreservesCookedCredit() {
        checkMenuXp(net.minecraft.world.inventory.ClickType.PICKUP, 0);
    }

    @Test void rightPickupPreservesCookedCredit() {
        checkMenuXp(net.minecraft.world.inventory.ClickType.PICKUP, 1);
    }

    @Test void hotbarSwapPreservesCookedCredit() {
        checkMenuXp(net.minecraft.world.inventory.ClickType.SWAP, 2);
    }

    @Test void quickTransferStillCreditsOnce() {
        checkMenuXp(net.minecraft.world.inventory.ClickType.QUICK_MOVE, 0);
    }

    @Test void oldMenuCannotInsertAfterPotRemoved() {
        var world = new Batch1ALevel(false);
        var p = player(world);
        var stove = new Stove(world);
        var menu = new HotPotScreenHandler(2, p.getInventory(), stove);
        assertTrue(menu.stillValid(p));
        stove.material = null;
        assertFalse(menu.stillValid(p));
        assertFalse(menu.getSlot(0).mayPlace(new ItemStack(Items.CARROT)));
        assertTrue(new StoveScreenHandler(3, p.getInventory(), stove).stillValid(p));
    }

    @Test void reattachingIdenticalPotDoesNotReviveOldMenu() {
        var world = new Batch1ALevel(false);
        var p = player(world);
        var stove = new Stove(world);
        var menu = new HotPotScreenHandler(2, p.getInventory(), stove);
        var fuel = new StoveScreenHandler(3, p.getInventory(), stove);
        assertTrue(menu.stillValid(p));
        stove.generation++;
        assertFalse(menu.stillValid(p));
        assertTrue(fuel.stillValid(p));
        var other = player(new Batch1ALevel(false));
        assertFalse(fuel.stillValid(other));
        fuel.getSlot(0).set(new ItemStack(Items.COAL));
        assertTrue(fuel.quickMoveStack(other, 0).isEmpty());
        assertEquals(1, fuel.getSlot(0).getItem().getCount());
        menu.getSlot(0).set(new ItemStack(Items.CARROT));
        menu.clicked(0, 0, net.minecraft.world.inventory.ClickType.PICKUP, p);
        assertTrue(menu.getCarried().isEmpty());
        assertEquals(1, stove.getItem(0).getCount());
        assertTrue(new HotPotScreenHandler(4, p.getInventory(), stove).stillValid(p));
    }

    @Test void sameCoordinatesAreNotSameInventory() {
        var world = new Batch1ALevel(false);
        var p = player(world);
        var stove = new Stove(world);
        var menu = new HotPotScreenHandler(2, p.getInventory(), stove);
        assertFalse(menu.stillValid(player(new Batch1ALevel(false))));
        stove.material = HotPotMaterial.IRON;
        assertFalse(menu.stillValid(p));
        stove.material = HotPotMaterial.COPPER;
        new Stove(world);
        assertFalse(menu.stillValid(p));
    }

    @Test void shiftMergeCannotFeedNonFuelAlreadyInStove() {
        var world = new Batch1ALevel(false);
        var p = player(world);
        var stove = new Stove(world);
        var menu = new StoveScreenHandler(2, p.getInventory(), stove);
        menu.getSlot(0).set(new ItemStack(Items.STONE));
        menu.getSlot(1).set(new ItemStack(Items.STONE, 5));
        assertTrue(menu.quickMoveStack(p, 1).isEmpty());
        assertEquals(1, menu.getSlot(0).getItem().getCount());
        assertEquals(5, menu.getSlot(1).getItem().getCount());
        assertFalse(menu.quickMoveStack(p, 0).isEmpty());
    }

    @Test void platedBowlCannotSpendSauceOrLoseContents() {
        var level = new Batch1ALevel(false);
        var p = player(level);
        var station = new SauceStationBlockEntity(BlockEntityType.BARREL, BlockPos.ZERO, Blocks.BARREL.defaultBlockState());
        station.rawInventory().setItem(0, new ItemStack(Items.APPLE));
        assertNotNull(station.kindDef(0));
        var bowl = new ItemStack(Items.BOWL);
        bowl.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(new ItemStack(Items.CARROT))));
        p.setItemInHand(InteractionHand.MAIN_HAND, bowl);
        int before = station.available(0);
        station.serve(p, InteractionHand.MAIN_HAND, 0);
        assertEquals(before, station.available(0));
        assertTrue(HotPotBlock.isPlate(p.getMainHandItem()));
    }

    @Test void savedPortionsNeverAliasLiveInventory() {
        var station = new SauceStationBlockEntity(BlockEntityType.BARREL, BlockPos.ZERO, Blocks.BARREL.defaultBlockState());
        var tag = new CompoundTag();
        var regs = new Batch1ALevel(false).registryAccess();
        tag.putIntArray("Portions", new int[]{3, -1});
        station.loadAdditional(tag, regs);
        var saved = new CompoundTag();
        station.saveAdditional(saved, regs);
        station.loadAdditional(new CompoundTag(), regs);
        assertEquals(3, saved.getIntArray("Portions")[0]);
        assertEquals(0, saved.getIntArray("Portions")[1]);
    }

    @Test void lootWorkersUseReloadedServerEvenWithOldClient(@TempDir Path dir) throws Exception {
        Config.init(dir, false);
        try {
            Config.acceptServer(Config.clientSyncSnapshot());
            boolean old = Config.cropsReplaceGrass();
            Files.writeString(dir.resolve(HotPot.MOD_ID + ".json"), """
                {"loot":{"chicken":{"chicken_feet":{"chance":0.314}}},"mode":{"crops_replace_grass":%s}}
                """.formatted(!old));
            assertTrue(Config.reload().warnings().isEmpty());
            var worker = new FutureTask<>(() -> {
                assertEquals(0.314F, Config.lootChickenFeetChance());
                assertEquals(!old, Config.cropsReplaceGrass());
                return null;
            });
            Thread.ofPlatform().start(worker);
            worker.get();
        } finally {
            Config.clearClient();
            Config.setServer(null);
        }
    }
}
