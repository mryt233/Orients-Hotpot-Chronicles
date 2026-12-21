// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import com.google.gson.JsonObject;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class HotPot043Test {
    @org.junit.jupiter.api.AfterEach void reset() { Config.clearClient(); Config.setServer(null); }
    @BeforeAll static void boot() { Opt3AttributesTest.bootstrapMinecraft(); }

    // mryt233 改：在进度触发器读取玩家进度的瞬间换料，避免只测到回调结束后的库存。
    private static class RewardPlayer extends net.minecraft.server.level.ServerPlayer {
        Runnable reward;
        ItemStack hand;
        net.minecraft.world.entity.player.Inventory bag;
        ItemStack offeredDrop;
        @Override public net.minecraft.world.entity.player.Inventory getInventory() { return bag; }
        @Override public net.minecraft.world.entity.item.ItemEntity drop(ItemStack stack, boolean scatter) {
            offeredDrop = stack;
            return null; // 记录原版满包交付尝试，不模拟地面实体成功生成。
        }
        @Override public ItemStack getItemInHand(net.minecraft.world.InteractionHand side) { return hand; }
        @Override public void setItemInHand(net.minecraft.world.InteractionHand side, ItemStack stack) { hand = stack; }
        @Override public boolean hasInfiniteMaterials() { return false; }
        RewardPlayer() { super(null, null, null, null); }
        @Override public net.minecraft.server.PlayerAdvancements getAdvancements() {
            var action = reward;
            reward = null;
            if (action != null) action.run();
            return null;
        }
    }

    @Test void bothTakePathsCommitOnePortionBeforeRewardCanReplaceIt() throws Exception {
        RewardPlayer player = rewardPlayer();
        var shrimp = HotPotContent.COOKED_SHRIMP;
        var held = HotPotContent.HELD_FOOD;
        try {
            HotPotContent.COOKED_SHRIMP = Items.COOKED_COD;
            HotPotContent.HELD_FOOD = net.minecraft.core.component.DataComponentType.<HeldFood>builder()
                .persistent(HeldFood.CODEC).build();
            for (boolean sticks : new boolean[]{false, true}) {
                var pot = new HotPotBlockEntity(net.minecraft.world.level.block.entity.BlockEntityType.CHEST,
                    net.minecraft.core.BlockPos.ZERO, net.minecraft.world.level.block.Blocks.CHEST.defaultBlockState()) {
                    @Override public boolean hasPot() { return true; }
                    @Override void finishCollection() { markDirtyAndSync(); }
                };
                pot.setLevel(new Batch1ALevel(false));
                var tool = new ItemStack(Items.STICK);
                pot.slots.replaceCooked(0, new ItemStack(Items.COOKED_COD));
                pot.slots.xpValue()[0] = .25f;
                player.reward = () -> {
                    assertTrue(pot.consumeOneCookedForMinigame(null).isEmpty());
                    assertEquals(.25f, pot.slots.pendingXp());
                    if (sticks) assertTrue(Chopsticks.held(tool).is(Items.COOKED_COD));
                    pot.setItem(0, new ItemStack(Items.APPLE));
                };
                if (sticks) assertTrue(pot.pickWithChopsticks(player, tool, 0));
                else assertTrue(pot.consumeOneCookedForMinigame(player).is(Items.COOKED_COD));
                assertNull(player.reward);
                assertTrue(pot.getItem(0).is(Items.APPLE));
                assertFalse(pot.slots.cooked()[0]);
            }
        } finally {
            HotPotContent.COOKED_SHRIMP = shrimp;
            HotPotContent.HELD_FOOD = held;
        }
    }

    // mryt233 改：真实容器调用次序，拒收与抽走后补同种新料不能混淆。
    @Test void hopperReturnKeepsOnlyTheUncommittedPortion() throws Exception {
        var pot = new HotPotBlockEntity(net.minecraft.world.level.block.entity.BlockEntityType.CHEST,
            net.minecraft.core.BlockPos.ZERO, net.minecraft.world.level.block.Blocks.CHEST.defaultBlockState()) {
            @Override public boolean hasPot() { return true; }
            @Override void finishCollection() { markDirtyAndSync(); }
        };
        pot.setLevel(new Batch1ALevel(false));
        pot.slots.replaceCooked(0, new ItemStack(Items.COOKED_COD));
        pot.slots.xpValue()[0] = .25f;
        pot.slots.overcook()[0] = 37;
        pot.slots.doneness()[0] = HotPotCooking.FULL_DONE;
        ItemStack original = pot.getItem(0).copy();
        // mryt233 改：直接走原版的单格抽取；漏斗五格都未满，但不能合并熟鳕鱼。
        net.minecraft.world.level.block.entity.HopperBlockEntity hopper =
            new net.minecraft.world.level.block.entity.HopperBlockEntity(
                net.minecraft.core.BlockPos.ZERO, net.minecraft.world.level.block.Blocks.HOPPER.defaultBlockState());
        java.lang.reflect.Method pull = hopper.getClass().getDeclaredMethod("tryTakeInItemFromSlot",
            net.minecraft.world.level.block.entity.Hopper.class, net.minecraft.world.Container.class,
            int.class, net.minecraft.core.Direction.class);
        pull.setAccessible(true);
        for (int i = 0; i < 5; i++) hopper.setItem(i, new ItemStack(Items.APPLE));
        assertEquals(false, pull.invoke(null, hopper, pot, 0, net.minecraft.core.Direction.DOWN));
        assertSame(Items.COOKED_COD, pot.getItem(0).getItem());
        pot.trackSlotChanges();
        assertTrue(pot.slots.cooked()[0]);
        assertEquals(.25f, pot.slots.xpValue()[0]);
        assertEquals(37, pot.slots.overcook()[0]);
        assertEquals(HotPotCooking.FULL_DONE, pot.slots.doneness()[0]);
        hopper.setItem(0, ItemStack.EMPTY);
        assertEquals(true, pull.invoke(null, hopper, pot, 0, net.minecraft.core.Direction.DOWN));
        assertSame(Items.COOKED_COD, hopper.getItem(0).getItem());
        assertTrue(pot.getItem(0).isEmpty());
        pot.setItem(0, original.copy());
        assertFalse(pot.slots.cooked()[0]);
        assertEquals(0F, pot.slots.xpValue()[0]);
        pot.slots.replaceCooked(0, original.copy());
        pot.removeItem(0, 1);
        pot.trackSlotChanges();
        pot.setItem(0, original.copy());
        assertFalse(pot.slots.cooked()[0]);
        pot.slots.replaceCooked(0, original.copy());
        pot.removeItem(0, 1);
        pot.setItem(0, new ItemStack(Items.APPLE));
        assertFalse(pot.slots.cooked()[0]);
    }

    private static RewardPlayer rewardPlayer() throws Exception {
        var access = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
        access.setAccessible(true);
        var player = (RewardPlayer) ((sun.misc.Unsafe) access.get(null)).allocateInstance(RewardPlayer.class);
        return player;
    }

    // mryt233 改：走原版点击分派；只有进度监听器委托给服务端玩家替身。
    private static void menuReward(ClickType action, int button, boolean sticks, Item replacement) throws Exception {
        Batch1ALevel world = new Batch1ALevel(false);
        Player p = new Player(world, BlockPos.ZERO, 0F, new GameProfile(UUID.randomUUID(), "cook")) {
            @Override public boolean isSpectator() { return false; }
            @Override public boolean isCreative() { return false; }
            @Override public boolean canInteractWithBlock(BlockPos pos, double range) { return true; }
        };
        RewardPlayer listener = rewardPlayer();
        boolean[] checkedHeat = {false};
        StoveBlockEntity stove = new StoveBlockEntity(BlockEntityType.FURNACE, BlockPos.ZERO, Blocks.FURNACE.defaultBlockState()) {
            @Override public boolean hasPot() { return true; }
            @Override public HotPotMaterial potMaterial() { return HotPotMaterial.IRON; }
            @Override public boolean isHeated() { checkedHeat[0] = true; return true; }
            @Override void notifyTaken(Player who, ItemStack taken) { super.notifyTaken(listener, taken); }
        };
        stove.setLevel(world);
        world.entities.put(BlockPos.ZERO, stove);
        HotPotScreenHandler menu = new HotPotScreenHandler(2, p.getInventory(), stove);
        Item shrimp = HotPotContent.COOKED_SHRIMP;
        Item chopsticks = HotPotContent.CHOPSTICKS;
        try {
            HotPotContent.COOKED_SHRIMP = Items.COOKIE;
            HotPotContent.CHOPSTICKS = Items.STICK;
            if (sticks) menu.setCarried(new ItemStack(Items.STICK));
            stove.slots.replaceCooked(0, new ItemStack(Items.COOKIE));
            stove.slots.xpValue()[0] = .25f;
            boolean[] special = {false};
            checkedHeat[0] = false;
            listener.reward = () -> {
                if (sticks) assertTrue(checkedHeat[0]);
                assertFalse(stove.slots.cooked()[0]);
                assertEquals(.25f, stove.slots.pendingXp());
                stove.setItem(0, new ItemStack(replacement));
                listener.reward = () -> special[0] = true;
            };
            menu.clicked(0, button, action, p);
            assertTrue(special[0]);
            assertSame(replacement, stove.getItem(0).getItem());
            assertFalse(stove.slots.cooked()[0]);
            assertEquals(.25f, stove.slots.pendingXp());
            if (sticks) assertSame(Items.STICK, menu.getCarried().getItem());
        } finally {
            HotPotContent.COOKED_SHRIMP = shrimp;
            HotPotContent.CHOPSTICKS = chopsticks;
        }
    }

    @Test void shiftRewardKeepsNewIngredient() throws Exception {
        menuReward(ClickType.QUICK_MOVE, 0, false, Items.APPLE);
        menuReward(ClickType.QUICK_MOVE, 0, false, Items.COOKIE);
    }

    @Test void clickAndHotbarRewardKeepNewIngredient() throws Exception {
        menuReward(ClickType.PICKUP, 0, false, Items.APPLE);
        menuReward(ClickType.SWAP, 2, false, Items.APPLE);
    }

    @Test void chopsticksRewardKeepsNewIngredient() throws Exception {
        menuReward(ClickType.PICKUP, 0, true, Items.APPLE);
    }

    @Test void bowlIsDeliveredBeforeRewardChangesHand() throws Exception {
        var pot = new HotPotBlockEntity(net.minecraft.world.level.block.entity.BlockEntityType.CHEST,
            net.minecraft.core.BlockPos.ZERO, net.minecraft.world.level.block.Blocks.CHEST.defaultBlockState()) {
            @Override public boolean hasPot() { return true; }
            @Override int shownIn(net.minecraft.world.entity.player.Player p, int cell) { return 0; }
        };
        pot.setLevel(new Batch1ALevel(false));
        RewardPlayer player = rewardPlayer();
        player.hand = new ItemStack(Items.BOWL);
        Item oldShrimp = HotPotContent.COOKED_SHRIMP;
        boolean[] special = {false};
        HotPotContent.COOKED_SHRIMP = Items.COOKED_COD;
        pot.slots.replaceCooked(0, new ItemStack(Items.COOKED_COD));
        pot.slots.xpValue()[0] = .25f;
        player.reward = () -> {
            assertTrue(pot.getItem(0).isEmpty());
            assertEquals(.25f, pot.slots.pendingXp());
            assertNotNull(player.hand.get(DataComponents.CONTAINER));
            player.hand = new ItemStack(Items.APPLE);
            player.reward = () -> special[0] = true;
        };
        try {
            assertTrue(pot.serveWithBowl(player, net.minecraft.world.InteractionHand.MAIN_HAND, 0));
            assertSame(Items.APPLE, player.hand.getItem());
            assertTrue(special[0]);
        } finally { HotPotContent.COOKED_SHRIMP = oldShrimp; }
    }

    @Test void stackedBowlsAttemptDeliveryBeforeRewardEvenWithFullInventory() throws Exception {
        for (boolean full : new boolean[]{false, true}) {
            var pot = new HotPotBlockEntity(BlockEntityType.CHEST, BlockPos.ZERO, Blocks.CHEST.defaultBlockState()) {
                @Override public boolean hasPot() { return true; }
                @Override int shownIn(Player p, int cell) { return 0; }
            };
            pot.setLevel(new Batch1ALevel(false));
            RewardPlayer player = rewardPlayer();
            player.hand = new ItemStack(Items.BOWL, 2);
            player.bag = new net.minecraft.world.entity.player.Inventory(player);
            if (full) for (int i = 0; i < 36; i++) player.bag.setItem(i, new ItemStack(Items.STONE, 64));
            pot.slots.replaceCooked(0, new ItemStack(Items.COOKED_COD));
            player.reward = () -> {
                assertEquals(1, player.hand.getCount());
                assertEquals(full, player.offeredDrop != null);
                ItemStack served = full ? player.offeredDrop : player.bag.getItem(0);
                assertNotNull(served.get(DataComponents.CONTAINER));
                assertTrue(pot.consumeOneCookedForMinigame(null).isEmpty());
                player.hand = new ItemStack(Items.APPLE);
            };
            assertTrue(pot.serveWithBowl(player, net.minecraft.world.InteractionHand.MAIN_HAND, 0));
            assertSame(Items.APPLE, player.hand.getItem());
        }
    }

    @Test void unrelatedRemoteValuesStayOutOfPatch() {
        var view = new JsonObject();
        var local = new JsonObject(); local.addProperty("particle_intensity", 29); view.add("client", local);
        var rack = new JsonObject(); rack.addProperty("rack_max_visual_items", 5);
        rack.addProperty("auto_overflow_to_adjacent", false); view.add("rack", rack);
        view.addProperty("mode", "x");
        var changes = Config.localChanges(view);
        assertFalse(Config.hasAuthorityChanges(changes));
        assertEquals(5, changes.getAsJsonObject("rack").get("rack_max_visual_items").getAsInt());
        assertEquals(29, changes.getAsJsonObject("client").get("particle_intensity").getAsInt());
        assertFalse(changes.has("mode"));
        assertTrue(Config.hasAuthorityChanges(view));
    }

    @Test void defaultFallbackKeepsPortionsAndFoodProperties(@TempDir Path temp) {
        HotPotCooking.cookRevision();
        Config.init(temp, true);
        Config.load();
        var input = new ItemStack(Items.APPLE, 3);
        input.set(DataComponents.CUSTOM_NAME, net.minecraft.network.chat.Component.literal("food"));
        var external = ResourceLocation.parse("sample:apple");
        assertTrue(HotPotCooking.externalFood(external, input));
        assertFalse(HotPotCooking.externalFood(HotPot.id("apple"), input));
        assertFalse(HotPotCooking.externalFood(ResourceLocation.withDefaultNamespace("apple"), input));
        assertFalse(HotPotCooking.externalFood(external, new ItemStack(Items.STICK)));
        assertEquals(200, HotPotCooking.cookTicks(null, input));
        var output = HotPotCooking.finishWithSoup(null, input, null);
        assertTrue(ItemStack.matches(input, output));
        assertNotSame(input, output);
        output.setCount(1);
        assertEquals(3, input.getCount());
    }

    @Test void oldCookedTofuDoesNotBorrowFallbackDuration(@TempDir Path temp) throws Exception {
        var old = HotPotContent.HOT_TOFU;
        try {
            HotPotContent.HOT_TOFU = Items.COOKED_COD;
            Config.init(temp, true);
            Config.rememberTofuCooking(200,600);
            java.nio.file.Files.writeString(temp.resolve(HotPot.MOD_ID+".json"), "{\"cooking\":{\"fallback_ticks\":600}}");
            Config.reload();
            var pot = new HotPotBlockEntity(net.minecraft.world.level.block.entity.BlockEntityType.CHEST,
                net.minecraft.core.BlockPos.ZERO, net.minecraft.world.level.block.Blocks.CHEST.defaultBlockState());
            pot.slots.ingredients().setItem(0, new ItemStack(Items.COOKED_COD));
            pot.slots.cooked()[0] = true;
            pot.slots.recomputeCookTimes();
            assertEquals(200, pot.slots.cookDur()[0]);
        } finally { HotPotContent.HOT_TOFU = old; }
    }

    @Test void clearAndZeroChiliRemoveOnlyOldFlavour() {
        var savedSoup = HotPotContent.COOKED_IN_SOUP;
        var savedLevel = HotPotContent.SPICY_LEVEL;
        try {
            HotPotContent.COOKED_IN_SOUP = net.minecraft.core.component.DataComponentType.<String>builder()
                .persistent(com.mojang.serialization.Codec.STRING).build();
            HotPotContent.SPICY_LEVEL = net.minecraft.core.component.DataComponentType.<Integer>builder()
                .persistent(com.mojang.serialization.Codec.INT).build();
            var dish = new ItemStack(Items.BREAD, 2);
            var original = dish.get(DataComponents.FOOD);
            HotPotCookingRun.applyBroth(dish, SoupBase.SPICY.def(), 3);
            assertEquals(3, dish.get(HotPotContent.SPICY_LEVEL));
            var part = dish.split(1);
            HotPotCookingRun.applyBroth(part, SoupBase.CLEAR.def(), 3);
            assertFalse(part.has(HotPotContent.SPICY_LEVEL));
            assertEquals("clear", part.get(HotPotContent.COOKED_IN_SOUP));
            assertEquals(3, dish.get(HotPotContent.SPICY_LEVEL));
            HotPotCookingRun.applyBroth(dish, SoupBase.SPICY.def(), 0);
            assertFalse(dish.has(HotPotContent.SPICY_LEVEL));
            assertEquals(original, dish.get(DataComponents.FOOD));
            assertEquals(original, part.get(DataComponents.FOOD));
        } finally {
            HotPotContent.COOKED_IN_SOUP = savedSoup;
            HotPotContent.SPICY_LEVEL = savedLevel;
        }
    }
}
