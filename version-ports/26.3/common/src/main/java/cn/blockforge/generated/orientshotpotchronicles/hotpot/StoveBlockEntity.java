// mryt233 改：0.4.2-beta 适配 26.3。
// mryt233 改：26.2 原版 API；第三批 3G 存读档适配。
package cn.blockforge.generated.orientshotpotchronicles.hotpot;
// mryt233 改：批 2B 专属操作音效。

// mryt233 改（2026-11-11）：限定类名改用 import，逻辑不变。
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;

// mryt233 改（2026-11-11）：第三批 3G 存读档改走适配小包，键名与结构不变。
import cn.blockforge.generated.orientshotpotchronicles.hotpot.adapter.BeIo;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.api.HotpotScreens;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

/**
 * 组合灶台的方块实体。
 * 作者：mryt233
 */
public class StoveBlockEntity extends HotPotBlockEntity {
    public static final int FUEL_SLOTS = 1;
    static final TagKey<Block> EXTERNAL_COOKWARE = TagKey.create(Registries.BLOCK, HotPot.id("external_cookware"));

    private final SimpleContainer fuel = new SimpleContainer(FUEL_SLOTS) {
        @Override
        public void setChanged() {
            StoveBlockEntity.this.setChanged();
        }
    };
    private int burnTicks = 0;
    private int burnTotal = 0;
    private int fuelType = -1;
    /** 汤锅空烧或空灶支撑外部厨具时，只要有燃料就点火，不消耗燃料。 */
    private boolean idleFlame = false;
    private boolean manualOff; // mryt233 改：手动停火不清空待用燃料。
    private boolean attachedPotDropped = false;

    public StoveBlockEntity(BlockPos worldPosition, BlockState state) {
        this(HotPotContent.STOVE_BE, worldPosition, state);
    }

    StoveBlockEntity(net.minecraft.world.level.block.entity.BlockEntityType<?> type, BlockPos worldPosition, BlockState state) {
        super(type, worldPosition, state);
    }

    @Override
    protected void serverTick(Level world) {
        if (cookingTick || isRemoved()) return;
        boolean changed = false;
        BlockState state = world.getBlockState(worldPosition);
        if (world.getGameTime() % 20L == 0L && state.getBlock() instanceof StoveBlock stove && stove.lift() > 0) {
            stove.placeTop(world, worldPosition);
        }
        if (manualOff) {
            syncLit(world, state, false);
            super.serverTick(world);
            return;
        }
        HotPotBlockEntity pot = heatedPot();
        boolean potHasSoup = pot != null && pot.hasSoup();
        boolean potWantsHeat = potHasSoup && HotPotCookingRun.hasCookableRaw(pot);
        boolean soupIdle = potHasSoup && !potWantsHeat;
        // mryt233 改：有汤但没有能煮的格时暂停余燃、仍可空烧；无汤或拆锅时已有余燃自然烧完。
        if (burnTicks > 0 && !soupIdle) {
            burnTicks--;
            if (burnTicks == 0) {
                fuelType = -1;
                burnTotal = 0;
                changed = true;
            }
        }
        // 像熔炉一样：只有锅里确实还有要煮的东西时才烧掉下一份燃料。
        if (burnTicks <= 0 && potWantsHeat && consumeFuel()) {
            changed = true;
        }
        // mryt233 改：无本模组锅时，外部厨具也能借用空烧；高灶的直接支撑格是上半截上方。
        boolean idle = burnTicks <= 0 && HotPotFuel.burnTicksOf(level, fuel.getItem(0), this) > 0
            && (soupIdle || pot == null && state.getBlock() instanceof StoveBlock stove
                && level.getBlockState(worldPosition.above(stove.lift() > 0 ? 2 : 1)).is(EXTERNAL_COOKWARE));
        if (idle != idleFlame) {
            idleFlame = idle;
            changed = true;
        }
        boolean lit = burnTicks > 0 || idleFlame;
        syncLit(world, state, lit);
        if (changed) {
            markDirtyAndSync();
        } else if (burnTicks > 0 && world.getGameTime() % 20L == 0L) {
            markCookingProgress(); // mryt233 改：余燃计时不改变锅槽候选。
        }
        int warmthDuration = Config.warmthDuration();
        if (lit && warmthDuration > 0 && world.getGameTime() % Math.max(1, Config.warmthIntervalTicks()) == 0L && pot != null) {
            giveWarmth(world, worldPosition, warmthDuration);
        }
        super.serverTick(world);
    }

