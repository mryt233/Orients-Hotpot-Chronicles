// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;

/** 蘸料台底部的两行通用储物；客户端由原版菜单同步，和搁板展示分离。 */
public final class SauceStorageMenu extends PlayerInventoryMenu {
    public static final int SLOT_X = 8, STORAGE_Y = 25, INVENTORY_Y = 76, HOTBAR_Y = 134;
    private final Container storage;
    private final SauceStationBlockEntity station;

    public SauceStorageMenu(int syncId, Inventory playerInventory, BlockPos pos) {
        this(syncId, playerInventory, SauceStationBlockEntity.newStorage(), null);
    }

    public SauceStorageMenu(int syncId, Inventory playerInventory, SauceStationBlockEntity station) {
        this(syncId, playerInventory, station.storageInventory(), station);
    }

    private SauceStorageMenu(int syncId, Inventory playerInventory, Container storage, SauceStationBlockEntity station) {
        super(HotPotContent.SAUCE_STORAGE_SCREEN, syncId);
        this.storage = storage;
        this.station = station;
        storage.startOpen(playerInventory.player);
        for (int i = 0; i < containerSlots(); i++) {
            // mryt233 改：旧 Slot 的带栈重载只返回容器上限，底仓也要遵守单件工具的上限。
            addSlot(new Slot(storage, i, SLOT_X + i % 9 * 18, STORAGE_Y + i / 9 * 18) {
                @Override public int getMaxStackSize(net.minecraft.world.item.ItemStack stack) {
                    return Math.min(getMaxStackSize(), stack.getMaxStackSize());
                }
            });
        }
        addPlayerInventory(playerInventory, SLOT_X, INVENTORY_Y, HOTBAR_Y);
    }

    @Override
    protected int containerSlots() { return SauceStationBlockEntity.STORAGE_SLOTS; }

    @Override
    public boolean stillValid(Player player) {
        return station == null || validStation(station, player);
    }

    // mryt233 改：旧版校验实体身份、维度和实际距离，不读取卸载区块。
    public static boolean validStation(SauceStationBlockEntity station, Player player) {
        BlockPos pos = station.getBlockPos();
        return !station.isRemoved() && station.getLevel() == player.level && player.level.hasChunkAt(pos)
            && player.level.getBlockEntity(pos) == station
            && player.distanceToSqr(pos.getX()+.5, pos.getY()+.5, pos.getZ()+.5) <= 64;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        storage.stopOpen(player);
    }
}
