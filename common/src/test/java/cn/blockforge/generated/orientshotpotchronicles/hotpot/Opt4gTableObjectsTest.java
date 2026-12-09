// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.adapter.UseOutcome;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import com.mojang.serialization.Lifecycle;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.RegistrationInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stat;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.storage.WritableLevelData;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 第四批 4G/4H：{@link TableItem} / {@link TableBlock} / {@link TableObjects} 单元测试（纯无平台部分）。
 * <p>说明：1.21.1 {@link BuiltInRegistries} 在测试引导期即冻结，无法再实例化未注册的 {@link Block} 或 {@link Item}；
 * 全部模组已注册盘/碗/杯/瓶/酱瓶/竹筷实例及外部自定义 {@code TableBlock} 的世界交互回归由服务端探针 {@code Opt4gProbe}
 * 与双端对照脚本 {@code run_4g4h_baseline.py} 覆盖。</p>
 * 作者：mryt233
 */
class Opt4gTableObjectsTest {
    @BeforeAll
    static void bootstrap() {
        Opt3AttributesTest.bootstrapMinecraft();
    }

    @Test
    void vanillaAndEmptyItemsMatchTableObjectsContracts() {
        ItemStack bowl = new ItemStack(Items.BOWL);
        TableItem bowlTableItem = TableObjects.item(bowl);
        assertNotNull(bowlTableItem);
        assertFalse(bowlTableItem.keepsSelf(bowl));
        assertTrue(TableObjects.canAutoPlace(bowl));
        assertFalse(TableObjects.keepsSelf(bowl));
        assertFalse(TableObjects.holdsFood(null, bowl));
        assertSame(HotPotContent.BOWL_BLOCK, TableObjects.placedFor(bowl));

        ItemStack apple = new ItemStack(Items.APPLE);
        assertNull(TableObjects.item(apple));
        assertNull(TableObjects.placedFor(apple));
        assertFalse(TableObjects.canAutoPlace(apple));
        assertFalse(TableObjects.keepsSelf(apple));
        assertTrue(TableObjects.holdsFood(null, apple));

        ItemStack stick = new ItemStack(Items.STICK);
        assertNull(TableObjects.item(stick));
        assertFalse(TableObjects.canAutoPlace(stick));
        assertFalse(TableObjects.holdsFood(null, stick));

        assertNull(TableObjects.item(ItemStack.EMPTY));
        assertNull(TableObjects.placedFor(ItemStack.EMPTY));
        assertFalse(TableObjects.canAutoPlace(ItemStack.EMPTY));
        assertFalse(TableObjects.keepsSelf(ItemStack.EMPTY));
        assertFalse(TableObjects.holdsFood(null, ItemStack.EMPTY));
        assertTrue(TableObjects.prepareForTable(ItemStack.EMPTY).isEmpty());
    }

