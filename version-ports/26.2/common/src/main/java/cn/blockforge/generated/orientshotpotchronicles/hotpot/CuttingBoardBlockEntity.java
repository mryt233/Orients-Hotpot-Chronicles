// mryt233 改：26.2 原版 API；第三批 3F/3G 合并与存读档适配。
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.world.level.block.entity.BlockEntityType;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.adapter.BeIo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * 砧板上放着的那一件东西。变了就存档并同步给客户端，CuttingBoardRenderer 画在板面上。
 * 作者：mryt233
 */
public class CuttingBoardBlockEntity extends SyncedBlockEntity {
    private ItemStack item = ItemStack.EMPTY;
    private ItemStack storedKnife = ItemStack.EMPTY;
    private boolean detaching;
    private int cuts;
    // mryt233 改：旧进度可能已逐刀出片。待退的是这一份原料，不是砧板本身。
    private boolean legacyCuts;

    boolean needsCutRefund() {
        return legacyCuts && !item.isEmpty() && cuts > 0 && pounds == 0;
    }

    /** 擀面杖已经捣了几下（和 cuts 分开记账，见上）。 */
    private int pounds;
    private Direction itemFacing = Direction.SOUTH;

    public CuttingBoardBlockEntity(BlockPos pos, BlockState state) {
        this(HotPotContent.CUTTING_BOARD_BE, pos, state);
    }

    CuttingBoardBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public ItemStack item() {
        return item;
    }

    public ItemStack storedKnife() {
        return storedKnife;
    }

    static boolean acceptsStoredKnife(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() == HotPotContent.KITCHEN_KNIFE;
    }

    boolean insertKnife(ItemStack held) {
        if (detaching || isRemoved() || !storedKnife.isEmpty() || !acceptsStoredKnife(held)) return false;
        storedKnife = held.split(1);
        sync();
        return true;
    }

    boolean releasePart(boolean knife, Predicate<ItemStack> deliver, Consumer<ItemStack> retain) {
        ItemStack taken = knife ? storedKnife : item;
        if (detaching || isRemoved() || taken.isEmpty()) return false;
        int oldCuts = cuts, oldPounds = pounds;
        Direction oldFacing = itemFacing;
        boolean oldLegacyCuts = legacyCuts;
        if (knife) storedKnife = ItemStack.EMPTY;
        else { item = ItemStack.EMPTY; cuts = pounds = 0; legacyCuts = false; }
        boolean accepted = false;
        try {
            accepted = deliver.test(taken.copy());
            return accepted;
        } finally {
            // 交付事件可能重入，甚至替换整块砧板；拒绝时不能覆盖新物品或回填已拆走的板。
            if (!accepted) {
                if (detaching || isRemoved() || !(knife ? storedKnife : item).isEmpty()) retain.accept(taken);
                else if (knife) storedKnife = taken;
                else { item = taken; cuts = oldCuts; pounds = oldPounds; itemFacing = oldFacing; legacyCuts = oldLegacyCuts; }
            }
            if (!detaching && !isRemoved()) sync();
        }
    }

    void removeContents(Consumer<ItemStack> deliver) {
        if (detaching) return;
        detaching = true;
        ItemStack food = item, knife = storedKnife;
        item = storedKnife = ItemStack.EMPTY;
        legacyCuts = false;
        cuts = pounds = 0;
        try { if (!food.isEmpty()) deliver.accept(food); }
        finally { if (!knife.isEmpty()) deliver.accept(knife); }
    }

    /** 板上的进度阶段数 = 切了几刀 + 捣了几下，供渲染器选择阶段贴图。 */
    public int cuts() {
        return cuts + pounds;
    }

    /** 纯切了几刀（不含捣的下数）。 */
    public int cutCount() {
        return cuts;
    }

    /** 擀面杖捣了几下。 */
    public int pounds() {
        return pounds;
    }

    private void sync() {
        setChanged();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    public void setCuts(int cuts) {
        this.cuts = cuts;
        sync();
    }

    public void setPounds(int pounds) {
        this.pounds = pounds;
        sync();
    }

    public Direction itemFacing() {
        return itemFacing;
    }

    public void setItem(ItemStack stack, Direction facing) {
        itemFacing = facing;
        setItem(stack);
    }

    public void setItem(ItemStack stack) {
        item = stack;
        legacyCuts = false;
        cuts = 0;
        pounds = 0;
        sync();
    }

    @Override
    protected void saveAdditional(ValueOutput nbt) {
        super.saveAdditional(nbt);
        BeIo.write(nbt, w -> {
            w.putItem("Item", item);
            w.putItem("StoredKnife", storedKnife);
            w.putInt("Cuts", cuts);
            // 仅标记新版末刀结算的进度，拒绝掉落或回调前存盘不得把旧进度升级。
            if (cuts > 0 && !legacyCuts) w.putInt("BatchCuts", 1);
            // mryt233 改（2026-11-07）：捣的下数单独存一个键，老存档没有 Pounds 时按 0 读（等价于没捣过）
            w.putInt("Pounds", pounds);
            w.putString("ItemFacing", itemFacing.getSerializedName());
        });
    }

    @Override
    protected void loadAdditional(ValueInput nbt) {
        super.loadAdditional(nbt);
        BeIo.read(nbt, r -> {
            item = r.getItem("Item");
            if (!r.has("StoredKnife")) storedKnife = ItemStack.EMPTY;
            else {
                try {
                    ItemStack incoming = r.getItem("StoredKnife");
                    if (incoming.getCount() == 1 && acceptsStoredKnife(incoming)) storedKnife = incoming;
                    else HotPot.LOGGER.warn("[hotpot] Invalid StoredKnife at {}; slot left unchanged", worldPosition);
                } catch (RuntimeException error) {
                    HotPot.LOGGER.warn("[hotpot] Unreadable StoredKnife at {}; slot left unchanged", worldPosition);
                }
            }
            cuts = r.getInt("Cuts", 0);
            pounds = r.getInt("Pounds", 0);   // mryt233 改（2026-11-07）：老存档没有这个键，按 0 读
            // 更早没有 Pounds 的存档曾把捣制也记在 Cuts，不能把普通肉浆当成半切食材。
            legacyCuts = !r.has("BatchCuts") && cuts > 0 && pounds == 0 && !item.isEmpty()
                && (r.has("Pounds") || item.is(CuttingBoardBlock.CUT_PIECE_BY_PIECE));
            Direction f = Direction.byName(r.getString("ItemFacing", ""));
            itemFacing = f != null && f.getAxis().isHorizontal() ? f : Direction.SOUTH;
        });
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return super.getUpdatePacket();
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return super.getUpdateTag(registries);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level instanceof net.minecraft.server.level.ServerLevel server) CuttingBoardBlock.onBoardRemoved(server,pos,this);
    }
}
