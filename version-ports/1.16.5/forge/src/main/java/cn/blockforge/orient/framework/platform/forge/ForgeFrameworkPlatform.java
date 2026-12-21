// 作者：mryt233
package cn.blockforge.orient.framework.platform.forge;

// mryt233 改（2026-11-10）：第三批 3C 平台接线。

import cn.blockforge.orient.framework.loader.Framework;
import cn.blockforge.orient.framework.loader.LootEventBridge;
import cn.blockforge.orient.framework.loader.MenuOpener;
import cn.blockforge.orient.framework.loader.MenuProviderLike;
import cn.blockforge.orient.framework.loader.NetworkApi;
import cn.blockforge.orient.framework.loader.Platform;
import cn.blockforge.orient.framework.loader.RegistrationApi;
import cn.blockforge.orient.framework.loader.RuntimeEvents;
import cn.blockforge.orient.framework.loader.RuntimeStats;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.event.server.FMLServerStartedEvent;
import net.minecraftforge.fml.event.server.FMLServerStoppingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.LogManager;

import java.nio.file.Path;

/**
 * Forge 框架 Runtime 的平台实现：注册队列 / 网络窗口 / 菜单 / 战利品 / 配置目录 / 环境查询。
 * 唯一入口 {@link ForgeFrameworkRuntime}；安装一次，内容模块只通过 Framework API 使用。
 * 不含任何内容业务。作者：mryt233
 */
public final class ForgeFrameworkPlatform implements Platform {
    private static final Logger LOGGER = LogManager.getLogger("orient-framework");
    private static ForgeFrameworkPlatform installed;
    private static final cn.blockforge.orient.framework.pure.DeferredRegistrations<ForgeFrameworkPlatform> CONTENT = new cn.blockforge.orient.framework.pure.DeferredRegistrations<>();

    public static void beforeBlockRegistration(Runnable callback) { CONTENT.add(platform -> callback.run()); }

    private final ForgeRuntimeEvents events = new ForgeRuntimeEvents();
    private final ForgeRegistrationApi registration = new ForgeRegistrationApi();
    private final ForgeNetworkApi network = new ForgeNetworkApi();

    private ForgeFrameworkPlatform() {
    }

    /** 幂等安装；框架 Runtime 与内容侧回退共用。 */
    public static void install(IEventBus modBus) {
        synchronized (ForgeFrameworkPlatform.class) {
            if (installed != null) {
                return;
            }
            ForgeFrameworkPlatform platform = new ForgeFrameworkPlatform();
            RuntimeStats.get().setProcess(FMLEnvironment.dist.isClient() ? "client" : "server");
            RuntimeStats.get().setSink(LOGGER::info);
            if (!Framework.isInstalled()) {
                Framework.install(platform);
            }
            installed = platform;
            ForgeLootEvents.install();
            cn.blockforge.orient.framework.compat.RecipeRegistrations.install(platform.registration::queueRecipeSerializer);
            RuntimeStats.get().runtimeInit();
            listenRegistry(modBus, net.minecraft.world.level.block.Block.class, platform.registration);
            listenRegistry(modBus, net.minecraft.world.item.Item.class, platform.registration);
            listenRegistry(modBus, net.minecraft.world.level.block.entity.BlockEntityType.class, platform.registration);
            listenRegistry(modBus, net.minecraft.world.inventory.MenuType.class, platform.registration);
            listenRegistry(modBus, net.minecraft.world.entity.EntityType.class, platform.registration);
            listenRegistry(modBus, net.minecraft.world.item.crafting.RecipeSerializer.class, platform.registration);
            listenRegistry(modBus, net.minecraft.sounds.SoundEvent.class, platform.registration);
            listenRegistry(modBus, net.minecraft.core.particles.ParticleType.class, platform.registration);
            listenRegistry(modBus, net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType.class, platform.registration);
            modBus.addListener((FMLCommonSetupEvent event) -> {
                event.enqueueWork(platform.registration::completeVanillaRegistrations);
                platform.network.finishRegistration();
                platform.registration.closeNonRegistryWindows();
            });

            if (FMLEnvironment.dist.isClient()) {
                ForgeClientEvents.installLifecycle(modBus);
            }
            MinecraftForge.EVENT_BUS.addListener((FMLServerStartedEvent event) -> RuntimeStats.get().logSummary("server-started"));
            MinecraftForge.EVENT_BUS.addListener((FMLServerStoppingEvent event) -> RuntimeStats.get().logSummary("server-stopped"));
            LOGGER.info("[ORIENT-FW] init process={} platform={} count={} installs={}",
                RuntimeStats.get().process(), platform.getClass().getSimpleName(),
                RuntimeStats.get().initCount(), RuntimeStats.get().installCount());
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void listenRegistry(IEventBus bus, Class<?> entry, ForgeRegistrationApi registration) {
        bus.addGenericListener((Class) entry, (net.minecraftforge.event.RegistryEvent.Register<?> event) -> {
            if (entry == net.minecraft.world.level.block.Block.class) CONTENT.bind(installed);
            registration.onRegisterEvent(event);
        });
    }

    @Override
    public RuntimeEvents events() {
        return events;
    }

    @Override
    public RegistrationApi registration() {
        return registration;
    }

    @Override
    public NetworkApi network() {
        return network;
    }

    @Override
    public MenuOpener menus() {
        return (player, menu, pos) -> net.minecraftforge.fml.network.NetworkHooks.openGui(player, new Provider(menu), pos);
    }

    @Override
    public LootEventBridge lootEvents() {
        return Framework.lootEvents();
    }

    @Override
    public Path configDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    @Override
    public boolean isDevelopmentEnvironment() {
        return !FMLEnvironment.production;
    }

    @Override
    public boolean isDedicatedServer() {
        return FMLEnvironment.dist.isDedicatedServer();
    }

    private static final class Provider implements MenuProvider {
        private final cn.blockforge.orient.framework.loader.MenuProviderLike menu;
        private Provider(cn.blockforge.orient.framework.loader.MenuProviderLike menu) {
            this.menu = menu;
        }
        public cn.blockforge.orient.framework.loader.MenuProviderLike menu() { return menu; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            Provider value = (Provider) other;
            return true && java.util.Objects.equals(menu, value.menu);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(menu);
            return hash;
        }
        @Override public String toString() { return "Provider[" + "menu=" + menu + "]"; }

        @Override
        public AbstractContainerMenu createMenu(int syncId, Inventory inventory, Player player) {
            return menu.createMenu(syncId, inventory, player);
        }

        @Override
        public Component getDisplayName() {
            return menu.title();
        }
    }
}