    @Test
    void externalRegisteredTableItemAndDualSoundPathsWorkWithoutCoreEdits() {
        Item vanillaHost = Items.PAPER;
        AtomicInteger placeCalls = new AtomicInteger();
        AtomicInteger addCalls = new AtomicInteger();
        AtomicReference<ItemStack> preparedFrom = new AtomicReference<>();

        TableItem externalAutoItem = new TableItem() {
            @Override
            public PlateBlock tableBlock(ItemStack stack) {
                return HotPotContent.BOWL_BLOCK; // 纯单元测试未注册内容时为 null，真实运行时为对应方块
            }

            @Override
            public boolean autoPlace(ItemStack stack) {
                return true;
            }

            @Override
            public boolean keepsSelf(ItemStack stack) {
                return true;
            }

            @Override
            public ItemStack prepareForTable(ItemStack stack) {
                preparedFrom.set(stack.copy());
                return new ItemStack(Items.SUGAR);
            }

            @Override
            public void playPlaceSound(Level world, BlockPos pos, ItemStack stack) {
                placeCalls.incrementAndGet();
                world.playSound(null, pos, SoundEvents.GLASS_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
            }

            @Override
            public void playAddSound(Level world, BlockPos pos, ItemStack stack) {
                addCalls.incrementAndGet();
                world.playSound(null, pos, SoundEvents.GLASS_PLACE, SoundSource.BLOCKS, 0.6F, 1.4F);
            }
        };

        try {
            TableObjects.registerItem(vanillaHost, externalAutoItem);
            ItemStack paper = new ItemStack(vanillaHost, 2);
            assertSame(externalAutoItem, TableObjects.item(paper));
            assertTrue(TableObjects.canAutoPlace(paper));
            assertTrue(TableObjects.keepsSelf(paper));
            // 所有登记为 TableItem 的物品一律不能被当成盘中食材塞进其他盘子
            assertFalse(TableObjects.holdsFood(null, paper));

            ItemStack prepared = TableObjects.prepareForTable(paper);
            assertTrue(prepared.is(Items.SUGAR));
            assertTrue(preparedFrom.get().is(vanillaHost));

            RecordingLevel level = new RecordingLevel();
            TableObjects.playPlaceSound(level, BlockPos.ZERO, null, paper);
            assertEquals(1, placeCalls.get());
            assertSound(level.sounds.get(0), SoundEvents.GLASS_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);

            level.sounds.clear();
            externalAutoItem.playAddSound(level, BlockPos.ZERO, paper);
            assertEquals(1, addCalls.get());
            assertSound(level.sounds.get(0), SoundEvents.GLASS_PLACE, SoundSource.BLOCKS, 0.6F, 1.4F);

            // 再测 autoPlace=false + 默认 playAddSound 委托 playPlaceSound
            TableItem sneakOnlyItem = new TableItem() {
                @Override
                public PlateBlock tableBlock(ItemStack stack) {
                    return null;
                }

                @Override
                public boolean autoPlace(ItemStack stack) {
                    return false;
                }

                @Override
                public void playPlaceSound(Level world, BlockPos pos, ItemStack stack) {
                    world.playSound(null, pos, SoundEvents.BAMBOO_WOOD_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
                }
            };
            TableObjects.registerItem(vanillaHost, sneakOnlyItem);
            assertFalse(TableObjects.canAutoPlace(paper));
            assertNull(TableObjects.placedFor(paper));
            assertTrue(TableObjects.keepsSelf(paper));
            assertFalse(TableObjects.holdsFood(null, paper));
            level.sounds.clear();
            sneakOnlyItem.playAddSound(level, BlockPos.ZERO, paper);
            assertSound(level.sounds.get(0), SoundEvents.BAMBOO_WOOD_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
        } finally {
            TableObjects.unregisterItem(vanillaHost);
        }

        // 卸载后恢复为非桌面食物
        assertNull(TableObjects.item(new ItemStack(vanillaHost)));
        assertFalse(TableObjects.canAutoPlace(new ItemStack(vanillaHost)));
    }

    @Test
    void tableBlockPropertiesHeightsAndDefaultsMatchContract() {
        assertTrue(PlateSize.values().length >= 9);
        assertEquals(3.0, PlateSize.BOWL.height());
        assertEquals(15.0, PlateSize.DRINK.height());
        assertEquals(6.0, PlateSize.CUP.height());
        assertEquals(6.0, SauceBottleBlock.heightOf(SauceBottleKind.SESAME_PASTE));
        assertEquals(8.0, SauceBottleBlock.heightOf(SauceBottleKind.OYSTER_SAUCE));
        assertEquals(8.0, SauceBottleBlock.heightOf(null));
        assertEquals(2.0, PlateHolderBlockEntity.TABLE_CHOPSTICKS_H);

        assertEquals(List.of(SoupVisual.NONE, SoupVisual.CLEAR, SoupVisual.RICH_STOCK,
            SoupVisual.MUSHROOM, SoupVisual.SPICY, SoupVisual.TOMATO, SoupVisual.THREE_FRESH, SoupVisual.OTHER),
            List.of(BowlBlock.SOUP.getPossibleValues().toArray(SoupVisual[]::new)));
        assertEquals("empty", DrinkBlock.EMPTY.getName());
        assertTrue(CupBlock.KIND.getPossibleValues().contains(DrinkKind.WATER));
        assertTrue(CupBlock.KIND.getPossibleValues().contains(DrinkKind.MILK));
        assertFalse(DrinkBlock.KIND.getPossibleValues().contains(DrinkKind.WATER));
        assertFalse(DrinkBlock.KIND.getPossibleValues().contains(DrinkKind.MILK));

        TableBlock defaultImpl = new TableBlock() {};
        assertEquals(UseOutcome.PASS,
            defaultImpl.useOnPlaced(null, null, BlockPos.ZERO, null, null, InteractionHand.MAIN_HAND, ItemStack.EMPTY));
        TableItem nullBlockItem = stack -> null;
        assertTrue(nullBlockItem.autoPlace(ItemStack.EMPTY));
        assertTrue(nullBlockItem.keepsSelf(ItemStack.EMPTY));
        ItemStack stick = new ItemStack(Items.STICK);
        assertSame(stick, nullBlockItem.prepareForTable(stick));
        RecordingLevel level = new RecordingLevel();
        nullBlockItem.playPlaceSound(level, BlockPos.ZERO, stick);
        assertTrue(level.sounds.isEmpty());
    }

    @Test
    void legacyPlateHolderSnbtFixturesParseAndUnknownPlateIdsSkipSafely() throws Exception {
        JsonObject root = readLegacyFixtures();
        JsonObject entries = root.getAsJsonObject("entries");
        assertNotNull(entries);
        for (String key : List.of("table_oak_mixed", "table_iron_bowl_food", "table_andesite_bowls_all_soups", "table_tall_quartz")) {
            JsonObject entry = entries.getAsJsonObject(key);
            assertNotNull(entry, () -> "缺少旧档夹具: " + key);
            assertTrue(entry.has("snbt"), () -> "旧档夹具缺少 snbt 字段: " + key);
            CompoundTag nbt = TagParser.parseTag(entry.get("snbt").getAsString());
            assertTrue(nbt.contains("Plates", Tag.TAG_LIST));
            assertFalse(nbt.getList("Plates", Tag.TAG_COMPOUND).isEmpty());
        }

        // 在未注册模组方块的纯单测 JVM 中加载旧版 Plates 列表应安全跳过未知方块而不崩溃
        CompoundTag legacyTag = new CompoundTag();
        ListTag list = new ListTag();
        list.add(legacyEntry("orients_hotpot_chronicles:quartz_small_dish", "x", "north", 3.0, 3.0));
        list.add(legacyEntry("orients_hotpot_chronicles:chopstick_rest", "x", "south", 8.0, 12.0));
        legacyTag.put("Plates", list);

        PlateHolderBlockEntity loaded = new PlateHolderBlockEntity(BlockPos.ZERO, Blocks.AIR.defaultBlockState()) {
            @Override
            public boolean isValidBlockState(BlockState state) {
                return true;
            }
        };
        var regs = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY).freeze();
        loaded.loadAdditional(legacyTag, regs);
        assertTrue(loaded.plates().isEmpty());
        CompoundTag saved = new CompoundTag();
        loaded.saveAdditional(saved, regs);
        assertTrue(saved.contains("Plates", Tag.TAG_LIST));
    }

    private static JsonObject readLegacyFixtures() throws Exception {
        try (InputStream stream = Opt4gTableObjectsTest.class.getResourceAsStream("/opt4/legacy-0.2.2-alpha/fixtures.json")) {
            assertNotNull(stream, "找不到测试资源 /opt4/legacy-0.2.2-alpha/fixtures.json");
            try (InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                return JsonParser.parseReader(reader).getAsJsonObject();
            }
        }
    }

    private static CompoundTag legacyEntry(String plateId, String axis, String facing, double x, double z) {
        CompoundTag tag = new CompoundTag();
        tag.putString("Plate", plateId);
        tag.putString("Axis", axis);
        tag.putString("Facing", facing);
        tag.put("X", DoubleTag.valueOf(x));
        tag.put("Z", DoubleTag.valueOf(z));
        tag.put("ChopsticksYaw", FloatTag.valueOf(45.0F));
        tag.put("Items", new ListTag());
        return tag;
    }

    // mryt233 改：用已登记原版栈代替冻结注册表之外的测试物品；真正的瓶、杯、桶另跑双端实机。
    @Test void bottleTakesOneDurabilityPerSipIncludingThreeRemainingAndReturnsOneBottle() {
        assertEquals(4, DrinkItem.SIPS);
        var held = new ItemStack(Items.FLINT_AND_STEEL);
        assertSame(held, DrinkSip.afterSip(held, true, true, () -> Items.GLASS_BOTTLE));
        assertEquals(0, held.getDamageValue());
        for (int damage = 1; damage < DrinkItem.SIPS; damage++) {
            assertSame(held, DrinkSip.afterSip(held, false, true, () -> Items.GLASS_BOTTLE));
            assertEquals(damage, held.getDamageValue());
            assertEquals(DrinkItem.SIPS - damage, DrinkItem.sipsLeft(held));
        }
        var empty = DrinkSip.afterSip(held, false, true, () -> Items.GLASS_BOTTLE);
        assertTrue(empty.is(Items.GLASS_BOTTLE));
        assertEquals(1, empty.getCount());
    }

    @Test void standardEatUsesAOneCountSampleAndNeverMutatesHeldBottle() {
        var level = new RecordingLevel();
        var player = new SippingPlayer(level);
        var held = new ItemStack(Items.FLINT_AND_STEEL);
        held.setDamageValue(1);
        var food = DrinkItem.sipFood();
        DrinkSip.eatSample(player, level, held, food);
        assertNotSame(held, player.sample);
        assertTrue(player.sample.is(Items.FLINT_AND_STEEL));
        assertEquals(1, player.sample.getCount());
        assertEquals(1, player.sample.getDamageValue());
        assertEquals(food, player.sample.get(DataComponents.FOOD));
        assertEquals(1, held.getCount());
        assertEquals(1, held.getDamageValue());
        assertFalse(held.has(DataComponents.FOOD));
        assertEquals(7 + food.nutrition(), player.getFoodData().getFoodLevel());
        assertEquals(food.saturation(), player.getFoodData().getSaturationLevel(), 1e-4F);
        assertEquals(1, player.uses);
        assertEquals(List.of(SoundEvents.PLAYER_BURP.getLocation(), held.getEatingSound().getLocation()),
            level.sounds.stream().map(SoundRecord::event).toList());
    }

    @Test void actualDrinkItemsUseDrinkingSoundWhenStandardEatFinishes() throws Exception {
        // mryt233 改：注册表已冻结，只实例化来调用不读字段的真实音效方法，不修改注册表。
        var field = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
        field.setAccessible(true);
        var unsafe = (sun.misc.Unsafe) field.get(null);
        for (Class<? extends Item> type : List.of(SoymilkBucketItem.class, DrinkItem.class, CupItem.class)) {
            var drink = type.cast(unsafe.allocateInstance(type));
            assertSame(SoundEvents.GENERIC_DRINK, drink.getEatingSound(), type.getSimpleName());
        }
    }

    @Test void cupAndBottleKeepEffectOrderAndCheersDoesNotEatTwice() {
        var old = HotPotContent.CHEERED;
        HotPotContent.CHEERED = DataComponents.ENCHANTMENT_GLINT_OVERRIDE;
        try {
            for (boolean bottle : List.of(true, false)) {
                var level = new RecordingLevel();
                var player = new SippingPlayer(level);
                player.getAbilities().instabuild = true; // 该断言检查效果顺序；替换容器另用独立断言。
                player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 200));
                var held = new ItemStack(Items.POTION);
                held.set(HotPotContent.CHEERED, true);
                assertSame(held, DrinkSip.finish(held, level, player, DrinkKind.ORANGE_DRINK, held.getItem(), bottle));
                var food = DrinkItem.sipFood();
                int bonus = bottle ? 0 : Config.cheersBonusHunger();
                float saturation = food.saturation() + 2 * bonus * Config.cheersBonusSaturation();
                assertEquals(7 + food.nutrition() + bonus, player.getFoodData().getFoodLevel());
                assertEquals(saturation, player.getFoodData().getSaturationLevel(), 1e-4F);
                assertEquals(bottle, player.hungerEffectAtEat);
                assertFalse(player.hasEffect(MobEffects.HUNGER));
                assertEquals(1, player.uses);
                assertEquals(List.of(SoundEvents.PLAYER_BURP.getLocation(), held.getEatingSound().getLocation()),
                    level.sounds.stream().map(SoundRecord::event).toList());
            }
            var emptyCup = DrinkSip.afterSip(new ItemStack(Items.POTION), false, false, () -> Items.GLASS_BOTTLE);
            assertTrue(emptyCup.is(Items.GLASS_BOTTLE));
            assertEquals(1, emptyCup.getCount());
        } finally {
            HotPotContent.CHEERED = old;
        }
    }

