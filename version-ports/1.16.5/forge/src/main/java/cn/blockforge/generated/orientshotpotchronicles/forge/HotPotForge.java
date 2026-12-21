// mryt233 改：0.4.3-beta 适配 1.16.5。
// 作者：mryt233；mryt233 改（2026-11-10）
package cn.blockforge.generated.orientshotpotchronicles.forge;

import cn.blockforge.generated.orientshotpotchronicles.HotpotContentModule;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPot;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotTracks;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.PrepRackBlock;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.WildCropConfigFilter;
import cn.blockforge.generated.orientshotpotchronicles.compat.modules.KaleidoscopeTavernCompat;
import net.minecraft.core.Registry;
import cn.blockforge.orient.framework.loader.ClientHooks;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.InteractionResult;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraft.server.level.ServerLevel;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.CuttingBoardBlock;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotBreaking;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.fml.event.server.FMLServerStartedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.event.RegistryEvent;

/** Forge 保留注册表解冻窗口及原生资源重载事件。 */
@Mod(HotPot.MOD_ID)
public final class HotPotForge {
    private static boolean contentRegistered;

    public HotPotForge() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        cn.blockforge.orient.framework.platform.forge.ForgeFrameworkPlatform.beforeBlockRegistration(() -> {
            if (contentRegistered) return;
            contentRegistered = true;
            ForgePlatform.install(modBus);
            HotpotContentModule.HOST.registerAll();
            HotpotContentModule.HOST.runtime(callback -> MinecraftForge.EVENT_BUS.addListener((FMLServerStartedEvent e) -> callback.run()));
            ForgePlatform.afterContentRegistration();
        });
        modBus.addGenericListener(net.minecraft.world.level.levelgen.placement.FeatureDecorator.class,
            (RegistryEvent.Register<net.minecraft.world.level.levelgen.placement.FeatureDecorator<?>> event) ->
                event.getRegistry().register(WildCropConfigFilter.TYPE.setRegistryName(WildCropConfigFilter.ID)));
        // mryt233 改：Forge 音效在原生注册窗口内注册，不等普通内容队列；配置特性仍通过 common setup。
        modBus.addGenericListener(net.minecraft.sounds.SoundEvent.class,
            (RegistryEvent.Register<net.minecraft.sounds.SoundEvent> event) ->
                cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotSounds.register(
                    (id, sound) -> event.getRegistry().register(sound.setRegistryName(id))));
        modBus.addListener((net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent event) -> event.enqueueWork(() -> {
            cn.blockforge.generated.orientshotpotchronicles.hotpot.FilefishFishing.register();
            cn.blockforge.generated.orientshotpotchronicles.hotpot.LegacyWorldgen.register(false);
            cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotRecipes.installIngredientClassifier(net.minecraft.world.item.crafting.Ingredient::isVanilla);
        }));
        MinecraftForge.EVENT_BUS.addListener(FilefishTradeHooks::addFisherman);
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.world.BiomeLoadingEvent event) -> {
            for (net.minecraft.resources.ResourceLocation feature : cn.blockforge.generated.orientshotpotchronicles.hotpot.LegacyWorldgen.features()) {
                if (cn.blockforge.generated.orientshotpotchronicles.hotpot.LegacyWorldgen.matches(feature, event.getName(), event.getClimate().temperature,
                    event.getClimate().precipitation == net.minecraft.world.level.biome.Biome.Precipitation.SNOW)) {
                    event.getGeneration().getFeatures(net.minecraft.world.level.levelgen.GenerationStep.Decoration.VEGETAL_DECORATION)
                        .add(() -> net.minecraft.data.BuiltinRegistries.CONFIGURED_FEATURE.get(feature));
                }
            }
        });
        if (FMLEnvironment.dist.isClient()) {
            new ForgeClient(modBus);
        }
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, (BlockEvent.BreakEvent event) -> {
            final Object[] orient$subject1 = new Object[1];
if (!event.isCanceled() && event.getState().getBlock() instanceof CuttingBoardBlock
                && (orient$subject1[0] = event.getWorld()) instanceof ServerLevel
                && HotPotBreaking.redirect(((ServerLevel) orient$subject1[0]), event.getPlayer(), event.getPos(), event.getState(), ((ServerLevel) orient$subject1[0]).getBlockEntity(event.getPos()))) {
                event.setCanceled(true);
            }
        });
        // mryt233 改：两种拒绝都须在架体换材、插刀或取饮的副作用之前判定。
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, (PlayerInteractEvent.RightClickBlock event) -> {
            net.minecraft.world.InteractionResult result = protectedUse(event.isCanceled(), event.getUseBlock(), event.getUseItem(), () -> {
                net.minecraft.world.InteractionResult knife = CuttingBoardBlock.onSneakKnifeUse(event.getPlayer(), event.getWorld(), event.getHand(), event.getHitVec());
                if (knife != InteractionResult.PASS) return knife;
                net.minecraft.world.InteractionResult rack = PrepRackBlock.onSneakUse(event.getPlayer(), event.getWorld(), event.getHand(), event.getHitVec());
                return rack != InteractionResult.PASS ? rack
                    : KaleidoscopeTavernCompat.onUse(event.getPlayer(), event.getWorld(), event.getHand(), event.getHitVec());
            });
            if (result != InteractionResult.PASS) {
                event.setCancellationResult(result);
                event.setCanceled(true);
            }
        });
        // 开发命令依赖原生事件参数，正式包不携带实现。
        MinecraftForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> HotpotContentModule.development(
            "ForgeDevTests", "register", new Class<?>[]{RegisterCommandsEvent.class}, event));
        if (Boolean.getBoolean("hotpot.expreg")) {
            HotpotContentModule.development("ForgeRegProbe", "register", new Class<?>[]{IEventBus.class}, modBus);
        }
    }

    static InteractionResult protectedUse(boolean canceled, Event.Result block, Event.Result item,
                                          java.util.function.Supplier<InteractionResult> use) {
        return canceled || block == Event.Result.DENY || item == Event.Result.DENY ? InteractionResult.PASS : use.get();
    }

    static void clientHooks(ClientHooks hooks) {
        HotpotContentModule.HOST.client(hooks);
    }
}
