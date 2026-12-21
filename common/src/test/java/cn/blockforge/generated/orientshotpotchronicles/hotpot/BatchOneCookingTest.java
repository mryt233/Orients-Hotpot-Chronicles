// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import java.nio.file.Path;
import java.util.UUID;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class BatchOneCookingTest {
    @BeforeAll static void bootstrap() { Opt3AttributesTest.bootstrapMinecraft(); }

    @Test void durationIsNotLimitedByTheUiScale() {
        for (int ticks : new int[]{200, 1000, 1001, 10000}) {
            for (float power : new float[]{0.1F, 1F, 2F}) {
                var slots = new HotPotSlots(null); slots.cookDur()[0] = ticks;
                int expected = (int) Math.ceil(ticks / (double) power);
                for (int i = 1; i < expected; i++) slots.advanceCook(0, power, 1F);
                assertTrue(slots.doneness()[0] < HotPotCooking.FULL_DONE);
                slots.advanceCook(0, power, 1F);
                assertEquals(HotPotCooking.FULL_DONE, slots.doneness()[0], ticks + " @ " + power);
            }
        }
    }
    @Test void rateChangesDoNotDiscardPartialHeat() {
        var slots = new HotPotSlots(null); slots.cookDur()[0] = 10000;
        for (int i = 0; i < 101; i++) slots.advanceCook(0, 1, 1);
        for (int i = 0; i < 49; i++) slots.advanceCook(0, 2, 1);
        assertEquals(19, slots.doneness()[0]); assertEquals(.9, slots.fraction()[0], 1e-8);
        slots.resetSlot(0, ItemStack.EMPTY); assertEquals(0, slots.fraction()[0]);
    }
    @Test void customCoalKeepsGradeAndMayBeDisabled(@TempDir Path dir) {
        var fuel = new ItemStack(Items.AMETHYST_SHARD);
        HotPotFuel.registerCustomSource(fuel.getItem(), HotPotFuel.COAL);
        Config.init(dir, true);
        try {
            for (int ticks : new int[]{7, 0}) {
                var doc = Config.defaultsCopy(); doc.getAsJsonObject("fuel").getAsJsonObject("coal").addProperty("burn_ticks", ticks);
                Config.saveAndReload(doc);
                assertEquals(ticks, HotPotFuel.burnTicksOf(fuel));
                assertEquals(HotPotFuel.COAL, HotPotFuel.gradeOf(fuel, ticks));
                assertEquals(ticks > 0, HotPotFuel.isFuel(fuel));
                assertEquals(1600, HotPotFuel.burnTicksOf(new ItemStack(Items.COAL)));
            }
        } finally { Config.saveAndReload(Config.defaultsCopy()); }
    }
    @Test void onlyARealServingFromTheHotSideCanBurn() throws Exception {
        var player = Phase4FurnitureTest.StubPlayer.withTool(ItemStack.EMPTY);
        var pot = new TestPot(); int[] awards = {0}; float[] health = {20};
        var uid = UUID.randomUUID();
        java.util.function.Consumer<net.minecraft.world.entity.player.Player> scald = p ->
            HotPotScald.apply(uid, 7, 20, 1F, true, false, () -> { health[0]--; return true; }, () -> awards[0]++);
        pot.slots.ingredients().setItem(0, new ItemStack(Items.CARROT));
        assertTrue(HotPotFoodOps.collectShown(pot, player, 0, scald)); // 生菜只消费点击，不交付。
        assertEquals(0, pot.transfers);
        pot.slots.cooked()[0] = true;
        pot.portions = 0;
        assertFalse(HotPotFoodOps.collectShown(pot, player, 0, scald));
        pot.portions = 1; pot.heated = false;
        assertTrue(HotPotFoodOps.collectShown(pot, player, 0, scald));
        pot.heated = true; pot.base = SoupIds.EMPTY;
        assertTrue(HotPotFoodOps.collectShown(pot, player, 0, scald));
        pot.base = 0;
        assertTrue(HotPotFoodOps.collectShown(pot, Phase4FurnitureTest.StubPlayer.withTool(new ItemStack(Items.BOWL)), 0, scald));
        assertEquals(20, health[0]); assertEquals(0, awards[0]);
        assertTrue(HotPotFoodOps.collectShown(pot, player, 0, scald));
        assertEquals(19, health[0]); assertEquals(1, awards[0]);
        HotPotScald.leave(uid);
    }

    private static final class TestPot extends HotPotBlockEntity {
        int portions = 1, base = 0, transfers;
        boolean heated = true;
        TestPot() { super(net.minecraft.world.level.block.entity.BlockEntityType.FURNACE,
            net.minecraft.core.BlockPos.ZERO, net.minecraft.world.level.block.Blocks.FURNACE.defaultBlockState()); }
        @Override public PotLayout layout() { return PotLayout.NINE_GRID; }
        @Override int shownIn(net.minecraft.world.entity.player.Player p, int cell) { return 0; }
        @Override public boolean isHeated() { return heated; }
        @Override public int baseOfSide(int side) { return base; }
        @Override int transferCookedSlot(net.minecraft.world.entity.player.Player p, int slot) { transfers++; return portions; }
        @Override void finishCollection() { }
    }

    @Test void partialCookRoundTripsWithOptionalLegacyFallback() {
        var pot = new TestPot(); var regs = net.minecraft.core.RegistryAccess.fromRegistryOfRegistries(
            net.minecraft.core.registries.BuiltInRegistries.REGISTRY);
        pot.slots.doneness()[0] = 42; pot.slots.fraction()[0] = .375;
        var tag = new net.minecraft.nbt.CompoundTag(); HotPotStorage.write(pot, tag, regs);
        var next = new TestPot(); HotPotStorage.read(next, tag, regs);
        assertEquals(42, next.slots.doneness()[0]); assertEquals(.375, next.slots.fraction()[0]);
        tag.remove("DonenessFraction"); HotPotStorage.read(next, tag, regs);
        assertEquals(42, next.slots.doneness()[0]); assertEquals(0, next.slots.fraction()[0]);
    }

    @Test void timingSnapshotSurvivesReloadAndOldSavesRecover() {
        var pot = new TestPot();
        var regs = net.minecraft.core.RegistryAccess.fromRegistryOfRegistries(net.minecraft.core.registries.BuiltInRegistries.REGISTRY);
        pot.slots.ingredients().setItem(0, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.CARROT));
        pot.slots.cookDur()[0] = 417;
        pot.slots.overcookTotal()[0] = 800;
        var tag = new net.minecraft.nbt.CompoundTag();
        HotPotStorage.write(pot, tag, regs);
        pot.slots.cookDur()[0] = 100;
        var next = new TestPot();
        HotPotStorage.read(next, tag, regs);
        next.slots.recomputeCookTimes();
        assertEquals(417, next.slots.cookDur()[0]);
        assertEquals(800, next.slots.overcookTotal()[0]);
        tag.remove("CookDuration");
        tag.remove("OvercookTotal");
        HotPotStorage.read(next, tag, regs);
        assertEquals(0, next.slots.cookDur()[0]);
        next.slots.recomputeCookTimes();
        assertTrue(next.slots.cookDur()[0] > 0);
    }

    @Test void rejectedRemovalDoesNotDeliver() {
        int[] delivered = {0};
        assertFalse(HotPotPack.removeAndDeliver(() -> false, () -> delivered[0]++));
        assertEquals(0, delivered[0]);
        assertTrue(HotPotPack.removeAndDeliver(() -> true, () -> delivered[0]++));
        assertEquals(1, delivered[0]);
    }
    @Test void burnsRequireHealthLossAndShareCooldownAcrossPots() {
        var player = UUID.randomUUID(); int[] events = {0, 0};
        java.util.function.BooleanSupplier hurt = () -> { events[0]++; return true; };
        Runnable award = () -> events[1]++;
        HotPotScald.apply(player, 1, 20, 1, true, true, hurt, award);
        HotPotScald.apply(player, 2, 20, 1, false, false, hurt, award);
        HotPotScald.apply(player, 3, 20, 0, true, false, hurt, award);
        HotPotScald.apply(player, 4, 20, 1, true, false, () -> false, award);
        assertArrayEquals(new int[]{0, 0}, events);
        for (int tick : new int[]{5, 6, 24, 25}) HotPotScald.apply(player, tick, 20, 1, true, false, hurt, award);
        assertArrayEquals(new int[]{2, 2}, events);
        HotPotScald.leave(player);
        HotPotScald.apply(player, 26, 20, 1, true, false, hurt, award);
        assertArrayEquals(new int[]{3, 3}, events);
        HotPotScald.clear();
    }
}