    @Test void ordinaryWaterAndMilkHaveNoFoodSettlementButMilkClearsEffects() {
        for (DrinkKind kind : List.of(DrinkKind.WATER, DrinkKind.MILK)) {
            var level = new RecordingLevel();
            var player = new SippingPlayer(level);
            player.getAbilities().instabuild = true;
            player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200));
            var held = new ItemStack(Items.POTION);
            DrinkSip.finish(held, level, player, kind, held.getItem(), false);
            assertEquals(kind == DrinkKind.WATER, player.hasEffect(MobEffects.CONFUSION));
            assertNull(player.sample);
            assertEquals(7, player.getFoodData().getFoodLevel());
            assertEquals(0F, player.getFoodData().getSaturationLevel());
            assertEquals(1, player.uses);
        }
    }

    @Test void soymilkUsesStandardFoodOnceAndReturnsSingleBucketWithoutClearingEffects() {
        var level = new RecordingLevel();
        var player = new SippingPlayer(level);
        player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200));
        var held = new ItemStack(Items.MILK_BUCKET);
        var empty = SoymilkBucketItem.finishDrink(held, level, player);
        assertTrue(empty.is(Items.BUCKET));
        assertEquals(1, empty.getCount());
        assertTrue(held.isEmpty());
        assertTrue(player.sample.is(Items.MILK_BUCKET));
        assertEquals(9, player.getFoodData().getFoodLevel());
        assertEquals(1F, player.getFoodData().getSaturationLevel(), 1e-4F);
        assertEquals(1, player.uses);
        assertTrue(player.hasEffect(MobEffects.CONFUSION));
    }

    private static final class SippingPlayer extends Player {
        ItemStack sample;
        int uses;
        boolean hungerEffectAtEat;

        SippingPlayer(Level level) {
            super(level, BlockPos.ZERO, 0F, new GameProfile(new UUID(0, 1), "SippingTest"));
            getFoodData().setFoodLevel(7);
            getFoodData().setSaturation(0F);
        }

        @Override public ItemStack eat(Level level, ItemStack stack, FoodProperties food) {
            sample = stack.copy();
            hungerEffectAtEat = hasEffect(MobEffects.HUNGER);
            return super.eat(level, stack, food);
        }

        @Override public void awardStat(Stat<?> stat, int amount) { uses += amount; }
        @Override public void displayClientMessage(Component text, boolean overlay) { }
        @Override public boolean isSpectator() { return false; }
        @Override public boolean isCreative() { return getAbilities().instabuild; }
    }

    private record SoundRecord(ResourceLocation event, SoundSource source, float volume, float pitch) {
    }

    private static void assertSound(SoundRecord actual, SoundEvent expected, SoundSource source, float volume, float pitch) {
        assertEquals(expected.getLocation(), actual.event());
        assertEquals(source, actual.source());
        assertEquals(volume, actual.volume(), 1e-4F);
        assertEquals(pitch, actual.pitch(), 1e-4F);
    }

    // mryt233 改：复用同一套原版世界测试基座，默认仍是服务端。
    static class RecordingLevel extends Level {
        final List<SoundRecord> sounds = new ArrayList<>();

        RecordingLevel() { this(false); }

        RecordingLevel(boolean client) {
            super(
                (WritableLevelData) Proxy.newProxyInstance(
                    RecordingLevel.class.getClassLoader(),
                    new Class<?>[]{WritableLevelData.class},
                    (proxy, method, args) -> defaultReturn(method.getReturnType())),
                Level.OVERWORLD,
                levelRegistries(),
                Holder.direct(new DimensionType(
                    java.util.OptionalLong.empty(), true, false, false, false, 1.0, false, false, 0, 256, 256,
                    net.minecraft.tags.BlockTags.INFINIBURN_OVERWORLD,
                    BuiltinDimensionTypes.OVERWORLD_EFFECTS, 0.0F,
                    new DimensionType.MonsterSettings(false, false,
                        net.minecraft.util.valueproviders.UniformInt.of(0, 7), 0))),
                () -> net.minecraft.util.profiling.InactiveProfiler.INSTANCE,
                client, false, 0L, 0);
        }

        private static RegistryAccess.Frozen levelRegistries() {
            RegistryAccess.Frozen base = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY).freeze();
            var damageLookup = VanillaRegistries.createLookup().lookupOrThrow(Registries.DAMAGE_TYPE);
            MappedRegistry<net.minecraft.world.damagesource.DamageType> damageTypes =
                new MappedRegistry<>(Registries.DAMAGE_TYPE, Lifecycle.stable());
            damageLookup.listElements().forEach(ref ->
                damageTypes.register(ref.key(), ref.value(), RegistrationInfo.BUILT_IN));
            damageTypes.freeze();
            return new RegistryAccess.Frozen() {
                @Override
                @SuppressWarnings("unchecked")
                public <E> Optional<Registry<E>> registry(ResourceKey<? extends Registry<? extends E>> key) {
                    if (Registries.DAMAGE_TYPE.equals(key)) {
                        return Optional.of((Registry<E>) damageTypes);
                    }
                    return base.registry(key);
                }

                @Override
                public Stream<RegistryEntry<?>> registries() {
                    return Stream.concat(
                        base.registries(),
                        Stream.of(new RegistryEntry<>(Registries.DAMAGE_TYPE, damageTypes)));
                }
            };
        }

        private static Object defaultReturn(Class<?> type) {
            if (type == boolean.class) return false;
            if (type == int.class) return 0;
            if (type == long.class) return 0L;
            if (type == float.class) return 0.0F;
            if (type == double.class) return 0.0;
            return null;
        }

        @Override
        public void playSeededSound(Player player, double x, double y, double z,
                                    Holder<SoundEvent> sound, SoundSource source,
                                    float volume, float pitch, long seed) {
            sounds.add(new SoundRecord(sound.value().getLocation(), source, volume, pitch));
        }

        @Override
        public void playSeededSound(Player player, Entity entity, Holder<SoundEvent> sound,
                                    SoundSource source, float volume, float pitch, long seed) {
            sounds.add(new SoundRecord(sound.value().getLocation(), source, volume, pitch));
        }

        @Override public void sendBlockUpdated(BlockPos pos, BlockState oldState, BlockState newState, int flags) {}
        @Override public void playSound(Player player, BlockPos pos, SoundEvent sound, SoundSource category, float volume, float pitch) {
            sounds.add(new SoundRecord(sound.getLocation(), category, volume, pitch));
        }
        @Override public void playLocalSound(double x, double y, double z, SoundEvent sound, SoundSource category, float volume, float pitch, boolean distanceDelay) {}
        @Override public String gatherChunkSourceStats() { return ""; }
        @Override public Entity getEntity(int id) { return null; }
        @Override public net.minecraft.world.level.saveddata.maps.MapItemSavedData getMapData(net.minecraft.world.level.saveddata.maps.MapId id) { return null; }
        @Override public void setMapData(net.minecraft.world.level.saveddata.maps.MapId id, net.minecraft.world.level.saveddata.maps.MapItemSavedData data) {}
        @Override public net.minecraft.world.level.saveddata.maps.MapId getFreeMapId() { return null; }
        @Override public void destroyBlockProgress(int breakerId, BlockPos pos, int progress) {}
        @Override public net.minecraft.world.scores.Scoreboard getScoreboard() { return new net.minecraft.world.scores.Scoreboard(); }
        @Override public net.minecraft.world.item.crafting.RecipeManager getRecipeManager() { return null; }
        @Override protected net.minecraft.world.level.entity.LevelEntityGetter<Entity> getEntities() { return null; }
        @Override public net.minecraft.world.ticks.LevelTickAccess<Block> getBlockTicks() { return net.minecraft.world.ticks.BlackholeTickAccess.emptyLevelList(); }
        @Override public net.minecraft.world.ticks.LevelTickAccess<net.minecraft.world.level.material.Fluid> getFluidTicks() { return net.minecraft.world.ticks.BlackholeTickAccess.emptyLevelList(); }
        @Override public net.minecraft.world.level.chunk.ChunkSource getChunkSource() { return null; }
        @Override public void levelEvent(Player player, int type, BlockPos pos, int data) {}
        @Override public void gameEvent(Holder<net.minecraft.world.level.gameevent.GameEvent> event, net.minecraft.world.phys.Vec3 pos, net.minecraft.world.level.gameevent.GameEvent.Context context) {}
        @Override public List<? extends Player> players() { return List.of(); }
        @Override public Holder<net.minecraft.world.level.biome.Biome> getUncachedNoiseBiome(int x, int y, int z) { return null; }
        @Override public float getShade(Direction direction, boolean shade) { return 1.0F; }
        @Override public net.minecraft.world.TickRateManager tickRateManager() { return null; }
        @Override public net.minecraft.world.item.alchemy.PotionBrewing potionBrewing() { return null; }
        @Override public net.minecraft.world.flag.FeatureFlagSet enabledFeatures() { return FeatureFlags.DEFAULT_FLAGS; }
        @Override public BlockPos getSharedSpawnPos() { return BlockPos.ZERO; }
        @Override public float getSharedSpawnAngle() { return 0.0F; }
    }
}
