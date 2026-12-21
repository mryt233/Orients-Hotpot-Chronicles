// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StoredBoardKnifeTest {
    static final BlockPos POS = new BlockPos(8, 64, -3);
    static HolderLookup.Provider registries;
    private Item previousKnife;

    @BeforeAll static void bootstrap() {
        Opt3AttributesTest.bootstrapMinecraft();
        registries = VanillaRegistries.createLookup();
    }
    @BeforeEach void installStandIn() {
        previousKnife = HotPotContent.KITCHEN_KNIFE;
        HotPotContent.KITCHEN_KNIFE = Items.IRON_SWORD;
    }
    @AfterEach void restoreItem() { HotPotContent.KITCHEN_KNIFE = previousKnife; }

    private static ItemStack knife() {
        var result = new ItemStack(HotPotContent.KITCHEN_KNIFE);
        result.setDamageValue(37);
        result.set(DataComponents.CUSTOM_NAME, Component.literal("厨房用刀"));
        var extra = new CompoundTag(); extra.putString("example:mark", "K7");
        result.set(DataComponents.CUSTOM_DATA, CustomData.of(extra));
        result.enchant(registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.UNBREAKING), 2);
        return result;
    }
    private static CuttingBoardBlockEntity board() {
        return new CuttingBoardBlockEntity(BlockEntityType.FURNACE, POS,
            Blocks.FURNACE.defaultBlockState().setValue(CuttingBoardBlock.FACING, Direction.SOUTH));
    }
    private static void prepareFood(CuttingBoardBlockEntity board) {
        board.setItem(new ItemStack(Items.BEEF), Direction.WEST); board.setCuts(2); board.setPounds(1);
    }
    private static void assertFood(CuttingBoardBlockEntity board) {
        assertTrue(board.item().is(Items.BEEF)); assertEquals(2, board.cutCount()); assertEquals(1, board.pounds());
        assertEquals(Direction.WEST, board.itemFacing());
    }
    private static BlockHitResult hit(double x, double y, double z) {
        return new BlockHitResult(Vec3.atLowerCornerOf(POS).add(x/16, y/16, z/16), Direction.UP, POS, false);
    }

    // mryt233 改：按旧版字段构造半切档，不依赖新版写入器生成旧标记。
    private static CompoundTag oldCut() {
        var tag = new CompoundTag();
        var potato = new ItemStack(Items.POTATO);
        potato.set(DataComponents.CUSTOM_NAME, Component.literal("留种土豆"));
        tag.put("Item", potato.save(registries));
        tag.put("StoredKnife", knife().save(registries));
        tag.putInt("Cuts", 2);
        tag.putInt("Pounds", 0);
        tag.putString("ItemFacing", "west");
        return tag;
    }

    @Test void legacyCutReturnsOriginalOnlyOnceWithoutTouchingKnife() {
        var tag = oldCut();
        var board = board(); board.loadAdditional(tag, registries);
        assertTrue(board.needsCutRefund());
        assertTrue(board.releasePart(false, food -> {
            assertFalse(board.needsCutRefund());
            assertFalse(board.releasePart(false, again -> fail(), lost -> fail()));
            assertEquals(tag.get("Item"), food.save(registries));
            return true;
        }, lost -> fail()));
        var restored = board(); restored.loadAdditional(board.saveWithoutMetadata(registries), registries);
        assertFalse(restored.needsCutRefund()); assertTrue(restored.item().isEmpty());
        assertEquals(0, restored.cuts());
        assertEquals(tag.get("StoredKnife"), restored.storedKnife().save(registries));
    }

    @Test void deniedOrInterruptedLegacyRefundSurvivesSaveAndRetry() {
        var tag = oldCut(); var board = board(); board.loadAdditional(tag, registries);
        assertFalse(board.releasePart(false, food -> { food.shrink(1); return false; }, lost -> fail()));
        assertThrows(IllegalStateException.class, () -> board.releasePart(false,
            food -> { throw new IllegalStateException(); }, lost -> fail()));
        assertEquals(tag, board.saveWithoutMetadata(registries));
        var retry = board(); retry.loadAdditional(board.saveWithoutMetadata(registries), registries);
        assertTrue(retry.needsCutRefund());
        assertTrue(retry.releasePart(true, tool -> true, lost -> fail()));
        assertTrue(retry.needsCutRefund());
        assertTrue(retry.releasePart(false, food -> food.save(registries).equals(tag.get("Item")), lost -> fail()));
    }

    @Test void newProgressAndReplacementDoNotInheritLegacyCut() {
        var board = board(); board.loadAdditional(oldCut(), registries);
        var kept = new ArrayList<ItemStack>();
        assertFalse(board.releasePart(false, food -> {
            board.setItem(new ItemStack(Items.POTATO)); board.setCuts(1); return false;
        }, kept::add));
        assertEquals(1, kept.size()); assertEquals(oldCut().get("Item"), kept.getFirst().save(registries));
        var current = board.saveWithoutMetadata(registries); assertEquals(1, current.getInt("BatchCuts"));
        board.loadAdditional(current, registries);
        assertFalse(board.needsCutRefund()); assertEquals(1, board.cutCount());
        assertTrue(board.item().is(Items.POTATO));
    }

    @Test void uncutEmptyAndPoundedBoardsAreNotLegacyCuts() {
        var board = board(); var tag = oldCut();
        tag.putInt("Cuts", 0); board.loadAdditional(tag, registries); assertFalse(board.needsCutRefund());
        tag.putInt("Pounds", 2); board.loadAdditional(tag, registries); assertFalse(board.needsCutRefund());
        assertEquals(2, board.pounds());
        tag.remove("Pounds"); tag.putInt("Cuts", 1); tag.put("Item", new ItemStack(Items.BEEF).save(registries));
        board.loadAdditional(tag, registries); assertFalse(board.needsCutRefund());
        tag.remove("Item"); board.loadAdditional(tag, registries); assertFalse(board.needsCutRefund());
    }

    @Test void realUpdateAndSaveCarryOneCompleteKnifeAndIndependentProgress() {
        var old = board(); prepareFood(old); var held = knife(); var encoded = held.save(registries);
        assertTrue(old.insertKnife(held)); assertTrue(held.isEmpty()); assertFood(old);
        ItemStack second = knife(); assertFalse(old.insertKnife(second)); assertEquals(1, second.getCount());
        var saved = old.saveWithoutMetadata(registries); assertEquals(encoded, saved.get("StoredKnife"));
        var loaded = board(); loaded.loadAdditional(saved, registries); assertFood(loaded);
        var client = board(); client.loadAdditional(loaded.getUpdateTag(registries), registries);
        assertEquals(encoded, client.storedKnife().save(registries)); assertFood(client);
        assertTrue(loaded.releasePart(true, got -> got.save(registries).equals(encoded), got -> fail())); assertFood(loaded);
        client.loadAdditional(loaded.getUpdateTag(registries), registries); assertTrue(client.storedKnife().isEmpty()); assertFood(client);
    }

    @Test void emptyBoardAndLastKnifeRemovalAlwaysSendFixedFields() {
        var server = board(); var client = board(); server.insertKnife(knife());
        var onlyKnife = server.getUpdateTag(registries); assertFalse(onlyKnife.contains("Item"));
        client.loadAdditional(onlyKnife, registries); assertFalse(client.storedKnife().isEmpty());
        server.releasePart(true, stack -> true, stack -> fail());
        var empty = server.getUpdateTag(registries); assertFalse(empty.isEmpty()); assertFalse(empty.contains("StoredKnife"));
        assertTrue(empty.contains("Cuts") && empty.contains("Pounds") && empty.contains("ItemFacing"));
        client.loadAdditional(empty, registries); assertTrue(client.storedKnife().isEmpty()); assertTrue(client.item().isEmpty());
    }

    @Test void malformedOrUnsupportedKnifeDoesNotReplaceEitherSlotAndOldSavesAreEmpty() {
        var original = board(); prepareFood(original);
        assertFalse(original.insertKnife(new ItemStack(Items.DIAMOND_SWORD)));
        var legacy = original.getUpdateTag(registries); original.insertKnife(knife());
        var expected = original.storedKnife().save(registries);
        var malformed = legacy.copy(); malformed.putString("StoredKnife", "invalid");
        original.loadAdditional(malformed, registries); assertFood(original); assertEquals(expected, original.storedKnife().save(registries));
        for (ItemStack bad : List.of(new ItemStack(Items.CARROT), knife().copyWithCount(2))) {
            var incorrect = legacy.copy(); incorrect.put("StoredKnife", bad.save(registries));
            original.loadAdditional(incorrect, registries); assertFood(original); assertEquals(expected, original.storedKnife().save(registries));
        }
        original.loadAdditional(legacy, registries); assertTrue(original.storedKnife().isEmpty()); assertFood(original);
    }

    @Test void splitHitsAndMiddlePickNeverCopyTheOtherSlot() {
        var board = board(); prepareFood(board); board.insertKnife(knife());
        for (Direction side : Direction.Plane.HORIZONTAL) {
            var shape = BoardKnifePose.hitShape(side);
            var handle = shape.toAabbs().stream().max(java.util.Comparator.comparingDouble(b -> b.maxY)).orElseThrow().getCenter();
            var aimed = CuttingBoardBlock.partAt(side, handle, true, true);
            assertEquals(CuttingBoardBlock.Part.KNIFE, aimed);
            assertEquals(CuttingBoardBlock.Part.BOARD, CuttingBoardBlock.partAt(side, handle, true, false));
            var picked = CuttingBoardBlock.pickPart(board, aimed); assertEquals(board.storedKnife().save(registries), picked.save(registries));
            picked.setDamageValue(50); assertEquals(37, board.storedKnife().getDamageValue());
            var food = CuttingBoardBlock.partAt(side, new Vec3(.5, 4.5/16, .5), true, true);
            assertEquals(CuttingBoardBlock.Part.FOOD, food); assertTrue(CuttingBoardBlock.pickPart(board, food).is(Items.BEEF));
            var bare = CuttingBoardBlock.partAt(side, new Vec3(.5, 3.0/16, .5), true, true);
            assertEquals(CuttingBoardBlock.Part.BOARD, bare); assertTrue(CuttingBoardBlock.pickPart(board, bare).isEmpty());
        }
    }

    @Test void deniedPartDropRestoresProgressAndDetachmentDoesNotDuplicate() {
        var board = board(); prepareFood(board); board.insertKnife(knife());
        assertFalse(board.releasePart(false, food -> { assertTrue(board.item().isEmpty()); return false; }, stack -> fail()));
        assertFood(board);
        var items = new ArrayList<ItemStack>();
        assertFalse(board.releasePart(true, taken -> {
            assertTrue(board.storedKnife().isEmpty()); board.removeContents(items::add); return false;
        }, items::add));
        board.removeContents(items::add);
        assertEquals(2, items.size()); assertTrue(items.getFirst().is(Items.BEEF));
        assertEquals(knife().save(registries), items.getLast().save(registries));
    }

    @Test void removedBoardDropsAreKeptAcrossReloadUntilTheirOwnChunkAcceptsOnce() {
        var board = board(); prepareFood(board); board.insertKnife(knife());
        var pending = new CuttingBoardBlock.PendingDrops();
        board.removeContents(stack -> pending.keep(POS, (CompoundTag)stack.save(registries)));
        var chunk = ChunkPos.asLong(POS); var reloaded = CuttingBoardBlock.PendingDrops.load(pending.save(new CompoundTag(), registries), registries);
        reloaded.deliver(chunk + 1, (p,s) -> fail());
        var delivered = new ArrayList<CompoundTag>();
        reloaded.deliver(chunk, (p,s) -> { assertEquals(POS,p); return false; });
        reloaded.deliver(chunk, (p,s) -> { delivered.add(s); reloaded.deliver(chunk, (a,b) -> fail()); return true; });
        reloaded.deliver(chunk, (p,s) -> fail()); assertEquals(2, delivered.size());
        assertEquals(knife().save(registries), delivered.getLast());
    }

    @Test void refusedDropSurvivesARealWorldDataFileRoundTrip(@org.junit.jupiter.api.io.TempDir java.nio.file.Path dir) {
        var storage = new net.minecraft.world.level.storage.DimensionDataStorage(dir.toFile(), net.minecraft.util.datafix.DataFixers.getDataFixer(), registries);
        var factory = CuttingBoardBlock.PendingDrops.FACTORY;
        var key = CuttingBoardBlock.PendingDrops.KEY;
        var encoded = (CompoundTag)knife().save(registries);
        storage.computeIfAbsent(factory,key).keep(POS,encoded); storage.save();
        var fresh = new net.minecraft.world.level.storage.DimensionDataStorage(dir.toFile(), net.minecraft.util.datafix.DataFixers.getDataFixer(),registries);
        var saved = fresh.get(factory,key); assertNotNull(saved);
        var received = new ArrayList<CompoundTag>();
        saved.deliver(ChunkPos.asLong(POS), (pos, tag) -> { assertEquals(POS,pos); received.add(tag); return true; });
        assertEquals(List.of(encoded),received); fresh.save();
        var last = new net.minecraft.world.level.storage.DimensionDataStorage(dir.toFile(), net.minecraft.util.datafix.DataFixers.getDataFixer(),registries);
        last.get(factory,key).deliver(ChunkPos.asLong(POS),(pos,tag) -> fail("重复交付"));
    }

    @Test void lightAndCollisionDoNotReadTheBoardEntityOrAnyNeighbour() throws Exception {
        var block = allocate(CuttingBoardBlock.class);
        var noRead = (BlockGetter)Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{BlockGetter.class},
            (p, m, args) -> { throw new AssertionError(m.getName()); });
        var state = Blocks.FURNACE.defaultBlockState();
        assertEquals(0,block.getLightBlock(state,noRead,POS)); assertTrue(block.propagatesSkylightDown(state,noRead,POS));
        assertSame(block.getOcclusionShape(state,noRead,POS), block.getCollisionShape(state,noRead,POS,CollisionContext.empty()));
    }

    private static <T> T allocate(Class<T> type) throws Exception {
        var f = sun.misc.Unsafe.class.getDeclaredField("theUnsafe"); f.setAccessible(true);
        return type.cast(((sun.misc.Unsafe) f.get(null)).allocateInstance(type));
    }

    private static class TestLevel extends ServerLevel {
        private CuttingBoardBlockEntity board;
        boolean allowed;
        net.minecraft.world.item.crafting.RecipeManager recipes;
        List<ItemStack> drops;
        @Override public net.minecraft.world.item.crafting.RecipeManager getRecipeManager() { return recipes; }
        @Override public net.minecraft.core.RegistryAccess registryAccess() { return net.minecraft.core.RegistryAccess.fromRegistryOfRegistries(net.minecraft.core.registries.BuiltInRegistries.REGISTRY); }
        // mryt233 改：拒收方可改写传入实体，待补不能从这个实体反推原成品。
        net.minecraft.world.level.storage.DimensionDataStorage storage;
        @Override public net.minecraft.world.level.storage.DimensionDataStorage getDataStorage() { return storage; }
        @Override public boolean addFreshEntity(net.minecraft.world.entity.Entity e) {
            var drop = (net.minecraft.world.entity.item.ItemEntity)e;
            assertFalse(drop.hasPickUpDelay(), "末刀成品应能立即拾取");
            var item = drop.getItem();
            if (storage != null) {
                assertTrue(board.item().isEmpty());
                item.setCount(0);
                board.setItem(new ItemStack(Items.APPLE));
                return false;
            }
            drops.add(item);
            return true;
        }
        @Override public void playSound(Player player, BlockPos pos, net.minecraft.sounds.SoundEvent sound,net.minecraft.sounds.SoundSource source,float volume,float pitch) { }
        @Override public <T extends net.minecraft.core.particles.ParticleOptions> int sendParticles(T options,double x,double y,double z,int count,double rx,double ry,double rz,double speed) { return 0; }
        TestLevel() { super(null,null,null,null,null,null,null,false,0,null,false,null); }
        @Override public BlockEntity getBlockEntity(BlockPos p) { return POS.equals(p) ? board : null; }
        @Override public boolean hasChunkAt(BlockPos p) { return POS.equals(p); }
        @Override public boolean mayInteract(Player p, BlockPos pos) { return allowed; }
    }
    private static class TestPlayer extends Player {
        Inventory slots; TestLevel world; boolean sneaking;
        TestPlayer() { super(null,POS,0,null); }
        @Override public Level level() { return world; }
        @Override public Inventory getInventory() { return slots; }
        @Override public ItemStack getItemBySlot(EquipmentSlot slot) { return slots.getItem(slot == EquipmentSlot.OFFHAND ? Inventory.SLOT_OFFHAND : 0); }
        @Override public void setItemSlot(EquipmentSlot slot, ItemStack value) { slots.setItem(slot == EquipmentSlot.OFFHAND ? Inventory.SLOT_OFFHAND : 0, value); }
        @Override public boolean isSecondaryUseActive() { return sneaking; }
        @Override public boolean canInteractWithBlock(BlockPos p,double reach) { return POS.equals(p); }
        @Override public boolean isAlive() { return true; }
        @Override public boolean isSpectator() { return false; }
        @Override public boolean isCreative() { return false; }
        @Override public void displayClientMessage(Component message, boolean overlay) { }
    }

    // mryt233 改：整料与切片不能同时发放，存取进度和刀架互不影响。
    @Test void taggedKnifePaysOnlyOnLastCutWhileTheStoredKnifeStaysPut(@org.junit.jupiter.api.io.TempDir java.nio.file.Path dir) throws Exception {
        var block = allocate(CuttingBoardBlock.class); var level = allocate(TestLevel.class); var player = allocate(TestPlayer.class);
        var rnd = Level.class.getDeclaredField("random"); rnd.setAccessible(true); rnd.set(level,net.minecraft.util.RandomSource.create(1));
        var board = level.board = board(); player.slots = new Inventory(player); player.world = level;
        var ingredients = net.minecraft.world.item.crafting.Ingredient.of(Items.POTATO);
        var output = new ItemStack(Items.BAKED_POTATO, 3);
        output.set(DataComponents.CUSTOM_NAME, Component.literal("切片"));
        var recipe = new net.minecraft.world.item.crafting.StonecutterRecipe("",ingredients,output);
        level.recipes = new net.minecraft.world.item.crafting.RecipeManager(registries); level.drops = new ArrayList<>();
        level.recipes.replaceRecipes(List.of(new net.minecraft.world.item.crafting.RecipeHolder<>(HotPot.id("test_potato"),recipe)));
        var registry = net.minecraft.core.registries.BuiltInRegistries.ITEM;
        registry.bindTags(java.util.Map.of(CuttingBoardBlock.KNIVES_TAG,List.of(Items.STICK.builtInRegistryHolder()),
            CuttingBoardBlock.CUTTABLE,List.of(Items.POTATO.builtInRegistryHolder()),
            CuttingBoardBlock.CUT_PIECE_BY_PIECE,List.of(Items.POTATO.builtInRegistryHolder())));
        try {
            board.insertKnife(knife()); var stored = board.storedKnife().save(registries);
            board.setItem(new ItemStack(Items.POTATO),Direction.WEST); var tool = new ItemStack(Items.STICK);
            player.slots.setItem(0,tool); player.sneaking=false; level.allowed=true;
            Runnable cut = () -> assertTrue(block.useItemOn(tool,level.board.getBlockState(),level,POS,player,
                InteractionHand.MAIN_HAND,hit(8,4.5,8)).consumesAction());
            cut.run();
            assertEquals(1,board.cutCount()); assertTrue(board.item().is(Items.POTATO));
            assertTrue(level.drops.isEmpty());
            player.slots.setItem(0, ItemStack.EMPTY);
            assertTrue(block.useWithoutItem(board.getBlockState(),level,POS,player,hit(8,4.5,8)).consumesAction());
            assertTrue(player.getMainHandItem().is(Items.POTATO)); assertEquals(1,player.getMainHandItem().getCount());
            assertTrue(board.item().isEmpty()); assertEquals(0, board.cutCount());
            board.setItem(player.getMainHandItem().split(1));
            player.slots.setItem(0, tool);
            cut.run(); cut.run();
            assertEquals(2, board.cutCount()); assertTrue(level.drops.isEmpty());
            var saved = board.saveWithoutMetadata(registries);
            var reloaded = level.board = board();
            reloaded.loadAdditional(saved, registries);
            cut.run();
            assertTrue(reloaded.item().isEmpty()); assertEquals(0, reloaded.cutCount());
            assertTrue(level.drops.stream().allMatch(s -> s.is(Items.BAKED_POTATO)));
            assertEquals(3,level.drops.stream().mapToInt(ItemStack::getCount).sum());
            assertEquals(stored,reloaded.storedKnife().save(registries));
            assertEquals(stored,board.storedKnife().save(registries)); assertFalse(CuttingBoardBlockEntity.acceptsStoredKnife(tool));

            // mryt233 改：末刀被拒且回调换料，只补一份完整成品栈，不退旧料也不覆盖新料。
            level.storage = new net.minecraft.world.level.storage.DimensionDataStorage(dir.toFile(),
                net.minecraft.util.datafix.DataFixers.getDataFixer(), registries);
            reloaded.setItem(new ItemStack(Items.POTATO));
            reloaded.setCuts(2);
            cut.run();
            assertTrue(reloaded.item().is(Items.APPLE));
            var pending = level.storage.get(CuttingBoardBlock.PendingDrops.FACTORY, CuttingBoardBlock.PendingDrops.KEY);
            assertNotNull(pending);
            var delivered = new ArrayList<CompoundTag>();
            pending.deliver(ChunkPos.asLong(POS), (pos, tag) -> delivered.add(tag));
            pending.deliver(ChunkPos.asLong(POS), (pos, tag) -> fail("成品重复补发"));
            assertEquals(List.of(output.save(registries)), delivered);
            assertEquals(stored, reloaded.storedKnife().save(registries));
        } finally { registry.resetTags(); CuttingBoardBlock.clearCache(); }
    }

    @Test void authorizedHandRoutesRespectOccupiedEmptyPartialAndFullInventory() throws Exception {
        var block = allocate(CuttingBoardBlock.class); var level = allocate(TestLevel.class); var player = allocate(TestPlayer.class);
        var board = level.board = board(); player.slots = new Inventory(player); player.world=level;
        for (int i = 1; i < 36; i++) player.slots.setItem(i, new ItemStack(Items.COBBLESTONE,64));
        var hand=InteractionHand.MAIN_HAND; var socket=hit(12.9,3,5.7); var center=hit(8,4.5,8); var handle=hit(13.1,10,6);
        player.slots.setItem(0, knife()); player.sneaking=true;
        assertEquals(InteractionResult.FAIL,CuttingBoardBlock.onSneakKnifeUse(player,level,hand,socket));
        assertEquals(1,player.getMainHandItem().getCount()); assertTrue(board.storedKnife().isEmpty());
        level.allowed=true;
        assertEquals(InteractionResult.PASS,CuttingBoardBlock.onSneakKnifeUse(player,level,hand,center));
        assertTrue(CuttingBoardBlock.onSneakKnifeUse(player,level,hand,socket).consumesAction()); assertTrue(player.getMainHandItem().isEmpty());
        assertTrue(CuttingBoardBlock.onSneakKnifeUse(player,level,hand,center).consumesAction()); assertTrue(board.storedKnife().isEmpty());
        assertEquals(knife().save(registries),player.getMainHandItem().save(registries));
        prepareFood(board); player.sneaking=false;
        assertEquals(InteractionResult.PASS,CuttingBoardBlock.onSneakKnifeUse(player,level,hand,socket));
        player.sneaking=true; CuttingBoardBlock.onSneakKnifeUse(player,level,hand,socket); assertFood(board);
        assertEquals(InteractionResult.PASS,CuttingBoardBlock.onSneakKnifeUse(player,level,hand,center));
        level.allowed=false;
        assertEquals(InteractionResult.FAIL,CuttingBoardBlock.onSneakKnifeUse(player,level,hand,handle)); assertFood(board);
        level.allowed=true;
        player.slots.setItem(0,knife()); assertTrue(CuttingBoardBlock.onSneakKnifeUse(player,level,hand,handle).consumesAction());
        assertEquals(1,player.getMainHandItem().getCount()); player.slots.setItem(0,ItemStack.EMPTY);
        assertTrue(CuttingBoardBlock.onSneakKnifeUse(player,level,hand,handle).consumesAction()); assertFood(board);
        var other = InteractionHand.OFF_HAND; player.setItemInHand(other,player.getMainHandItem()); player.slots.setItem(0,ItemStack.EMPTY);
        assertEquals(InteractionResult.PASS,CuttingBoardBlock.onSneakKnifeUse(player,level,hand,socket));
        assertTrue(CuttingBoardBlock.onSneakKnifeUse(player,level,other,socket).consumesAction()); assertFood(board);
        player.sneaking=false; assertTrue(block.useWithoutItem(board.getBlockState(),level,POS,player,center).consumesAction());
        assertTrue(player.getMainHandItem().is(Items.BEEF)); assertFalse(board.storedKnife().isEmpty());
    }
}
