// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client;

import cn.blockforge.orient.framework.client.LegacyGui;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPot;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotBlockEntity;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.StoveScreenHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

import static cn.blockforge.generated.orientshotpotchronicles.client.GuiKit.*;

/**
 * 灶膛界面：像熔炉一样只有一个燃料槽，左边是砌砖灶膛。不显示温度和剩余秒数，火的状态全靠画面：
 * 炉口沿用方块正面贴图；燃烧、自动待机、手动熄火由开关灯区分。
 * 空烧仍亮炉口，但燃料槽下方的余燃条不把未燃燃料画成满格。
 * 只负责显示，燃料能否放入、烧多久都由 {@link StoveScreenHandler} 决定。
 * 网页预览 viewer/screens.js 的 stove 与本类一一对应，改这里要同步改那边。
 */
public class StoveScreen extends AbstractContainerScreen<StoveScreenHandler> {
    /**
     * 灶台正面贴图（和方块用的同一张）：没烧 / 烧着（竖排动画）；方块正面看得见的是最下面 11 行。
     * mryt233 改（2026-11-05，移植同步清单 #104）：一律从方块图集取精灵，不再直接 blit 贴图文件。
     * 以前写死 16×256 / 16 帧，玩家整合包的资源包把这张图换成单帧 16×16 后，
     * 切出来的只剩第一行被拉长，灶膛窗口就是满框粉白竖条纹（用户 1.20.1 Forge 整合包截图）。
     * 图集精灵会自己按资源包的实际帧数播放，换帧数 / 换贴图都不会再错位。
     */
    private static final ResourceLocation FRONT = HotPot.id("block/stove_front");
    private static final ResourceLocation FRONT_LIT = HotPot.id("block/stove_front_lit");
    private static final int FRONT_ROWS = 11;

    private static final int W = 176;
    private static final int H = 166;
    // 灶膛 + 箭头 + 燃料槽 + 炉火开关作为一组在面板内水平居中（mryt233 改）
    private static final int HX = 20;
    private static final int HY = 23;
    private static final int HW = 52;
    private static final int HH = 46;
    private static final int BTN_W = 42;
    private static final int BTN_X = W - HX - BTN_W;
    private static final int BTN_Y = 28;
    private static final int BTN_H = 36;
    private static final int INV_X = 8;
    private static final int INV_Y = 84;
    private static final int HOTBAR_Y = 142;
    private Button fireButton; // mryt233 改：两种操作、三态指示，位置与查看器同步。
    private Boolean displayedOff;

    /** 9x10 迷你火苗图标（用于开关上半区状态灯）：'#' 外焰，'o' 内焰。 */
    private static final String[] MINI_FLAME = {
        "    #    ",
        "   ##    ",
        "   ###   ",
        "  #### # ",
        " ##o#### ",
        "##ooo####",
        "##oooo###",
        "##oooo###",
        " #ooo### ",
        "  #####  ",
    };

    /** 14x14 火焰图标：'#' 外焰，'o' 内焰。 */
    private static final String[] FLAME = {
        "      #       ",
        "      ##      ",
        "     ###      ",
        "     ###  #   ",
        "  #  ####  #  ",
        "  # #####  ## ",
        " ## ####o# ## ",
        " ######oo#### ",
        " #####ooo#### ",
        "######oooo####",
        "#####oooooo###",
        "####oooooooo##",
        " ###oooooooo# ",
        "  ##########  ",
    };

