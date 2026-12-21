// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.adapter.BeIo;
import cn.blockforge.orient.framework.loader.RegistrationApi;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class Batch2BTuningTest {
    @BeforeAll static void bootstrap() { Opt3AttributesTest.bootstrapMinecraft(); }

    private static HolderLookup.Provider registries() {
        return RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
    }

    private static SauceStationBlockEntity station() {
        return new SauceStationBlockEntity(BlockEntityType.BARREL, BlockPos.ZERO, Blocks.BARREL.defaultBlockState());
    }

    @Test void bottomStorageRoundTripsWithoutChangingRawFieldsAndOldTagClearsIt() {
        var regs = registries();
        var old = new CompoundTag();
        var raw = NonNullList.withSize(9, ItemStack.EMPTY);
        raw.set(2, new ItemStack(Items.WHEAT, 8));
        BeIo.write(old, regs, w -> {
            w.putItems(raw);
            w.putIntArray("Portions", new int[]{0,0,2,0,0,0,0,0,0});
            w.putStringList("KindIds", List.of("", "", SauceIds.fullId(Seasoning.MSG.def()), "", "", "", "", "", ""));
        });
        var station = station();
        station.loadAdditional(old, regs);
        assertEquals(18, station.storageInventory().getContainerSize());
        assertTrue(station.storageInventory().isEmpty());
        station.storageInventory().setItem(17, new ItemStack(Items.DIAMOND, 64));
        station.storageInventory().setItem(1, new ItemStack(Items.IRON_PICKAXE));
        var saved = new CompoundTag();
        station.saveAdditional(saved, regs);
        for (String field : List.of("Items", "Portions", "KindIds")) assertEquals(old.get(field), saved.get(field));
        assertTrue(saved.contains("Storage"));
        var loaded = station();
        loaded.loadAdditional(saved, regs);
        assertEquals(64, loaded.storageInventory().getItem(17).getCount());
        assertTrue(loaded.storageInventory().getItem(17).is(Items.DIAMOND));
        assertTrue(loaded.storageInventory().getItem(1).is(Items.IRON_PICKAXE));
        assertEquals(8, loaded.rawInventory().getItem(2).getCount());
        assertFalse(loaded.getUpdateTag(regs).contains("Storage"));
        loaded.loadAdditional(old, regs);
        assertTrue(loaded.storageInventory().isEmpty());
        assertEquals(2, loaded.portions(2));
    }

    @Test void scansFourNonEmptyStacksAndDropsBothInventoriesExactlyOnce() {
        var station = station();
        var stored = station.storageInventory();
        for (int slot : new int[]{1,3,5,11,17}) stored.setItem(slot, new ItemStack(Items.STONE, slot + 1));
        station.rawInventory().setItem(8, new ItemStack(Items.WHEAT, 4));
        assertEquals(List.of(2,4,6,12), SauceStationBlockEntity.firstOccupied(stored).stream().map(ItemStack::getCount).toList());
        stored.removeItemNoUpdate(1);
        assertEquals(List.of(4,6,12,18), SauceStationBlockEntity.firstOccupied(stored).stream().map(ItemStack::getCount).toList());
        var drops = new ArrayList<Container>();
        station.dropInventories(drops::add);
        assertEquals(List.of(station.rawInventory(), stored), drops);
        assertEquals(4, drops.getFirst().getItem(8).getCount());
        assertEquals(18, drops.getLast().getItem(17).getCount());
        var menu = new SauceStorageMenu(1, new Inventory(null), station);
        assertEquals(54, menu.slots.size());
        assertTrue(menu.getSlot(17).mayPlace(new ItemStack(Items.DIAMOND)));
        assertEquals(64, menu.getSlot(17).getMaxStackSize(new ItemStack(Items.DIAMOND)));
        assertEquals(1, menu.getSlot(17).getMaxStackSize(new ItemStack(Items.IRON_PICKAXE)));
        var oversized = new ItemStack(Items.PAPER, 80);
        oversized.set(DataComponents.MAX_STACK_SIZE, 99);
        assertEquals(64, menu.getSlot(17).getMaxStackSize(oversized));
        stored.setItem(2, oversized);
        assertEquals(64, stored.getItem(2).getCount());
    }

    @Test void storageEdgeUsesTheBaseAndShelfCellsStayInsideBothAxes() {
        BlockPos pos = new BlockPos(20,77,20);
        double edge = pos.getY() + 9.9 / 16;
        assertTrue(SauceStationBlock.isStorageHit(pos, new Vec3(20.5, Math.nextDown(edge), 20.5)));
        assertFalse(SauceStationBlock.isStorageHit(pos, new Vec3(20.5, edge, 20.5)));
        assertFalse(SauceStationBlock.isStorageHit(pos, new Vec3(20.5, 78.2, 20.5)));
        assertNull(SauceStationGeometry.Style.CABINET.layout().shelf());
        var shelf = SauceStationGeometry.Style.OPEN.layout().shelf();
        assertTrue(shelf.centerX(0) > shelf.centerX(1));
        assertTrue(shelf.centerZ(0) < shelf.centerZ(2));
        for (int i = 0; i < 4; i++) {
            assertTrue(shelf.centerX(i) - 2.4 > shelf.x0() && shelf.centerX(i) + 2.4 < shelf.x1());
            assertTrue(shelf.centerZ(i) - 2.4 > shelf.z0() && shelf.centerZ(i) + 2.4 < shelf.z1());
        }
        assertTrue(shelf.floor() + .14 + 4.25 + .76 < shelf.ceiling());
    }

    @Test void manualOffClearsActiveFireButNotQueuedFuelAndSurvivesReload() {
        var regs = registries();
        var stove = new StoveBlockEntity(BlockEntityType.FURNACE, BlockPos.ZERO, Blocks.FURNACE.defaultBlockState());
        var old = new CompoundTag();
        BeIo.write(old, regs, w -> {
            w.putInt("BurnTicks", 900); w.putInt("BurnTotal", 1600); w.putInt("FuelType", 1);
            w.child("Fuel").putItems(List.of(new ItemStack(Items.COAL, 4)));
        });
        stove.loadAdditional(old, regs);
        assertFalse(stove.manualOff());
        assertTrue(stove.burning());
        stove.setManualOff(true);
        assertTrue(stove.manualOff());
        assertFalse(stove.burning());
        assertEquals(0, stove.burnTicks());
        assertEquals(0, stove.burnTotal());
        assertEquals(-1, stove.fuelType());
        assertEquals(4, stove.fuelInventory().getItem(0).getCount());
        var saved = new CompoundTag();
        stove.saveAdditional(saved, regs);
        saved.putBoolean("IdleFlame", true); // 读到不一致的旧字段也不能复燃。
        saved.putInt("BurnTicks", 400);
        stove.loadAdditional(saved, regs);
        assertTrue(stove.manualOff());
        assertFalse(stove.burning());
        assertFalse(stove.idle());
        stove.setManualOff(false);
        assertFalse(stove.manualOff());
        assertFalse(stove.burning()); // 点按钮不直接吞煤；下一游戏刻按原条件点燃。
        assertEquals(4, stove.fuelInventory().getItem(0).getCount());
    }

    // mryt233 改：真实轮廓命中的柜式台沿在阈值，开放架台身可在阈值两侧分别命中。
    @Test void clippedStationSurfacesRouteToStorageOrOverviewAtTheBaseThreshold() {
        BlockPos pos = new BlockPos(20, 77, -20);
        var cabinet = SauceStationGeometry.Style.CABINET.layout();
        var open = SauceStationGeometry.Style.OPEN.layout();
        var north = net.minecraft.core.Direction.NORTH;
        Vec3 edge = Vec3.atLowerCornerOf(pos).add(8 / 16.0, 9.9 / 16, .3 / 16);
        var top = cabinet.outline(north, false).clip(edge.add(0, .4, 0), edge.add(0, -.2, 0), pos);
        assertNotNull(top);
        assertEquals(edge.y, top.getLocation().y, 1e-10);
        assertFalse(SauceStationBlock.isStorageHit(pos, top.getLocation()));
        for (double y : new double[]{9.8, 10}) {
            Vec3 front = Vec3.atLowerCornerOf(pos).add(.5, y / 16, -.5);
            var hit = open.outline(north, false).clip(front, front.add(0, 0, 1), pos);
            assertNotNull(hit);
            assertEquals(y < 9.9, SauceStationBlock.isStorageHit(pos, hit.getLocation()));
        }
    }

    @Test void stoveMenuSeparatesDecorativeFlameFromActualFuelUse() {
        var regs = registries();
        var stove = new StoveBlockEntity(BlockEntityType.FURNACE, BlockPos.ZERO, Blocks.FURNACE.defaultBlockState());
        var menu = new StoveScreenHandler(1, new Inventory(null), stove);
        assertFalse(menu.hasHearthFlame());
        var nbt = new CompoundTag();
        nbt.putBoolean("IdleFlame", true);
        stove.loadAdditional(nbt, regs);
        assertEquals(0F, menu.burnRatio());
        assertFalse(menu.hasBurningFuel());
        assertTrue(menu.hasHearthFlame());
        nbt.putBoolean("IdleFlame", false);
        nbt.putInt("BurnTicks", 1);
        nbt.putInt("BurnTotal", 1);
        nbt.putInt("FuelType", 1);
        stove.loadAdditional(nbt, regs);
        assertTrue(menu.hasBurningFuel());
        assertEquals(1F, menu.burnRatio());
        stove.setManualOff(true);
        assertFalse(menu.hasBurningFuel());
        assertFalse(menu.hasHearthFlame());
        assertEquals(0F, menu.burnRatio());
    }

    @Test void registrationKeepsBothRecordingsBeforeVanillaAliases() {
        var output = new LinkedHashMap<ResourceLocation, SoundEvent>();
        RegistrationApi.SoundRegistrar sink = (id, event) -> {
            assertNull(output.put(id, event));
            return event;
        };
        var registration = (RegistrationApi) Proxy.newProxyInstance(getClass().getClassLoader(),
            new Class<?>[]{RegistrationApi.class}, (proxy, method, args) -> {
                assertEquals("sounds", method.getName());
                return sink;
            });
        HotPotSounds.register(registration);
        // mryt233 改：仅登记两组专属音轨。
        assertEquals(2, output.size());
        assertEquals(List.of(HotPot.id("board_pound"), HotPot.id("cup_cheers")), List.copyOf(output.keySet()));
        output.forEach((id, sound) -> assertEquals(id, sound.getLocation()));
        assertSame(HotPotSounds.BOARD_POUND, output.get(HotPot.id("board_pound")));
        assertSame(HotPotSounds.CUP_CHEERS, output.get(HotPot.id("cup_cheers")));
    }
}
