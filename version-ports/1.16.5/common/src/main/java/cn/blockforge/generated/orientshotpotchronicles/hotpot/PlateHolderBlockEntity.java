// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

// mryt233 改（2026-11-11）：限定类名改用 import，逻辑不变。
// mryt233 改（2026-11-11）：第三批 3F 合并重复实现，保留各入口原有行为。
// mryt233 改（2026-11-11）：第三批 3G 存读档改走适配小包，键名与结构不变。
import cn.blockforge.generated.orientshotpotchronicles.hotpot.adapter.BeIo;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.adapter.StoreChildList;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.adapter.StoreWriter;
import cn.blockforge.orient.framework.compat.DataComponents;
import cn.blockforge.orient.framework.compat.ItemContainerContents;
import cn.blockforge.orient.framework.compat.ItemData;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;

import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Function;

/**
 * 一格里摆着的若干个盘子：每个盘子记它是哪种（材质 + 大小）、中心位置（像素）、长边方向和里面的菜。
 * 盘子之间不能重叠，所以一格能摆几个由盘子大小自然决定（小碟 5 个、长盘 2 个、方盘 1 个，也能混着摆）。
 */
public class PlateHolderBlockEntity extends SyncedBlockEntity {
    /** 摆着的一个盘子。 */
    public static final class Placed {
        public final PlateBlock plate;
        public double x;
        public double z;
        public Direction.Axis axis;
        // mryt233 改（r146e）：筷尖四向与碗沿角度分别存档，角度遵循玩家 yaw（0=南）。
        public Direction facing;
        public float chopsticksYaw;
        public final NonNullList<ItemStack> items;
        /** 整件摆上来的东西（汤碗、橙子饮料、空瓶；r99）：拿起来原样还回去；空 = 盘子 / 装菜的碗。 */
        public ItemStack self = ItemStack.EMPTY;
        /** 架在碗沿 / 盘沿上的筷子（连夹着的菜；2026-10-27 用户，新增）：拿筷子 Shift+右键碗、盘子架上去，空手右键拿回来。 */
        public ItemStack chopsticks = ItemStack.EMPTY;

        /**
         * 能不能架筷子：委托给桌面方块 {@link TableBlock#restsChopsticks}。
         * （mryt233 改，4H）
         */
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

        /** 放第一个空格，满了返回 false。 */
        public boolean add(ItemStack single) {
            for (int i = 0; i < items.size(); i++) {
                if (items.get(i).isEmpty()) {
                    items.set(i, cn.blockforge.orient.framework.compat.LegacyGame.copyCount(single, 1));
                    return true;
                }
            }
            return false;
        }

        /** 拿走最后放进去的那一样。 */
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

        /** 能不能往里放菜：汤碗、瓶子不行。 */
        public boolean holdsFood() {
            return plate.holdsFood(this);
        }

        /** 变回手里的盘子物品（带着菜）；具体转换由桌面方块 {@link TableBlock#toTableItem} 负责。 */
        public ItemStack toItem() {
            return plate.toTableItem(this);
        }
    }

    private final List<Placed> plates = new ArrayList<>();
    private static final String PLATES = "Plates";
    private static final AtomicLong LAST_UNRESOLVED_WARNING = new AtomicLong();
    private static final long WARNING_INTERVAL = 30_000_000_000L;
    // mryt233 改：无法解释的记录仍保存到原 Plates 列表；不参与碰撞、摆盘或掉落。
    private static final class UnresolvedPlate {
        private final int index;
        private final net.minecraft.nbt.CompoundTag raw;
        private UnresolvedPlate(int index, net.minecraft.nbt.CompoundTag raw) {
            this.index = index;
            this.raw = raw;
        }
        public int index() { return index; }
        public net.minecraft.nbt.CompoundTag raw() { return raw; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            UnresolvedPlate value = (UnresolvedPlate) other;
            return true && java.util.Objects.equals(index, value.index) && java.util.Objects.equals(raw, value.raw);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(index);
            hash = 31 * hash + java.util.Objects.hashCode(raw);
            return hash;
        }
        @Override public String toString() { return "UnresolvedPlate[" + "index=" + index + ", raw=" + raw + "]"; }
 }
    private final List<UnresolvedPlate> unresolved = new ArrayList<>();
    private static final VoxelShape EMPTY_OUTLINE = Block.box(6, 0, 6, 10, 1, 10);
    // mryt233 改：每次改变盘内容时一次性发布零位和两种桌高；形状查询不遍历活的盘列表。
    private static final class SurfaceShapes {
        private final net.minecraft.world.phys.shapes.VoxelShape base;
        private final net.minecraft.world.phys.shapes.VoxelShape low;
        private final net.minecraft.world.phys.shapes.VoxelShape tall;
        private SurfaceShapes(net.minecraft.world.phys.shapes.VoxelShape base, net.minecraft.world.phys.shapes.VoxelShape low, net.minecraft.world.phys.shapes.VoxelShape tall) {
            this.base = base;
            this.low = low;
            this.tall = tall;
        }
        public net.minecraft.world.phys.shapes.VoxelShape base() { return base; }
        public net.minecraft.world.phys.shapes.VoxelShape low() { return low; }
        public net.minecraft.world.phys.shapes.VoxelShape tall() { return tall; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            SurfaceShapes value = (SurfaceShapes) other;
            return true && java.util.Objects.equals(base, value.base) && java.util.Objects.equals(low, value.low) && java.util.Objects.equals(tall, value.tall);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(base);
            hash = 31 * hash + java.util.Objects.hashCode(low);
            hash = 31 * hash + java.util.Objects.hashCode(tall);
            return hash;
        }
        @Override public String toString() { return "SurfaceShapes[" + "base=" + base + ", low=" + low + ", tall=" + tall + "]"; }

