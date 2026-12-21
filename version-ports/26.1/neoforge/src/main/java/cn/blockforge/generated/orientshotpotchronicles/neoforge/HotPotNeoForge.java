// mryt233 改：0.4.2-beta 适配 26.1。
// 作者：mryt233；mryt233 改（2026-11-10）
package cn.blockforge.generated.orientshotpotchronicles.neoforge;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotSounds;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.PrepRackBlock;

import cn.blockforge.generated.orientshotpotchronicles.HotpotContentModule;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPot;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotTracks;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotRecipes;
import net.minecraft.world.item.crafting.Ingredient;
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
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.bus.api.ICancellableEvent;
import net.minecraft.world.entity.player.Player;
import cn.blockforge.generated.orientshotpotchronicles.compat.modules.KaleidoscopeTavernCompat;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.FilefishFishing;

/** NeoForge 保留注册表解冻窗口及原生资源重载事件。 */
@Mod(HotPot.MOD_ID)
public class HotPotNeoForge {
    private static boolean contentRegistered;

    public HotPotNeoForge(IEventBus modBus, ModContainer container) {
        NeoForgePlatform.install(modBus);
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.TagsUpdatedEvent event) -> cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotRecipes.tagsChanged());
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.OnDatapackSyncEvent.class,
            afterReload(players -> cn.blockforge.generated.orientshotpotchronicles.network.HotPotNetwork.broadcast(players.getServer())));
        // mryt233 改：非原生原料由原配方谓词逐项兜底。
        HotPotRecipes.installNativeIngredientCheck(ingredient -> ((Ingredient) ingredient).getCustomIngredient() == null);
        // mryt233 改：重定向的顶面先检查点击许可；ItemStack.useOn 仍触发加载器放置事件及取消回滚。
        cn.blockforge.generated.orientshotpotchronicles.hotpot.BenchBlock.installStackUseGate((context, original) -> {
            // 原版方块交互先于物品交互；重定向不能借方块回调绕过原点击的 useItem 禁令。
            if (!allowsStackUse(context, original)) return false;
            if (original.getBlockPos().equals(context.getClickedPos()) && original.getDirection() == context.getClickedFace()) return true;
            return allowsStackUse(context, new net.minecraft.world.phys.BlockHitResult(context.getClickLocation(),
                context.getClickedFace(), context.getClickedPos(), context.isInside()));
        });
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
            } else if (event.getRegistryKey().equals(Registries.LOOT_POOL_ENTRY_TYPE)) {
                event.register(Registries.LOOT_POOL_ENTRY_TYPE, FilefishFishing.ID, () -> FilefishFishing.CODEC);
            } else if (event.getRegistryKey().equals(Registries.SOUND_EVENT)) {
                HotPotSounds.register((id, sound) -> event.register(Registries.SOUND_EVENT, id, () -> sound));
            } else if (event.getRegistryKey().equals(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS)) {
                // mryt233 改：9 种野生作物使用公共生态规则，橙树仍走原版添加类型。
                event.register(NeoForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, WildCropBiomeModifier.ID,
                    () -> WildCropBiomeModifier.CODEC);
            }
        });
        registerBoardBreak(NeoForge.EVENT_BUS);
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
    }

    // mryt233 改：外包独立绑定，允许 26.1.2 同装时选中仍无新适配类的旧同号前置。
    static void registerBoardBreak(IEventBus bus) {
        Module module = BlockEvent.class.getModule();
        Class<?> type = Class.forName(module, "net.neoforged.neoforge.event.level.block.BreakBlockEvent");
        if (type == null) type = Class.forName(module, "net.neoforged.neoforge.event.level.BlockEvent$BreakEvent");
        if (type == null || !ICancellableEvent.class.isAssignableFrom(type)) {
            throw new IllegalStateException("Missing cancellable NeoForge block break event");
        }
        final java.lang.reflect.Method getPlayer;
        try {
            getPlayer = type.getMethod("getPlayer");
        } catch (NoSuchMethodException ex) {
            throw new IllegalStateException(type.getName(), ex);
        }
        bus.addListener(EventPriority.LOWEST, false, type.asSubclass(BlockEvent.class), event -> {
            var cancel = (ICancellableEvent) event;
            if (cancel.isCanceled() || !(event.getState().getBlock() instanceof CuttingBoardBlock)
                || !(event.getLevel() instanceof ServerLevel level)) return;
            try {
                var player = (Player) getPlayer.invoke(event);
                if (HotPotBreaking.redirect(level, player, event.getPos(), event.getState(), level.getBlockEntity(event.getPos()))) {
                    cancel.setCanceled(true);
                }
            } catch (ReflectiveOperationException ex) {
                throw new IllegalStateException(getPlayer.toString(), ex);
            }
        });
    }

    static void clientHooks(ClientHooks hooks) {
        HotpotContentModule.HOST.client(hooks);
    }
    static java.util.function.Consumer<net.neoforged.neoforge.event.OnDatapackSyncEvent> afterReload(java.util.function.Consumer<net.minecraft.server.players.PlayerList> send) {
        // 指定玩家是入服通知，登录回调已定向同步；只有整服通知才代表重载提交。
        return event -> dispatchRoster(event.getPlayer(), event::getPlayerList, send);
    }


    private static boolean allowsStackUse(net.minecraft.world.item.context.UseOnContext ctx, net.minecraft.world.phys.BlockHitResult hit) {
        var event = net.neoforged.neoforge.common.CommonHooks.onRightClickBlock(ctx.getPlayer(), ctx.getHand(), hit.getBlockPos(), hit);
        return !event.isCanceled() && !event.getUseItem().isFalse() && !event.getUseBlock().isFalse();
    }

    static <T> void dispatchRoster(Object joining, java.util.function.Supplier<T> roster, java.util.function.Consumer<T> send) {
        if (joining == null) send.accept(roster.get());
    }

    static InteractionResult protectedUse(boolean canceled, TriState block, TriState item,
                                          java.util.function.Supplier<InteractionResult> use) {
        return canceled || block == TriState.FALSE || item == TriState.FALSE ? InteractionResult.PASS : use.get();
    }


}