    private void syncLit(Level world, BlockState state, boolean lit) {
        if (StoveBlock.isStove(state) && state.getValue(StoveBlock.LIT) != lit) {
            world.setBlock(worldPosition, state.setValue(StoveBlock.LIT, lit), Block.UPDATE_CLIENTS);
            syncTallTop(state);
        }
    }

    public boolean manualOff() { return manualOff; }

    void setManualOff(boolean off) {
        if (manualOff == off || level != null && level.isClientSide()) return;
        manualOff = off;
        if (off) {
            clearFlame();
            if (level != null) {
                syncLit(level, level.getBlockState(worldPosition), false);
                HotPotBlockEntity pot = heatedPot();
                if (pot != null && pot != this) pot.updateStandaloneBoilingVisual(false);
            }
        }
        markDirtyAndSync();
    }

    private void clearFlame() {
        burnTicks = 0;
        burnTotal = 0;
        fuelType = -1;
        idleFlame = false;
    }

    /** 围锅回血：默认每 4 秒给范围内玩家续一次生命恢复 I，做法同原版信标（环境效果、粒子很淡）；mryt233 改：参数读取 Config.warmth*()。 */
    static void giveWarmth(Level world, BlockPos worldPosition) {
        giveWarmth(world, worldPosition, Config.warmthDuration());
    }

