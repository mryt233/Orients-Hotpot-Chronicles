// mryt233 改：0.4.2-beta 适配 26.3。
// mryt233 改：26.2 原版 API；第三批 3F/3G 合并与存读档适配。
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.adapter.BeIo;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.adapter.StoreChildList;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.adapter.StoreWriter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Function;

/**
 * 一格里摆着的若干个盘子：每个盘子记它是哪种、中心位置、长边方向和里面的菜。
 */
public class PlateHolderBlockEntity extends SyncedBlockEntity {
    public static final class Placed {
        public final PlateBlock plate;
        public double x;
        public double z;
        public Direction.Axis axis;
        public Direction facing;
        public float chopsticksYaw;
        public final NonNullList<ItemStack> items;
        public ItemStack self = ItemStack.EMPTY;
        public ItemStack chopsticks = ItemStack.EMPTY;

        public boolean restsChopsticks() {
            return plate.restsChopsticks(this);
        }

        Placed(PlateBlock plate, double x, double z, Direction.Axis axis) {
            this.plate = plate;
            this.x = x;
            this.z = z;
            this.axis = axis;
            this.facing = axis == Direction.Axis.Z ? Direction.SOUTH : Direction.EAST;
            this.chopsticksYaw = axis == Direction.Axis.Z ? 135F : 45F;
            this.items = NonNullList.withSize(plate.size().capacity(), ItemStack.EMPTY);
        }

        public double halfX() {
            return (axis == Direction.Axis.Z ? plate.footprintWidth() : plate.footprintLength()) / 2;
        }

        public double halfZ() {
            return (axis == Direction.Axis.Z ? plate.footprintLength() : plate.footprintWidth()) / 2;
        }

        boolean overlaps(double ox, double oz, double hx, double hz) {
            return Math.abs(x - ox) < halfX() + hx - 1e-6 && Math.abs(z - oz) < halfZ() + hz - 1e-6;
        }

        double distanceTo(double px, double pz) {
            double dx = Math.max(0, Math.abs(px - x) - halfX());
            double dz = Math.max(0, Math.abs(pz - z) - halfZ());
            return Math.sqrt(dx * dx + dz * dz);
        }

        public boolean add(ItemStack single) {
            for (int i = 0; i < items.size(); i++) {
                if (items.get(i).isEmpty()) {
                    items.set(i, single.copyWithCount(1));
                    return true;
                }
            }
            return false;
        }

        public ItemStack takeLast() {
            for (int i = items.size() - 1; i >= 0; i--) {
                if (!items.get(i).isEmpty()) {
                    ItemStack out = items.get(i);
                    items.set(i, ItemStack.EMPTY);
                    return out;
                }
            }
            return ItemStack.EMPTY;
        }

        public boolean holdsFood() {
            return plate.holdsFood(this);
        }

        public ItemStack toItem() {
            return plate.toTableItem(this);
        }
    }

    private final List<Placed> plates = new ArrayList<>();
    private static final String PLATES = "Plates";
    private static final AtomicLong LAST_UNRESOLVED_WARNING = new AtomicLong();
    private static final long WARNING_INTERVAL = 30_000_000_000L;
    // mryt233 改：无法解释的记录仍保存到原 Plates 列表；不参与碰撞、摆盘或掉落。
    private record UnresolvedPlate(int index, CompoundTag raw) { }
    private final List<UnresolvedPlate> unresolved = new ArrayList<>();
    private static final VoxelShape EMPTY_OUTLINE = Block.box(6, 0, 6, 10, 1, 10);
    // mryt233 改：每次改变盘内容时一次性发布零位和两种桌高；形状查询不遍历活的盘列表。
    private record SurfaceShapes(VoxelShape base, VoxelShape low, VoxelShape tall) {
        SurfaceShapes(VoxelShape base) {
            this(base, base.move(0, -PlateSize.TABLE_DROP / 16.0, 0), base.move(0, 7.0 / 16.0, 0));
        }
    }
    private volatile SurfaceShapes shapes = new SurfaceShapes(EMPTY_OUTLINE);
    /** 盘里的菜高出盘子多少像素（选中框 / 碰撞算上它）。 */
    static final double FOOD_H = 2.5;

    public PlateHolderBlockEntity(BlockPos worldPosition, BlockState state) {
        super(HotPotContent.PLATE_HOLDER_BE, worldPosition, state);
    }

    public List<Placed> plates() {
        return plates;
    }

