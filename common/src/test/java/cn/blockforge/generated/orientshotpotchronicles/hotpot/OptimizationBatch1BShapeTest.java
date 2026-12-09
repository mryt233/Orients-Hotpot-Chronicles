// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OptimizationBatch1BShapeTest {
    private static final BlockPos POS = new BlockPos(10, 72, -5);
    private static CollisionContext emptyContext;

    @BeforeAll static void bootstrap() {
        Opt3AttributesTest.bootstrapMinecraft();
        emptyContext = CollisionContext.empty();
    }

    @Test void allRackOccupanciesMatchThePreviousPerSlotUnionInAllDirections() {
        int checked = 0;
        for (var kind : PrepRackBlock.Kind.values()) {
            for (var mount : PrepRackBlock.Mount.values()) {
                if (kind != PrepRackBlock.Kind.HANGING && mount == PrepRackBlock.Mount.CEILING) continue;
                for (Direction facing : Direction.Plane.HORIZONTAL) {
                    for (int mask = 0; mask < (1 << kind.slots()); mask++) {
                        var frame = PrepRackFrames.get(kind, mount, facing);
                        VoxelShape expected = frame;
                        for (int i = 0; i < kind.slots(); i++) {
                            if ((mask & (1 << i)) != 0) {
                                expected = Shapes.or(expected, PrepRackGeometry.shape(PrepRackGeometry.cell(kind, mount, i), facing, 0));
                            }
                        }
                        var outline = PrepRackBlock.outline(kind, mount, facing, mask);
                        equivalent(expected, outline);
                        assertSame(outline, PrepRackBlock.outline(kind, mount, facing, mask));
                        if (mask == 0) assertSame(frame, outline);
                        checked++;
                    }
                }
            }
        }
        assertEquals(352, checked); // 多层 256、桌面 64，挂架两种挂法共 32。
    }

    @Test void desktopRackOutlineIsUnshiftedAndCollisionOnlyUsesFrameAtEverySupport() throws Exception {
        var block = rack(PrepRackBlock.Kind.DESKTOP);
        var regs = registries();
        var rack = new PrepRackBlockEntity(POS, Blocks.FURNACE.defaultBlockState()) {
            @Override public boolean isValidBlockState(BlockState state) { return true; }
        };
        var world = new Batch1ALevel(false);
        world.entities.put(POS, rack);
        var content = new CompoundTag();
        content.put("Slot3", new ItemStack(Items.CARROT).save(regs));
        content.put("Slot5", new ItemStack(Items.APPLE).save(regs)); // 无效位不会参与桌面架轮廓。
        rack.loadAdditional(content, regs);
        assertEquals(0b101000, rack.occupiedSlots());
        BuiltInRegistries.BLOCK.bindTags(Map.of(TableDecor.TABLE_DECORATIONS, List.of(Blocks.FURNACE.builtInRegistryHolder())));
        try {
            var supports = List.of(Blocks.STONE.defaultBlockState(), support(HotPotTableBlock.class), support(TallHotPotTableBlock.class));
            double[] shifts = {0, -5.0 / 16.0, 7.0 / 16.0};
            for (int i = 0; i < shifts.length; i++) {
                world.states.put(POS.below(), supports.get(i));
                for (Direction facing : Direction.Plane.HORIZONTAL) {
                    var state = Blocks.FURNACE.defaultBlockState().setValue(PrepRackBlock.FACING, facing);
                    double lift = TableDecor.liftOf(world, POS, state);
                    assertEquals(shifts[i], lift);
                    var outline = block.getShape(state, world, POS, emptyContext);
                    assertSame(PrepRackBlock.outline(block.kind(), PrepRackBlock.Mount.WALL, facing, 8), outline);
                    assertEquals(0, outline.min(Direction.Axis.Y));
                    assertEquals(lift, outline.move(0, lift, 0).min(Direction.Axis.Y)); // 与实机中注入应用同一次平移。
                    var frame = PrepRackFrames.get(block.kind(), PrepRackBlock.Mount.WALL, facing);
                    var collision = block.getCollisionShape(state, world, POS, emptyContext);
                    equivalent(frame.move(0, lift, 0), collision);
                    assertTrue(Shapes.joinIsNotEmpty(outline.move(0, lift, 0), collision, BooleanOp.ONLY_FIRST));
                }
            }
            rack.loadAdditional(new CompoundTag(), regs);
            assertEquals(0, rack.occupiedSlots());
            var state = Blocks.FURNACE.defaultBlockState();
            assertSame(PrepRackFrames.get(block.kind(), PrepRackBlock.Mount.WALL, state.getValue(PrepRackBlock.FACING)),
                block.getShape(state, world, POS, emptyContext));
        } finally { BuiltInRegistries.BLOCK.resetTags(); }
    }

    @Test void plateHolderUpdatesOutlineAndCollisionAfterWarmCacheSupportSwaps() throws Exception {
        var holder = allocate(PlateHolderBlock.class);
        properties(holder);
        var states = new StateDefinition.Builder<Block, BlockState>(holder)
            .add(PlateHolderBlock.ON_TABLE, PlateHolderBlock.ON_TALL_TABLE).create(b -> null, BlockState::new);
        var state = states.any();
        var level = new Batch1ALevel(false);
        var be = holder();
        level.entities.put(POS, be);
        var dish = dish();
        assertTrue(be.tryAdd(dish, Direction.Axis.X, 8, 8, ItemStack.EMPTY));
        var plate = be.plates().getFirst();
        var base = PlateHolderBlockEntity.partShape(plate, 0);
        var supports = List.of(Blocks.STONE.defaultBlockState(), support(HotPotTableBlock.class), support(TallHotPotTableBlock.class));
        int[] pixels = {0, -5, 7};
        for (int i : new int[]{0, 1, 2, 1, 0, 2, 0}) {
            level.states.put(POS.below(), supports.get(i));
            state = holder.updateShape(state, Direction.DOWN, supports.get(i), level, POS, POS.below());
            assertEquals(pixels[i], PlateHolderBlock.lift(state));
            var picked = state.getShape(level, POS, emptyContext);
            assertSame(picked, state.getCollisionShape(level, POS, emptyContext));
            equivalent(base.move(0, pixels[i] / 16.0, 0), picked);
            assertSame(picked, be.shape(pixels[i]));
        }
        assertTrue(plate.add(new ItemStack(Items.CARROT)));
        be.changed();
        assertEquals((PlateSize.S1X1.height() + PlateHolderBlockEntity.FOOD_H) / 16.0,
            be.shape(0).max(Direction.Axis.Y), 1e-9);
        assertFalse(plate.takeLast().isEmpty());
        be.changed();
        equivalent(base, be.shape(0));
        be.remove(plate);
        assertTrue(be.canRemoveWhenEmpty());
    }

    @Test void lightingAndFaceOcclusionDoNotConsultBlockEntityOrWorld() throws Exception {
        var plate = allocate(PlateHolderBlock.class);
        properties(plate);
        var world = new BlockGetter() {
            @Override public BlockEntity getBlockEntity(BlockPos pos) { throw new AssertionError("光照读取实体"); }
            @Override public BlockState getBlockState(BlockPos pos) { throw new AssertionError("光照读取世界方块"); }
            @Override public FluidState getFluidState(BlockPos pos) { throw new AssertionError("光照读取世界流体"); }
            @Override public int getHeight() { return 384; }
            @Override public int getMinBuildHeight() { return -64; }
        };
        for (Block block : List.of(plate, rack(PrepRackBlock.Kind.MULTI_TIER), rack(PrepRackBlock.Kind.DESKTOP), rack(PrepRackBlock.Kind.HANGING))) {
            var state = new BlockState(block, new Reference2ObjectArrayMap<>(), MapCodec.unit(Blocks.AIR.defaultBlockState()));
            assertFalse(state.canOcclude());
            assertEquals(0, state.getLightBlock(world, POS));
            assertTrue(state.propagatesSkylightDown(world, POS));
            assertTrue(state.getOcclusionShape(world, POS).isEmpty());
            for (Direction face : Direction.values()) assertTrue(state.getFaceOcclusionShape(world, POS, face).isEmpty());
        }
    }

    @Test void unreadablePlateEntriesSurviveSaveInPlaceWithoutHidingValidNeighbors() throws Exception {
        var regs = registries();
        var dish = dish();
        for (String missing : List.of("bad namespace:BAD #", "future:plate_not_registered")) {
            var list = new ListTag();
            var first = entry("fixture:known_dish", 4, "north", Items.CARROT.getDefaultInstance().save(regs));
            var bad = entry(missing, 6, "east", Items.POTATO.getDefaultInstance().save(regs));
            bad.putString("FutureData", "keep verbatim");
            bad.put("Nested", new CompoundTag());
            bad.getCompound("Nested").putIntArray("Opaque", new int[]{9, 1, 3});
            var last = entry("fixture:known_dish", 12, "west", Items.APPLE.getDefaultInstance().save(regs));
            list.add(first); list.add(bad); list.add(last);
            var holder = holder();
            java.util.function.Function<net.minecraft.resources.ResourceLocation, Block> lookup = id ->
                id.toString().equals("fixture:known_dish") ? dish : BuiltInRegistries.BLOCK.getOptional(id).orElse(null);
            holder.loadPlates(list, regs, lookup);
            assertEquals(2, holder.plates().size());
            assertEquals(Direction.NORTH, holder.plates().get(0).facing);
            assertTrue(holder.plates().get(0).items.getFirst().is(Items.CARROT));
            assertEquals(Direction.WEST, holder.plates().get(1).facing);
            assertTrue(holder.plates().get(1).items.getFirst().is(Items.APPLE));
            var saved = new CompoundTag();
            holder.saveAdditional(saved, regs);
            var restored = saved.getList("Plates", Tag.TAG_COMPOUND);
            assertEquals(3, restored.size());
            assertEquals(bad, restored.getCompound(1));
            assertNotSame(bad, restored.getCompound(1));
            assertEquals(4D, restored.getCompound(0).getDouble("X"));
            assertEquals(12D, restored.getCompound(2).getDouble("X"));
            assertEquals(2, holder.getUpdateTag(regs).getList("Plates", Tag.TAG_COMPOUND).size());
            holder.remove(holder.plates().getLast());
            holder.remove(holder.plates().getFirst());
            assertFalse(holder.canRemoveWhenEmpty());
            holder.saveAdditional(saved, regs);
            assertEquals(List.of(bad), List.copyOf(saved.getList("Plates", Tag.TAG_COMPOUND)));
            assertTrue(holder.getUpdateTag(regs).getList("Plates", Tag.TAG_COMPOUND).isEmpty());
        }
    }

    @Test void preservedHighStoveAndSauceParticleSamplingBudgets() {
        for (Direction.Axis axis : List.of(Direction.Axis.X, Direction.Axis.Z)) {
            assertEquals(112, BlockBreakSamples.destroy(StoveBlock.potShapeFor(StoveBlock.TALL_LIFT, axis)).size());
        }
        assertEquals(64, BlockBreakSamples.destroy(Shapes.block()).size());
        assertTrue(BlockBreakSamples.destroy(Shapes.empty()).isEmpty());
    }

    private static CompoundTag entry(String id, int x, String facing, Tag item) {
        var tag = new CompoundTag();
        tag.putString("Plate", id); tag.putDouble("X", x); tag.putDouble("Z", 8);
        tag.putString("Axis", "x"); tag.putString("Facing", facing);
        var items = new ListTag();
        var stack = (CompoundTag) item;
        stack.putByte("Slot", (byte) 0);
        items.add(stack);
        tag.put("Items", items);
        return tag;
    }

    private static void equivalent(VoxelShape a, VoxelShape b) {
        assertFalse(Shapes.joinIsNotEmpty(a, b, BooleanOp.NOT_SAME));
    }

    private static RegistryAccess registries() {
        return RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
    }

    private static PlateHolderBlockEntity holder() {
        return new PlateHolderBlockEntity(POS, Blocks.AIR.defaultBlockState()) {
            @Override public boolean isValidBlockState(BlockState state) { return true; }
        };
    }

    private static PlateBlock dish() throws ReflectiveOperationException {
        var dish = allocate(PlateBlock.class);
        set(dish, PlateBlock.class, "size", PlateSize.S1X1);
        return dish;
    }

    private static PrepRackBlock rack(PrepRackBlock.Kind kind) throws ReflectiveOperationException {
        var block = allocate(PrepRackBlock.class);
        set(block, PrepRackBlock.class, "kind", kind);
        properties(block);
        return block;
    }

    private static void properties(Block block) throws ReflectiveOperationException {
        set(block, BlockBehaviour.class, "properties", BlockBehaviour.Properties.of().dynamicShape().noOcclusion());
    }

    private static BlockState support(Class<? extends Block> type) throws ReflectiveOperationException {
        Block block = allocate(type);
        properties(block);
        return new BlockState(block, new Reference2ObjectArrayMap<Property<?>, Comparable<?>>(), MapCodec.unit(Blocks.AIR.defaultBlockState()));
    }

    private static void set(Object obj, Class<?> owner, String name, Object value) throws ReflectiveOperationException {
        var field = owner.getDeclaredField(name);
        field.setAccessible(true);
        field.set(obj, value);
    }

    private static <T> T allocate(Class<T> type) throws ReflectiveOperationException {
        var field = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
        field.setAccessible(true);
        return type.cast(((sun.misc.Unsafe) field.get(null)).allocateInstance(type));
    }
}