        SurfaceShapes(VoxelShape base) {
            this(base, base.move(0, -PlateSize.TABLE_DROP / 16.0, 0), base.move(0, 7.0 / 16.0, 0));
        }
    }
    private volatile SurfaceShapes shapes = new SurfaceShapes(EMPTY_OUTLINE);
    /** 盘里的菜高出盘子多少像素（选中框 / 碰撞算上它）。 */
    static final double FOOD_H = 2.5;

    public PlateHolderBlockEntity() { this(BlockPos.ZERO, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState()); }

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

    /** keepSelf：整件摆上来（汤碗、橙子饮料），记着原来那件物品。 */
    public boolean tryAdd(PlateBlock plate, Direction.Axis axis, double hitX, double hitZ, ItemStack fromItem,
                          boolean keepSelf) {
        return tryAdd(plate, axis, hitX, hitZ, fromItem, keepSelf,
            axis == Direction.Axis.Z ? Direction.SOUTH : Direction.EAST);
    }

    /** mryt233 改：只有桌面竹筷的占地跟随筷尖朝向，普通餐具保持旧 axis。 */
    public boolean tryAdd(PlateBlock plate, Direction.Axis axis, double hitX, double hitZ, ItemStack fromItem,
                          boolean keepSelf, Direction facing) {
        if (facing == null || !facing.getAxis().isHorizontal()) facing = Direction.EAST;
        Placed p = new Placed(plate, 8, 8, axis);
        p.facing = facing;
        // mryt233 改（4H）：onLoadedOrAdded 必须在算 halfX / halfZ 之前调用（例如竹筷会按朝向改轴向）
        plate.onLoadedOrAdded(p, facing);
        double hx = p.halfX(), hz = p.halfZ();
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
                    p.self = cn.blockforge.orient.framework.compat.LegacyGame.copyCount(TableObjects.prepareForTable(fromItem), 1);
                } else {
                    ItemData.getOrDefault(fromItem, DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(p.items);
                }
                plates.add(p);
                changed();
                return true;
            }
        }
        return false;
    }

    /** 准星点到的那个盘子（点在盘子上，或离盘子边不到 2 像素的最近一个）。 */
    public Placed at(double px, double pz) {
        Placed best = null;
        double bestD = 2.0;
        for (Placed p : plates) {
            double d = p.distanceTo(px, pz);
            if (d <= bestD) {
                bestD = d;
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
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), cn.blockforge.orient.framework.compat.LegacyGame.NOTIFY_CLIENTS);
        }
    }

    /** mryt233 改（r146e）：筷架最高 1.6，竹条最高约 1.74 像素；夹菜另计高度。 */
    public static final double TABLE_CHOPSTICKS_H = 2.0; // mryt233 改：最高竹条约 1.74 像素，留到 2。

    /**
     * 摆着的这件有多高（像素）：一般按盘子大小；之晗可乐（原名 之晗可乐，2026-10-26 用户改名）的玻璃汽水瓶只有 11.75（2026-10-26）；
     * 直接摆在桌上的竹筷（{@link ChopstickRestBlock}）按筷架 + 筷子算（r136b，2026-11-05 用户）。
     */
    public static double heightOf(Placed p) {
        // mryt233 改（4H）：委托给 TableBlock#tableHeight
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

    // mryt233 改（2026-11-11）：第三批 3G 存读档改走适配小包，键名、结构与兜底值不变。
    @Override
    protected void saveAdditional(CompoundTag nbt) {
        super.saveAdditional(nbt);
        BeIo.write(nbt, w -> {
            StoreChildList list = w.childList(PLATES);
            for (Placed p : plates) {
                StoreWriter c = list.addChild();
                c.putString("Plate", Registry.BLOCK.getKey(p.plate).toString());
                c.putDouble("X", p.x);
                c.putDouble("Z", p.z);
                c.putString("Axis", p.axis.getSerializedName());
                c.putString("Facing", p.facing.getSerializedName());
                c.putFloat("ChopsticksYaw", p.chopsticksYaw);
                c.putItems(p.items);
                c.putItem("Self", p.self);
                c.putItem("Chopsticks", p.chopsticks);
            }
        });
        if (!unresolved.isEmpty()) {
            ListTag stored = nbt.getList(PLATES, cn.blockforge.orient.framework.compat.LegacyGame.TAG_COMPOUND);
            for (UnresolvedPlate entry : unresolved) {
                stored.add(Math.min(entry.index(), stored.size()), entry.raw().copy());
            }
            nbt.put(PLATES, stored);
        }
    }

    @Override
    public void load(BlockState blockState, CompoundTag nbt) {
        super.load(blockState, nbt);
        loadPlates(nbt.getList(PLATES, cn.blockforge.orient.framework.compat.LegacyGame.TAG_COMPOUND),
            id -> Registry.BLOCK.getOptional(id).orElse(null));
    }

    void loadPlates(ListTag list, Function<ResourceLocation, Block> lookup) {
        plates.clear();
        unresolved.clear();
        for (int i = 0; i < list.size(); i++) {
            CompoundTag raw = list.getCompound(i);
            String storedId = raw.getString("Plate");
            ResourceLocation id = storedId.isEmpty() ? null : ResourceLocation.tryParse(storedId);
            final Object[] orient$subject1 = new Object[1];
if (id == null || !((orient$subject1[0] = lookup.apply(id)) instanceof PlateBlock)) {
                unresolved.add(new UnresolvedPlate(i, raw.copy()));
                continue;
            }
            BeIo.read(raw, c -> {
                Direction.Axis axis = "z".equals(c.getString("Axis", "")) ? Direction.Axis.Z : Direction.Axis.X;
                Placed p = new Placed(((PlateBlock) orient$subject1[0]), c.getDouble("X", 0.0), c.getDouble("Z", 0.0), axis);
                // mryt233 改：旧档缺字段或字段损坏，使用构造时按 axis 得到的默认值。
                p.facing = LegacyFacing.readHorizontal(c.getString("Facing", ""), p.facing);
                ((PlateBlock) orient$subject1[0]).onLoadedOrAdded(p, p.facing);
                if (c.hasNumber("ChopsticksYaw")) {
                    float yaw = c.getFloat("ChopsticksYaw", 0F);
                    if (Float.isFinite(yaw)) p.chopsticksYaw = ((yaw % 360F) + 360F) % 360F;
                }
                c.loadItems(p.items);
                p.self = c.getItem("Self");
                p.chopsticks = c.getItem("Chopsticks");
                plates.add(p);
            });
        }
        refreshShapes();
        if (!unresolved.isEmpty() && (level == null || !level.isClientSide)) warnUnresolvedPlates();
    }

    private void warnUnresolvedPlates() {
        long now = System.nanoTime();
        long last = LAST_UNRESOLVED_WARNING.get();
        if ((last == 0 || now - last >= WARNING_INTERVAL) && LAST_UNRESOLVED_WARNING.compareAndSet(last, now)) {
            HotPot.LOGGER.warn("[hotpot] 盘格 {}：{} 条餐具记录无法识别，原数据已保留在 Plates 列表。",
                worldPosition, unresolved.size());
        }
    }

    /** 保留公开入口，实际更新格式由公共基类提供。 */
    @Override
    public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket() {
        return super.getUpdatePacket();
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag update = super.getUpdateTag();
        if (!unresolved.isEmpty()) {
            // 存盘保留原样，客户端仍只接收合法餐具。按保存时插入顺序倒序移除，保留其他原版字段。
            ListTag list = update.getList(PLATES, cn.blockforge.orient.framework.compat.LegacyGame.TAG_COMPOUND);
            for (int i = unresolved.size() - 1; i >= 0; i--) {
                list.remove(Math.min(unresolved.get(i).index(), list.size() - 1));
            }
        }
        return update;
    }
}