    boolean canRemoveWhenEmpty() {
        return plates.isEmpty() && unresolved.isEmpty();
    }

    /**
     * 在点的位置附近摆一个盘子：先把中心放在点的地方（不出格），重叠了就找最近的空位（0.5 像素一档）。
     * 找不到返回 false。
     */
    public boolean tryAdd(PlateBlock plate, Direction.Axis axis, double hitX, double hitZ, ItemStack fromItem) {
        return tryAdd(plate, axis, hitX, hitZ, fromItem, false);
    }

    public boolean tryAdd(PlateBlock plate, Direction.Axis axis, double hitX, double hitZ, ItemStack fromItem,
                          boolean keepSelf) {
        return tryAdd(plate, axis, hitX, hitZ, fromItem, keepSelf,
            axis == Direction.Axis.Z ? Direction.SOUTH : Direction.EAST);
    }

    public boolean tryAdd(PlateBlock plate, Direction.Axis axis, double hitX, double hitZ, ItemStack fromItem,
                          boolean keepSelf, Direction facing) {
        if (facing == null || !facing.getAxis().isHorizontal()) {
            facing = Direction.EAST;
        }
        Placed p = new Placed(plate, 8, 8, axis);
        p.facing = facing;
        plate.onLoadedOrAdded(p, facing);
        double hx = p.halfX();
        double hz = p.halfZ();
        List<double[]> spots = new ArrayList<>();
        for (double x = hx; x <= 16 - hx + 1e-6; x += 0.5) {
            for (double z = hz; z <= 16 - hz + 1e-6; z += 0.5) {
                spots.add(new double[]{x, z});
            }
        }
        spots.sort(Comparator.comparingDouble(s -> (s[0] - hitX) * (s[0] - hitX) + (s[1] - hitZ) * (s[1] - hitZ)));
        for (double[] s : spots) {
            if (plates.stream().noneMatch(o -> o.overlaps(s[0], s[1], hx, hz))) {
                p.x = s[0];
                p.z = s[1];
                if (keepSelf) {
                    p.self = TableObjects.prepareForTable(fromItem).copyWithCount(1);
                } else {
                    fromItem.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(p.items);
                }
                plates.add(p);
                changed();
                return true;
            }
        }
        return false;
    }

    public Placed at(double px, double pz) {
        Placed best = null;
        double bestD = 2.0;
        double bestCenterD = Double.POSITIVE_INFINITY;
        for (Placed p : plates) {
            double d = p.distanceTo(px, pz);
            double dx = px - p.x;
            double dz = pz - p.z;
            double centerD = dx * dx + dz * dz;
            if (d < bestD || (d == bestD && centerD < bestCenterD)) {
                bestD = d;
                bestCenterD = centerD;
                best = p;
            }
        }
        return best;
    }

    public void remove(Placed p) {
        plates.remove(p);
        changed();
    }

