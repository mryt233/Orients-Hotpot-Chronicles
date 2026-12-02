// 作者：mryt233；mryt233 改（2026-11-10）
package cn.blockforge.generated.orientshotpotchronicles;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPot;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotTracks;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.PrepRackBlock;
import cn.blockforge.generated.orientshotpotchronicles.platform.FabricPlatform;
import cn.blockforge.orient.framework.loader.ClientHooks;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.CuttingBoardBlock;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotBreaking;
import cn.blockforge.generated.orientshotpotchronicles.compat.modules.KaleidoscopeTavernCompat;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import org.slf4j.Logger;

/** Fabric 只负责加载阶段与原生资源重载事件。 */
public class GeneratedMod implements ModInitializer {
    public static final String MOD_ID = HotPot.MOD_ID;
    public static final Logger LOGGER = HotPot.LOGGER;

    public static Identifier id(String path) {
        return HotPot.id(path);
    }

    static ServerLifecycleEvents.EndDataPackReload afterReload(java.util.function.Consumer<net.minecraft.server.MinecraftServer> send) {
        return (server, resources, success) -> { if (success) send.accept(server); };
    }

    public static void clientHooks(ClientHooks hooks) {
        HotpotContentModule.HOST.client(hooks);
    }

    @Override
    public void onInitialize() {
        FabricPlatform.install();
        if (Boolean.getBoolean("hotpot.expreg")) {
            HotpotContentModule.development("FabricRegProbe", "run", new Class<?>[0]);
        }
        HotpotContentModule.HOST.registerAll();
        HotpotContentModule.HOST.runtime(callback ->
            ServerLifecycleEvents.SERVER_STARTED.register(server -> callback.run()));
        FabricPlatform.afterContentRegistration();
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register(afterReload(cn.blockforge.generated.orientshotpotchronicles.network.HotPotNetwork::broadcast));
        UseBlockCallback.EVENT.register(PrepRackBlock::onSneakUse); // mryt233 改：只接管合格架体材质。
        UseBlockCallback.EVENT.register(KaleidoscopeTavernCompat::onUse);
        // 默认保护监听先判定；不依赖某个内嵌前置版本的监听注册顺序。
        var boardPhase = id("cutting_board_interaction");
        UseBlockCallback.EVENT.addPhaseOrdering(Event.DEFAULT_PHASE, boardPhase);
        UseBlockCallback.EVENT.register(boardPhase, CuttingBoardBlock::onSneakKnifeUse);
        PlayerBlockBreakEvents.BEFORE.addPhaseOrdering(Event.DEFAULT_PHASE, boardPhase);
        PlayerBlockBreakEvents.BEFORE.register(boardPhase, (level, player, pos, state, entity) ->
            !(state.getBlock() instanceof CuttingBoardBlock) || !HotPotBreaking.redirect(level, player, pos, state, entity));
        // 资源重载监听器的原生类型属于 Fabric，公共生命周期只接收一次 reload 通知。
        ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
            @Override
            public Identifier getFabricId() {
                return id("content_reload");
            }

            @Override
            public void onResourceManagerReload(ResourceManager manager) {
                HotPotTracks.reload(manager);
                HotpotContentModule.HOST.reload();
            }
        });
        // /hpt 注册入口使用 Fabric 命令事件，只在开发源码存在。
        HotpotContentModule.development("FabricDevTests", "register", new Class<?>[0]);
    }
}
