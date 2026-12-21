// mryt233 改：0.4.3-beta 适配 1.16.5。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.adapter.BeIo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 小石磨方块实体：存放投入原料、湿磨储水次数、待接取槽成品及推动圈数，驱动上扇石磨同步旋转。
 * 作者：mryt233
 */
public class StoneMillBlockEntity extends SyncedBlockEntity {
    public static final int MAX_WATER_USES = 12;

    private ItemStack input = ItemStack.EMPTY;
    private ItemStack troughResult = ItemStack.EMPTY;
    private String expectedContainerId = "";
    private int troughColor = StoneMillRecipe.DEFAULT_COLOR;
    private int waterUses;
    private int turns;
    private int turnGoal; // mryt233 改：第一推时确定本次目标。
    private int quarterTurns;

    // mryt233 改：只进同步包，不进存档；客户端用 quarterTurns 区分新动作和区块初次加载。
    private boolean renderGrindWet;
    private boolean renderGrindSpill;
    private int renderGrindColor;
    private transient StoneMillMotion clientMotion;

    public StoneMillMotion clientMotion() {
        if (clientMotion == null) clientMotion = new StoneMillMotion();
        return clientMotion;
    }

    public boolean renderGrindWet() { return renderGrindWet; }
    public boolean renderGrindSpill() { return renderGrindSpill; }
    public int renderGrindColor() { return renderGrindColor; }

    public StoneMillBlockEntity() { this(BlockPos.ZERO, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState()); }

    public StoneMillBlockEntity(BlockPos pos, BlockState state) {
        super(HotPotContent.STONE_MILL_BE, pos, state);
    }

    public ItemStack input() {
        return input;
    }

    public ItemStack troughResult() {
        return troughResult;
    }

    public String expectedContainerId() {
        return expectedContainerId;
    }

    public int troughColor() {
        return troughColor;
    }

    public int waterUses() {
        return waterUses;
    }

    public int turnGoal() { return turnGoal; }

    public int turns() {
        return turns;
    }

    public int quarterTurns() {
        return quarterTurns;
    }