    public StoveScreen(StoveScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, new net.minecraft.network.chat.TranslatableComponent(HotPotBlockEntity.key("screen.stove")));
        this.imageWidth = W;
        this.imageHeight = H;
    }

    @Override
    protected void init() {
        super.init();
        fireButton = addButton(new Button(leftPos + BTN_X, topPos + BTN_Y, BTN_W, BTN_H,
            new net.minecraft.network.chat.TextComponent(""), button -> {
                if (minecraft != null && minecraft.gameMode != null) {
                    // mryt233 改：发送当前所显示动作的目标，不让服务端反转状态。
                    minecraft.gameMode.handleInventoryButtonClick(menu.containerId,
                        Boolean.TRUE.equals(displayedOff) ? StoveScreenHandler.BUTTON_LIGHT : StoveScreenHandler.BUTTON_EXTINGUISH);
                }
            }) {
            @Override
            public void renderButton(com.mojang.blaze3d.vertex.PoseStack pose, int mouseX, int mouseY, float delta) {
                LegacyGui g = new LegacyGui(pose);
                renderFireSwitch(g, x, y, getWidth(), getHeight(),
                    menu.manualOff(), menu.hasBurningFuel(), isHovered(), getMessage());
            }
            @Override
            public void renderToolTip(com.mojang.blaze3d.vertex.PoseStack pose, int mouseX, int mouseY) {
                StoveScreen.this.renderTooltip(pose, new net.minecraft.network.chat.TranslatableComponent(HotPotBlockEntity.key(
                    menu.manualOff() ? "screen.stove.light.hint" : "screen.stove.extinguish.hint")), mouseX, mouseY);
            }
        });
        displayedOff = null;
        updateFireButton();
    }

    /** mryt233 改：木框黄铜双态炉火开关，开火/待机/手动熄火三态一眼区分。 */
    private void renderFireSwitch(LegacyGui g, int x, int y, int w, int h,
                                  boolean manualOff, boolean burning, boolean hover, Component label) {
        int border = manualOff ? (hover ? BRASS : 0xFF5A493C) : (hover ? BRASS_HI : BRASS);
        int borderDark = manualOff ? 0xFF2E2620 : BRASS_DARK;
        int bodyBg = manualOff
            ? (hover ? 0xFF473322 : 0xFF2A231F)
            : (burning ? (hover ? 0xFF8C481B : 0xFF6B3514) : (hover ? 0xFF75421D : 0xFF563015));
        int topBevel = manualOff ? (hover ? 0xFF785838 : 0xFF443931) : (hover ? 0xFFE5A44D : 0xFFB87426);
        int bottomBevel = manualOff ? 0xFF191411 : 0xFF3A1C0A;

        // 外框与双层黄铜斜角
        g.fill(x, y, x + w, y + h, RIM_LINE);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, borderDark);
        g.fill(x + 1, y + 1, x + w - 1, y + 2, border);
        g.fill(x + 1, y + 1, x + 2, y + h - 1, border);
        g.fill(x + 2, y + 2, x + w - 2, y + h - 2, bodyBg);
        g.fill(x + 2, y + 2, x + w - 2, y + 3, topBevel);
        g.fill(x + 2, y + h - 3, x + w - 2, y + h - 2, bottomBevel);

        // 上半区暗凹铭牌槽 + 迷你火苗状态灯
        int wellX = x + 5, wellY = y + 5, wellW = w - 10, wellH = 14;
        g.fill(wellX, wellY, wellX + wellW, wellY + wellH, SLOT_LIGHT);
        g.fill(wellX, wellY, wellX + wellW - 1, wellY + wellH - 1, SLOT_SHADOW);
        g.fill(wellX + 1, wellY + 1, wellX + wellW - 1, wellY + wellH - 1, manualOff ? 0xFF1A1614 : 0xFF24140A);

        int outer = manualOff ? 0xFF473E38 : (burning ? 0xFFE2582B : 0xFFB55D26);
        int inner = manualOff ? 0xFF63574F : (burning ? 0xFFFBE08A : 0xFFE8B05A);
        int fx = x + (w - 9) / 2, fy = wellY + 2;
        for (int ry = 0; ry < MINI_FLAME.length; ry++) {
            String row = MINI_FLAME[ry];
            for (int rx = 0; rx < row.length(); rx++) {
                char ch = row.charAt(rx);
                if (ch == ' ') continue;
                g.fill(fx + rx, fy + ry, fx + rx + 1, fy + ry + 1, ch == 'o' ? inner : outer);
            }
        }
        // 手动熄火态在火苗上划一道细斜线，强化“已关闸”识别
        if (manualOff) {
            for (int d = 0; d < 9; d++) {
                g.fill(fx + d, fy + 8 - d, fx + d + 1, fy + 9 - d, hover ? 0xFFC47A42 : 0xFF8C5343);
            }
        }

        // 刻槽分隔线 + 底部文字
        g.fill(x + 4, y + 21, x + w - 4, y + 22, RIM_LINE);
        g.fill(x + 4, y + 22, x + w - 4, y + 23, topBevel);
        int textColor = manualOff ? (hover ? 0xFFFFDF96 : 0xFFCFC2B4) : (hover ? 0xFFFFF4D2 : TITLE);
        fittedText(g, font, label, x + w / 2, y + 24, w - 6, textColor, 0F);
    }

    private void updateFireButton() {
        boolean off = menu.manualOff();
        if (displayedOff != null && displayedOff == off) return;
        displayedOff = off;
        fireButton.setMessage(new net.minecraft.network.chat.TranslatableComponent(HotPotBlockEntity.key(
            off ? "screen.stove.light" : "screen.stove.extinguish")));
    }

    @Override
    protected void renderBg(com.mojang.blaze3d.vertex.PoseStack pose, float delta, int mouseX, int mouseY) {
        LegacyGui context = new LegacyGui(pose);
        context.pose().pushPose();
        context.pose().translate(this.leftPos, this.topPos, 0);

        frame(context, W, H, 3, false);
        drawHearth(context);

        int fx = StoveScreenHandler.FUEL_X;
        int fy = StoveScreenHandler.FUEL_Y;
        context.fill(fx - 4, fy - 4, fx + 20, fy + 20, RIM_LINE);
        context.fill(fx - 3, fy - 3, fx + 19, fy + 19, BRASS_DARK);
        context.fill(fx - 2, fy - 2, fx + 18, fy + 18, BRASS);
        context.fill(fx - 2, fy - 2, fx + 18, fy - 1, BRASS_HI);
        slotFrame(context, fx, fy);
        // 燃料槽 → 灶膛的黄铜箭头（朝左）
        int ax = HX + HW + 3;
        int ay = 39;
        context.fill(ax + 5, ay + 1, ax + 8, ay + 8, BRASS);
        context.fill(ax + 3, ay + 3, ax + 8, ay + 6, BRASS_HI);
        context.fill(ax + 1, ay + 4, ax + 8, ay + 5, BRASS_HI);
        drawFlameGauge(context, fx + 1, fy + 22, menu.burnRatio());
        inventoryFrames(context, INV_X, INV_Y, HOTBAR_Y);

        context.pose().popPose();
    }

    /**
     * 灶膛窗口：直接画灶台方块正面的贴图（2026-10-26 用户：界面里的灶台用灶台本身的贴图；以前手画的大拱门和方块对不上，
     * 照方块拱门手画的版本用户也说怪。调整）。方块正面看得见的是贴图第 5～16 行（炉口在下面），放大 3 倍、
     * 居中，窗口只框这一块；烧着用 stove_front_lit、没烧用 stove_front，帧数和节奏由图集按资源包里的实际内容播放。
     */
    private void drawHearth(LegacyGui c) {
        // 窗口就是灶台正面那一块（16×11 放大 3 倍），不再另外铺砖——砖纹和贴图里的砖对不上，拼在一起很怪（用户截图）
        // mryt233 改（2026-11-04）：用方块图集里的精灵，只取下面 11/16 那一截；动画由图集按实际帧数处理。
        int s = 3, w = 16 * s, h = FRONT_ROWS * s;
        int x = HX + (HW - w) / 2, y = HY + (HH - h) / 2;
        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
            .apply(menu.hasHearthFlame() ? FRONT_LIT : FRONT);
        // 按精灵在图集里的像素位置只切下面 11/16 那一截来画（高清资源包的 32、64 像素贴图也按比例切）。
        // 不用 blit(..., sprite, 四个小数) ——那是染色的重载，不是 UV；也不用裁剪框——这里坐标已平移到窗口左上角。
        int sw = sprite.getWidth(), sh = sprite.getHeight();
        int atlasW = Math.round(sw / (sprite.getU1() - sprite.getU0()));
        int atlasH = Math.round(sh / (sprite.getV1() - sprite.getV0()));
        int skip = sh * (16 - FRONT_ROWS) / 16;
        c.blit(InventoryMenu.BLOCK_ATLAS, x, y, w, h, sprite.getU0() * atlasW, sprite.getV0() * atlasH + skip, sw, sh - skip, atlasW, atlasH);
        c.fill(x - 1, y - 1, x + w + 1, y, RIM_LINE);
        c.fill(x - 1, y + h, x + w + 1, y + h + 1, RIM_LINE);
        c.fill(x - 1, y, x, y + h, RIM_LINE);
        c.fill(x + w, y, x + w + 1, y + h, RIM_LINE);
    }

    /** 原版熔炉式火焰：燃料越少，从上往下熄掉越多。 */
    private static void drawFlameGauge(LegacyGui c, int x, int y, float ratio) {
        int lit = Math.round(14 * ratio);
        for (int ry = 0; ry < 14; ry++) {
            String row = FLAME[ry];
            for (int rx = 0; rx < 14; rx++) {
                char ch = row.charAt(rx);
                if (ch == ' ') {
                    continue;
                }
                boolean on = ry >= 14 - lit;
                c.fill(x + rx, y + ry, x + rx + 1, y + ry + 1,
                    on ? (ch == 'o' ? 0xFFFBE08A : 0xFFE2582B) : 0xFF24160A);
            }
        }
    }

    @Override
    protected void renderLabels(com.mojang.blaze3d.vertex.PoseStack pose, int mouseX, int mouseY) {
        LegacyGui context = new LegacyGui(pose);
        context.drawString(this.font, this.title, 12, 7, TITLE, true);
        context.fill(12, 17, W - 12, 18, BRASS_DARK);

        context.drawString(this.font, new net.minecraft.network.chat.TranslatableComponent(HotPotBlockEntity.key("screen.inventory")),
            INV_X, INV_Y - 11, LABEL, true);
    }

    /** 原版 AbstractContainerScreen.render 不画悬停提示，要子类自己调（漏了这步，格子里的东西指上去看不到名字和属性；2026-10-23 用户报，补充）。 */
    @Override
    public void render(com.mojang.blaze3d.vertex.PoseStack pose, int mouseX, int mouseY, float delta) {
        LegacyGui context = new LegacyGui(pose);
        updateFireButton();
        renderBackground(pose);
        super.render(context.pose(), mouseX, mouseY, delta);
        if (fireButton.isHovered()) fireButton.renderToolTip(pose, mouseX, mouseY);
        renderTooltip(context.pose(), mouseX, mouseY);
    }

    /** 空燃料槽上悬停：说明能放什么（原先常驻的提示行挪到这里，给背包标签腾位置）。 */
    @Override
    protected void renderTooltip(com.mojang.blaze3d.vertex.PoseStack pose, int mouseX, int mouseY) {
        LegacyGui context = new LegacyGui(pose);
        Slot focused = this.hoveredSlot;
        if (focused == null || focused.index != 0 || !minecraft.player.inventory.getCarried().isEmpty()) {
            super.renderTooltip(context.pose(), mouseX, mouseY);
            return;
        }
        // mryt233 改：燃料悬停向面板左边展开，避免从燃料槽向右盖住火闸。
        int tipX = leftPos - 8;
        int wrap = BTN_X - 12;
        if (focused.hasItem()) {
            super.renderTooltip(context.pose(), tipX, mouseY);
            return;
        }
        List<FormattedCharSequence> lines = new ArrayList<>();
        lines.add(new net.minecraft.network.chat.TranslatableComponent(HotPotBlockEntity.key("screen.stove.fuel")).withStyle(ChatFormatting.GOLD).getVisualOrderText());
        lines.addAll(this.font.split(
            new net.minecraft.network.chat.TranslatableComponent(HotPotBlockEntity.key("screen.stove.hint")).withStyle(ChatFormatting.GRAY), wrap));
        if (!menu.manualOff() && !menu.hasBurningFuel() && !menu.hasFuelInSlot()) {
            lines.addAll(this.font.split(
                new net.minecraft.network.chat.TranslatableComponent(HotPotBlockEntity.key("screen.stove.waiting")).withStyle(ChatFormatting.DARK_GRAY), wrap));
        }
        context.renderTooltip(this.font, lines, tipX, mouseY);
    }
}