    public void changed() {
        refreshShapes();
        setChanged();
        if (level != null && !level.isClientSide()) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    public static final double TABLE_CHOPSTICKS_H = 2.0;

    public static double heightOf(Placed p) {
        return p.plate.tableHeight(p);
    }

    public static VoxelShape partShape(Placed p, double lift) {
        double top = heightOf(p);
        if (p.items.stream().anyMatch(i -> !i.isEmpty())) {
            top += FOOD_H;
        }
        return Block.box(p.x - p.halfX(), lift, p.z - p.halfZ(), p.x + p.halfX(), lift + top, p.z + p.halfZ());
    }

    private void refreshShapes() {
        VoxelShape base = Shapes.empty();
        for (Placed p : plates) base = Shapes.or(base, partShape(p, 0));
        shapes = new SurfaceShapes(base.isEmpty() ? EMPTY_OUTLINE : base);
    }

    /** 支撑高度来自当前 BlockState，不由首次查询顺序决定。lift 的单位是像素。 */
    public VoxelShape shape(double lift) {
        SurfaceShapes snapshot = shapes;
        if (lift == 0) return snapshot.base();
        if (lift == -PlateSize.TABLE_DROP) return snapshot.low();
        if (lift == 7) return snapshot.tall();
        return snapshot.base().move(0, lift / 16.0, 0);
    }

    @Override
    protected void saveAdditional(ValueOutput nbt) {
        super.saveAdditional(nbt);
        writePlates(nbt, true);
    }

    // mryt233 改：通过 ValueOutput 子列表保持原始条目顺序，不重编码未识别字段。
    private void writePlates(net.minecraft.world.level.storage.ValueOutput out, boolean keepUnresolved) {
        var list = out.childrenList(PLATES);
        int unresolvedIndex = 0;
        int knownIndex = 0;
        int position = 0;
        while (knownIndex < plates.size() || (keepUnresolved && unresolvedIndex < unresolved.size())) {
            if (keepUnresolved && unresolvedIndex < unresolved.size() &&
                (unresolved.get(unresolvedIndex).index() <= position || knownIndex == plates.size())) {
                list.addChild().store(com.mojang.serialization.MapCodec.assumeMapUnsafe(CompoundTag.CODEC),
                    unresolved.get(unresolvedIndex++).raw());
            } else {
                Placed p = plates.get(knownIndex++);
                BeIo.write(list.addChild(), c -> {
                    c.putString("Plate", BuiltInRegistries.BLOCK.getKey(p.plate).toString());
                    c.putDouble("X", p.x);
                    c.putDouble("Z", p.z);
                    c.putString("Axis", p.axis.getSerializedName());
                    c.putString("Facing", p.facing.getSerializedName());
                    c.putFloat("ChopsticksYaw", p.chopsticksYaw);
                    c.putItems(p.items);
                    c.putItem("Self", p.self);
                    c.putItem("Chopsticks", p.chopsticks);
                });
            }
            position++;
        }
    }

    @Override
    protected void loadAdditional(ValueInput nbt) {
        super.loadAdditional(nbt);
        loadPlates(nbt.read(com.mojang.serialization.MapCodec.assumeMapUnsafe(CompoundTag.CODEC))
            .orElseGet(CompoundTag::new).getListOrEmpty(PLATES), nbt.lookup(),
            id -> BuiltInRegistries.BLOCK.getOptional(id).orElse(null));
    }

    void loadPlates(ListTag list, HolderLookup.Provider registries, Function<Identifier, Block> lookup) {
        plates.clear();
        unresolved.clear();
        for (int i = 0; i < list.size(); i++) {
            CompoundTag raw = list.getCompoundOrEmpty(i);
            String storedId = raw.getStringOr("Plate", "");
            Identifier id = storedId.isEmpty() ? null : Identifier.tryParse(storedId);
            if (id == null || !(lookup.apply(id) instanceof PlateBlock plate)) {
                unresolved.add(new UnresolvedPlate(i, raw.copy()));
                continue;
            }
            BeIo.read(raw, registries, c -> {
                Direction.Axis axis = "z".equals(c.getString("Axis", "")) ? Direction.Axis.Z : Direction.Axis.X;
                Placed p = new Placed(plate, c.getDouble("X", 0.0), c.getDouble("Z", 0.0), axis);
                Direction facing = Direction.byName(c.getString("Facing", ""));
                if (facing != null && facing.getAxis().isHorizontal()) {
                    p.facing = facing;
                }
                plate.onLoadedOrAdded(p, p.facing);
                if (c.hasNumber("ChopsticksYaw")) {
                    float yaw = c.getFloat("ChopsticksYaw", 0F);
                    if (Float.isFinite(yaw)) {
                        p.chopsticksYaw = ((yaw % 360F) + 360F) % 360F;
                    }
                }
                c.loadItems(p.items);
                p.self = c.getItem("Self");
                p.chopsticks = c.getItem("Chopsticks");
                plates.add(p);
            });
        }
        refreshShapes();
        if (!unresolved.isEmpty() && (level == null || !level.isClientSide())) warnUnresolvedPlates();
    }

    private void warnUnresolvedPlates() {
        long now = System.nanoTime();
        long last = LAST_UNRESOLVED_WARNING.get();
        if ((last == 0 || now - last >= WARNING_INTERVAL) && LAST_UNRESOLVED_WARNING.compareAndSet(last, now)) {
            HotPot.LOGGER.warn("[hotpot] 盘格 {}：{} 条餐具记录无法识别，原数据已保留在 Plates 列表。",
                worldPosition, unresolved.size());
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return super.getUpdatePacket();
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        var out = StorageSupport.output(registries);
        writePlates(out, false);
        return out.buildResult();
    }
    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level != null) {
            for (Placed plate : plates) {
                Block.popResource(level, pos, plate.toItem());
                if (!plate.chopsticks.isEmpty()) {
                    Block.popResource(level, pos, plate.chopsticks);
                }
            }
            plates.clear();
        }
    }

}