    static void giveWarmth(Level world, BlockPos worldPosition, int duration) {
        if (duration <= 0) {
            return;
        }
        int range = Math.max(1, Config.warmthRange());
        int amplifier = Math.max(0, Config.warmthAmplifier());
        AABB area = new AABB(worldPosition).inflate(range);
        for (Player player : world.getEntitiesOfClass(Player.class, area)) {
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, duration, amplifier, true, true));
        }
    }

    @Nullable
    private HotPotBlockEntity heatedPot() {
        if (hasPot()) {
            return this;
        }
        if (level != null && level.getBlockEntity(worldPosition.above()) instanceof HotPotBlockEntity pot) {
            return pot;
        }
        return null;
    }

    private boolean consumeFuel() {
        if (level == null || manualOff) {
            return false;
        }
        ItemStack stack = fuel.getItem(0);
        int ticks = HotPotFuel.burnTicksOf(level, stack, this);
        if (ticks <= 0) {
            return false;
        }
        HotPotFuel grade = HotPotFuel.gradeOf(stack, ticks);
        var remainderItem = stack.getItem().getCraftingRemainder();
        stack.shrink(1);
        if (stack.isEmpty()) {
            fuel.setItem(0, remainderItem == null ? ItemStack.EMPTY : remainderItem.create());
        }
        burnTicks = ticks;
        burnTotal = ticks;
        fuelType = grade.ordinal();
        return true;
    }

    // mryt233 改：委托平台已装配的原版掉落桥，保留游戏规则与回滚语义。
    public interface DropSpawner {
        void spawn(net.minecraft.world.level.Level world,
                   java.util.function.Supplier<net.minecraft.world.entity.item.ItemEntity> factory, ItemStack stack);
    }
    private static DropSpawner dropSpawner = (world, factory, stack) -> {
        throw new IllegalStateException("方块掉落调用桥未安装");
    };
    public static void installDropSpawner(DropSpawner spawner) {
        dropSpawner = java.util.Objects.requireNonNull(spawner);
    }

    public boolean attachPot(HotPotMaterial material, Direction.Axis handleAxis) {
        if (level == null || level.isClientSide() || material == null) {
            return false;
        }
        BlockState state = level.getBlockState(worldPosition);
        if (!StoveBlock.isStove(state) || state.getValue(StoveBlock.POT).hasPot()) {
            return false;
        }
        if (!level.setBlock(worldPosition, state.setValue(StoveBlock.POT, StovePot.of(material))
            .setValue(StoveBlock.SOUP, SoupVisual.NONE)
            .setValue(StoveBlock.POT_AXIS, handleAxis), Block.UPDATE_CLIENTS)) return false;
        syncTallTop(state);
        markDirtyAndSync();
        return true;
    }

    /** mryt233 改：点灶和原版放块转锅共用；只在装上且读入内容后广播一次。 */
    boolean mountPot(HotPotMaterial material, Direction.Axis axis, ItemStack stack) {
        if (!attachPot(material, axis)) return false;
        loadPotContents(stack);
        level.playSound(null, worldPosition, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.3F, 1.5F);
        return true;
    }

    /**
     * 潜行右键拆锅：整锅（汤底 + 食材 + 熟度）打包成锅物品给玩家，灶台恢复为空灶。
     */
    public void detachPot(Player player) {
        if (level == null || level.isClientSide() || !hasPot()) {
            return;
        }
        HotPotMaterial material = potMaterial();
        if (material == null) {
            return;
        }
        ItemStack pot = toPotItem(material);
        HotPotCriterion.fire(player, "carry_pot");
        removePot();
        if (!player.getInventory().add(pot)) {
            player.drop(pot, false, net.minecraft.util.Prediction.SERVER_ONLY); // mryt233 改：26.3 服务端掉落
        }
        level.playSound(null, worldPosition, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.25F, 0.75F);
        markDirtyAndSync();
    }

    // mryt233 改：同刻拆装相同材质也不能让旧菜单接管新锅。只在内存中标记。
    private int potGeneration;
    int potGeneration() { return potGeneration; }

    /** 锅从灶上拿走后：清空锅数据，灶台变回空灶。 */
    private void removePot() {
        potGeneration++;
        clearPotContents();
        attachedPotDropped = false;
        BlockState state = level.getBlockState(worldPosition);
        level.setBlock(worldPosition, state.setValue(StoveBlock.POT, StovePot.NONE)
            .setValue(StoveBlock.SOUP, SoupVisual.NONE), Block.UPDATE_CLIENTS);
        syncTallTop(state);
        markDirtyAndSync();
    }

    /** mryt233 改（2026-11-20）：装锅、拆锅、挖锅后立即同步高灶台上半截状态，不等 20 tick 周期补顶。 */
    private void syncTallTop(BlockState state) {
        if (level != null && state.getBlock() instanceof StoveBlock stove && stove.lift() > 0) {
            stove.placeTop(level, worldPosition);
        }
    }

    public void breakPot(Player player) {
        if (level == null || level.isClientSide() || !hasPot()) {
            return;
        }
        HotPotMaterial material = potMaterial();
        if (material == null) {
            return;
        }
        HotPotBlock potBlock = HotPotContent.blockFor(material);
        BlockState potState = potBlock.defaultBlockState()
            .setValue(HotPotBlock.AXIS, getBlockState().getValue(StoveBlock.POT_AXIS));
        // mryt233 改（2026-11-19）：快照独立于随后移除的锅状态，客户端按真实锅形状生成效果。
        if (level instanceof net.minecraft.server.level.ServerLevel server) {
            cn.blockforge.generated.orientshotpotchronicles.network.HotPotNetwork.potBroken(
                server, worldPosition, getBlockState(), potState);
        }
        if (!player.isCreative()) {
            if (player.hasCorrectToolForDrops(potState)) {
                dropPotResource(toPotItem(material));
            } else {
                dropContents();
            }
            player.getMainHandItem().mineBlock(level, potState, worldPosition, player);
            player.awardStat(Stats.BLOCK_MINED.get(potBlock));
            player.causeFoodExhaustion(0.005F);
        }
        removePot();
    }

    /** mryt233 改（2026-11-19）：从锅沿掉落；原版仍负责掉落开关、拾取延迟与平台捕获。 */
    @Override
    protected void dropPotResource(ItemStack stack) {
        if (level == null || level.isClientSide() || stack.isEmpty()) return;
        BlockState state = getBlockState();
        if (!StoveBlock.isStove(state)) {
            super.dropPotResource(stack);
            return;
        }
        var point = StoveBlock.potDropPoint(worldPosition, state);
        dropSpawner.spawn(level,
            () -> new net.minecraft.world.entity.item.ItemEntity(level,
                point.x + (level.getRandom().nextDouble() - .5) * .25,
                point.y, point.z + (level.getRandom().nextDouble() - .5) * .25, stack), stack);
    }

    public void dropAttachedPot(HotPotMaterial material) {
        if (attachedPotDropped || level == null || level.isClientSide()) {
            return;
        }
        attachedPotDropped = true;
        if (material != null) {
            dropPotResource(toPotItem(material));
            clearPotContents();
        }
    }

    public Container fuelInventory() {
        return fuel;
    }

    public void openFuelScreen(Player player) {
        if (level == null || level.isClientSide() || !(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        HotpotScreens.openFuel(serverPlayer, this);
    }

    public void dropFuel() {
        if (level == null || level.isClientSide()) {
            return;
        }
        ItemStack stack = fuel.getItem(0);
        if (!stack.isEmpty()) {
            Block.popResource(level, worldPosition, stack);
            fuel.setItem(0, ItemStack.EMPTY);
            markDirtyAndSync();
        }
    }

    public boolean burning() {
        return burnTicks > 0 || idleFlame;
    }

    public boolean idle() {
        return idleFlame && burnTicks <= 0;
    }

    int menuFireState() {
        if (manualOff) return MenuFire.MANUAL_OFF;
        if (burnTicks > 0) return MenuFire.FUEL;
        return idleFlame ? MenuFire.IDLE : MenuFire.OFF;
    }

    int menuBurnProgress() {
        return MenuFire.encodeProgress(burnTicks, burnTotal);
    }

    public int burnTicks() {
        return burnTicks;
    }

    public int burnTotal() {
        return burnTotal;
    }

    public int fuelType() {
        return fuelType;
    }

    public float power() {
        HotPotFuel fuel = HotPotFuel.byId(fuelType);
        return fuel == null ? 0F : fuel.power();
    }

    public int fuelComparatorLevel() {
        if (burnTotal <= 0) {
            return 0;
        }
        return (int) Math.min(15, Math.ceil(15.0 * burnTicks / burnTotal));
    }

    @Override
    protected void saveAdditional(ValueOutput nbt) {
        super.saveAdditional(nbt);
        BeIo.write(nbt, w -> {
            w.putInt("BurnTicks", burnTicks);
            w.putInt("BurnTotal", burnTotal);
            w.putInt("FuelType", fuelType);
            w.putBoolean("IdleFlame", idleFlame);
            w.putBoolean("ManualOff", manualOff);
            // 灶膛燃料单独存进 "Fuel" 子标签，避开父类 81 格用的 "Items" 键。
            NonNullList<ItemStack> list = NonNullList.withSize(FUEL_SLOTS, ItemStack.EMPTY);
            list.set(0, fuel.getItem(0));
            w.child("Fuel").putItems(list);
        });
    }

    @Override
    protected void loadAdditional(ValueInput nbt) {
        super.loadAdditional(nbt);
        BeIo.read(nbt, r -> {
            burnTicks = r.getInt("BurnTicks", 0);
            burnTotal = r.getInt("BurnTotal", 0);
            fuelType = r.getInt("FuelType", -1);
            idleFlame = r.getBoolean("IdleFlame", false);
            manualOff = r.getBoolean("ManualOff", false);
            if (manualOff) clearFlame();
            fuel.clearContent();
            if (r.hasCompound("Fuel")) {
                NonNullList<ItemStack> list = NonNullList.withSize(FUEL_SLOTS, ItemStack.EMPTY);
                r.child("Fuel").loadItems(list);
                fuel.setItem(0, list.get(0));
            }
        });
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level != null && !consumeBreakHandled()) {
            dropAttachedPot(state.getValue(StoveBlock.POT).material());
            dropContents();
            dropFuel();
        }
    }
}
