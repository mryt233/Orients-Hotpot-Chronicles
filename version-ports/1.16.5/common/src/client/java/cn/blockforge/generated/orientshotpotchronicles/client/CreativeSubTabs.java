// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client;

// mryt233 改（2026-11-11）：限定类名改用 import，逻辑不变。
import cn.blockforge.generated.orientshotpotchronicles.hotpot.ChopstickRestBlock;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.Config;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.ConfigurableFood;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.CupBlock;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.DippingSauceItem;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.DrinkBlock;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStationBlock;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.TableItem;
import java.util.function.Consumer;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.BenchBlock;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotBlock;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotContent;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotTableBlock;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.PrepRackBlock;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.StoveBlock;
import cn.blockforge.generated.orientshotpotchronicles.mixin.CreativeInventoryScreenAccessor;
import cn.blockforge.orient.framework.client.LegacyGui;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import com.mojang.math.Vector3f;

import java.util.ArrayList;
import java.util.List;

/**
 * 创造模式「之晗的火锅物语」分类页左边的一列子类标签：全部 / 厨具 / 餐具 / 桌子 / 凳子（r86 用户要求，不再细分）/ 食物（r98）。
 * r98：一次显示 5 个，上下各一个翻页按钮，鼠标在这一列上滚轮也能翻（用户要求）。
 * r88 美化（用户要求）：用原版分类页标签的贴图横过来贴在物品栏左边，标签上画图标、鼠标停上去显示名字；
 * 位置按物品栏背景算，换界面尺寸、窗口大小都贴着物品栏。选中某一类时右边只显示这一类（过滤在 CreativeInventoryScreenMixin）。
 * 作者：mryt233 */
public final class CreativeSubTabs {
    public enum Sub {
        // 桌子和凳子合成一类「桌凳」（2026-10-26 用户要求，调整）
        ALL("all"), COOKWARE("cookware"), TABLEWARE("tableware"), FURNITURE("furniture"), FOOD("food");

        final String key;

        Sub(String key) {
            this.key = key;
        }
    }

    /** 当前选中的子类（关掉物品栏也记着，下次打开还是这一类）。 */
    public static Sub current = Sub.ALL;

    /** 这一列往下翻了几个（同样关掉物品栏也记着）。 */
    public static int offset = 0;
    /** 一次显示几个标签：5 个正好是物品栏背景的高度。 */
    private static final int VISIBLE = 5;
    /** 翻页按钮大小。 */
    private static final int ARROW_W = 28;
    private static final int ARROW_H = 14;

    /** 原版顶上分类标签的贴图（26 × 32，开口朝下），转 90° 后变成 32 × 26、开口朝右贴在物品栏左边。 */
    private static final ResourceLocation TAB_UNSELECTED = new ResourceLocation("container/creative_inventory/tab_top_unselected_2");
    private static final ResourceLocation TAB_SELECTED = new ResourceLocation("container/creative_inventory/tab_top_selected_2");
    private static final int TAB_W = 32;
    private static final int TAB_H = 26;
    /** 原版标签之间的间距（顶上那排是 27）。 */
    private static final int STEP = 27;
    /** 选中的标签往物品栏里压几像素，盖住物品栏左边框，看起来和物品栏连成一体（同原版选中标签）。 */
    private static final int SELECTED_OVERLAP = 3;
    /** 原版创造物品栏背景的大小（195 × 136）。 */
    private static final int BG_W = 195;
    private static final int BG_H = 136;

    private CreativeSubTabs() {
    }

