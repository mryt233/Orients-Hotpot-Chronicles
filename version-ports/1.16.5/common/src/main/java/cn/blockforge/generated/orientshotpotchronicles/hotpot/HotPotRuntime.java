// mryt233 改：0.4.3-beta 适配 1.16.5。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import cn.blockforge.generated.orientshotpotchronicles.compat.CompatRegistry;
import cn.blockforge.generated.orientshotpotchronicles.compat.HotPotCompat;
import cn.blockforge.generated.orientshotpotchronicles.network.HotPotNetwork;
import cn.blockforge.orient.framework.loader.Framework;
import cn.blockforge.orient.framework.loader.RuntimeHooks;
import cn.blockforge.orient.framework.pure.ConfigStore;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.Collection;
import java.util.LinkedHashSet;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;

/** 配置、命令、网络、可燃及运行期清理，两个加载器共用。 */
public final class HotPotRuntime {
    private static boolean compatInitialized;
    private static volatile MinecraftServer activeServer;
    private HotPotRuntime() { }

    public static void install(RuntimeHooks hooks) {
        HotPotFuel.values();
        Seasonings.all();
        SoupBase.values();
        HotPotCooking.cookRevision();
        cn.blockforge.orient.framework.loader.Platform platform = Framework.platform();
        HotPotCompat.install(platform::isModLoaded);
        Config.init(platform.configDir(), platform.isDedicatedServer());
        Config.saveDefaultsIfNeeded();
        HotPotNetwork.register();
        cn.blockforge.orient.framework.loader.RuntimeEvents events = hooks.events();
        events.onServerStarting(server -> {
            if (!compatInitialized) {
                CompatRegistry.init();
                compatInitialized = true;
            }
            activeServer = server;
            Config.setServer(server);
            HotPotRecipes.setServer(server);
            HotPotHooks.freezeRegistries();
            HotPotTracks.start(resources(server));
            RackRules.start(server); // mryt233 改：在首轮标签绑定后读取。
        });
        events.onPlayerJoin(player -> {
            TableMigration.migrateInventory(player);
            HotPotNetwork.sendConfig(player);
            HotPotNetwork.sendTracks(player);
            HotPotNetwork.sendRackRules(player);
        });
        events.onChunkLoad(TableMigration::migrateChunk);
        events.onChunkLoad(CuttingBoardBlock::recoverDrops);
        events.onPlayerLeave(player -> {
            HotPotScald.leave(player.getUUID());
            ClothApronProtection.removePlayer(player.getUUID());
            HotPotMinigames.onPlayerLeave(player);
            // mryt233 改：离线只清理本人的瞄准，切配缓存属于整个服务端。
            ChopsticksAim.leave(player.getUUID());
        });
        events.onServerTick(HotPotMinigames::tick);
        events.onServerStopping(server -> {
            HotPotScald.clear();
            ChopsticksAim.clear();
            ClothApronProtection.clearCache();
            HotPotMinigames.clearAll();
            CuttingBoardBlock.clearCache();
        });
        events.onServerStopped(server -> {
            HotPotTracks.stop();
            RackRules.stop(server);
            activeServer = null;
            Config.setServer(null);
            HotPotRecipes.setServer(null);
            HotPotMinigames.clearAll();
        });
        events.onCommands((dispatcher, selection) -> dispatcher.register(
            Commands.literal("orientshotpot")
                .then(reloadCommand(command -> reload(command.getSource()), command -> reloadConfig(command.getSource())))
                .then(Commands.literal("mode")
                    .requires(source -> source.hasPermission(2))
                    .executes(command -> showMode(command.getSource()))
                    .then(Commands.literal("full").executes(command -> applyMode(command.getSource(), Config.MODE_FULL)))
                    .then(Commands.literal("simple").executes(command -> applyMode(command.getSource(), Config.MODE_SIMPLE))))
                .then(Commands.literal("minigame")
                    .executes(command -> showMinigameStatus(command.getSource()))
                    .then(Commands.literal("tracks").executes(command -> listTracks(command.getSource())))
                    .then(Commands.literal("accept").executes(command -> respondInvite(command.getSource(), true)))
                    .then(Commands.literal("decline").executes(command -> respondInvite(command.getSource(), false)))
                    .then(Commands.literal("solo")
                        .executes(command -> runMinigame(command.getSource(), "rush", "real", "", false))
                        .then(Commands.argument("mode", StringArgumentType.word())
                            .executes(command -> runMinigame(command.getSource(),
                                StringArgumentType.getString(command, "mode"), "real", "", false))
                            .then(Commands.argument("food", StringArgumentType.word())
                                .executes(command -> runMinigame(command.getSource(),
                                    StringArgumentType.getString(command, "mode"),
                                    StringArgumentType.getString(command, "food"), "", false))
                                .then(Commands.argument("track", StringArgumentType.greedyString())
                                    .executes(command -> runMinigame(command.getSource(),
                                        StringArgumentType.getString(command, "mode"),
                                        StringArgumentType.getString(command, "food"),
                                        StringArgumentType.getString(command, "track"), false))))))
                    .then(Commands.literal("invite")
                        .executes(command -> runMinigame(command.getSource(), "rush", "real", "", true))
                        .then(Commands.argument("mode", StringArgumentType.word())
                            .executes(command -> runMinigame(command.getSource(),
                                StringArgumentType.getString(command, "mode"), "real", "", true))
                            .then(Commands.argument("food", StringArgumentType.word())
                                .executes(command -> runMinigame(command.getSource(),
                                    StringArgumentType.getString(command, "mode"),
                                    StringArgumentType.getString(command, "food"), "", true))
                                .then(Commands.argument("track", StringArgumentType.greedyString())
                                    .executes(command -> runMinigame(command.getSource(),
                                        StringArgumentType.getString(command, "mode"),
                                        StringArgumentType.getString(command, "food"),
                                        StringArgumentType.getString(command, "track"), true)))))))));
        for (int i = 0; i < HotPotContent.TABLE_WOODS.size(); i++) {
            String wood = HotPotContent.TABLE_WOODS.get(i);
            if (wood.equals("crimson") || wood.equals("warped")) continue;
            // mryt233 改（2026-11-16）：全系列火锅桌统一不可燃，不再向原版火焰表登记木桌。
            events.flammable(HotPotContent.BENCHES.get(i), 5, 20);
            events.flammable(HotPotContent.TALL_BENCHES.get(i), 5, 20);
            events.flammable(HotPotContent.SAUCE_STATIONS.get(i), 5, 20);
            // mryt233 改：开放式同材质沿用既有蘸料台的燃烧规则。
            events.flammable(HotPotContent.OPEN_SAUCE_STATIONS.get(i), 5, 20);
        }
        events.flammable(HotPotContent.CUTTING_BOARD, 5, 20);
        events.flammable(HotPotContent.ORANGE_LOG, 5, 5);
        events.flammable(HotPotContent.ORANGE_WOOD, 5, 5);
        events.flammable(HotPotContent.STRIPPED_ORANGE_LOG, 5, 5);
        events.flammable(HotPotContent.STRIPPED_ORANGE_WOOD, 5, 5);
        events.flammable(HotPotContent.ORANGE_LEAVES, 30, 60);
        for (WildCropBlock wild : HotPotContent.WILD_CROPS) {
            events.flammable(wild, 60, 100);
        }
        // 砧板由加载器在保护监听之后分件处理，避免同一格处理两次。
        events.beforeBlockBreak((world, player, pos, state, entity) -> !(state.getBlock() instanceof CuttingBoardBlock)
            && HotPotBreaking.redirect(world, player, pos, state, entity));
    }

