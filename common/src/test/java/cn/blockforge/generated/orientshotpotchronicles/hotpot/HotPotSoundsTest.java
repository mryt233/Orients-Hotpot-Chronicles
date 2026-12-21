// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HotPotSoundsTest {
    @BeforeAll static void bootstrap() { Opt3AttributesTest.bootstrapMinecraft(); }

    private record Played(String event, float volume, float pitch) { }

    private static final class SoundLevel extends Opt4gTableObjectsTest.RecordingLevel {
        final List<Played> actions = new ArrayList<>();
        int tick, bubbles, pops, removals;
        boolean loaded = true;
        BlockEntity atSource;

        @Override public boolean hasChunkAt(BlockPos pos) { return loaded; }
        @Override public BlockEntity getBlockEntity(BlockPos pos) {
            assertTrue(loaded, "must not load missing chunks for a tail");
            return atSource;
        }
        @Override public boolean removeBlock(BlockPos pos, boolean moving) { removals++; return true; }

        SoundLevel(boolean client) { super(client); }

        @Override public void playSound(Player except, BlockPos pos, SoundEvent event, SoundSource source,
                                        float volume, float pitch) {
            assertNull(except);
            assertEquals(SoundSource.BLOCKS, source);
            actions.add(new Played(event.getLocation().getPath(), volume, pitch));
        }

        @Override public void playLocalSound(double x, double y, double z, SoundEvent event, SoundSource source,
                                             float volume, float pitch, boolean distanceDelay) {
            assertEquals(SoundSource.BLOCKS, source);
            assertFalse(distanceDelay);
            if (event == SoundEvents.BUBBLE_COLUMN_BUBBLE_POP) {
                assertEquals(0.35F, volume, 1e-6F);
                assertTrue(pitch >= 0.55F && pitch <= 0.91F);
                bubbles++;
            } else {
                assertSame(SoundEvents.LAVA_POP, event);
                assertEquals(0.25F, volume);
                assertTrue(pitch >= 0.8F && pitch <= 1.21F);
                pops++;
            }
        }
    }

    private static final class Pot extends HotPotBlockEntity {
        boolean soup = true;
        Pot() { super(BlockEntityType.FURNACE, BlockPos.ZERO, Blocks.FURNACE.defaultBlockState()); }
        @Override public boolean hasPot() { return true; }
        @Override public boolean hasFire() { return true; }
        @Override public boolean hasSoup() { return soup; }
    }

    @Test void boilIsLocalPerPotAndStopsWithoutSoup() {
        var world = new SoundLevel(true);
        world.random.setSeed(20261217L);
        var first = new Pot();
        for (; world.tick < 3000; world.tick++) {
            HotPotEffects.tick(first, world, BlockPos.ZERO, first.getBlockState(), 1F);
        }
        assertTrue(world.actions.isEmpty());
        assertTrue(world.bubbles > 0 && world.pops > 0);
        int count = world.bubbles + world.pops;
        first.soup = false;
        for (int i = 0; i < 1000; i++) HotPotEffects.tick(first, world, BlockPos.ZERO, first.getBlockState(), 1F);
        assertEquals(count, world.bubbles + world.pops);
    }

    private static final class Stove extends StoveBlockEntity {
        HotPotMaterial material;
        int loads;
        Stove(SoundLevel level) {
            super(BlockEntityType.FURNACE, BlockPos.ZERO, Blocks.FURNACE.defaultBlockState());
            setLevel(level);
            level.atSource = this;
        }
        @Override public boolean hasPot() { return material != null; }
        @Override public HotPotMaterial potMaterial() { return material; }
        @Override public boolean attachPot(HotPotMaterial incoming, Direction.Axis axis) {
            if (hasPot()) return false;
            material = incoming;
            return true;
        }
        @Override public void loadPotContents(ItemStack stack) { loads++; }
    }

    @Test void bothMountPathsRequireSuccessAndOnlyConversionMutesVanilla() {
        var world = new SoundLevel(false);
        var stove = new Stove(world);
        var pos = BlockPos.ZERO.above();
        assertTrue(stove.mountPot(HotPotMaterial.IRON, Direction.Axis.X, ItemStack.EMPTY));
        assertFalse(stove.mountPot(HotPotMaterial.COPPER, Direction.Axis.X, ItemStack.EMPTY));
        assertEquals(1, stove.loads);
        assertEquals(List.of(new Played("block.anvil.land", 0.3F, 1.5F)), world.actions);
        assertFalse(HotPotBlockItem.suppressPlacementSound());
        HotPotBlockItem.duringPlacement(world, pos, () -> {
            HotPotBlock.mountAboveStove(world, pos, stove, HotPotMaterial.COPPER, Direction.Axis.X, ItemStack.EMPTY);
            assertFalse(HotPotBlockItem.suppressPlacementSound());
            assertEquals(0, world.removals);
            stove.material = null;
            HotPotBlock.mountAboveStove(world, pos, stove, HotPotMaterial.COPPER, Direction.Axis.X, ItemStack.EMPTY);
            assertTrue(HotPotBlockItem.suppressPlacementSound());
            assertEquals(1, world.removals);
            assertEquals(2, stove.loads);
            assertEquals(2, world.actions.size());
            assertEquals(world.actions.get(0), world.actions.get(1));
            assertThrows(IllegalStateException.class, () -> HotPotBlockItem.duringPlacement(world, pos.above(), () -> {
                HotPotBlockItem.mounted(world, pos);
                assertFalse(HotPotBlockItem.suppressPlacementSound());
                throw new IllegalStateException("nested placement");
            }));
            assertTrue(HotPotBlockItem.suppressPlacementSound());
            return InteractionResult.SUCCESS;
        });
        assertFalse(HotPotBlockItem.suppressPlacementSound());
        var client = new SoundLevel(true);
        var predicted = new Stove(client);
        HotPotBlockItem.duringPlacement(client, pos, () -> {
            HotPotBlock.mountAboveStove(client, pos, predicted, HotPotMaterial.IRON, Direction.Axis.X, ItemStack.EMPTY);
            assertTrue(HotPotBlockItem.suppressPlacementSound());
            assertEquals(0, predicted.loads);
            assertEquals(0, client.removals);
            assertTrue(client.actions.isEmpty());
            return InteractionResult.SUCCESS;
        });
        assertFalse(HotPotBlockItem.suppressPlacementSound());
    }
}
