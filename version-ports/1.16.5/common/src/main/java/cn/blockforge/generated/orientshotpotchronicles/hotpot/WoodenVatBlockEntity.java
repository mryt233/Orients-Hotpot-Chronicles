// mryt233 改：0.4.3-beta 适配 1.16.5。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.adapter.BeIo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 开口大木桶方块实体：存放液体种类（清水 / 豆浆）、压制或泡发物料、木压板覆盖态与计时进度。
 * 作者：mryt233
 */
public class WoodenVatBlockEntity extends SyncedBlockEntity implements net.minecraft.world.level.block.entity.TickableBlockEntity {
    @Override public void tick() {
        if (level == null || isRemoved()) return;
        if (level.isClientSide) clientTick(level, getBlockPos(), getBlockState(), this);
        else serverTick(level, getBlockPos(), getBlockState(), this);
    }

    private CompoundTag extraFields = new CompoundTag();
    private String fluid = "";
    private int fluidUses;
    private ItemStack input = ItemStack.EMPTY;
    private ItemStack output = ItemStack.EMPTY;
    private boolean hasLid;
    private int progress;
    private int totalTicks;
    private int color = WoodenVatRecipe.DEFAULT_COLOR;
    // mryt233 改：只同步推进标志；活体记住投入时的配方约定，不改变旧档结构。
    private static final String ADVANCING = "BatchAdvancing";
    private boolean advancing;
    private WoodenVatRecipe startedRecipe;

    public WoodenVatBlockEntity() { this(BlockPos.ZERO, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState()); }

    public WoodenVatBlockEntity(BlockPos pos, BlockState state) {
        this(HotPotContent.WOODEN_VAT_BE, pos, state);
    }