    // mryt233 改：两个入口共用权限；轻量重载只刷新配置并同步现有曲谱。
    static LiteralArgumentBuilder<CommandSourceStack> reloadCommand(Command<CommandSourceStack> full,
                                                                   Command<CommandSourceStack> configOnly) {
        return Commands.literal("reload").requires(source -> source.hasPermission(2)).executes(full)
            .then(Commands.literal("config").executes(configOnly));
    }

    private static int reloadConfig(CommandSourceStack source) {
        MinecraftServer server = source.getServer();
        long before = Config.revision();
        Config.Loaded result = Config.reload();
        if (result.saveStatus() == cn.blockforge.orient.framework.pure.ConfigStore.SaveStatus.FAILED) {
            source.sendFailure(new net.minecraft.network.chat.TranslatableComponent("text." + HotPot.MOD_ID + ".config.msg.save_failed", result.saveReason()));
            return 0;
        }
        if (before != Config.revision()) HotPotNetwork.broadcast(server);
        source.sendSuccess(new net.minecraft.network.chat.TranslatableComponent(HotPotBlockEntity.key("msg.config_reloaded"),
            result.warnings().size()), true);
        for (cn.blockforge.orient.framework.pure.ConfigWarning warning : result.warnings()) source.sendSuccess(Config.describe(warning), false);
        return 1;
    }

