// mryt233 改：0.4.2-beta 适配 26.3。
// mryt233 改：26.2 移植同步。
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
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.flag.FeatureFlagSet;

/** 配置、命令、网络、可燃及运行期清理，两个加载器共用。 */
public final class HotPotRuntime {
    private static boolean compatInitialized;
    private static volatile MinecraftServer activeServer;
    private HotPotRuntime() { }

    public static void install(RuntimeHooks hooks) {
        HotPotFuel.values();
        Seasonings.all();
        // mryt233 改（2026-11-11，第四批 4B-1）：强制初始化 SoupBase，让六个内置汤底定义在读配置（Config.init）之前
        // 登记进汤底登记表（Soups）并把默认值记进配置模板。以前靠别的类碰巧先加载它。
        SoupBase.values();
        // mryt233 改（2026-11-13，第四批 4I）：强制初始化 HotPotCooking，避免仅引用编译期常量导致 cooking.items.* 晚于 Config.init() 才登记。
        HotPotCooking.cookRevision();
        // mryt233 改：公共默认只由 Config 初始化；上方触发烹饪物品时长登记。
        var platform = Framework.platform();
        // mryt233 改（2026-11-13）：客户端联机不触发 onServerStarting，须在安装期注入模组加载判定，否则 JEI/REI 避让区域判断失效。
        HotPotCompat.install(platform::isModLoaded);
        Config.init(platform.configDir(), platform.isDedicatedServer());
        Config.saveDefaultsIfNeeded();
        HotPotNetwork.register();
        var events = hooks.events();
        // 兼容模块按 ID 查询第三方物品：统一等到全部注册完成、冻结之前，只初始化一次。
        events.onServerStarting(server -> {
            if (!compatInitialized) {
                CompatRegistry.init();
                compatInitialized = true;
            }
            activeServer = server;
            Config.setServer(server);
            HotPotRecipes.setServer(server); // mryt233 改（2026-11-11）
            HotPotHooks.freezeRegistries();
            HotPotTracks.start(server.getResourceManager());
            RackRules.start(server); // mryt233 改：首轮标签绑定后读取。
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
            RackRules.stop(server);
            HotPotTracks.stop();
            activeServer = null;
            Config.setServer(null);
            HotPotRecipes.setServer(null);
            HotPotMinigames.clearAll();
        });
        events.onCommands((dispatcher, context, selection) -> dispatcher.register(
            Commands.literal("orientshotpot")
                .then(reloadCommand(command -> reload(command.getSource()), command -> reloadConfig(command.getSource())))
                .then(Commands.literal("mode")
                    .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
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

    // mryt233 改：两个入口共用权限；轻量重载只刷新配置，曲谱仅在资源重载并发生变化时重发。
    static LiteralArgumentBuilder<CommandSourceStack> reloadCommand(Command<CommandSourceStack> full,
                                                                   Command<CommandSourceStack> configOnly) {
        return Commands.literal("reload").requires(source -> source.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER)).executes(full)
            .then(Commands.literal("config").executes(configOnly));
    }

    private static int reloadConfig(CommandSourceStack source) {
        MinecraftServer server = source.getServer();
        long before = Config.revision();
        var result = Config.reload();
        if (result.saveStatus() == ConfigStore.SaveStatus.FAILED) {
            source.sendFailure(Component.translatable("text." + HotPot.MOD_ID + ".config.msg.save_failed", result.reason()));
            return 0;
        }
        if (before != Config.revision()) HotPotNetwork.broadcast(server);
        source.sendSuccess(() -> Component.translatable(HotPotBlockEntity.key("msg.config_reloaded"),
            result.warnings().size()), true);
        for (var warning : result.warnings()) source.sendSuccess(() -> Config.describe(warning), false);
        return 1;
    }

    // mryt233 改：跟原版 /reload 使用同一套资源、标签与规则提交链；只报告实际已落地的版本。
    private static int reload(CommandSourceStack source) {
        if (reloadConfig(source) == 0) return 0;
        MinecraftServer server = source.getServer();
        var repo = server.getPackRepository();
        var selected = new LinkedHashSet<>(repo.getSelectedIds());
        repo.reload();
        // mryt233 改：未列入 disabled 不等于选择了实验玩法。只为新发现的包检查来源与世界功能，
        // 保留玩家明确启用的包、优先级和普通数据包的热加载，不在重载时改变世界功能。
        var config = server.getWorldData().getDataConfiguration();
        var packs = reloadPackIds(selected, repo.getAvailablePacks(), config.dataPacks().getDisabled(),
            config.enabledFeatures());
        long before = RackRules.serverRevision();
        server.reloadResources(packs).whenCompleteAsync((none, error) -> {
            if (error != null) {
                HotPot.LOGGER.warn("[hotpot] datapack reload failed", error);
                source.sendFailure(Component.translatable("commands.reload.failure"));
            } else {
                long updated = RackRules.serverRevision();
                if (updated > before) {
                    source.sendSuccess(() -> Component.translatable(HotPotBlockEntity.key("msg.rack_rules_reloaded"), updated), false);
                } else {
                    source.sendFailure(Component.translatable(HotPotBlockEntity.key("msg.rack_rules_kept"), updated));
                }
            }
        }, server);
        return 1;
    }

    static Collection<String> reloadPackIds(Collection<String> selected, Collection<Pack> available,
                                             Collection<String> disabled, FeatureFlagSet enabled) {
        var ids = new LinkedHashSet<>(selected);
        for (Pack pack : available) {
            if (pack.getPackSource().shouldAddAutomatically() && !disabled.contains(pack.getId())
                && pack.getRequestedFeatures().isSubsetOf(enabled)) {
                ids.add(pack.getId());
            }
        }
        return ids;
    }

    private static int showMode(CommandSourceStack source) {
        Component modeName = Component.translatable("text." + HotPot.MOD_ID + ".config.mode." + Config.modePreset());
        source.sendSuccess(() -> Component.translatable(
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
            source.sendFailure(Component.translatable("text." + HotPot.MOD_ID + ".config.msg.save_failed", loaded.saveReason()));
            return 0;
        }
        HotPotNetwork.broadcast(source.getServer());
        Component modeName = Component.translatable("text." + HotPot.MOD_ID + ".config.mode." + Config.modePreset());
        source.sendSuccess(() -> Component.translatable(
            HotPotBlockEntity.key("msg.mode_switched"), modeName, loaded.warnings().size()), true);
        for (var warning : loaded.warnings()) {
            source.sendSuccess(() -> Config.describe(warning), false);
        }
        return 1;
    }

    private static String onOff(boolean value) {
        return value ? "ON" : "OFF";
    }

    public static void afterReload(MinecraftServer server) {
        if (server == activeServer) cn.blockforge.generated.orientshotpotchronicles.HotpotContentModule.HOST.reload();
    }

    public static void onDataReloaded() {
        MinecraftServer server = activeServer;
        if (server == null) return;
        HotPotCooking.reviseCookTimes();
        CuttingBoardBlock.clearCache();
        if (HotPotTracks.reloadChanged(server.getResourceManager())) HotPotNetwork.broadcastTracks(server);
    }

    private static int showMinigameStatus(CommandSourceStack source) {
        var player = source.getPlayer();
        source.sendSuccess(() -> Component.literal("[minigame] " + HotPotMinigames.statusSummary(player)), false);
        return 1;
    }

    private static int listTracks(CommandSourceStack source) {
        var list = HotPotTracks.all(false);
        String summary = list.stream().map(t -> t.id() + "(" + t.bpm() + "bpm," + t.notes().size() + "n)")
            .collect(java.util.stream.Collectors.joining(", "));
        source.sendSuccess(() -> Component.literal("[hotpot_tracks] count=" + list.size() + " | " + summary), false);
        return list.size();
    }

    private static int respondInvite(CommandSourceStack source, boolean accept) {
        var player = source.getPlayer();
        if (player == null) {
            return 0;
        }
        boolean ok = HotPotMinigames.respondPendingInvite(player, accept);
        source.sendSuccess(() -> Component.literal("[minigame] " + (ok ? (accept ? "accepted" : "declined") : "no_invite")), false);
        return ok ? 1 : 0;
    }

    private static int runMinigame(CommandSourceStack source, String modeStr, String foodStr, String trackStr, boolean invite) {
        var player = source.getPlayer();
        if (player == null) {
            return 0;
        }
        HotPotMinigameLogic.Mode mode = HotPotMinigameLogic.Mode.fromId(modeStr);
        boolean virtual = "virtual".equalsIgnoreCase(foodStr) || "v".equalsIgnoreCase(foodStr) || "true".equalsIgnoreCase(foodStr);
        Identifier trackId = trackStr == null || trackStr.isBlank()
            ? HotPotTracks.DEFAULT_TRACK_ID
            : Identifier.tryParse(trackStr.contains(":") ? trackStr : HotPot.MOD_ID + ":" + trackStr);
        return HotPotMinigames.startCommandChallenge(player, null, mode, virtual, trackId, invite) ? 1 : 0;
    }
}
