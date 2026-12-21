// mryt233 改：0.4.3-beta 适配 1.16.5。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.core.BlockPos;

/**
 * 灶膛界面：像熔炉一样只有一个燃料槽，可放入任何原版熔炉燃料。
 * 炉火状态独立于有界余燃比例，两个值都适合原版的有符号短整型同步。
 */
// mryt233 改（2026-11-11）：第三批 3F 合并重复实现，保留各入口原有行为。
public class StoveScreenHandler extends PlayerInventoryMenu {
    /** 燃料槽相对屏幕的位置（mryt233 改：三件套居中，给右侧炉火开关留出对称呼吸间距）。 */
    public static final int FUEL_X = 90;
    public static final int FUEL_Y = 35;
    public static final int BUTTON_EXTINGUISH = 0;
    public static final int BUTTON_LIGHT = 1;
    private static final int FIRE_STATE = 0, BURN_PROGRESS = 1;

    private final Container fuel;
    /** 服务端的灶台（客户端为 null）：判断界面是否还有效用。 */
    private final StoveBlockEntity stove;
    private final DataSlot[] properties;
    private final int[] clientData = new int[2];

    // 服务端构造
    public StoveScreenHandler(int syncId, Inventory playerInventory, StoveBlockEntity be) {
        this(syncId, playerInventory, be.fuelInventory(), be);
    }

    // 客户端构造（扩展数据里只带方块坐标）
    public StoveScreenHandler(int syncId, Inventory playerInventory, BlockPos pos) {
        this(syncId, playerInventory, clientFuel(playerInventory, pos), null);
    }

    private StoveScreenHandler(int syncId, Inventory playerInventory, Container fuel,
                               StoveBlockEntity be) {
        super(HotPotContent.STOVE_SCREEN, syncId);
        this.fuel = fuel;
        this.stove = be;
        fuel.startOpen(playerInventory.player);

        addSlot(new FuelSlot(fuel, 0, FUEL_X, FUEL_Y));
        addPlayerInventory(playerInventory, 8, 84, 142);

        // mryt233 改：空烧不借用刻数或进度作标记，最后一刻也由火态独立表示。
        properties = bindData(clientData, be == null ? null : index ->
            index == FIRE_STATE ? be.menuFireState() : be.menuBurnProgress());
    }

    private static Container clientFuel(Inventory playerInventory, BlockPos pos) {
        final Object[] orient$subject1 = new Object[1];
if ((orient$subject1[0] = playerInventory.player.level.getBlockEntity(pos)) instanceof StoveBlockEntity) {
            return ((StoveBlockEntity) orient$subject1[0]).fuelInventory();
        }
        return new SimpleContainer(StoveBlockEntity.FUEL_SLOTS);
    }

    // ------------------------------------------------------------------ UI 数据

    private int fireState() {
        return properties[FIRE_STATE].get();
    }

    /** 已投入一份燃料在烧；空烧不算余燃。 */
    public boolean hasBurningFuel() {
        return fireState() == MenuFire.FUEL;
    }

    /** 空烧仍显示亮炉面，但不开亮余燃条。 */
    public boolean hasHearthFlame() {
        return MenuFire.lit(fireState());
    }

    /** 剩余燃烧比例 [0..1]。 */
    public float burnRatio() {
        return hasBurningFuel() ? MenuFire.decodeProgress(properties[BURN_PROGRESS].get()) : 0F;
    }

    public boolean hasFuelInSlot() {
        return fuel.getItem(0) != null && !fuel.getItem(0).isEmpty();
    }

    public boolean manualOff() { return fireState() == MenuFire.MANUAL_OFF; }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if ((id != BUTTON_EXTINGUISH && id != BUTTON_LIGHT) || stove == null
                || player.containerMenu != this || !stillValid(player)) return false;
        stove.setManualOff(id == BUTTON_EXTINGUISH);
        return true;
    }

    // ------------------------------------------------------------------ 行为

    @Override
    public boolean stillValid(Player player) {
        // 以前走 SimpleContainer.stillValid（恒为 true）：走远不关界面，灶台被挖掉后往里放的东西直接消失
        // （mryt233 2026-11-01，代码检查 B2）。改成和原版熔炉一样的判断。
        // mryt233 改：按钮包也必须命中当前世界中原来的那一台灶，不操作已经换走的实体。
        return stove == null || !stove.isRemoved() && stove.getLevel() == player.level
            && player.level.hasChunkAt(stove.getBlockPos())
            && player.level.getBlockEntity(stove.getBlockPos()) == stove
            && cn.blockforge.orient.framework.compat.PlayerCompat.canInteractWithBlock(player, stove.getBlockPos(), 5.0);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slotId) {
        return stillValid(player) ? super.quickMoveStack(player, slotId) : ItemStack.EMPTY;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        fuel.stopOpen(player);
    }

    /** 灶膛槽：只接受原版熔炉燃料。 */
    private static final class FuelSlot extends Slot {
        FuelSlot(Container inventory, int index, int x, int y) {
            super(inventory, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return HotPotFuel.isFuel(stack);
        }

        @Override
        public int getMaxStackSize() {
            return 64;
        }
    }

    @Override
    protected boolean acceptsQuickMove(ItemStack stack) { return HotPotFuel.isFuel(stack); }

    @Override
    protected int containerSlots() { return 1; }
}