    // mryt233 改：跟原版 /reload 使用同一套资源、标签与规则提交链；只报告实际已落地的版本。
    private static int reload(CommandSourceStack source) {
        if (reloadConfig(source) == 0) return 0;
        MinecraftServer server = source.getServer();
        net.minecraft.server.packs.repository.PackRepository repo = server.getPackRepository();
        java.util.LinkedHashSet<java.lang.String> selected = new LinkedHashSet<>(repo.getSelectedIds());
        repo.reload();
        java.util.Collection<java.lang.String> packs = reloadPackIds(selected, repo.getAvailableIds(), server.getWorldData().getDataPackConfig().getDisabled());
        long before = RackRules.serverRevision();
        server.reloadResources(packs).whenCompleteAsync((none, error) -> {
            if (error != null) {
                HotPot.LOGGER.warn("[hotpot] datapack reload failed", error);
                source.sendFailure(new net.minecraft.network.chat.TranslatableComponent("commands.reload.failure"));
            } else {
                long updated = RackRules.serverRevision();
                if (updated > before) {
                    source.sendSuccess(new net.minecraft.network.chat.TranslatableComponent(HotPotBlockEntity.key("msg.rack_rules_reloaded"), updated), false);
                } else {
                    source.sendFailure(new net.minecraft.network.chat.TranslatableComponent(HotPotBlockEntity.key("msg.rack_rules_kept"), updated));
                }
            }
        }, server);
        return 1;
    }

    static Collection<String> reloadPackIds(Collection<String> selected, Collection<String> available,
                                             Collection<String> disabled) {
        java.util.LinkedHashSet<java.lang.String> ids = new LinkedHashSet<>(selected);
        for (String id : available) if (!disabled.contains(id)) ids.add(id);
        return ids;
    }

    private static int showMode(CommandSourceStack source) {
        Component modeName = new net.minecraft.network.chat.TranslatableComponent("text." + HotPot.MOD_ID + ".config.mode." + Config.modePreset());
        source.sendSuccess(new net.minecraft.network.chat.TranslatableComponent(
            HotPotBlockEntity.key("msg.mode_current"),
            modeName,
            onOff(Config.detailedTofuProcessing()),
            onOff(Config.penaltiesEnabled()),
            onOff(Config.cropsReplaceGrass()),
            onOff(Config.minigamesEnabled()),
            onOff(Config.rackSwapMaterials()),
            onOff(Config.simpleUiCollapse())), false);
        return 1;
    }

    private static int applyMode(CommandSourceStack source, String preset) {
        Config.Loaded loaded = Config.switchMode(preset);
        if (loaded.saveStatus() == ConfigStore.SaveStatus.FAILED) {
            source.sendFailure(new net.minecraft.network.chat.TranslatableComponent("text." + HotPot.MOD_ID + ".config.msg.save_failed", loaded.saveReason()));
            return 0;
        }
        HotPotNetwork.broadcast(source.getServer());
        Component modeName = new net.minecraft.network.chat.TranslatableComponent("text." + HotPot.MOD_ID + ".config.mode." + Config.modePreset());
        source.sendSuccess(new net.minecraft.network.chat.TranslatableComponent(
            HotPotBlockEntity.key("msg.mode_switched"), modeName, loaded.warnings().size()), true);
        for (cn.blockforge.orient.framework.pure.ConfigWarning warning : loaded.warnings()) {
            source.sendSuccess(Config.describe(warning), false);
        }
        return 1;
    }

