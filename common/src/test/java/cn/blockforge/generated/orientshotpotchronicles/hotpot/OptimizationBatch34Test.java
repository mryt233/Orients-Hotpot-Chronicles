// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import cn.blockforge.orient.framework.game.MaterialRenderHost;
import java.lang.reflect.Modifier;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OptimizationBatch34Test {
    @BeforeAll static void bootstrap() { Opt3AttributesTest.bootstrapMinecraft(); }

    @Test void tableAndRackPublishWholeImmutableRecordsWithoutChangingDiskKeys() throws Exception {
        assertTrue(Modifier.isVolatile(HotPotTableBlockEntity.class.getDeclaredField("materials").getModifiers()));
        assertTrue(Modifier.isVolatile(PrepRackBlockEntity.class.getDeclaredField("materials").getModifiers()));
        var table = new HotPotTableBlockEntity(BlockPos.ZERO, Blocks.FURNACE.defaultBlockState()) {
            @Override public boolean isValidBlockState(BlockState s) { return true; }
        };
        var rack = new PrepRackBlockEntity(BlockPos.ZERO, Blocks.FURNACE.defaultBlockState()) {
            @Override public boolean isValidBlockState(BlockState s) { return true; }
        };
        TableMaterialData tableA = new TableMaterialData("minecraft:oak_planks", "minecraft:bricks", "old:ring", true, false);
        TableMaterialData tableB = new TableMaterialData("minecraft:birch_planks", "minecraft:tuff", "", false, true);
        CompoundTag rackA = new CompoundTag(), rackB = new CompoundTag();
        rackA.putString("MatTop",tableA.top());
        rackB.putString("MatTop",tableB.top());
        table.setMaterials(tableA);
        rack.loadAdditional(rackA, RegistryAccess.EMPTY);
        TableMaterialData heldTable = material(table), heldRack = material(rack);
        CountDownLatch start = new CountDownLatch(1);
        try (var threads = Executors.newFixedThreadPool(2)) {
            var writer = threads.submit(() -> {
                start.await();
                for (int i = 0; i < 4_000; i++) {
                    table.setMaterials((i & 1) == 0 ? tableA : tableB);
                    rack.loadAdditional((i & 1) == 0 ? rackA : rackB, RegistryAccess.EMPTY);
                }
                return null;
            });
            var reader = threads.submit(() -> {
                start.await();
                for (int i = 0; i < 8_000; i++) {
                    var t = material(table);
                    assertTrue(t.equals(tableA) || t.equals(tableB), "桌面/桌脚必须同一份快照");
                    var r = material(rack);
                    assertTrue(r.top().equals(tableA.top()) || r.top().equals(tableB.top()));
                    assertTrue(r.base().isEmpty());
                    CompoundTag saved = new CompoundTag();
                    table.saveAdditional(saved, RegistryAccess.EMPTY);
                    var expected = saved.getString("Top").equals(tableA.top()) ? tableA : tableB;
                    assertEquals(expected.base(), saved.getString("Base"));
                    assertEquals(expected.legacyRing(), saved.getString("LegacyRing"));
                    assertEquals(expected.topLegacy(), saved.getBoolean("TopLegacy"));
                    assertEquals(expected.baseLegacy(), saved.getBoolean("BaseLegacy"));
                }
                return null;
            });
            start.countDown();
            writer.get(10, TimeUnit.SECONDS);
            reader.get(10, TimeUnit.SECONDS);
        }
        assertSame(tableA,heldTable);
        assertSame(tableB,table.materials());
        assertEquals(tableA.top(),heldRack.top());
        assertEquals(tableB.top(),rack.materials().top());
        var savedRack = new CompoundTag();
        rack.saveAdditional(savedRack, RegistryAccess.EMPTY);
        assertEquals(tableB.top(),savedRack.getString("MatTop"));
    }

    private static TableMaterialData material(MaterialRenderHost host) {
        return assertInstanceOf(TableMaterialData.class, host.materialRenderData());
    }
}
