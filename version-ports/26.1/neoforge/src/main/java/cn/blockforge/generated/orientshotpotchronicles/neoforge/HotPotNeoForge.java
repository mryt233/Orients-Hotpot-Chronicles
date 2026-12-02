// 作者：mryt233；mryt233 改（2026-11-10）
package cn.blockforge.generated.orientshotpotchronicles.neoforge;

import cn.blockforge.generated.orientshotpotchronicles.HotpotContentModule;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPot;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotTracks;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.PrepRackBlock;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.WildCropConfigFilter;
import net.minecraft.core.registries.Registries;
import cn.blockforge.orient.framework.loader.ClientHooks;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.EventPriority;
import net.minecraft.world.InteractionResult;
import net.minecraft.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.CuttingBoardBlock;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotBreaking;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import cn.blockforge.generated.orientshotpotchronicles.compat.modules.KaleidoscopeTavernCompat;
import net.neoforged.neoforge.registries.RegisterEvent;

/** NeoForge 保留注册表解冻窗口及原生资源重载事件。 */
@Mod(HotPot.MOD_ID)
public class HotPotNeoForge {
    private static boolean contentRegistered;

    public HotPotNeoForge(IEventBus modBus, ModContainer container) {
        NeoForgePlatform.install(modBus);
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.OnDatapackSyncEvent.class,
            afterReload(players -> cn.blockforge.generated.orientshotpotchronicles.network.HotPotNetwork.broadcast(players.getServer())));
        // 第一次 RegisterEvent 在解冻之后，物品与方块构造需要这个原生窗口。
        modBus.addListener((RegisterEvent event) -> {
            if (contentRegistered) return;
            contentRegistered = true;
            HotpotContentModule.HOST.registerAll();
            HotpotContentModule.HOST.runtime(callback -> NeoForge.EVENT_BUS.addListener(
                (ServerStartedEvent e) -> callback.run()));
            NeoForgePlatform.afterContentRegistration();
        });
        modBus.addListener((RegisterEvent event) -> {
            if (event.getRegistryKey().equals(Registries.PLACEMENT_MODIFIER_TYPE)) {
                // 内容自己的类型直接登记，不依赖前置版本。
                event.register(Registries.PLACEMENT_MODIFIER_TYPE, WildCropConfigFilter.ID, () -> WildCropConfigFilter.TYPE);
            }
        });
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, (BreakBlockEvent event) -> {
            if (!event.isCanceled() && event.getState().getBlock() instanceof CuttingBoardBlock
                && event.getLevel() instanceof ServerLevel level
                && HotPotBreaking.redirect(level, event.getPlayer(), event.getPos(), event.getState(), level.getBlockEntity(event.getPos()))) {
                event.setCanceled(true);
            }
        });
        // mryt233 改：潜行接管同样尊重方块和物品的使用许可。
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, (PlayerInteractEvent.RightClickBlock event) -> {
            var result = protectedUse(event.isCanceled(), event.getUseBlock(), event.getUseItem(), () -> {
                var knife = CuttingBoardBlock.onSneakKnifeUse(event.getEntity(), event.getLevel(), event.getHand(), event.getHitVec());
                if (knife != InteractionResult.PASS) return knife;
                var rack = PrepRackBlock.onSneakUse(event.getEntity(), event.getLevel(), event.getHand(), event.getHitVec());
                return rack != InteractionResult.PASS ? rack
                    : KaleidoscopeTavernCompat.onUse(event.getEntity(), event.getLevel(), event.getHand(), event.getHitVec());
            });
            if (result != InteractionResult.PASS) {
                event.setCancellationResult(result);
                event.setCanceled(true);
            }
        });
        // 开发命令依赖原生事件参数，正式包不携带实现。
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> HotpotContentModule.development(
            "NeoForgeDevTests", "register", new Class<?>[]{RegisterCommandsEvent.class}, event));
        if (Boolean.getBoolean("hotpot.expreg")) {
            HotpotContentModule.development("NeoForgeRegProbe", "register", new Class<?>[]{IEventBus.class}, modBus);
        }
        // 两端原生资源重载 API 不同，统一通知公共宿主。
        NeoForge.EVENT_BUS.addListener((AddServerReloadListenersEvent event) ->
            event.addListener(Identifier.fromNamespaceAndPath(HotPot.MOD_ID, "content_reload"),
                new SimplePreparableReloadListener<Void>() {
                    @Override
                    protected Void prepare(ResourceManager manager, ProfilerFiller profiler) {
                        return null;
                    }

                    @Override
                    protected void apply(Void unused, ResourceManager manager, ProfilerFiller profiler) {
                        HotPotTracks.reload(manager);
                        HotpotContentModule.HOST.reload();
                    }
                }));
    }

    static void clientHooks(ClientHooks hooks) {
        HotpotContentModule.HOST.client(hooks);
    }
    static java.util.function.Consumer<net.neoforged.neoforge.event.OnDatapackSyncEvent> afterReload(java.util.function.Consumer<net.minecraft.server.players.PlayerList> send) {
        // 指定玩家是入服通知，登录回调已定向同步；只有整服通知才代表重载提交。
        return event -> dispatchRoster(event.getPlayer(), event::getPlayerList, send);
    }

    static <T> void dispatchRoster(Object joining, java.util.function.Supplier<T> roster, java.util.function.Consumer<T> send) {
        if (joining == null) send.accept(roster.get());
    }

    static InteractionResult protectedUse(boolean canceled, TriState block, TriState item,
                                          java.util.function.Supplier<InteractionResult> use) {
        return canceled || block == TriState.FALSE || item == TriState.FALSE ? InteractionResult.PASS : use.get();
    }


}