    WoodenVatBlockEntity(net.minecraft.world.level.block.entity.BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public String fluid() {
        return fluid;
    }

    public int fluidUses() {
        return fluidUses;
    }

    public ItemStack input() {
        return input;
    }

    public ItemStack output() {
        return output;
    }

    public boolean hasLid() {
        return hasLid;
    }

    public int progress() {
        return progress;
    }

    public int totalTicks() {
        return totalTicks;
    }

    public int color() {
        return color;
    }

    public static final float LID_CLEARANCE = 0.15F;

    public float fillFraction() {
        if (fluid.isEmpty() || fluidUses <= 0) {
            return output.isEmpty() ? 0F : 0.45F;
        }
        return 0.9F;
    }

    public float progressRatio() {
        return progressRatio(0F);
    }

    public float progressRatio(float tickDelta) {
        if (totalTicks <= 0) {
            return 0F;
        }
        float delta = advancing && progress < totalTicks
            ? Math.max(0F, Math.min(1F, tickDelta))
            : 0F;
        return Math.max(0F, Math.min(1F, (progress + delta) / (float) totalTicks));
    }

    /** 根据是否成品与压制进度计算 3D 木压板底面高度（像素 0..16 坐标，mryt233 改）。 */
    public static float lidBottomY(boolean hasOutput, float press) {
        if (hasOutput) {
            return 9.8F;
        }
        float clamped = Math.max(0F, Math.min(1F, press));
        return 11.2F - clamped * 1.4F;
    }

    /** 盖上木压板后液面同步随压板底面下沉，恒保留 0.15 px 防穿模间隙（mryt233 改）。 */
    public static float effectiveLiquidY(float fill, boolean hasLid, boolean hasOutput, float press) {
        float raw = 3.8F + Math.max(0F, fill) * 8.7F;
        if (!hasLid) {
            return raw;
        }
        return Math.min(raw, lidBottomY(hasOutput, press) - LID_CLEARANCE);
    }

    // mryt233 改：客户端自己逐刻推进，稳定加工只隔两秒纠偏。
    static final int PROGRESS_SYNC_TICKS = 40;

    private void sync() {
        setChanged();
        broadcastState();
    }

    private void broadcastState() {
        if (level != null && !level.isClientSide) {
            BlockState current = getBlockState();
            if (current.hasProperty(WoodenVatBlock.HAS_LID) && current.getValue(WoodenVatBlock.HAS_LID) != hasLid) {
                level.setBlock(worldPosition, current.setValue(WoodenVatBlock.HAS_LID, hasLid), cn.blockforge.orient.framework.compat.LegacyGame.UPDATE_ALL);
            } else {
                level.sendBlockUpdated(worldPosition, current, current, cn.blockforge.orient.framework.compat.LegacyGame.NOTIFY_CLIENTS);
            }
        }
    }

    private void persistProgress() {
        final Object[] orient$subject1 = new Object[1];
if ((orient$subject1[0] = level) instanceof ServerLevel) {
            net.minecraft.world.level.chunk.LevelChunk chunk = ((ServerLevel) orient$subject1[0]).getChunkSource().getChunkNow(worldPosition.getX() >> 4, worldPosition.getZ() >> 4);
            // 保存清脏后的下一次推进必须重新标脏，不能等到下一个广播窗口。
            if (chunk != null && chunk.isUnsaved()) return;
        }
        setChanged();
    }

    public static void clientTick(Level world, BlockPos pos, BlockState state, WoodenVatBlockEntity vat) {
        if (world.isClientSide) vat.advanceClientProgress();
    }

    void advanceClientProgress() {
        if (advancing && progress < totalTicks) progress++;
    }

    private boolean hasBatch() {
        return output.isEmpty() && !fluid.isEmpty() && fluidUses > 0 && !input.isEmpty();
    }

    private boolean acceptsBatchRecipe(WoodenVatRecipe recipe) {
        // 必须等于已投入份数：加量缺原料，减量也不能静默吞掉多的原料。
        return recipe != null && recipe.matchesState(fluid, input) && recipe.ingredientCount() == input.getCount()
            && (startedRecipe == null || startedRecipe == recipe
                || (startedRecipe.needsLid() == recipe.needsLid()
                    && ItemStack.matches(startedRecipe.result(), recipe.result())));
    }

    private boolean pausedForRecipe(WoodenVatRecipe recipe) {
        return hasBatch() && (!acceptsBatchRecipe(recipe) || hasLid && !recipe.needsLid());
    }

    boolean advanceBatch(WoodenVatRecipe recipe) {
        advancing = hasBatch() && !pausedForRecipe(recipe) && hasLid == recipe.needsLid();
        if (!advancing) return false;
        startedRecipe = recipe;
        if (totalTicks <= 0) totalTicks = recipe.effectiveTicks(); // mryt233 改：仅补没有快照的旧档
        if (progress < totalTicks) progress++;
        return true;
    }

    public static void serverTick(Level world, BlockPos pos, BlockState state, WoodenVatBlockEntity vat) {
        if (world.isClientSide) return;
        WoodenVatRecipe recipe = vat.hasBatch() ? HotPotRecipes.woodenVat(world, vat.fluid, vat.input) : null;
        boolean wasAdvancing = vat.advancing;
        int previousTotal = vat.totalTicks;
        if (!vat.advanceBatch(recipe)) {
            if (wasAdvancing) vat.broadcastState();
            return;
        }
        if (vat.progress % 12 == 0 && world instanceof ServerLevel) {
            ((ServerLevel) world).sendParticles(recipe.needsLid() ? ParticleTypes.CLOUD : ParticleTypes.BUBBLE_POP,
                pos.getX() + 0.5, pos.getY() + 0.85, pos.getZ() + 0.5,
                2, 0.18, 0.04, 0.18, 0.01);
        }
        if (vat.progress >= vat.totalTicks) {
            vat.output = recipe.result().copy();
            vat.color = recipe.color();
            vat.input = ItemStack.EMPTY;
            vat.progress = 0;
            vat.totalTicks = 0;
            vat.fluid = "";
            vat.fluidUses = 0;
            vat.advancing = false;
            vat.startedRecipe = null;
            world.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.45F, 1.35F);
            vat.sync();
        } else {
            vat.persistProgress();
            if (!wasAdvancing || previousTotal != vat.totalTicks || vat.progress % PROGRESS_SYNC_TICKS == 0) {
                vat.broadcastState();
            }
        }
    }

