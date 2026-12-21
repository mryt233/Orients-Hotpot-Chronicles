// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotBlockEntity;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStorageMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static cn.blockforge.generated.orientshotpotchronicles.client.GuiKit.*;
import static cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStationBlockEntity.STORAGE_SLOTS;
import static cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStorageMenu.*;

/** 两行通用槽位和玩家背包全部在木框内，沿用原版容器的操作和提示。 */
public final class SauceStorageScreen extends AbstractContainerScreen<SauceStorageMenu> {
    public SauceStorageScreen(SauceStorageMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 176;
        imageHeight = 158;
    }

    @Override
    protected void renderBg(GuiGraphics g, float delta, int mouseX, int mouseY) {
        g.pose().pushPose();
        g.pose().translate(leftPos, topPos, 0);
        frame(g, imageWidth, imageHeight, 3, false);
        for (int i = 0; i < STORAGE_SLOTS; i++) slotFrame(g, SLOT_X + i % 9 * 18, STORAGE_Y + i / 9 * 18);
        inventoryFrames(g, SLOT_X, INVENTORY_Y, HOTBAR_Y);
        g.pose().popPose();
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, 12, 7, TITLE, true);
        g.fill(12, 17, imageWidth - 12, 18, BRASS_DARK);
        g.drawString(font, Component.translatable(HotPotBlockEntity.key("screen.inventory")),
            SLOT_X, INVENTORY_Y - 11, LABEL, true);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        renderTooltip(g, mouseX, mouseY);
    }
}
