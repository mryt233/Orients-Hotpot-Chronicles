// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import java.nio.file.Path;
import com.google.gson.JsonObject;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class BatchOneMigrationTest {
    @BeforeAll static void bootstrap() { Opt3AttributesTest.bootstrapMinecraft(); }

    @Test void invalidSauceUsesIdentityAcrossCompartmentsAndIsIdempotent() {
        var regs = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
        for (int slot : new int[]{0, 6, 20, 40}) {
            var inventory = new Inventory(null);
            var neighbor = new ItemStack(Items.APPLE, 31);
            neighbor.set(DataComponents.CUSTOM_NAME, Component.literal("留在原格"));
            var before = neighbor.save(regs);
            int other = slot == 0 ? 1 : 0;
            inventory.setItem(other, neighbor);
            var tracked = new ItemStack(Items.STICK);
            inventory.setItem(slot, tracked);
            DippingSauceItem.replaceInvalid(inventory, tracked, 2);
            assertSame(tracked, inventory.getItem(slot));
            DippingSauceItem.replaceInvalid(inventory, tracked.copy(), 0);
            assertSame(tracked, inventory.getItem(slot));
            DippingSauceItem.replaceInvalid(inventory, tracked, 0);
            var bowl = inventory.getItem(slot);
            assertTrue(bowl.is(Items.BOWL));
            DippingSauceItem.replaceInvalid(inventory, tracked, 0);
            assertSame(bowl, inventory.getItem(slot));
            assertEquals(before, inventory.getItem(other).save(regs));
        }
    }

    @Test void legacyTableKeepsCountNameAndComponentOverrides() {
        var stack = new ItemStack(Items.OAK_PLANKS, 17);
        stack.set(DataComponents.CUSTOM_NAME, Component.literal("旧桌"));
        stack.set(DataComponents.REPAIR_COST, 7);
        var type = net.minecraft.core.component.DataComponentType.<TableMaterialData>builder()
            .persistent(TableMaterialData.CODEC).build();
        var preset = TableMaterialData.fromLegacyPreset(TableMaterials.legacyPresets().get("oak_hotpot_table"), false);
        var result = TableMigration.copyToTable(stack, Items.SPRUCE_PLANKS, type, preset);
        assertTrue(result.get(type).topLegacy());
        assertEquals(preset, result.get(type));
        assertTrue(result.is(Items.SPRUCE_PLANKS));
        assertEquals(17, result.getCount());
        assertEquals(7, result.get(DataComponents.REPAIR_COST));
        assertEquals("旧桌", result.getHoverName().getString());
    }

    @Test void retiredWaterAloneIsClearedOnBothReads() throws Exception {
        var regs = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
        for (String fluid : new String[]{"water", "soymilk", "third_party:water"}) {
            var tag = new CompoundTag(); tag.putString("Fluid", fluid); tag.putInt("FluidUses", fluid.startsWith("third_party:") ? 7 : 1);
            tag.putString("third_party:batch", "v3");
            var vat = Phase3ProcessingTest.allocateVat();
            for (int pass = 0; pass < 2; pass++) {
                vat.loadAdditional(tag, regs);
                assertEquals(fluid.equals("water") ? "" : fluid, vat.fluid());
                assertEquals(fluid.equals("water") ? 0 : fluid.equals("soymilk") ? 1 : 7, vat.fluidUses());
                assertEquals(fluid.equals("water"), vat.canReceiveSoymilk());
                tag = new CompoundTag(); vat.saveAdditional(tag, regs);
                assertEquals("v3", tag.getString("third_party:batch"));
                assertFalse(vat.getUpdateTag(regs).contains("third_party:batch"));
            }
        }
    }

    @Test void localDisplayEditsDoNotRequestAnAuthorityBroadcast() {
        var before = Config.defaultsCopy();
        var edited = before.deepCopy();
        edited.getAsJsonObject("rack").addProperty("rack_max_visual_items", 1);
        edited.getAsJsonObject("client").addProperty("particle_intensity", 29);
        assertFalse(Config.hasAuthorityChanges(Config.editedChanges(before, edited)));
        edited.getAsJsonObject("rack").addProperty("override_max_stack", 31);
        assertTrue(Config.hasAuthorityChanges(Config.editedChanges(before, edited)));
        var wire = Config.clientSyncSnapshot();
        assertFalse(wire.has("client"));
        if (wire.has("worldgen")) assertEquals(java.util.Set.of("wild_crop_density_multiplier"),
            wire.getAsJsonObject("worldgen").keySet());
        if (wire.has("rack")) assertFalse(wire.getAsJsonObject("rack").has("rack_max_visual_items"));
    }

    @Test void savingParticlesAfterStopKeepsEveryOtherLeaf(@TempDir Path dir) {
        SoupBase.values(); Config.init(dir, false);
        JsonObject values = Config.defaultsCopy();
        values.getAsJsonObject("soup_speed").addProperty("clear", 2.0);
        values.getAsJsonObject("worldgen").addProperty("wild_crops_enabled", false);
        Config.saveAndReload(values);
        var before = Config.editableCopy(); Config.setServer(null);
        var edited = Config.editableCopy(); edited.getAsJsonObject("client").addProperty("particle_intensity", 29);
        Config.saveAndReload(edited);
        before.getAsJsonObject("client").addProperty("particle_intensity", 29);
        var after = Config.editableCopy();
        assertFalse(after.getAsJsonObject("worldgen").get("wild_crops_enabled").getAsBoolean());
        assertEquals(2.0, after.getAsJsonObject("soup_speed").get("clear").getAsDouble());
        assertEquals(com.google.gson.JsonParser.parseString(before.toString()),
            com.google.gson.JsonParser.parseString(after.toString()));
    }
}