    public static Sub categoryOf(ItemStack stack) {
        // mryt233 改（4H）：餐具与桌面容器/饮品判断收敛到 TableItem / TableBlock 接口，分类结果与原逻辑不变。
        // mryt233 改：整桶豆浆有饮用营养，但仍不进入食物或餐具子栏。
        if (stack.getItem() instanceof cn.blockforge.generated.orientshotpotchronicles.hotpot.SoymilkBucketItem) return Sub.ALL;
        final Object[] orient$subject1 = new Object[1];
if ((orient$subject1[0] = stack.getItem()) instanceof TableItem
            && (((TableItem) orient$subject1[0]).tableBlock(stack) instanceof ChopstickRestBlock
                || ((TableItem) orient$subject1[0]).tableBlock(stack) instanceof CupBlock
                || !((TableItem) orient$subject1[0]).keepsSelf(stack))) {
            return Sub.TABLEWARE;   // 玻璃杯（空的、装满的）算餐具（2026-10-26 用户报有的没分类，新增）
        }
        if (cn.blockforge.orient.framework.compat.LegacyGame.is(stack, HotPotContent.KITCHEN_KNIFE) || cn.blockforge.orient.framework.compat.LegacyGame.is(stack, HotPotContent.CUTTING_BOARD_ITEM)
            || cn.blockforge.orient.framework.compat.LegacyGame.is(stack, HotPotContent.ROLLING_PIN) || cn.blockforge.orient.framework.compat.LegacyGame.is(stack, HotPotContent.HOTPOT_GUIDE)
            || cn.blockforge.orient.framework.compat.LegacyGame.is(stack, HotPotContent.STONE_MILL_ITEM) || cn.blockforge.orient.framework.compat.LegacyGame.is(stack, HotPotContent.WOODEN_VAT_ITEM)
            || cn.blockforge.orient.framework.compat.LegacyGame.is(stack, HotPotContent.WOODEN_PRESS_LID)) {
            return Sub.COOKWARE;   // 菜刀、砧板算厨具（2026-10-23）；火锅指南（菜刀合成）也放这里（2026-10-26）
        }
        if (cn.blockforge.orient.framework.compat.LegacyGame.is(stack, HotPotContent.TOMATO_HOTPOT_BASE) || cn.blockforge.orient.framework.compat.LegacyGame.is(stack, HotPotContent.THREE_FRESH_HOTPOT_BASE)
            || cn.blockforge.orient.framework.compat.LegacyGame.is(stack, HotPotContent.TOMATO_SOUP_BUCKET) || cn.blockforge.orient.framework.compat.LegacyGame.is(stack, HotPotContent.THREE_FRESH_SOUP_BUCKET)) {
            return Sub.FOOD;   // 锅底料、汤底桶不能直接吃，下面按「能吃」认不出来（2026-10-26）
        }
        final Object[] orient$subject2 = new Object[1];
if (cn.blockforge.orient.framework.compat.LegacyGame.is(stack, HotPotContent.RAW_TRIPE) || cn.blockforge.orient.framework.compat.LegacyGame.is(stack, HotPotContent.COOKED_TRIPE)
            || cn.blockforge.orient.framework.compat.LegacyGame.is(stack, HotPotContent.MINCED_PORK)
            || ((orient$subject2[0] = stack.getItem()) instanceof TableItem && ((TableItem) orient$subject2[0]).tableBlock(stack) instanceof DrinkBlock)
            || stack.getItem() instanceof DippingSauceItem
            || ((!(stack.getItem() instanceof BlockItem) || stack.getItem() instanceof ConfigurableFood)
                && stack.getItem().isEdible())) {
            return Sub.FOOD;
        }
        final Object[] orient$subject3 = new Object[1];
if ((orient$subject3[0] = stack.getItem()) instanceof BlockItem) {
            if (((BlockItem) orient$subject3[0]).getBlock() instanceof StoveBlock || ((BlockItem) orient$subject3[0]).getBlock() instanceof HotPotBlock
                || ((BlockItem) orient$subject3[0]).getBlock() instanceof SauceStationBlock) {   // 蘸料台算厨具（r103）
                return Sub.COOKWARE;
            }
            if (((BlockItem) orient$subject3[0]).getBlock() instanceof HotPotTableBlock
                || ((BlockItem) orient$subject3[0]).getBlock() instanceof BenchBlock
                || ((BlockItem) orient$subject3[0]).getBlock() instanceof PrepRackBlock) {
                return Sub.FURNITURE;
            }
        }
        return Sub.ALL;
    }

    /** 精简界面折叠开关：保留全部永久注册物品不断档，同时向子类页签与提示暴露当前模式。 */
    public static boolean simpleUiActive() {
        return Config.simpleUiCollapse();
    }

    public static void filter(List<ItemStack> items) {
        if (current != Sub.ALL) {
            items.removeIf(stack -> categoryOf(stack) != current);
        }
    }

    public static boolean ourTabSelected() {
        return HotPotContent.ITEM_GROUP != null && CreativeInventoryScreenAccessor.getSelectedTab() == HotPotContent.ITEM_GROUP.getId();
    }

    /** 每个子类标签上的图标。全部 = 分类页图标（煮着红汤的铁锅），厨具 = 菜刀。 */
    private static ItemStack iconOf(Sub sub) {
        switch (sub) {
            case ALL : return  HotPotContent.ITEM_GROUP.getIconItem();
            case COOKWARE : return  new ItemStack(HotPotContent.KITCHEN_KNIFE);   // 菜刀（2026-10-25 用户要求；r91 起是空铁锅，再之前是灶台）
            case TABLEWARE : return  new ItemStack(HotPotContent.CHOPSTICKS);
            case FURNITURE : return  new ItemStack(HotPotContent.TALL_HOTPOT_TABLE_ITEM);
            case FOOD : return  new ItemStack(HotPotContent.RAW_TRIPE);   // 生毛肚（r98 用户要求）
        default: throw new IllegalStateException("Unhandled value");
}
    }

