// 作者：mryt233；mryt233 改（2026-11-10）
package cn.blockforge.generated.orientshotpotchronicles;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPot;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.PrepRackBlock;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.WildCropConfigFilter;
import cn.blockforge.generated.orientshotpotchronicles.compat.modules.KaleidoscopeTavernCompat;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import cn.blockforge.generated.orientshotpotchronicles.platform.FabricPlatform;
import cn.blockforge.orient.framework.loader.ClientHooks;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.CuttingBoardBlock;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotBreaking;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

/** Fabric 只负责加载阶段与原生资源重载事件。 */
public final class GeneratedMod implements ModInitializer {
    public static final String MOD_ID = HotPot.MOD_ID;
    public static final Logger LOGGER = HotPot.LOGGER;

    public static ResourceLocation id(String path) {
        return HotPot.id(path);
    }

    public static void clientHooks(ClientHooks hooks) {
        HotpotContentModule.HOST.client(hooks);
    }

    @Override
    public void onInitialize() {
        // mryt233 改：Fabric 的 main 入口没有可靠的前置调用顺序，安装统一走幂等入口。
        FabricPlatform.install();
        if (Boolean.getBoolean("hotpot.expreg")) {
            HotpotContentModule.development("FabricRegProbe", "run", new Class<?>[0]);
        }
        // mryt233 改：位于 1.20.1 内容入口，前置登记接口不变。
        Registry.register(BuiltInRegistries.PLACEMENT_MODIFIER_TYPE, WildCropConfigFilter.ID, WildCropConfigFilter.TYPE);
        // mryt233 改：音效由加载器自己的注册入口落地。
        cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotSounds.register(
            (id, sound) -> Registry.register(BuiltInRegistries.SOUND_EVENT, id, sound));
        net.fabricmc.fabric.api.event.lifecycle.v1.CommonLifecycleEvents.TAGS_LOADED.register((registries, client) ->
            cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotRecipes.invalidateCookingIndex());
        HotpotContentModule.HOST.registerAll();
        HotpotContentModule.HOST.runtime(callback ->
            ServerLifecycleEvents.SERVER_STARTED.register(server -> callback.run()));
        FabricPlatform.afterContentRegistration();
        // mryt233 改：只在原版潜行跳过方块前接管合格的架体换材质。
        UseBlockCallback.EVENT.register(PrepRackBlock::onSneakUse);
        // mryt233 改：只接管挂在本模组饮料锅上的酒馆龙头取饮。
        UseBlockCallback.EVENT.register(KaleidoscopeTavernCompat::onUse);
        // 默认保护监听先判定；不依赖某个内嵌前置版本的监听注册顺序。
        var boardPhase = id("cutting_board_interaction");
        UseBlockCallback.EVENT.addPhaseOrdering(Event.DEFAULT_PHASE, boardPhase);
        UseBlockCallback.EVENT.register(boardPhase, CuttingBoardBlock::onSneakKnifeUse);
        PlayerBlockBreakEvents.BEFORE.addPhaseOrdering(Event.DEFAULT_PHASE, boardPhase);
        PlayerBlockBreakEvents.BEFORE.register(boardPhase, (level, player, pos, state, entity) ->
            !(state.getBlock() instanceof CuttingBoardBlock) || !HotPotBreaking.redirect(level, player, pos, state, entity));
        // /hpt 注册入口使用 Fabric 命令事件，只在开发源码存在。
        HotpotContentModule.development("FabricDevTests", "register", new Class<?>[0]);
    }
}
