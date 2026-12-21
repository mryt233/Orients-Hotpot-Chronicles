// mryt233 改：0.4.3-beta 适配 1.16.5。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import net.minecraft.world.level.block.entity.BlockEntityType;
// mryt233 改：批 2B 专属操作音效。

// mryt233 改（2026-11-11）：限定类名改用 import，逻辑不变。
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.tags.Tag;

// mryt233 改（2026-11-11）：第三批 3G 存读档改走适配小包，键名与结构不变。
import cn.blockforge.generated.orientshotpotchronicles.hotpot.adapter.BeIo;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.api.HotpotScreens;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

/**
 * 组合灶台的方块实体。
 *
 * <p>它继承火锅方块实体，因此燃料、锅内 81 格、汤底和烹饪数据都在同一个
 * 方块实体中保存；灶台未放锅时只运行燃料部分。</p>
 *
 * <p>燃料采用熔炉式交互：右键灶台底座打开灶膛界面，把煤、木柴等原版熔炉燃料
 * 放进专用槽位。可烧的物品与各自的燃烧时长完全取自原版熔炉数据，只有确实需要
 * 加热时才消耗下一份燃料，不会空烧。</p>
 */
public class StoveBlockEntity extends HotPotBlockEntity {
    /** 灶膛只留一个燃料槽，和熔炉的燃料槽一样。 */
    public static final int FUEL_SLOTS = 1;
    static final Tag.Named<Block> EXTERNAL_COOKWARE = cn.blockforge.orient.framework.compat.LegacyGame.blockTag(HotPot.id("external_cookware"));

    /** mryt233 改（2026-11-19）：平台安装原版掉落调用桥，公共代码不依赖 Mixin 源码集。 */
    @FunctionalInterface
    public interface DropSpawner {
        void spawn(Level level, java.util.function.Supplier<net.minecraft.world.entity.item.ItemEntity> factory, ItemStack stack);
    }

    private static DropSpawner dropSpawner = (world, factory, stack) -> {
        throw new IllegalStateException("精确掉落入口尚未安装");
    };

    public static void installDropSpawner(DropSpawner spawner) {
        dropSpawner = java.util.Objects.requireNonNull(spawner);
    }

    private final SimpleContainer fuel = new SimpleContainer(FUEL_SLOTS);
    private int burnTicks = 0;
    private int burnTotal = 0;
    private int fuelType = -1;
    /** 汤锅空烧或空灶支撑外部厨具时，只要有燃料就点火，不消耗燃料。 */
    private boolean idleFlame = false;
    private boolean manualOff; // mryt233 改：手动停火不清空待用燃料。
    private boolean attachedPotDropped = false;

    public StoveBlockEntity() { this(BlockPos.ZERO, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState()); }

    public StoveBlockEntity(BlockPos worldPosition, BlockState state) {
        this(HotPotContent.STOVE_BE, worldPosition, state);
    }

    StoveBlockEntity(BlockEntityType<?> type, BlockPos worldPosition, BlockState state) {
        super(type, worldPosition, state);
        // 界面里放 / 取燃料只改这个小容器，以前不会让灶台存档：灶上没锅或没汤时燃料不消耗，
        // 重启后燃料可能消失（mryt233 2026-11-01，代码检查 B1）。照蘸料台的做法挂监听。
        fuel.addListener(c -> setChanged());
    }

    // ------------------------------------------------------------------ tick