    /** 一个横过来的分类标签。 */
    private static final class SubTab extends AbstractWidget {
        private final Sub sub;
        private final int baseX;
        private final ItemStack icon;
        private final Runnable onSelect;
        private Component tooltip;
        void setTooltip(Component tip) { tooltip = tip; }

        SubTab(Sub sub, int x, int y, Runnable onSelect) {
            super(x, y, TAB_W, TAB_H, new net.minecraft.network.chat.TranslatableComponent("itemGroup.orients_hotpot_chronicles.sub." + sub.key));
            this.sub = sub;
            this.baseX = x;
            this.icon = iconOf(sub);
            this.onSelect = onSelect;
            setTooltip(getMessage());
        }

        @Override
        public void renderButton(com.mojang.blaze3d.vertex.PoseStack pose, int mouseX, int mouseY, float delta) {
            LegacyGui context = new LegacyGui(pose);
            boolean selected = current == sub;
            x = selected ? baseX + SELECTED_OVERLAP : baseX;
            // 贴图 26 × 32 绕左上角转 -90°：贴图的底边（开口）转到右边，正好对着物品栏
            context.pose().pushPose();
            context.pose().translate(x, y + TAB_H, 0);
            context.pose().mulPose(Vector3f.ZP.rotationDegrees(-90F));
            context.blit(new ResourceLocation("textures/gui/container/creative_inventory/tabs.png"), 0, 0, TAB_H, selected ? TAB_W : 0, TAB_H, TAB_W);
            context.pose().popPose();
            context.renderItem(icon, x + 9, y + 5);
            if (tooltip != null && isHovered()) context.renderTooltip(net.minecraft.client.Minecraft.getInstance().font, tooltip, mouseX, mouseY);
        }

        @Override
        public void onClick(double mouseX, double mouseY) {
            onSelect.run();
        }

    }

    @FunctionalInterface
    public interface ScrollHandler {
        boolean allow(double mouseX, double mouseY, double vertical);
    }

    /** 两平台将自己的屏幕事件接入同一份状态。作者：mryt233 */
    public static final class Hooks {
        private final java.lang.Runnable beforeRender;
        private final cn.blockforge.generated.orientshotpotchronicles.client.CreativeSubTabs.ScrollHandler scroll;
        public Hooks(java.lang.Runnable beforeRender, cn.blockforge.generated.orientshotpotchronicles.client.CreativeSubTabs.ScrollHandler scroll) {
            this.beforeRender = beforeRender;
            this.scroll = scroll;
        }
        public java.lang.Runnable beforeRender() { return beforeRender; }
        public cn.blockforge.generated.orientshotpotchronicles.client.CreativeSubTabs.ScrollHandler scroll() { return scroll; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            Hooks value = (Hooks) other;
            return true && java.util.Objects.equals(beforeRender, value.beforeRender) && java.util.Objects.equals(scroll, value.scroll);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(beforeRender);
            hash = 31 * hash + java.util.Objects.hashCode(scroll);
            return hash;
        }
        @Override public String toString() { return "Hooks[" + "beforeRender=" + beforeRender + ", scroll=" + scroll + "]"; }
}