    private static String onOff(boolean value) {
        return value ? "ON" : "OFF";
    }

    private static net.minecraft.server.packs.resources.ResourceManager resources(MinecraftServer server) {
        return ((cn.blockforge.orient.framework.compat.mixin.ServerResourcesAccessor) (Object) server).orient$getServerResources().getResourceManager();
    }
    public static void afterReload(MinecraftServer server) {
        if (server == activeServer) cn.blockforge.generated.orientshotpotchronicles.HotpotContentModule.HOST.reload();
    }

    public static void onDataReloaded() {
        MinecraftServer server = activeServer;
        if (server == null) return;
        HotPotCooking.reviseCookTimes();
        CuttingBoardBlock.clearCache();
        if (HotPotTracks.reloadChanged(resources(server))) HotPotNetwork.broadcastTracks(server);
    }

    private static int showMinigameStatus(CommandSourceStack source) {
        net.minecraft.server.level.ServerPlayer player = source.getEntity() instanceof net.minecraft.server.level.ServerPlayer ? (net.minecraft.server.level.ServerPlayer) source.getEntity() : null;
        source.sendSuccess(new net.minecraft.network.chat.TextComponent("[minigame] " + HotPotMinigames.statusSummary(player)), false);
        return 1;
    }

    private static int listTracks(CommandSourceStack source) {
        java.util.List<cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotTracks.HotPotTrack> list = HotPotTracks.all(false);
        String summary = list.stream().map(t -> t.id() + "(" + t.bpm() + "bpm," + t.notes().size() + "n)")
            .collect(java.util.stream.Collectors.joining(", "));
        source.sendSuccess(new net.minecraft.network.chat.TextComponent("[hotpot_tracks] count=" + list.size() + " | " + summary), false);
        return list.size();
    }

    private static int respondInvite(CommandSourceStack source, boolean accept) {
        net.minecraft.server.level.ServerPlayer player = source.getEntity() instanceof net.minecraft.server.level.ServerPlayer ? (net.minecraft.server.level.ServerPlayer) source.getEntity() : null;
        if (player == null) {
            return 0;
        }
        boolean ok = HotPotMinigames.respondPendingInvite(player, accept);
        source.sendSuccess(new net.minecraft.network.chat.TextComponent("[minigame] " + (ok ? (accept ? "accepted" : "declined") : "no_invite")), false);
        return ok ? 1 : 0;
    }

    private static int runMinigame(CommandSourceStack source, String modeStr, String foodStr, String trackStr, boolean invite) {
        net.minecraft.server.level.ServerPlayer player = source.getEntity() instanceof net.minecraft.server.level.ServerPlayer ? (net.minecraft.server.level.ServerPlayer) source.getEntity() : null;
        if (player == null) {
            return 0;
        }
        HotPotMinigameLogic.Mode mode = HotPotMinigameLogic.Mode.fromId(modeStr);
        boolean virtual = "virtual".equalsIgnoreCase(foodStr) || "v".equalsIgnoreCase(foodStr) || "true".equalsIgnoreCase(foodStr);
        ResourceLocation trackId = trackStr == null || cn.blockforge.orient.framework.pure.Java8.isBlank(trackStr)
            ? HotPotTracks.DEFAULT_TRACK_ID
            : ResourceLocation.tryParse(trackStr.contains(":") ? trackStr : HotPot.MOD_ID + ":" + trackStr);
        return HotPotMinigames.startCommandChallenge(player, null, mode, virtual, trackId, invite) ? 1 : 0;
    }
}
