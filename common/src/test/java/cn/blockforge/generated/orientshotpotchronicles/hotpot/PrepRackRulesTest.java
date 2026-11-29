// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class PrepRackRulesTest {
    @BeforeAll static void bootstrap() { SharedConstants.tryDetectVersion(); Bootstrap.bootStrap(); }
    private static ResourceLocation id(String id) { return ResourceLocation.parse(id); }
    private static RackRuleDef def(String id,String json) {
        return RackRuleDef.parse(id(id),JsonParser.parseString(json).getAsJsonObject());
    }

    @Test void exactBeatsTagAndCategoryRegardlessOfPriority() {
        var item=id("minecraft:bread");
        var tag=def("example:high", "{\"tag\":\"#example:foods\",\"priority\":900,\"max_stack\":8}");
        var exact=def("example:one", "{\"item\":\"minecraft:bread\",\"layout\":\"row_depth\",\"max_stack\":16,\"overrides\":{\"desktop\":{\"max_stack\":12}}}");
        var fallback=def("example:food", "{\"category\":\"food\",\"max_stack\":3}");
        var tags=new ArrayList<>(List.of(item,id("minecraft:carrot")));
        var snapshot=RackRules.compile(5,List.of(tag,fallback,exact),i->true,i->tags);
        tags.clear();
        var roundTrip=RackRules.Snapshot.fromJson(snapshot.toJson());
        assertEquals(snapshot,roundTrip);
        assertEquals(16,roundTrip.resolve(item,RackRuleDef.Category.FOOD,PrepRackBlock.Kind.MULTI_TIER).maxStack());
        var desk=roundTrip.resolve(item,RackRuleDef.Category.FOOD,PrepRackBlock.Kind.DESKTOP);
        assertEquals(12,desk.maxStack());
        assertEquals(RackRuleDef.Layout.ROW_DEPTH,desk.layout());
        assertEquals(8,roundTrip.resolve(id("minecraft:carrot"),RackRuleDef.Category.FOOD,PrepRackBlock.Kind.MULTI_TIER).maxStack());
        assertEquals(3,roundTrip.resolve(id("minecraft:fish"),RackRuleDef.Category.FOOD,PrepRackBlock.Kind.MULTI_TIER).maxStack());
    }

    @Test void rejectInvalidSyntaxCountsAndIndices() {
        for (String json : List.of("{\"category\":\"other\",\"max_stack\":65}","{\"category\":\"food\",\"max_visual\":17}",
            "{\"category\":\"food\",\"max_stack\":2.5}","{\"category\":\"food\",\"scale\":1e90}",
            "{\"item\":\"minecraft:apple\",\"tag\":\"#example:all\"}","{\"category\":\"food\",\"layout\":\"popup\"}")) {
            assertThrows(RuntimeException.class,()->def("example:test",json));
        }
        assertThrows(IllegalArgumentException.class,()->RackRules.Snapshot.fromJson(
            "{\"revision\":1,\"items\":{\"minecraft:bread\":0},\"profiles\":[],\"categories\":{}}"));
    }

    @Test void clientReplacesAtomicallyButRejectsBrokenOrOldGeneration() {
        RackRules.clearClient();
        try {
            RackRules.acceptClient(new RackRules.Snapshot(4,List.of(),Map.of(),Map.of()).toJson());
            assertTrue(RackRules.clientReady());
            RackRules.acceptClient("{\"revision\":5}");
            RackRules.acceptClient(new RackRules.Snapshot(0,List.of(),Map.of(),Map.of()).toJson());
            assertTrue(RackRules.clientReady());
        } finally { RackRules.clearClient(); }
        assertFalse(RackRules.clientReady());
    }

    @Test void realItemLimitsAndDifferentComponents() {
        ItemStack bread = new ItemStack(Items.BREAD,5);
        ItemStack named = bread.copy();
        named.set(DataComponents.CUSTOM_NAME,Component.literal("Left"));
        var slots = List.of(named,bread.copyWithCount(2),ItemStack.EMPTY,bread.copyWithCount(7));
        assertEquals(3,PrepRackBlockEntity.insertionSlot(slots,4,bread,12,0,i->i==3?0:i));
        assertEquals(2,PrepRackBlockEntity.insertionSlot(slots,4,bread,2,0,i->i));
        assertEquals(0,PrepRackBlockEntity.insertionSlot(slots,4,named,12,0,i->i));
        assertEquals(-1,PrepRackBlockEntity.insertionSlot(List.of(bread),1,bread,4,0,i->0));
        assertEquals(1,RackRules.capacity(null,new ItemStack(Items.IRON_PICKAXE),PrepRackBlock.Kind.HANGING));
    }

    @Test void bothHangingMountsHaveTwoSeparateCellsAtTheRealTips() {
        for (var mount : PrepRackBlock.Mount.values()) {
            var a = PrepRackGeometry.cell(PrepRackBlock.Kind.HANGING, mount, 0);
            var b = PrepRackGeometry.cell(PrepRackBlock.Kind.HANGING, mount, 1);
            assertEquals(7.0, (b.x() - a.x()) * 16, 1e-8);
            assertEquals(9.0, a.top() * 16, 1e-8);
            assertEquals(8.0, (a.top() - a.floor()) * 16, 1e-8);
            assertFalse(a.box().intersects(b.box()));
            var collision = PrepRackFrames.get(PrepRackBlock.Kind.HANGING, mount, Direction.SOUTH);
            assertEquals(a.top(), collision.min(Direction.Axis.Y), 1e-8);
            assertTrue(PrepRackGeometry.shape(a, Direction.SOUTH, 0).min(Direction.Axis.Y) < collision.min(Direction.Axis.Y));
        }
    }

    @Test void equalShelfClearancesProduceEqualSizesAndRetainSmallItemSize() {
        for (var kind : List.of(PrepRackBlock.Kind.MULTI_TIER, PrepRackBlock.Kind.DESKTOP)) {
            var first = PrepRackGeometry.cell(kind, PrepRackBlock.Mount.WALL, 0);
            var fit = PrepRackDisplay.shelf(first, RackRuleDef.Layout.ROW_DEPTH, 10, .9, .8, .06, .14, .5, .042);
            if (kind == PrepRackBlock.Kind.DESKTOP) {
                assertTrue(fit.count() < 10, "浅桌面架优先保比例而不是挤进更多可视副本");
            }
            for (int slot = 0; slot < kind.slots(); slot++) {
                var cell = PrepRackGeometry.cell(kind, PrepRackBlock.Mount.WALL, slot);
                assertEquals(first.halfWidth(), cell.halfWidth());
                assertEquals(first.halfHeight(), cell.halfHeight());
                assertEquals(first.halfDepth(), cell.halfDepth());
                assertEquals(fit, PrepRackDisplay.shelf(cell, RackRuleDef.Layout.ROW_DEPTH, 10, .9, .8, .06, .14, .5, .042));
                assertTrue(fit.height() * fit.scale() + (fit.count() - 1) * fit.stagger() <= 2 * cell.halfHeight());
            }
            assertEquals(.5, PrepRackDisplay.shelf(first, RackRuleDef.Layout.SINGLE, 1, .15, .10, .06, 0, .5, .042).scale());
        }
    }

    @Test void opaqueHangerBalancesADiagonalToolAndFitsBelowTheHook() {
        var outline = List.of(new PrepRackDisplay.Point(.1, .1), new PrepRackDisplay.Point(.2, .1),
            new PrepRackDisplay.Point(.9, .8), new PrepRackDisplay.Point(.9, .9), new PrepRackDisplay.Point(.8, .9));
        var hanger = PrepRackDisplay.hanger(outline, new PrepRackDisplay.Point(.15, .1), .5, .5, true);
        for (var mount : PrepRackBlock.Mount.values()) {
            var cell = PrepRackGeometry.cell(PrepRackBlock.Kind.HANGING, mount, 0);
            double scale = PrepRackDisplay.hungScale(cell, hanger, .06, .5);
            assertTrue(scale > .4 && scale <= .5);
            var a = hanger.anchor();
            assertTrue(outline.stream().anyMatch(p -> Math.abs(a.x() - p.x()) < 1e-7 && Math.abs(a.y() - p.y()) < 1e-7));
            for (var p : outline) {
                double x = (p.x() - a.x()) * Math.cos(hanger.angle()) - (p.y() - a.y()) * Math.sin(hanger.angle());
                double y = (p.x() - a.x()) * Math.sin(hanger.angle()) + (p.y() - a.y()) * Math.cos(hanger.angle());
                assertTrue(Math.abs(x * scale) < cell.halfWidth());
                assertTrue(cell.top() + y * scale >= cell.floor() - 1e-7 && y < 1e-7);
            }
        }
    }

    @Test void legacyHangingSlotsKeepComponentsAndNeverRepeatDrops() {
        var original = new ItemStack(Items.CARROT, 2);
        var named = new ItemStack(Items.BREAD, 12);
        named.set(DataComponents.CUSTOM_NAME, Component.literal("旧挂架"));
        var overflowA = new ItemStack(Items.BUCKET, 3);
        var overflowB = new ItemStack(Items.APPLE, 5);
        var items = new ArrayList<>(List.of(ItemStack.EMPTY, original, named, overflowA, ItemStack.EMPTY, overflowB));
        var excess = PrepRackBlockEntity.moveLegacySlots(items, PrepRackBlock.Kind.HANGING.slots());
        assertEquals(List.of(overflowA, overflowB), excess);
        assertSame(original, items.get(1));
        assertSame(named, items.get(0));
        assertEquals(12, items.get(0).getCount());
        assertEquals("旧挂架", items.get(0).getHoverName().getString());
        assertTrue(items.subList(2, 6).stream().allMatch(ItemStack::isEmpty));
        assertTrue(PrepRackBlockEntity.moveLegacySlots(items, 2).isEmpty());
        assertEquals(List.of(named, original), PrepRackBlockEntity.moveLegacySlots(items, 0));
        assertTrue(items.stream().allMatch(ItemStack::isEmpty));
    }

    @Test void facingCellsRetainGeometryAndStableDistance() {
        var pos=BlockPos.ZERO;
        Vec3 south=PrepRackGeometry.local(Direction.SOUTH,pos,0,new Vec3(.25,.35,.75));
        Vec3 west=PrepRackGeometry.local(Direction.WEST,pos,0,new Vec3(.25,.35,.25));
        assertEquals(south,west);
        var a=PrepRackGeometry.cell(PrepRackBlock.Kind.MULTI_TIER,PrepRackBlock.Mount.WALL,0);
        var b=PrepRackGeometry.cell(PrepRackBlock.Kind.MULTI_TIER,PrepRackBlock.Mount.WALL,1);
        assertFalse(a.box().intersects(b.box()));
        assertTrue(a.distance(south)<b.distance(south));
        var r=Config.defaultsCopy().getAsJsonObject("rack");
        assertEquals(12,r.get("rack_default_max_stack").getAsInt());
        assertEquals(8,r.get("rack_max_visual_items").getAsInt());
    }
}