    public static Hooks init(CreativeModeInventoryScreen creative, int width, int height,
                             Consumer<AbstractWidget> addWidget) {
            // 物品栏背景左上角（原版 HandledScreen 也是这样居中算的），标签开口贴着它的左边
            int left = (width - BG_W) / 2;
            int top = (height - BG_H) / 2;
            List<SubTab> tabs = new ArrayList<>();
            for (Sub sub : Sub.values()) {
                SubTab tab = new SubTab(sub, left - TAB_W, top, () -> {
                    current = sub;
                    // 重新选一次本分类页，让物品列表按新的子类刷新
                    ((CreativeInventoryScreenAccessor) creative).invokeSetSelectedTab(HotPotContent.ITEM_GROUP);
                });
                tabs.add(tab);
                addWidget.accept(tab);
            }
            int maxOffset = Math.max(0, tabs.size() - VISIBLE);
            offset = Math.min(Math.max(offset, 0), maxOffset);
            // 翻页按钮：原版按钮样式，上面那个贴着第一个标签的上沿，下面那个贴着最后一个可见标签的下沿
            Button up = LegacyWidgets.builder(new net.minecraft.network.chat.TextComponent("▲"), b -> offset = Math.max(0, offset - 1))
                .bounds(left - TAB_W + 2, top - ARROW_H - 1, ARROW_W, ARROW_H)
                .tooltip(new net.minecraft.network.chat.TranslatableComponent("itemGroup.orients_hotpot_chronicles.sub.up")).build();
            Button down = LegacyWidgets.builder(new net.minecraft.network.chat.TextComponent("▼"), b -> offset = Math.min(maxOffset, offset + 1))
                .bounds(left - TAB_W + 2, top + VISIBLE * STEP + 1, ARROW_W, ARROW_H)
                .tooltip(new net.minecraft.network.chat.TranslatableComponent("itemGroup.orients_hotpot_chronicles.sub.down")).build();
            addWidget.accept(up);
            addWidget.accept(down);
            // 鼠标在这一列（含两个按钮）上滚轮：往上滚往前翻，往下滚往后翻；别处的滚轮照原版翻物品
            ScrollHandler scroll = (mouseX, mouseY, vertical) -> {
                if (!ourTabSelected() || vertical == 0
                    || mouseX < left - TAB_W || mouseX >= left
                    || mouseY < top - ARROW_H - 1 || mouseY >= top + VISIBLE * STEP + 1 + ARROW_H) {
                    return true;
                }
                offset = Math.min(Math.max(offset + (vertical > 0 ? -1 : 1), 0), maxOffset);
                return false;
            };
            // 只在选中本模组分类页时显示；每帧按翻到的位置摆标签，并避让左侧其他模组按钮（如 Axiom）
            // mryt233 改（2026-11-15）：固定同在 leftPos-32 时，先入队的左侧按钮（如 Axiom 调色盘）会拦走子页签点击；
            // 选中本页签时把重合物移至子页签外侧（left-TAB_W-4-width），切回其他页签时原位还原，零破坏共存。
            List<AbstractWidget> own = new ArrayList<>(tabs);
            own.add(up);
            own.add(down);
            java.util.Map<AbstractWidget, Integer> displacedOriginals = new java.util.IdentityHashMap<>();
            Runnable render = () -> {
                boolean show = ourTabSelected();
                for (SubTab t : tabs) {
                    int row = t.sub.ordinal() - offset;
                    t.visible = show && row >= 0 && row < VISIBLE;
                    t.y = top + row * STEP;
                    if (t.sub == Sub.ALL) {
                        Component baseMsg = t.getMessage();
                        t.setTooltip(simpleUiActive()
                            ? baseMsg.copy().append(" (").append(new net.minecraft.network.chat.TranslatableComponent("text.orients_hotpot_chronicles.config.mode.simple")).append(")")
                            : baseMsg);
                    }
                }
                up.visible = show && maxOffset > 0;
                down.visible = show && maxOffset > 0;
                up.active = offset > 0;
                down.active = offset < maxOffset;
                relocateLeftConflicts(creative, own, displacedOriginals, show,
                    left - TAB_W, left, top - ARROW_H - 2, top + VISIBLE * STEP + ARROW_H + 2);
            };
        render.run();
        return new Hooks(render, scroll);
    }

    private static void relocateLeftConflicts(CreativeModeInventoryScreen creative,
                                              List<AbstractWidget> own,
                                              java.util.Map<AbstractWidget, Integer> displacedOriginals,
                                              boolean show,
                                              int stripLeft, int stripRight, int stripTop, int stripBottom) {
        if (!show) {
            if (!displacedOriginals.isEmpty()) {
                for (java.util.Map.Entry<net.minecraft.client.gui.components.AbstractWidget, java.lang.Integer> entry : displacedOriginals.entrySet()) {
                    entry.getKey().x = entry.getValue();
                }
                displacedOriginals.clear();
            }
            return;
        }
        java.util.Iterator<java.util.Map.Entry<net.minecraft.client.gui.components.AbstractWidget, java.lang.Integer>> it = displacedOriginals.entrySet().iterator();
        while (it.hasNext()) {
            java.util.Map.Entry<net.minecraft.client.gui.components.AbstractWidget, java.lang.Integer> entry = it.next();
            AbstractWidget w = entry.getKey();
            if (!w.visible) {
                w.x = entry.getValue();
                it.remove();
            }
        }
        for (net.minecraft.client.gui.components.events.GuiEventListener child : creative.children()) {
            if (!(child instanceof AbstractWidget) || !((AbstractWidget) child).visible || own.contains(((AbstractWidget) child))) {
                continue;
            }
            int origX = displacedOriginals.getOrDefault(((AbstractWidget) child), ((AbstractWidget) child).x);
            boolean overlapsX = origX < stripRight && origX + ((AbstractWidget) child).getWidth() > stripLeft - 2;
            boolean overlapsY = ((AbstractWidget) child).y < stripBottom && ((AbstractWidget) child).y + ((AbstractWidget) child).getHeight() > stripTop;
            if (overlapsX && overlapsY) {
                displacedOriginals.putIfAbsent(((AbstractWidget) child), origX);
                ((AbstractWidget) child).x = Math.max(2, stripLeft - 4 - ((AbstractWidget) child).getWidth());
            } else if (displacedOriginals.containsKey(((AbstractWidget) child))) {
                ((AbstractWidget) child).x = displacedOriginals.remove(((AbstractWidget) child));
            }
        }
    }
}
