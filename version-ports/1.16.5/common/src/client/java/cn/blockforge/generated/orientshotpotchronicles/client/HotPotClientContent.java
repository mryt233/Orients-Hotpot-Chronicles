// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client;

// mryt233 改（2026-11-11）：限定类名改用 import，逻辑不变。

import cn.blockforge.generated.orientshotpotchronicles.hotpot.*;
import cn.blockforge.generated.orientshotpotchronicles.network.MinigameSyncPayload;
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
    private HotPotClientContent() { }
    public static void install() {
        // mryt233 改（2026-11-11）：旧无世界入口的客户端回退，不持有世界。
        HotPotRecipes.clientLevel(() -> Minecraft.getInstance().level);
        ClientContent client = ClientContent.get();
        ClientNetwork.install(payload -> Framework.platform().network().sendToServer(payload));
        ChopsticksAimClient.install();
        GuideBookItem.clientOpen = () -> Minecraft.getInstance().setScreen(new GuideBookScreen());
        SauceStationBlock.openOverview = (pos, title) -> Minecraft.getInstance().setScreen(new SauceOverviewScreen(pos, title));
        HotPotTableBlockEntity.clientRefresh = client::refreshBlockModel;
        PrepRackBlockEntity.clientRefresh = client::refreshBlockModel;
        MinigameSyncPayload.clientReceiver = HotPotMinigameClient::acceptServerJson;
        // mryt233 改（2026-11-19）：独立状态快照，不依赖客户端此刻是否还显示锅。
        cn.blockforge.generated.orientshotpotchronicles.network.PotBreakEffectPayload.clientReceiver = BlockPartParticles::potBroken;
        client.wrappedModels(new TableModelRule());
        client.wrappedModels(new StoveModelRule());
        client.onDisconnect(() -> {
            Config.clearClient();
            RackRules.clearClient(); // mryt233 改：不把上一连接的货架快照带进新世界。
            HotPotMinigameClient.onDisconnect();
        });
        client.keyMappings(HotPotKeybinds.all());
        client.clientTick(HotPotMinigameClient::onClientTick);
        client.clientTick(IrisShaderCompat::onClientTick);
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
        client.blockEntityRenderer(HotPotContent.BENCH_BE, BenchLegsRenderer::new);
        client.blockEntityRenderer(HotPotContent.STONE_MILL_BE, StoneMillRenderer::new);
        client.blockEntityRenderer(HotPotContent.WOODEN_VAT_BE, WoodenVatRenderer::new);
        client.blockEntityRenderer(HotPotContent.PREP_RACK_BE, PrepRackRenderer::new);
        client.entityRenderer(HotPotContent.SEAT, SeatRenderer::new);
        client.armorModels((entity, stack, slot, original) -> slot == EquipmentSlot.CHEST ? ApronModel.get() : null, HotPotContent.CLOTH_APRONS.toArray(new Item[0]));
        client.tooltip((stack, context, flag, lines) -> ClientTooltips.append(stack, lines));
        client.cutout(HotPotContent.SAUCE_STATIONS.toArray(new Block[0]));
        // mryt233 改：开放式和旧柜式共享补货菜单、方块实体渲染器与透明图层。
        client.cutout(HotPotContent.OPEN_SAUCE_STATIONS.toArray(new Block[0]));
        client.cutout(HotPotContent.CUTOUT_BLOCKS.toArray(new Block[0]));
        client.screens((screen, add) -> {
            if (!(screen instanceof CreativeModeInventoryScreen)) return null;
            cn.blockforge.generated.orientshotpotchronicles.client.CreativeSubTabs.Hooks hooks = CreativeSubTabs.init(((CreativeModeInventoryScreen) screen), ((CreativeModeInventoryScreen) screen).width, ((CreativeModeInventoryScreen) screen).height, add);
            return new ClientContent.ScreenHooks(hooks.beforeRender(), hooks.scroll()::allow);
        });
        client.blockOutline(PartOutlineDrawing::render);
        SharedClientSetup.registerItems();
    }
}
