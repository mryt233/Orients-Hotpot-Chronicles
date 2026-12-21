// 作者：mryt233
package cn.blockforge.orient.framework.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/** 客户端能力入口；仅 client 层引用此类，可在 ContentModule.client(hooks) 内取得。 */
public interface ClientContent {
    static ClientContent get() {
        ClientContent instance = Installed.instance;
        if (instance == null) throw new IllegalStateException("client content platform not installed");
        return instance;
    }

    static void install(ClientContent implementation) {
        Objects.requireNonNull(implementation);
        synchronized (Installed.class) {
            if (Installed.instance != null && Installed.instance != implementation) {
                throw new IllegalStateException("client content platform already installed");
            }
            Installed.instance = implementation;
        }
    }

    @FunctionalInterface
    interface ScreenFactory<M extends AbstractContainerMenu, S extends Screen & MenuAccess<M>> {
        S create(M menu, Inventory inventory, Component title);
    }

    /** 1.20.1 没有 Item.TooltipContext，保留统一四参签名（Fabric 传 null，Forge 传 player）。 */
    @FunctionalInterface
    interface Tooltip {
        void append(ItemStack stack, Object context, TooltipFlag flag, List<Component> lines);
    }

    @FunctionalInterface
    interface ArmorModel {
        HumanoidModel<?> model(LivingEntity entity, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original);
    }

    <M extends AbstractContainerMenu, S extends Screen & MenuAccess<M>> void menu(MenuType<M> type, ScreenFactory<M, S> factory);

    @FunctionalInterface
    interface BlockRendererFactory<T extends BlockEntity> {
        net.minecraft.client.renderer.blockentity.BlockEntityRenderer<T> create(net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher dispatcher);
    }

    @FunctionalInterface
    interface EntityRendererFactory<T extends Entity> {
        net.minecraft.client.renderer.entity.EntityRenderer<? super T> create(net.minecraft.client.renderer.entity.EntityRenderDispatcher dispatcher);
    }

    <T extends BlockEntity> void blockEntityRenderer(BlockEntityType<T> type, BlockRendererFactory<T> factory);

    <T extends Entity> void entityRenderer(EntityType<T> type, EntityRendererFactory<T> factory);

    void tooltip(Tooltip callback);

    /** 模型使用物品原有 ArmorMaterial 的贴图层；平台负责复制原版姿势与槽位可见性。 */
    void armorModels(ArmorModel factory, Item... items);

    void onDisconnect(Runnable callback);

    // mryt233 改（2026-11-10）：客户端公共接线所需的窄事件能力，旧平台保留二进制兼容。
    default void cutout(Block... blocks) {
        throw new UnsupportedOperationException("cutout requires Runtime 0.1.6");
    }

    @FunctionalInterface
    interface Scroll { boolean allow(double x, double y, double delta); }

    final class ScreenHooks {
        private final java.lang.Runnable beforeRender;
        private final cn.blockforge.orient.framework.client.ClientContent.Scroll scroll;
        public ScreenHooks(java.lang.Runnable beforeRender, cn.blockforge.orient.framework.client.ClientContent.Scroll scroll) {
            this.beforeRender = beforeRender;
            this.scroll = scroll;
        }
        public java.lang.Runnable beforeRender() { return beforeRender; }
        public cn.blockforge.orient.framework.client.ClientContent.Scroll scroll() { return scroll; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            ScreenHooks value = (ScreenHooks) other;
            return true && java.util.Objects.equals(beforeRender, value.beforeRender) && java.util.Objects.equals(scroll, value.scroll);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(beforeRender);
            hash = 31 * hash + java.util.Objects.hashCode(scroll);
            return hash;
        }
        @Override public String toString() { return "ScreenHooks[" + "beforeRender=" + beforeRender + ", scroll=" + scroll + "]"; }
 }

    @FunctionalInterface
    interface ScreenInit {
        ScreenHooks init(Screen screen, Consumer<AbstractWidget> add);
    }

    default void screens(ScreenInit initializer) {
        throw new UnsupportedOperationException("screen events require Runtime 0.1.6");
    }

    @FunctionalInterface
    interface BlockOutline {
        boolean render(BlockState state, BlockPos pos,
                       double cameraX, double cameraY, double cameraZ,
                       PoseStack pose, VertexConsumer vertices);
    }

    default void blockOutline(BlockOutline callback) {
        throw new UnsupportedOperationException("block outline requires Runtime 0.1.6");
    }
    /** mryt233 改（2026-11-16）：登记可换材质的跨端烘焙方块 / 物品模型包装规则。 */
    default void wrappedModels(SwappableModelRule rule) {
        throw new UnsupportedOperationException("wrappedModels requires Runtime 0.2.1");
    }
    /** mryt233 改（2026-11-16）：在客户端材质更新后请求区块重建与模型数据刷新。 */
    default void refreshBlockModel(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos) {
        throw new UnsupportedOperationException("refreshBlockModel requires Runtime 0.2.1");
    }
    /** mryt233 改（2026-11-16）：客户端刻末回调。 */
    default void clientTick(Runnable callback) {
        throw new UnsupportedOperationException("clientTick requires Runtime 0.2.1");
    }
    @FunctionalInterface
    interface HudRender {
        void render(cn.blockforge.orient.framework.client.LegacyGui graphics, float partialTick);
    }
    /** mryt233 改（2026-11-16）：客户端 HUD 覆层绘制回调。 */
    default void hudRender(HudRender callback) {
        throw new UnsupportedOperationException("hudRender requires Runtime 0.2.1");
    }
    /** mryt233 改（2026-11-16）：登记可改键快捷键绑定。 */
    default void keyMappings(net.minecraft.client.KeyMapping... mappings) {
        throw new UnsupportedOperationException("keyMappings requires Runtime 0.2.1");
    }

    final class Installed {
        private static volatile ClientContent instance;
        private Installed() { }
    }
}
