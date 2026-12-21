// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.adapter.BeIo;
import cn.blockforge.orient.framework.game.MaterialRenderHost;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * 食材架 / 备菜架通用方块实体：管理至多 6 格摆盘 / 食材 / 悬挂厨具槽位及统一换材质状态。
 * 作者：mryt233
 */
public class PrepRackBlockEntity extends SyncedBlockEntity implements MaterialRenderHost, net.minecraft.world.level.block.entity.TickableBlockEntity {
    @Override public void tick() {
        if (level == null || isRemoved()) return;
        if (!level.isClientSide && getBlockState().getBlock() instanceof PrepRackBlock && ((PrepRackBlock) getBlockState().getBlock()).kind() == PrepRackBlock.Kind.HANGING) recoverLegacySlots();
    }

    public static final int MAX_SLOTS = 6;
    public static BiConsumer<Level, BlockPos> clientRefresh = (level, pos) -> {};

    private final NonNullList<ItemStack> items = NonNullList.withSize(MAX_SLOTS, ItemStack.EMPTY);
    // mryt233 改：材质和占用形状独立发布；渲染数据不暴露活库存。
    private volatile TableMaterialData materials = TableMaterialData.EMPTY;
    private boolean legacyHangingSlots;
    // mryt233 改：轮廓只消费发布后的六位占用快照，不逐格读可变物品栈。
    private volatile int occupiedSlots;

    public PrepRackBlockEntity() { this(BlockPos.ZERO, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState()); }

    public PrepRackBlockEntity(BlockPos pos, BlockState state) {
        super(HotPotContent.PREP_RACK_BE, pos, state);
    }

    public int slotCount() {
        final Object[] orient$subject1 = new Object[1];
return (orient$subject1[0] = getBlockState().getBlock()) instanceof PrepRackBlock ? ((PrepRackBlock) orient$subject1[0]).kind().slots() : MAX_SLOTS;
    }

    public ItemStack itemAt(int index) {
        return index >= 0 && index < items.size() ? items.get(index) : ItemStack.EMPTY;
    }

    public TableMaterialData materials() {
        return materials;
    }

    public void setMaterials(@Nullable TableMaterialData next) {
        this.materials = next == null || next.top().isEmpty()
            ? TableMaterialData.EMPTY
            : new TableMaterialData(next.top(), "", "", false, false);
        sync();
    }

    public BlockState frameBlockState() {
        return TableMaterials.resolveDisplayState(materials.top(), Blocks.OAK_PLANKS.defaultBlockState());
    }

    @Override
    public @Nullable Object materialRenderData() {
        return materials;
    }

    int occupiedSlots() { return occupiedSlots; }

    private void refreshOccupiedSlots() {
        int mask = 0;
        for (int i = 0; i < MAX_SLOTS; i++) if (!items.get(i).isEmpty()) mask |= 1 << i;
        occupiedSlots = mask;
    }

