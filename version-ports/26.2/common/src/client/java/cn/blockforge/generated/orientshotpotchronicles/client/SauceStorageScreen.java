// mryt233 改：0.4.2-beta 适配 26.2。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotBlockEntity;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStorageMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static cn.blockforge.generated.orientshotpotchronicles.client.GuiKit.*;
import static cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStationBlockEntity.STORAGE_SLOTS;
import static cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStorageMenu.*;

/** 两行通用槽位和玩家背包全部在木框内，沿用原版容器的操作和提示。 */
public final class SauceStorageScreen extends AbstractContainerScreen<SauceStorageMenu> {
    public SauceStorageScreen(SauceStorageMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 158);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractBackground(g, mouseX, mouseY, delta);
        g.pose().pushMatrix();
        g.pose().translate(leftPos, topPos);
        frame(g, imageWidth, imageHeight, 3, false);
        for (int i = 0; i < STORAGE_SLOTS; i++) slotFrame(g, SLOT_X + i % 9 * 18, STORAGE_Y + i / 9 * 18);
        inventoryFrames(g, SLOT_X, INVENTORY_Y, HOTBAR_Y);
        g.pose().popMatrix();
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        g.text(font, title, 12, 7, TITLE, true);
        g.fill(12, 17, imageWidth - 12, 18, BRASS_DARK);
        g.text(font, Component.translatable(HotPotBlockEntity.key("screen.inventory")),
            SLOT_X, INVENTORY_Y - 11, LABEL, true);
    }

}