    public boolean tryCollectOutput(Player player) {
        if (output.isEmpty()) {
            return false;
        }
        if (level != null && !level.isClientSide) {
            giveOrDrop(player, output.copy());
            output = ItemStack.EMPTY;
            if (hasLid) {
                hasLid = false;
                giveOrDrop(player, new ItemStack(HotPotContent.WOODEN_PRESS_LID));
            }
            level.playSound(null, worldPosition, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.6F, 1.15F);
            sync();
            drainAdjacentMills();
        }
        return true;
    }

    // mryt233 加：允许紧挨小石磨出料口时自动接取现磨豆浆，并在取走成品腾空木桶后触发石磨续灌。
    public boolean canReceiveSoymilk() {
        return output.isEmpty() && input.isEmpty() && !hasLid && fluid.isEmpty();
    }

    public boolean receiveSoymilkFromMill(int millColor) {
        if (!canReceiveSoymilk()) {
            return false;
        }
        if (level != null && level.isClientSide) {
            return false;
        }
        fluid = WoodenVatRecipe.FLUID_SOYMILK;
        fluidUses = 1;
        color = (millColor & 0xFFFFFF) | 0xFF000000;
        if (level != null) {
            level.playSound(null, worldPosition, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.65F, 1.05F);
            final Object[] orient$subject2 = new Object[1];
if ((orient$subject2[0] = level) instanceof ServerLevel) {
                ((ServerLevel) orient$subject2[0]).sendParticles(ParticleTypes.SPLASH, worldPosition.getX() + 0.5,
                    worldPosition.getY() + 0.8, worldPosition.getZ() + 0.5, 6, 0.16, 0.06, 0.16, 0.02);
            }
            sync();
        }
        return true;
    }