    private void sync() {
        refreshOccupiedSlots();
        setChanged();
        if (level == null) {
            return;
        }
        if (!level.isClientSide) {
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, cn.blockforge.orient.framework.compat.LegacyGame.UPDATE_ALL);
        } else {
            clientRefresh.accept(level, worldPosition);
        }
    }

    // mryt233 改：按规则堆叠并保留旧档的 NBT；取菜只移除一件。
    private PrepRackBlock.Kind kind() {
        final Object[] orient$subject2 = new Object[1];
return (orient$subject2[0] = getBlockState().getBlock()) instanceof PrepRackBlock ? ((PrepRackBlock) orient$subject2[0]).kind() : PrepRackBlock.Kind.MULTI_TIER;
    }

    private PrepRackGeometry.Cell cell(int slot) { return PrepRackGeometry.cell(kind(),getBlockState().getValue(PrepRackBlock.MOUNT),slot); }

    private Vec3 center(int slot) {
        cn.blockforge.generated.orientshotpotchronicles.hotpot.PrepRackGeometry.Cell cell=cell(Math.max(0,Math.min(slotCount()-1,slot)));
        return new Vec3(cell.x(),cell.y(),cell.z());
    }

    public boolean tryInsert(Player player, InteractionHand hand, ItemStack held, int preferredSlot) {
        return tryInsert(player,hand,held,preferredSlot,center(preferredSlot));
    }

    public boolean tryInsert(Player player, InteractionHand hand, ItemStack held, int preferredSlot, Vec3 hit) {
        if (held.isEmpty() || isRemoved() || level == null || level.isClientSide) return false;
        recoverLegacySlots();
        if (isRemoved()) return false;
        int capacity = RackRules.capacity(level,held,kind());
        if (!insertOne(items, slotCount(), held, capacity, preferredSlot, Config.rackAutoOverflow(),
            player.abilities.instabuild, i -> cell(i).distance(hit))) return false;
        level.playSound(null,worldPosition,SoundEvents.ITEM_FRAME_ADD_ITEM,SoundSource.BLOCKS,.7F,1.05F);
        sync();
        return true;
    }

    static boolean insertOne(List<ItemStack> items, int count, ItemStack held, int capacity, int preferred,
                             boolean overflow, boolean creative, java.util.function.IntToDoubleFunction distance) {
        int target = insertionSlot(items, count, held, capacity, preferred, overflow, distance);
        if (target < 0) return false;
        ItemStack old = items.get(target);
        items.set(target, old.isEmpty() ? cn.blockforge.orient.framework.compat.LegacyGame.copyCount(held, 1) : cn.blockforge.orient.framework.compat.LegacyGame.copyCount(old, old.getCount() + 1));
        if (!creative) held.shrink(1);
        return true;
    }

    /** mryt233 改：准星格优先，其次最近的可合并格，再其次最近空格。 */
    static int insertionSlot(java.util.List<ItemStack> slots, int count, ItemStack held, int capacity, int preferred,
                             java.util.function.IntToDoubleFunction distance) {
        return insertionSlot(slots, count, held, capacity, preferred, true, distance);
    }

    private static int insertionSlot(List<ItemStack> slots, int count, ItemStack held, int capacity, int preferred,
                                     boolean overflow, java.util.function.IntToDoubleFunction distance) {
        if (held.isEmpty() || capacity < 1 || count == 0) return -1;
        int s = Math.max(0,Math.min(count-1,preferred));
        if (slots.get(s).isEmpty() || canMerge(slots.get(s),held,capacity)) return s;
        if (!overflow) return -1;
        int nearest = nearest(count, distance, i -> canMerge(slots.get(i),held,capacity));
        return nearest >= 0 ? nearest : nearest(count,distance,i -> slots.get(i).isEmpty());
    }

    private static boolean canMerge(ItemStack old, ItemStack held, int capacity) {
        return !old.isEmpty() && old.getCount()<capacity && cn.blockforge.orient.framework.compat.LegacyGame.sameItemAndTag(old,held);
    }

    private static int nearest(int count, java.util.function.IntToDoubleFunction distance, java.util.function.IntPredicate test) {
        double best=Double.POSITIVE_INFINITY;
        int slot=-1;
        for(int i=0;i<count;i++) if (test.test(i)) {
            double next=distance.applyAsDouble(i);
            if (next<best) { best=next; slot=i; }
        }
        return slot;
    }

    boolean hasStoredItems() {
        if (legacyHangingSlots) return true;
        for (int i = 0, count = slotCount(); i < count; i++) if (!items.get(i).isEmpty()) return true;
        return false;
    }

    public boolean tryTake(Player player,int preferredSlot) { return tryTake(player,preferredSlot,center(preferredSlot)); }

    public boolean tryTake(Player player,int preferredSlot,Vec3 hit) {
        if (isRemoved() || level == null || level.isClientSide) return false;
        recoverLegacySlots();
        if (isRemoved()) return false;
        int p=Math.max(0,Math.min(slotCount()-1,preferredSlot));
        int slot=items.get(p).isEmpty() ? nearest(slotCount(), i -> cell(i).distance(hit), i -> !items.get(i).isEmpty()) : p;
        if (slot<0) return false;
        ItemStack taken = takeOne(items, slot);
        if (!player.inventory.add(taken) && !taken.isEmpty()) player.drop(taken,false);
        level.playSound(null,worldPosition,SoundEvents.ITEM_FRAME_REMOVE_ITEM,SoundSource.BLOCKS,.7F,1.05F);
        sync();
        return true;
    }

    static ItemStack takeOne(List<ItemStack> items, int slot) {
        ItemStack old = items.get(slot);
        ItemStack taken = cn.blockforge.orient.framework.compat.LegacyGame.copyCount(old, 1);
        items.set(slot, old.getCount() == 1 ? ItemStack.EMPTY : cn.blockforge.orient.framework.compat.LegacyGame.copyCount(old, old.getCount() - 1));
        return taken;
    }

    public boolean applyMaterial(Player player, ItemStack stack, Block targetBlock) {
        String newId = TableMaterials.encodeBlock(targetBlock);
        if (newId.isEmpty()) {
            return false;
        }
        String currentRaw = materials.top();
        String effectiveCurrent = currentRaw.isEmpty() ? TableMaterials.DEFAULT_TOP_ID : currentRaw;
        if (effectiveCurrent.equals(newId)) {
            if (level != null && !level.isClientSide) {
                player.displayClientMessage(cn.blockforge.orient.framework.compat.LegacyGame.translatableWithFallback(
                    HotPotBlockEntity.key("msg.table_same_material"), "这一部位已经是这种材质了"), true);
            }
            return true;
        }
        if (level != null && !level.isClientSide) {
            boolean creative = player.abilities.instabuild;
            if (!creative) {
                stack.shrink(1);
                if (!currentRaw.isEmpty()) {
                    Block oldBlock = TableMaterials.resolveBlock(currentRaw);
                    if (oldBlock != null && oldBlock.asItem() != Items.AIR) {
                        ItemStack refund = new ItemStack(oldBlock.asItem());
                        if (!player.inventory.add(refund)) {
                            player.drop(refund, false);
                        }
                    }
                }
            }
            materials = new TableMaterialData(newId, "", "", false, false);
            sync();
            level.playSound(null, worldPosition, targetBlock.defaultBlockState().getSoundType().getPlaceSound(),
                SoundSource.BLOCKS, 1.0F, 1.0F);
        }
        return true;
    }

    public boolean tryPopMaterial(Player player) {
        String current = materials.top();
        if (current.isEmpty()) {
            return false;
        }
        if (level != null && !level.isClientSide) {
            if (!player.abilities.instabuild) {
                Block oldBlock = TableMaterials.resolveBlock(current);
                if (oldBlock != null && oldBlock.asItem() != Items.AIR) {
                    ItemStack refund = new ItemStack(oldBlock.asItem());
                    if (!player.inventory.add(refund)) {
                        player.drop(refund, false);
                    }
                }
            }
            materials = TableMaterialData.EMPTY;
            sync();
            level.playSound(null, worldPosition, SoundEvents.WOOD_BREAK, SoundSource.BLOCKS, 0.75F, 1.05F);
        }
        return true;
    }

    /** mryt233 改：读档只标记；在服务端世界已就绪时转移整栈，多余的安全掉出。 */
    void recoverLegacySlots() {
        if (!legacyHangingSlots || level == null || level.isClientSide || isRemoved()) return;
        legacyHangingSlots = false;
        java.util.List<net.minecraft.world.item.ItemStack> excess = moveLegacySlots(items, slotCount());
        Level dropLevel = level;
        sync();
        for (ItemStack stack : excess) dropStack(dropLevel, worldPosition, stack);
    }

    static List<ItemStack> moveLegacySlots(List<ItemStack> slots, int liveCount) {
        java.util.ArrayList<net.minecraft.world.item.ItemStack> excess = new ArrayList<ItemStack>();
        int free = 0;
        for (int old = liveCount; old < slots.size(); old++) {
            ItemStack stack = slots.set(old, ItemStack.EMPTY);
            if (stack.isEmpty()) continue;
            while (free < liveCount && !slots.get(free).isEmpty()) free++;
            if (free < liveCount) slots.set(free++, stack);
            else excess.add(stack);
        }
        return excess;
    }

    public void dropStoredItems() {
        if (level == null || level.isClientSide) return;
        // 破坏先移交全部槽位的所有权；马上破坏尚未迁移的挂架也能掉出每一格。
        legacyHangingSlots = false;
        java.util.List<net.minecraft.world.item.ItemStack> drops = moveLegacySlots(items, 0);
        refreshOccupiedSlots();
        Level dropLevel = level;
        for (ItemStack stack : drops) dropStack(dropLevel, worldPosition, stack);
    }

    private static void dropStack(Level level, BlockPos pos, ItemStack stack) {
        int limit = Math.max(1, Math.min(64, stack.getMaxStackSize()));
        for (int left = stack.getCount(); left > 0; ) {
            int count = Math.min(left, limit);
            left -= count;
            Containers.dropItemStack(level, pos.getX() + .5, pos.getY() + .4, pos.getZ() + .5, cn.blockforge.orient.framework.compat.LegacyGame.copyCount(stack, count));
        }
    }

    @Override
    protected void saveAdditional(CompoundTag out) {
        super.saveAdditional(out);
        BeIo.write(out, writer -> {
            writer.putString("MatTop", materials.top());
            for (int i = 0; i < MAX_SLOTS; i++) {
                writer.putItem("Slot" + i, items.get(i));
            }
        });
    }

    @Override
    public void load(BlockState blockState, CompoundTag in) {
        super.load(blockState, in);
        BeIo.read(in, reader -> {
            materials = new TableMaterialData(reader.getString("MatTop", ""), "", "", false, false);
            for (int i = 0; i < MAX_SLOTS; i++) {
                items.set(i, reader.getItem("Slot" + i));
            }
        });
        // mryt233 改：旧原版在实体入世界前调用 load；迁移读传入状态，不从 Level 反查。
        legacyHangingSlots = false;
        if (blockState.getBlock() instanceof PrepRackBlock
                && ((PrepRackBlock) blockState.getBlock()).kind() == PrepRackBlock.Kind.HANGING) {
            for (int i = 2; i < MAX_SLOTS; i++) {
                if (!items.get(i).isEmpty()) {
                    legacyHangingSlots = true;
                    break;
                }
            }
        }
        refreshOccupiedSlots();
        if (level != null && level.isClientSide) {
            clientRefresh.accept(level, worldPosition);
        }
    }
}
