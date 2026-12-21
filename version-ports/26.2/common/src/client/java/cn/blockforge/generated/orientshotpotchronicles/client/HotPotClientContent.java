// mryt233 改：0.4.2-beta 适配 26.2。
// mryt233 改：26.2 移植同步。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client;

// mryt233 改（2026-11-11）：限定类名改用 import，逻辑不变。
import net.minecraft.client.renderer.entity.NoopRenderer;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.*;
import cn.blockforge.generated.orientshotpotchronicles.network.MinigameSyncPayload;
import cn.blockforge.generated.orientshotpotchronicles.network.PotBreakEffectPayload;
import cn.blockforge.orient.framework.client.ClientContent;
import cn.blockforge.orient.framework.client.ClientNetwork;
import cn.blockforge.orient.framework.client.PartOutlineDrawing;
import cn.blockforge.orient.framework.loader.Framework;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/** 仅客户端源码使用 ClientContent；所有火锅客户端内容在此登记一次。 */
public final class HotPotClientContent {
    // mryt233 改：可选查看器可先于自定义配方同步启动；不装查看器时不会解析任何外部类。
    private static java.util.function.BooleanSupplier initialViewerRegistration;

    public static void deferInitialViewerRegistration(java.util.function.BooleanSupplier action) {
        initialViewerRegistration = action;
    }

    private static void finishInitialViewerRegistration() {
        var task = initialViewerRegistration;
        if (task != null && task.getAsBoolean() && initialViewerRegistration == task) {
            initialViewerRegistration = null;
        }
    }

    private HotPotClientContent() { }
    public static void install() {
        // mryt233 改（2026-11-11）：旧无世界入口的客户端回退，不持有世界。
        HotPotRecipes.clientLevel(() -> Minecraft.getInstance().level);
        ClientContent client = ClientContent.get();
        ClientNetwork.install(payload -> Framework.platform().network().sendToServer(payload));
        ChopsticksAimClient.install();
        GuideBookItem.clientOpen = () -> Minecraft.getInstance().gui.setScreen(new GuideBookScreen());
        SauceStationBlock.openOverview = (pos, title) -> Minecraft.getInstance().gui.setScreen(new SauceOverviewScreen(pos, title));
        HotPotTableBlockEntity.clientRefresh = client::refreshBlockModel;
        PrepRackBlockEntity.clientRefresh = client::refreshBlockModel;
        MinigameSyncPayload.clientReceiver = HotPotMinigameClient::acceptServerJson;
        client.wrappedModels(new TableModelRule());
        client.wrappedModels(new StoveModelRule());
        client.onDisconnect(() -> {
            deferInitialViewerRegistration(null);
            Config.clearClient();
            RackRules.clearClient(); // mryt233 改：断线不保留远端的架体快照。
            HotPotMinigameClient.onDisconnect();
        });
        client.keyMappings(HotPotKeybinds.all());
        // mryt233 改：拆锅前的状态快照只用于渲染。
        PotBreakEffectPayload.clientReceiver = BlockPartParticles::potBroken;
        client.clientTick(HotPotMinigameClient::onClientTick);
        client.clientTick(IrisShaderCompat::onClientTick);
        client.clientTick(HotPotClientContent::finishInitialViewerRegistration);
        client.hudRender(HotPotMinigameClient::renderHud);
        client.menu(HotPotContent.HOT_POT_SCREEN, HotPotScreen::new);
        client.menu(HotPotContent.STOVE_SCREEN, StoveScreen::new);
        client.menu(HotPotContent.SAUCE_STATION_SCREEN, SauceStationScreen::new);
        client.menu(HotPotContent.SAUCE_STORAGE_SCREEN, SauceStorageScreen::new); // mryt233 改
        client.blockEntityRenderer(HotPotContent.HOT_POT_BE, HotPotBlockEntityRenderer::new);
        client.blockEntityRenderer(HotPotContent.STOVE_BE, HotPotBlockEntityRenderer::new);
        client.blockEntityRenderer(HotPotContent.SAUCE_STATION_BE, SauceStationRenderer::new);
        client.blockEntityRenderer(HotPotContent.CUTTING_BOARD_BE, CuttingBoardRenderer::new);
        client.blockEntityRenderer(HotPotContent.PLATE_HOLDER_BE, PlateHolderRenderer::new);
        // mryt233 改（26.x）：条凳斜腿已烘焙进方块模型，不再注册 BenchLegsRenderer。
        client.blockEntityRenderer(HotPotContent.STONE_MILL_BE, StoneMillRenderer::new);
        client.blockEntityRenderer(HotPotContent.WOODEN_VAT_BE, WoodenVatRenderer::new);
        client.blockEntityRenderer(HotPotContent.PREP_RACK_BE, PrepRackRenderer::new);
        client.entityRenderer(HotPotContent.SEAT, NoopRenderer::new);
        client.armorModels((stack, slot, original) -> slot == EquipmentSlot.CHEST ? ApronModel.get() : null, HotPotContent.CLOTH_APRONS.toArray(Item[]::new));
        client.tooltip((stack, context, flag, lines) -> ClientTooltips.append(stack, lines));
        client.cutout(HotPotContent.SAUCE_STATIONS.toArray(Block[]::new));
        // mryt233 改：开放式和旧柜式共享补货菜单、方块实体渲染器与透明图层。
        client.cutout(HotPotContent.OPEN_SAUCE_STATIONS.toArray(Block[]::new));
        client.cutout(HotPotContent.CUTOUT_BLOCKS.toArray(Block[]::new));
        client.screens((screen, add) -> {
            if (!(screen instanceof CreativeModeInventoryScreen creative)) return null;
            var hooks = CreativeSubTabs.init(creative, creative.width, creative.height, add);
            return new ClientContent.ScreenHooks(hooks.beforeRender(), hooks.scroll()::allow);
        });
        client.blockOutline(PartOutlineDrawing::extract);
        SharedClientSetup.registerItems();
    }
}
