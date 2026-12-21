// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import com.google.gson.JsonParser;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.packs.resources.Resource;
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

    @Test void reloadKeepsPackOrderAndDoesNotEnableDisabledPacks() {
        assertEquals(List.of("vanilla", "file/high", "file/new"), List.copyOf(HotPotRuntime.reloadPackIds(
            List.of("vanilla", "file/high"), List.of("vanilla", "file/new", "file/off", "file/high"), List.of("file/off"))));
    }

    @Test void reloadSubcommandKeepsPermissionAndDispatchesOnlyTheChosenPath() throws Exception {
        // mryt233 改：通过实际 Brigadier 命令树验证路由和父节点的管理员权限。
        var dispatcher = new com.mojang.brigadier.CommandDispatcher<net.minecraft.commands.CommandSourceStack>();
        var calls = new ArrayList<String>();
        dispatcher.register(net.minecraft.commands.Commands.literal("orientshotpot").then(HotPotRuntime.reloadCommand(
            ctx -> { calls.add("full"); return 1; }, ctx -> { calls.add("config"); return 1; })));
        var op = new net.minecraft.commands.CommandSourceStack(net.minecraft.commands.CommandSource.NULL,
            Vec3.ZERO, net.minecraft.world.phys.Vec2.ZERO, null, 2, "test", Component.empty(), null, null);
        var visitor = op.withPermission(1);
        assertThrows(com.mojang.brigadier.exceptions.CommandSyntaxException.class,
            () -> dispatcher.execute("orientshotpot reload", visitor));
        assertThrows(com.mojang.brigadier.exceptions.CommandSyntaxException.class,
            () -> dispatcher.execute("orientshotpot reload config", visitor));
        assertTrue(calls.isEmpty());
        assertEquals(1, dispatcher.execute("orientshotpot reload config", op));
        assertEquals(List.of("config"), calls);
        assertEquals(1, dispatcher.execute("orientshotpot reload", op));
        assertEquals(List.of("config", "full"), calls);
    }

    @Test void dataReloadPublishesOnceAfterTagsAndNotOnVanillaFailure() {
        var pending = new java.util.concurrent.CompletableFuture<Void>();
        var queue = new java.util.ArrayDeque<Runnable>();
        var order = new ArrayList<String>();
        var done = RackRules.afterDataReload(pending, queue::add, () -> order.add("rules and broadcast"));
        assertFalse(done.isDone());
        assertTrue(queue.isEmpty());
        order.add("tags bound");
        pending.complete(null);
        assertFalse(done.isDone());
        assertEquals(1, queue.size());
        queue.remove().run();
        assertTrue(done.isDone());
        assertEquals(List.of("tags bound", "rules and broadcast"), order);
        var failed = java.util.concurrent.CompletableFuture.<Void>failedFuture(new IllegalStateException("bad pack"));
        assertTrue(RackRules.afterDataReload(failed, queue::add, () -> fail("must keep old rules")).isCompletedExceptionally());
        assertTrue(queue.isEmpty());
    }

    // mryt233 改：用与服务端相同的文件读取、编译和编码入口，不修改全局快照。
    private static Resource rule(byte[] bytes) {
        return new Resource(null, () -> new ByteArrayInputStream(bytes));
    }

    private static Resource paddedRule(int size) {
        // BOM 占三个字节、一个字符，便于暴露按字符数扣减预算的错误。
        byte[] json = "\uFEFF{\"category\":\"food\",\"max_stack\":9}".getBytes(StandardCharsets.UTF_8);
        byte[] bytes = java.util.Arrays.copyOf(json, size);
        java.util.Arrays.fill(bytes, json.length, size, (byte) ' ');
        return rule(bytes);
    }

    @Test void badInputKeepsWholeGenerationAndValidReplacementCanRecover() {
        var previous = new RackRules.Generation(RackRules.compile(7, List.of(def("test:food",
            "{\"category\":\"food\",\"max_stack\":4}")), i -> true, i -> List.of()));
        var files = new LinkedHashMap<ResourceLocation, Resource>();
        files.put(id("test:prep_rack_rules/food.json"), paddedRule(128));
        var last = id("test:prep_rack_rules/last.json");
        // 旧的替换式解码会把坏字节藏在注释内，JSON 解析不会报错。
        var malformed = "/*x*/{\"category\":\"block\"}".getBytes(StandardCharsets.UTF_8);
        malformed[2] = (byte) 0xff;
        for (var bad : List.of(rule(malformed), paddedRule(8193), rule(new byte[]{'{'}),
                new Resource(null, () -> { throw new java.io.IOException("broken stream"); }))) {
            files.put(last, bad);
            assertSame(previous, RackRules.loadOrKeep(previous, 8, () -> files));
        }
        files.remove(last);
        var recovered = RackRules.loadOrKeep(previous, 8, () -> files);
        assertEquals(8, recovered.snapshot.revision());
        assertEquals(recovered.snapshot, RackRules.Snapshot.fromJson(recovered.wire));
        assertEquals(9, recovered.snapshot.resolve(id("minecraft:bread"), RackRuleDef.Category.FOOD,
            PrepRackBlock.Kind.DESKTOP).maxStack());
    }

    @Test void cumulativeBudgetCountsUtf8BytesAndProbesAtMostOneExtraByte() {
        var empty = new RackRules.Generation(new RackRules.Snapshot(0, List.of(), Map.of(), Map.of()));
        var files = new LinkedHashMap<ResourceLocation, Resource>();
        for (int i = 0; i < 32; i++) files.put(id("test:prep_rack_rules/r" + i + ".json"), paddedRule(8192));
        var full = RackRules.loadOrKeep(empty, 1, () -> files);
        assertEquals(1, full.snapshot.revision());
        files.put(id("test:prep_rack_rules/r31.json"), paddedRule(8190));
        var probe = new ByteArrayInputStream(new byte[64]) {
            boolean closed;
            @Override public void close() { closed = true; }
        };
        files.put(id("test:prep_rack_rules/extra.json"), new Resource(null, () -> probe));
        assertSame(full, RackRules.loadOrKeep(full, 2, () -> files));
        assertEquals(64 - 3, probe.available());
        assertTrue(probe.closed);
    }

    @Test void validSmallInputKeepsPreviousGenerationWhenExpandedWireIsTooLarge() {
        // mryt233 改：单个小文件、物品 ID 长度和标签条数均合法，只有展开后的同步文本超限。
        String json = "{\"tag\":\"#test:foods\",\"max_stack\":9}";
        var files = Map.of(id("test:prep_rack_rules/food.json"), rule(json.getBytes(StandardCharsets.UTF_8)));
        var empty = new RackRules.Generation(new RackRules.Snapshot(0, List.of(), Map.of(), Map.of()));
        var previous = RackRules.loadOrKeep(empty, 1, () -> files, tag -> List.of(id("minecraft:bread")));
        assertEquals(1, previous.snapshot.revision());
        var items = new ArrayList<ResourceLocation>();
        for (int i = 0; i < 3000; i++) items.add(id("test:" + "a".repeat(90) + i));
        var expanded = RackRules.compile(2, List.of(def("test:food", json)), item -> true, tag -> items);
        assertEquals(items.size(), expanded.byItem().size());
        assertTrue(items.size() * 90 > RackRules.MAX_WIRE_BYTES);
        assertThrows(IllegalArgumentException.class, expanded::toJson);
        assertSame(previous, RackRules.loadOrKeep(previous, 2, () -> files, tag -> items));
        assertEquals(previous.snapshot, RackRules.Snapshot.fromJson(previous.wire));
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

    @Test void policiesKeepRuleAndHookExceptionsAndRespectNativeLimit() {
        var stone = new ItemStack(Items.STONE);
        var shelf = PrepRackBlock.Kind.MULTI_TIER;
        var hook = PrepRackBlock.Kind.HANGING;
        for (int n : List.of(1, 12, 64)) {
            assertEquals(n, RackRules.capacity(stone, shelf, 2, n, true, n));
            assertEquals(2, RackRules.capacity(stone, shelf, 2, n, false, n));
            assertEquals(n, RackRules.capacity(stone, shelf, null, n, false, 12));
            assertEquals(1, RackRules.capacity(stone, hook, 1, 12, true, n));
            assertEquals(1, RackRules.capacity(new ItemStack(Items.IRON_PICKAXE), shelf, 64, 64, true, n));
        }
    }

    @Test void strictPlacementKeepsBothHandsAndEvenOverfullLegacyStacksIntact() {
        var legacy = new ItemStack(Items.BREAD, 30);
        legacy.set(DataComponents.CUSTOM_NAME, Component.literal("保留"));
        var slots = new ArrayList<>(List.of(legacy, ItemStack.EMPTY));
        var bread = legacy.copyWithCount(3);
        var apple = new ItemStack(Items.APPLE, 7);
        for (var hand : List.of(bread, apple)) {
            int before = hand.getCount();
            assertFalse(PrepRackBlockEntity.insertOne(slots, 2, hand, 8, 0, false, false, i -> i));
            assertEquals(before, hand.getCount());
            assertSame(legacy, slots.get(0));
            assertEquals(30, slots.get(0).getCount());
            assertTrue(slots.get(1).isEmpty());
        }
        assertTrue(PrepRackBlockEntity.insertOne(slots, 2, bread, 8, 0, true, false, i -> i));
        assertEquals(2, bread.getCount());
        assertEquals(1, slots.get(1).getCount());
        for (int i = 0; i < 30; i++) {
            var taken = PrepRackBlockEntity.takeOne(slots, 0);
            assertEquals(1, taken.getCount());
            assertEquals("保留", taken.getHoverName().getString());
        }
        assertTrue(slots.get(0).isEmpty());
    }

    @Test void cubeCopiesStayInsideShelfAndHaveIndependentVisualBudgets() {
        var stack = new ItemStack(Items.STONE, 25);
        for (var kind : List.of(PrepRackBlock.Kind.MULTI_TIER, PrepRackBlock.Kind.DESKTOP)) {
            for (int slot = 0; slot < kind.slots(); slot++) {
                var cell = PrepRackGeometry.cell(kind, PrepRackBlock.Mount.WALL, slot);
                for (int budget : List.of(1, 2, 3, 4, 16)) {
                    var fit = PrepRackDisplay.cubeGrid(cell, stack.getCount(), budget, .5);
                    assertEquals(Math.min(4, budget), fit.count());
                    for (int i = 0; i < fit.count(); i++) {
                        assertTrue(Math.abs(fit.x(i)) + fit.scale()/2 < cell.halfWidth());
                        assertTrue(Math.abs(fit.z(i)) + fit.scale()/2 < cell.halfDepth());
                        assertTrue(fit.scale() + PrepRackDisplay.GAP < 2 * cell.halfHeight());
                        for (int j = 0; j < i; j++) assertTrue(Math.abs(fit.x(i)-fit.x(j)) > fit.scale()
                            || Math.abs(fit.z(i)-fit.z(j)) > fit.scale());
                    }
                    if (budget == 2) { assertTrue(fit.x(0) < fit.x(1)); assertEquals(fit.z(0), fit.z(1)); }
                    assertEquals(25, stack.getCount());
                }
            }
        }
    }

    @Test void incomingServerBudgetCannotReplaceLocalRenderBudget(@org.junit.jupiter.api.io.TempDir java.nio.file.Path dir) {
        Config.init(dir, false);
        var old = Config.editableCopy();
        try {
            for (int local : List.of(1, 4)) {
                var copy = old.deepCopy();
                copy.getAsJsonObject("rack").addProperty("rack_max_visual_items", local);
                Config.saveAndReload(copy);
                var remote = copy.deepCopy();
                remote.getAsJsonObject("rack").addProperty("rack_max_visual_items", 16);
                remote.getAsJsonObject("rack").addProperty("capacity_policy", "override");
                remote.getAsJsonObject("rack").addProperty("override_max_stack", 48);
                Config.acceptServer(remote);
                assertEquals(local, Config.rackMaxVisualItems());
                assertEquals(48, RackRules.capacity(null, new ItemStack(Items.STONE), PrepRackBlock.Kind.DESKTOP));
            }
        } finally {
            Config.clearClient();
            Config.saveAndReload(old);
        }
    }

    @Test void cubeEligibilityHonoursExplicitSingleAndNeedsVerifiedGeometry() {
        var kind = PrepRackBlock.Kind.MULTI_TIER;
        assertTrue(PrepRackDisplay.autoCube(kind, true, true, null));
        assertFalse(PrepRackDisplay.autoCube(kind, true, true, RackRuleDef.Layout.SINGLE));
        assertFalse(PrepRackDisplay.autoCube(kind, false, true, null));
        assertFalse(PrepRackDisplay.autoCube(kind, true, false, null));
        assertFalse(PrepRackDisplay.autoCube(PrepRackBlock.Kind.HANGING, true, true, null));
        assertEquals(-1, PrepRackDisplay.faceCorner(Direction.NORTH, 0, .5, 0));
        assertEquals(-1, PrepRackDisplay.faceCorner(Direction.NORTH, 0, 0, 1));
        for (Direction face : Direction.values()) {
            int corners = 0;
            for (int x=0;x<2;x++) for (int y=0;y<2;y++) for (int z=0;z<2;z++) {
                int c = PrepRackDisplay.faceCorner(face, x, y, z);
                if (c >= 0) corners |= 1 << c;
            }
            assertEquals(15, corners);
        }
    }

    @Test void rackConfigurationDefaultsAreCompatibleAndValidated() {
        var r = Config.defaultsCopy().getAsJsonObject("rack");
        assertEquals("rules", r.get("capacity_policy").getAsString());
        assertEquals(12, r.get("override_max_stack").getAsInt());
        assertTrue(r.get("auto_overflow_to_adjacent").getAsBoolean());
        assertNotNull(Config.typedRule("rack.capacity_policy"));
        assertNotNull(Config.typedRule("rack.auto_overflow_to_adjacent"));
        assertNotNull(Config.rule("rack.override_max_stack"));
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