    private void drainAdjacentMills() {
        if (level == null || level.isClientSide || !canReceiveSoymilk()) {
            return;
        }
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            final Object[] orient$subject3 = new Object[1];
if ((orient$subject3[0] = level.getBlockEntity(worldPosition.relative(dir))) instanceof StoneMillBlockEntity
                && ((StoneMillBlockEntity) orient$subject3[0]).spoutFacing() == dir.getOpposite()
                && ((StoneMillBlockEntity) orient$subject3[0]).tryAutoDrainToAdjacentVat()) {
                return;
            }
        }
    }

    public boolean tryPourFluid(Player player, InteractionHand hand, ItemStack stack) {
        if (!output.isEmpty() || !input.isEmpty() || hasLid) {
            return false;
        }
        if (cn.blockforge.orient.framework.compat.LegacyGame.is(stack, HotPotContent.SOYMILK_BUCKET)) {
            if (!fluid.isEmpty()) {
                return false;
            }
            if (level != null && !level.isClientSide) {
                fluid = WoodenVatRecipe.FLUID_SOYMILK;
                fluidUses = 1;
                color = 0xFFF3ECD8;
                consumeAndReturn(player, hand, stack, 1, new ItemStack(Items.BUCKET));
                level.playSound(null, worldPosition, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.7F, 1.0F);
                sync();
            }
            return true;
        }
        return false;
    }

    public boolean tryApplyLid(Player player, InteractionHand hand, ItemStack stack) {
        if (!cn.blockforge.orient.framework.compat.LegacyGame.is(stack, HotPotContent.WOODEN_PRESS_LID) || hasLid || !output.isEmpty()) {
            return false;
        }
        if (level == null) {
            return false;
        }
        WoodenVatRecipe recipe = HotPotRecipes.woodenVat(level, fluid, input);
        if (pausedForRecipe(recipe)) {
            showRecipePaused(player);
            return true;
        }
        if (recipe == null || !recipe.needsLid()) {
            if (!level.isClientSide) {
                player.displayClientMessage(cn.blockforge.orient.framework.compat.LegacyGame.translatableWithFallback(
                    HotPotBlockEntity.key("msg.vat_need_coagulant"),
                    "请先往木桶倒入豆浆并加入点卤剂，再盖上木压板压制"), true);
            }
            return true;
        }
        if (!level.isClientSide) {
            if (!player.abilities.instabuild) {
                stack.shrink(1);
            }
            hasLid = true;
            progress = 0;
            if (totalTicks <= 0) totalTicks = recipe.effectiveTicks();
            level.playSound(null, worldPosition, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.75F, 0.95F);
            sync();
        }
        return true;
    }

    public boolean tryInsertItem(Player player, InteractionHand hand, ItemStack stack) {
        if (level == null || !input.isEmpty() || !output.isEmpty() || hasLid || stack.isEmpty()) {
            return false;
        }
        if (fluid.isEmpty() || fluidUses <= 0) {
            return false;
        }
        WoodenVatRecipe recipe = HotPotRecipes.woodenVat(level, fluid, stack);
        if (recipe == null) {
            return false;
        }
        if (stack.getCount() < recipe.ingredientCount()) {
            if (!level.isClientSide) {
                player.displayClientMessage(cn.blockforge.orient.framework.compat.LegacyGame.translatableWithFallback(
                    HotPotBlockEntity.key("msg.vat_need_more"),
                    "原料数量不足，需要 %s 个", recipe.ingredientCount()), true);
            }
            return true;
        }
        if (!level.isClientSide) {
            Item remItem = stack.getItem().getCraftingRemainingItem();
            ItemStack remainder = remItem != null ? new ItemStack(remItem, recipe.ingredientCount()) : ItemStack.EMPTY;
            input = cn.blockforge.orient.framework.compat.LegacyGame.copyCount(stack, recipe.ingredientCount());
            startedRecipe = recipe;
            consumeAndReturn(player, hand, stack, recipe.ingredientCount(), remainder);
            progress = 0;
            totalTicks = recipe.effectiveTicks();
            color = recipe.color();
            level.playSound(null, worldPosition, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.45F, 1.25F);
            sync();
        }
        return true;
    }

    public boolean tryInteractEmpty(Player player) {
        if (tryCollectOutput(player)) {
            return true;
        }
        boolean paused = level != null && hasBatch()
            && pausedForRecipe(HotPotRecipes.woodenVat(level, fluid, input));
        if (paused) showRecipePaused(player);
        if (hasLid) {
            if (level != null && !level.isClientSide) {
                hasLid = false;
                progress = 0;
                advancing = false;
                giveOrDrop(player, new ItemStack(HotPotContent.WOODEN_PRESS_LID));
                level.playSound(null, worldPosition, SoundEvents.WOOD_BREAK, SoundSource.BLOCKS, 0.65F, 1.1F);
                sync();
            }
            return true;
        }
        if (!input.isEmpty() && input.getItem().getCraftingRemainingItem() == null) {
            if (level != null && !level.isClientSide) {
                giveOrDrop(player, input.copy());
                input = ItemStack.EMPTY;
                progress = 0;
                totalTicks = 0;
                advancing = false;
                startedRecipe = null;
                level.playSound(null, worldPosition, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.5F, 0.95F);
                sync();
            }
            return true;
        }
        return paused;
    }

    private void showRecipePaused(Player player) {
        if (level != null && !level.isClientSide) {
            player.displayClientMessage(cn.blockforge.orient.framework.compat.LegacyGame.translatableWithFallback(
                HotPotBlockEntity.key("msg.vat_recipe_paused"),
                "加工已暂停：现有投料不符合当前配方。投料已保留。"), true);
        }
    }

    public void dropContents() {
        if (level == null || level.isClientSide) {
            return;
        }
        double x = worldPosition.getX() + 0.5;
        double y = worldPosition.getY() + 0.6;
        double z = worldPosition.getZ() + 0.5;
        if (!input.isEmpty() && input.getItem().getCraftingRemainingItem() == null) {
            Containers.dropItemStack(level, x, y, z, input.copy());
            input = ItemStack.EMPTY;
        }
        if (!output.isEmpty()) {
            Containers.dropItemStack(level, x, y, z, output.copy());
            output = ItemStack.EMPTY;
        }
        if (hasLid) {
            Containers.dropItemStack(level, x, y, z, new ItemStack(HotPotContent.WOODEN_PRESS_LID));
            hasLid = false;
        }
    }

    private static void consumeAndReturn(Player player, InteractionHand hand, ItemStack stack, int count,
                                         ItemStack remainder) {
        if (!player.abilities.instabuild) {
            stack.shrink(count);
        }
        if (!remainder.isEmpty()) {
            if (stack.isEmpty() && !player.abilities.instabuild) {
                player.setItemInHand(hand, remainder);
            } else if (!player.inventory.add(remainder)) {
                player.drop(remainder, false);
            }
        }
    }

    private static void giveOrDrop(Player player, ItemStack stack) {
        if (!player.inventory.add(stack)) {
            player.drop(stack, false);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag out) {
        if (extraFields != null) out.merge(extraFields);
        super.saveAdditional(out);
        writeVat(out);
    }

    @Override
    public CompoundTag getUpdateTag() {
        // 1.16.5 区块初始同步需要保留原版 id/坐标；仅剔除私有扩展字段。
        CompoundTag out = super.getUpdateTag();
        if (extraFields != null) for (String key : extraFields.getAllKeys()) out.remove(key);
        out.putBoolean(ADVANCING, advancing);
        return out;
    }

    private void writeVat(CompoundTag out) {
        BeIo.write(out, writer -> {
            writer.putString("Fluid", fluid);
            writer.putInt("FluidUses", fluidUses);
            writer.putItem("Input", input);
            writer.putItem("Output", output);
            writer.putBoolean("HasLid", hasLid);
            writer.putInt("Progress", progress);
            writer.putInt("TotalTicks", totalTicks);
            writer.putInt("Color", color);
        });
    }

    @Override
    public void load(BlockState blockState, CompoundTag in) {
        super.load(blockState, in);
        // 本桶不解释第三方扩展字段；引擎元数据与附件仍由各自的保存入口管理。
        extraFields = new CompoundTag();
        for (String key : in.getAllKeys()) {
            switch (key) {
                case "Fluid": case "FluidUses": case "Input": case "Output": case "HasLid": case "Progress": case "TotalTicks": case "Color": case ADVANCING: case "id": case "x": case "y": case "z": case "keepPacked": case "components": case "ForgeCaps": case "ForgeData" : { { } break; }
                default : { extraFields.put(key, in.get(key).copy()); break; }
            }
        }
        advancing = in.getBoolean(ADVANCING);
        startedRecipe = null;
        BeIo.read(in, reader -> {
            fluid = reader.getString("Fluid", "");
            fluidUses = reader.getInt("FluidUses", 0);
            if (fluid.isEmpty() || WoodenVatRecipe.FLUID_SOYMILK.equals(fluid)) {
                fluidUses = Math.max(0, Math.min(1, fluidUses));
            }
            if ("water".equals(fluid)) {
                fluid = "";
                fluidUses = 0;
            }
            input = reader.getItem("Input");
            output = reader.getItem("Output");
            hasLid = reader.getBoolean("HasLid", false);
            progress = Math.max(0, reader.getInt("Progress", 0));
            totalTicks = Math.max(0, reader.getInt("TotalTicks", 0));
            color = reader.getInt("Color", WoodenVatRecipe.DEFAULT_COLOR);
        });
    }
}