    private void sync() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), cn.blockforge.orient.framework.compat.LegacyGame.NOTIFY_CLIENTS);
        }
    }

    public boolean tryAddWater(Player player, InteractionHand hand, ItemStack stack) {
        if (waterUses >= MAX_WATER_USES) {
            return false;
        }
        int gain = 0;
        ItemStack remainder = ItemStack.EMPTY;
        if (cn.blockforge.orient.framework.compat.LegacyGame.is(stack, Items.WATER_BUCKET)) {
            gain = Config.millWaterUses();
            remainder = new ItemStack(Items.BUCKET);
        } else if (cn.blockforge.orient.framework.compat.LegacyGame.is(stack, Items.POTION)
            && PotionUtils.getPotion(stack) == Potions.WATER) {
            gain = 1;
            remainder = new ItemStack(Items.GLASS_BOTTLE);
        }
        if (gain <= 0) {
            return false;
        }
        if (level != null && !level.isClientSide) {
            waterUses = Math.min(MAX_WATER_USES, waterUses + gain);
            consumeAndReturn(player, hand, stack, 1, remainder);
            level.playSound(null, worldPosition, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.7F, 1.15F);
            spawnFluidParticles(ParticleTypes.SPLASH, 6);
            sync();
        }
        return true;
    }

    public boolean tryCollectTrough(Player player, InteractionHand hand, ItemStack stack) {
        if (troughResult.isEmpty()) {
            return false;
        }
        boolean hasExpectedContainer = expectedContainerId != null && !expectedContainerId.isEmpty();
        Item expected = hasExpectedContainer
            ? Registry.ITEM.getOptional(ResourceLocation.tryParse(expectedContainerId)).orElse(Items.AIR)
            : Items.AIR;
        if (expected != Items.AIR && !cn.blockforge.orient.framework.compat.LegacyGame.is(stack, expected)) {
            if (level != null && !level.isClientSide) {
                player.displayClientMessage(cn.blockforge.orient.framework.compat.LegacyGame.translatableWithFallback(
                    HotPotBlockEntity.key("msg.stone_mill_need_container"),
                    "磨槽已盛满成品，请拿 %s 盛出",
                    new ItemStack(expected).getHoverName()), true);
            }
            return true;
        }
        if (level != null && !level.isClientSide) {
            ItemStack out = troughResult.copy();
            if (expected != Items.AIR) {
                consumeAndReturn(player, hand, stack, 1, out);
            } else {
                giveOrDrop(player, out);
            }
            troughResult = ItemStack.EMPTY;
            expectedContainerId = "";
            clearGrindEffect();
            turns = 0;
            turnGoal = 0;
            level.playSound(null, worldPosition, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 0.7F, 1.1F);
            sync();
        }
        return true;
    }

    public boolean tryInsertInput(Player player, InteractionHand hand, ItemStack stack) {
        if (level == null || !troughResult.isEmpty() || stack.isEmpty()) {
            return false;
        }
        StoneMillRecipe recipe = HotPotRecipes.stoneMill(level, stack);
        if (recipe == null) {
            return false;
        }
        if (!input.isEmpty() && !cn.blockforge.orient.framework.compat.LegacyGame.sameItemAndTag(input, stack)) {
            return false;
        }
        int needed = recipe.ingredientCount() - input.getCount();
        if (needed <= 0) {
            return false;
        }
        if (!level.isClientSide) {
            int move = Math.min(needed, stack.getCount());
            if (input.isEmpty()) {
                input = cn.blockforge.orient.framework.compat.LegacyGame.copyCount(stack, move);
                turns = 0;
                turnGoal = 0;
            } else {
                input.grow(move);
            }
            if (!player.abilities.instabuild) {
                stack.shrink(move);
            }
            level.playSound(null, worldPosition, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.5F, 1.1F);
            sync();
        }
        return true;
    }

    public boolean tryWithdrawInput(Player player) {
        if (input.isEmpty() || !troughResult.isEmpty()) {
            return false;
        }
        if (level != null && !level.isClientSide) {
            giveOrDrop(player, input.copy());
            input = ItemStack.EMPTY;
            clearGrindEffect();
            turns = 0;
            turnGoal = 0;
            level.playSound(null, worldPosition, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.45F, 0.9F);
            sync();
        }
        return true;
    }

    public boolean tryGrind(Player player, Direction facing) {
        if (level == null) {
            return false;
        }
        if (!troughResult.isEmpty()) {
            if (tryAutoDrainToAdjacentVat(facing, false)) {
                return true;
            }
            return tryCollectTrough(player, InteractionHand.MAIN_HAND, player.getMainHandItem());
        }
        if (input.isEmpty()) {
            return false;
        }
        StoneMillRecipe recipe = HotPotRecipes.stoneMill(level, input);
        if (recipe == null || input.getCount() < recipe.ingredientCount()) {
            if (!level.isClientSide) {
                int req = recipe != null ? recipe.ingredientCount() : 1;
                player.displayClientMessage(cn.blockforge.orient.framework.compat.LegacyGame.translatableWithFallback(
                    HotPotBlockEntity.key("msg.stone_mill_need_more"),
                    "原料数量不足（当前 %s / %s）",
                    input.getCount(), req), true);
            }
            return true;
        }
        if (recipe.requiresWater() && waterUses <= 0) {
            if (!level.isClientSide) {
                level.playSound(null, worldPosition, SoundEvents.STONE_HIT, SoundSource.BLOCKS, 0.6F, 0.85F);
                player.displayClientMessage(cn.blockforge.orient.framework.compat.LegacyGame.translatableWithFallback(
                    HotPotBlockEntity.key("msg.stone_mill_need_water"),
                    "磨制该配方需要先倒入一桶水或水瓶"), true);
            }
            return true;
        }
        if (!level.isClientSide) {
            if (turnGoal <= 0) turnGoal = recipe.effectiveTurns();
            turns++;
            quarterTurns++;
            renderGrindWet = recipe.requiresWater();
            renderGrindSpill = false;
            renderGrindColor = recipe.color();
            level.playSound(null, worldPosition, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS,
                0.65F, 0.9F + level.random.nextFloat() * 0.25F);
            final Object[] orient$subject1 = new Object[1];
if ((orient$subject1[0] = level) instanceof ServerLevel) {
                // mryt233 改（2026-11-20）：传入独立单份快照，避免后续 input.shrink() 在异步编码粒子包前把原栈减空引发断线。
                ItemParticleOption grit = itemParticle(input);
                if (grit != null) {
                    ((ServerLevel) orient$subject1[0]).sendParticles(grit,
                        worldPosition.getX() + 0.5, worldPosition.getY() + 1.22, worldPosition.getZ() + 0.5,
                        6, 0.16, 0.06, 0.16, 0.04);
                }
                if (recipe.requiresWater()) {
                    spawnFluidParticles(ParticleTypes.SPLASH, 5);
                }
            }
            int goal = turnGoal;
            if (turns >= goal) {
                input.shrink(recipe.ingredientCount());
                if (input.isEmpty()) {
                    input = ItemStack.EMPTY;
                }
                if (recipe.requiresWater()) {
                    waterUses = Math.max(0, waterUses - 1);
                }
                turns = 0;
                turnGoal = 0;
                if (recipe.container().isPresent()) {
                    troughResult = recipe.result().copy();
                    troughColor = recipe.color();
                    renderGrindSpill = renderGrindWet;
                    expectedContainerId = Registry.ITEM.getKey(recipe.container().get()).toString();
                    level.playSound(null, worldPosition, SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.5F, 1.2F);
                    tryAutoDrainToAdjacentVat(facing, true);
                } else {
                    double dx = worldPosition.getX() + 0.5 + facing.getStepX() * 0.45;
                    double dy = worldPosition.getY() + 0.95;
                    double dz = worldPosition.getZ() + 0.5 + facing.getStepZ() * 0.45;
                    Containers.dropItemStack(level, dx, dy, dz, recipe.result().copy());
                    level.playSound(null, worldPosition, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.6F, 1.15F);
                }
            }
            sync();
        }
        return true;
    }

    public void dropContents() {
        if (level == null || level.isClientSide) {
            return;
        }
        if (!input.isEmpty()) {
            Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 1.1,
                worldPosition.getZ() + 0.5, input.copy());
            input = ItemStack.EMPTY;
        }
    }

    // mryt233 加：若出料口正前方紧邻空大木桶，则将磨槽豆浆直接流进桶内。
    public Direction spoutFacing() {
        BlockState state = getBlockState();
        return state != null && state.hasProperty(StoneMillBlock.FACING)
            ? state.getValue(StoneMillBlock.FACING) : Direction.SOUTH;
    }

    public boolean tryAutoDrainToAdjacentVat() {
        return tryAutoDrainToAdjacentVat(spoutFacing(), false);
    }

    private boolean tryAutoDrainToAdjacentVat(Direction facing, boolean fromGrind) {
        if (level == null || level.isClientSide || troughResult.isEmpty()) {
            return false;
        }
        if (!cn.blockforge.orient.framework.compat.LegacyGame.is(troughResult, HotPotContent.SOYMILK_BUCKET)) {
            return false;
        }
        final Object[] orient$subject2 = new Object[1];
if (!((orient$subject2[0] = level.getBlockEntity(worldPosition.relative(facing))) instanceof WoodenVatBlockEntity)
            || !((WoodenVatBlockEntity) orient$subject2[0]).canReceiveSoymilk()) {
            return false;
        }
        if (!((WoodenVatBlockEntity) orient$subject2[0]).receiveSoymilkFromMill(troughColor)) {
            return false;
        }
        troughResult = ItemStack.EMPTY;
        expectedContainerId = "";
        turns = 0;
        turnGoal = 0;
        if (!fromGrind) {
            clearGrindEffect();
            sync();
        }
        return true;
    }

    private void spawnFluidParticles(net.minecraft.core.particles.SimpleParticleType type, int count) {
        final Object[] orient$subject3 = new Object[1];
if ((orient$subject3[0] = level) instanceof ServerLevel) {
            ((ServerLevel) orient$subject3[0]).sendParticles(type, worldPosition.getX() + 0.5, worldPosition.getY() + 1.15,
                worldPosition.getZ() + 0.5, count, 0.22, 0.05, 0.22, 0.02);
        }
    }

    /** 拷贝单份物品快照构造粒子选项，确保后续原地修改/缩减原栈不影响 Netty 异步编码。 */
    static ItemParticleOption itemParticle(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        return new ItemParticleOption(ParticleTypes.ITEM, cn.blockforge.orient.framework.compat.LegacyGame.copyCount(stack, 1));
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

    private void clearGrindEffect() {
        renderGrindWet = false;
        renderGrindSpill = false;
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = super.getUpdateTag();
        if (renderGrindWet) {
            tag.putInt("RenderGrindColor", renderGrindColor);
            tag.putBoolean("RenderGrindSpill", renderGrindSpill);
        }
        return tag;
    }

    @Override
    protected void saveAdditional(CompoundTag out) {
        super.saveAdditional(out);
        BeIo.write(out, writer -> {
            writer.putItem("Input", input);
            writer.putItem("TroughResult", troughResult);
            writer.putString("ContainerId", expectedContainerId);
            writer.putInt("TroughColor", troughColor);
            writer.putInt("WaterUses", waterUses);
            writer.putInt("Turns", turns);
            writer.putInt("TurnGoal", turnGoal);
            writer.putInt("QuarterTurns", quarterTurns);
        });
    }

    @Override
    public void load(BlockState blockState, CompoundTag in) {
        super.load(blockState, in);
        renderGrindWet = in.contains("RenderGrindColor", cn.blockforge.orient.framework.compat.LegacyGame.TAG_INT);
        renderGrindSpill = renderGrindWet && in.getBoolean("RenderGrindSpill");
        renderGrindColor = in.getInt("RenderGrindColor");
        BeIo.read(in, reader -> {
            input = reader.getItem("Input");
            troughResult = reader.getItem("TroughResult");
            expectedContainerId = reader.getString("ContainerId", "");
            troughColor = reader.getInt("TroughColor", StoneMillRecipe.DEFAULT_COLOR);
            waterUses = Math.max(0, Math.min(MAX_WATER_USES, reader.getInt("WaterUses", 0)));
            turns = Math.max(0, reader.getInt("Turns", 0));
            turnGoal = turns > 0 ? Math.max(0, reader.getInt("TurnGoal", 0)) : 0;
            quarterTurns = Math.max(0, reader.getInt("QuarterTurns", 0));
        });
    }
}