    /**
     * 先消耗灶火，再让父类推进锅内烹饪。
     * mryt233 改（2026-11-07）：块状态取一次、锅取一次、81 格只扫一次。
     * 以前同一条「锅里还有没有生食材」每刻被问三遍（soupIdle / wantsHeat / soupIdle），
     * 每次都要 heatedPot() 各查一次方块实体并完整扫 81 格。
     */
    @Override
    protected void serverTick(Level world) {
        if (cookingTick || isRemoved()) return;
        boolean changed = false;
        BlockState state = world.getBlockState(worldPosition);
        // r83 放下的高灶台还没有「上半截」，补上（每秒查一次）；矮灶台 placeTop 自己会直接返回，这里先判掉省一次调用
        final Object[] orient$subject1 = new Object[1];
if (world.getGameTime() % 20L == 0L && (orient$subject1[0] = state.getBlock()) instanceof StoveBlock && ((StoveBlock) orient$subject1[0]).lift() > 0) {
            ((StoveBlock) orient$subject1[0]).placeTop(world, worldPosition);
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
        final Object[] orient$subject2 = new Object[1];
boolean idle = burnTicks <= 0 && HotPotFuel.burnTicksOf(fuel.getItem(0)) > 0
            && (soupIdle || pot == null && (orient$subject2[0] = state.getBlock()) instanceof StoveBlock
                && world.getBlockState(worldPosition.above(((StoveBlock) orient$subject2[0]).lift() > 0 ? 2 : 1)).is(EXTERNAL_COOKWARE));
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
            world.setBlock(worldPosition, state.setValue(StoveBlock.LIT, lit), cn.blockforge.orient.framework.compat.LegacyGame.NOTIFY_CLIENTS);
            syncTallTop(state);
        }
    }

    public boolean manualOff() { return manualOff; }

    void setManualOff(boolean off) {
        if (manualOff == off || level != null && level.isClientSide) return;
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

    /** 给 pos 周围的玩家续生命恢复；duration <= 0 时直接跳过扫描与加效果。 */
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

    /** 被这台灶台加热的锅：坐在灶里的锅就是自己，否则是正上方的旧式独立锅。 */
    @Nullable
    private HotPotBlockEntity heatedPot() {
        if (hasPot()) {
            return this;
        }
        final Object[] orient$subject3 = new Object[1];
if (level != null && (orient$subject3[0] = level.getBlockEntity(worldPosition.above())) instanceof HotPotBlockEntity) {
            return ((HotPotBlockEntity) orient$subject3[0]);
        }
        return null;
    }

    /** 锅里有汤但没有要煮的生食材（空汤或全是熟的）：火可以烧着、汤可以沸腾，但不耗燃料。 */
    private boolean soupIdle() {
        HotPotBlockEntity pot = heatedPot();
        return pot != null && pot.hasSoup() && !pot.hasRawIngredient();
    }

    /**
     * 从灶膛里取出下一份燃料点燃。燃烧时长直接取该物品的原版熔炉数值；
     * 桶类燃料烧完后退回空桶，和熔炉一致。
     */
    private boolean consumeFuel() {
        if (level == null || manualOff) {
            return false;
        }
        ItemStack stack = fuel.getItem(0);
        int ticks = HotPotFuel.burnTicksOf(stack);
        if (ticks <= 0) {
            return false;
        }
        HotPotFuel grade = HotPotFuel.gradeOf(stack, ticks);
        Item remainderItem = stack.getItem().getCraftingRemainingItem();
        stack.shrink(1);
        if (stack.isEmpty()) {
            fuel.setItem(0, remainderItem == null || remainderItem == Items.AIR
                ? ItemStack.EMPTY : new ItemStack(remainderItem));
        }
        burnTicks = ticks;
        burnTotal = ticks;
        fuelType = grade.ordinal();
        return true;
    }

    // ------------------------------------------------------------------ 锅状态

    /**
     * 将锅材质写入灶台自身的 POT 状态，不创建第二个方块。
     * mryt233 改（2026-11-07）：返回是否真的装上。调用方要据此决定要不要读锅内容、扣锅物品；
     * 以前是 void，装不上也照扣，等于把玩家一整锅东西吞掉。
     */
    public boolean attachPot(HotPotMaterial material, Direction.Axis handleAxis) {
        if (level == null || level.isClientSide || material == null) {
            return false;
        }
        BlockState state = level.getBlockState(worldPosition);
        if (!StoveBlock.isStove(state) || state.getValue(StoveBlock.POT).hasPot()) {
            return false;
        }
        if (!level.setBlock(worldPosition, state.setValue(StoveBlock.POT, StovePot.of(material))
            .setValue(StoveBlock.SOUP, SoupVisual.NONE)
            .setValue(StoveBlock.POT_AXIS, handleAxis), cn.blockforge.orient.framework.compat.LegacyGame.NOTIFY_CLIENTS)) return false;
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
        if (level == null || level.isClientSide || !hasPot()) {
            return;
        }
        HotPotMaterial material = potMaterial();
        if (material == null) {
            return;
        }
        ItemStack pot = toPotItem(material);
        HotPotCriterion.fire(player, "carry_pot");
        removePot();
        if (!player.inventory.add(pot)) {
            player.drop(pot, false);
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
            .setValue(StoveBlock.SOUP, SoupVisual.NONE), cn.blockforge.orient.framework.compat.LegacyGame.NOTIFY_CLIENTS);
        syncTallTop(state);
        markDirtyAndSync();
    }

    /** mryt233 改（2026-11-20）：装锅、拆锅、挖锅后立即同步高灶台上半截状态，不等 20 tick 周期补顶。 */
    private void syncTallTop(BlockState state) {
        if (level == null || !(state.getBlock() instanceof StoveBlock)) return;
        StoveBlock stove = (StoveBlock) state.getBlock();
        if (stove.lift() > 0) stove.placeTop(level, worldPosition);
    }

    /**
     * 对着锅挖：只挖下锅，灶台保留。效果照原版挖方块：锅的碎屑和破坏声、工具耐久、统计；
     * 能挖下来（石镐以上）就整锅打包掉落，挖不下来就只撒出食材。创造模式直接拿掉。
     */
    public void breakPot(Player player) {
        if (level == null || level.isClientSide || !hasPot()) {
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
        final Object[] orient$subject5 = new Object[1];
if ((orient$subject5[0] = level) instanceof net.minecraft.server.level.ServerLevel) {
            cn.blockforge.generated.orientshotpotchronicles.network.HotPotNetwork.potBroken(
                ((net.minecraft.server.level.ServerLevel) orient$subject5[0]), worldPosition, getBlockState(), potState);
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
        if (level == null || level.isClientSide || stack.isEmpty()) return;
        BlockState state = getBlockState();
        if (!StoveBlock.isStove(state)) {
            super.dropPotResource(stack);
            return;
        }
        net.minecraft.world.phys.Vec3 point = StoveBlock.potDropPoint(worldPosition, state);
        dropSpawner.spawn(level,
            () -> new net.minecraft.world.entity.item.ItemEntity(level,
                point.x + (level.random.nextDouble() - .5) * .25,
                point.y, point.z + (level.random.nextDouble() - .5) * .25, stack), stack);
    }

    /**
     * 破坏灶台时掉落附着的锅（连汤带食材打包）。用标记防止玩家破坏回调和状态替换回调重复掉落。
     */
    public void dropAttachedPot(HotPotMaterial material) {
        if (attachedPotDropped || level == null || level.isClientSide) {
            return;
        }
        attachedPotDropped = true;
        if (material != null) {
            dropPotResource(toPotItem(material));
            clearPotContents();
        }
    }

    // ------------------------------------------------------------------ 灶膛交互

    /** 灶膛燃料槽，供灶台界面读取与操作。 */
    public Container fuelInventory() {
        return fuel;
    }

    /** 打开灶膛界面；只有服务端会真正发打开屏幕的包。 */
    public void openFuelScreen(Player player) {
        if (level == null || level.isClientSide || !(player instanceof ServerPlayer)) {
            return;
        }
        HotpotScreens.openFuel(((ServerPlayer) player), this);
    }

    /** 破坏灶台时把灶膛里剩下的燃料原样掉出来。 */
    public void dropFuel() {
        if (level == null || level.isClientSide) {
            return;
        }
        ItemStack stack = fuel.getItem(0);
        if (!stack.isEmpty()) {
            Block.popResource(level, worldPosition, stack);
            fuel.setItem(0, ItemStack.EMPTY);
            markDirtyAndSync();
        }
    }

    // ------------------------------------------------------------------ 状态查询

    public boolean burning() {
        return burnTicks > 0 || idleFlame;
    }

    /** 正在空烧（有汤、有燃料、没生食材，不耗燃料）。 */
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

    // ------------------------------------------------------------------ NBT

    // mryt233 改（2026-11-11）：第三批 3G 存读档改走适配小包，键名、结构与兜底值不变。
    @Override
    protected void saveAdditional(CompoundTag nbt) {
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
    public void load(BlockState blockState, CompoundTag nbt) {
        super.load(blockState, nbt);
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
}
