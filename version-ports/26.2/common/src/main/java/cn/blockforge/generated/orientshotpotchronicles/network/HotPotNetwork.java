// mryt233 改：0.4.2-beta 适配 26.2。
// 作者：mryt233；mryt233 改：26.2 同步配方列表。
package cn.blockforge.generated.orientshotpotchronicles.network;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.Config;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPot;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotTracks;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.RackRules;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.RecipeSync;
import cn.blockforge.orient.framework.loader.Framework;
import cn.blockforge.orient.framework.loader.ProtocolPolicy;
import com.google.gson.JsonParser;
import java.util.List;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/** 网络通道及配置、谱面、小游戏收发的唯一登记处。 */
public final class HotPotNetwork {
    private HotPotNetwork() { }

    public static void register() {
        var network = Framework.platform().network();
        // mryt233 改：仅 S2C，全量快照原子更换，服务端不等待确认。
        network.registerS2C(SyncRackRulesPayload.ID, SyncRackRulesPayload.CODEC,
            (payload, context) -> RackRules.acceptClient(payload.json()), ProtocolPolicy.OPTIONAL);
        network.registerS2C(ConfigPayload.ID, ConfigPayload.CODEC,
            (payload, context) -> acceptClient(payload), ProtocolPolicy.OPTIONAL);
        network.registerS2C(FramedConfigPayload.ID, FramedConfigPayload.CODEC,
            (payload, context) -> acceptClient(payload.snapshot()), ProtocolPolicy.OPTIONAL);
        network.registerC2S(ChopsticksAimPayload.ID, ChopsticksAimPayload.CODEC,
            (payload, context) -> payload.handle((ServerPlayer) context.player()), ProtocolPolicy.REQUIRED);
        network.registerC2S(OpenSauceRestockPayload.ID, OpenSauceRestockPayload.CODEC,
            (payload, context) -> payload.handle((ServerPlayer) context.player()), ProtocolPolicy.REQUIRED);
        // mryt233 改：新增总览储物请求，不改既有补货通道。
        network.registerC2S(OpenSauceStoragePayload.ID, OpenSauceStoragePayload.CODEC,
            (payload, context) -> payload.handle((ServerPlayer) context.player()), ProtocolPolicy.OPTIONAL);
        network.registerS2C(SyncTracksPayload.ID, SyncTracksPayload.CODEC,
            (payload, context) -> HotPotTracks.acceptClientJson(payload.json()), ProtocolPolicy.OPTIONAL);
        network.registerC2S(MinigameActionPayload.ID, MinigameActionPayload.CODEC,
            (payload, context) -> payload.handle((ServerPlayer) context.player()), ProtocolPolicy.REQUIRED);
        network.registerS2C(MinigameSyncPayload.ID, MinigameSyncPayload.CODEC,
            (payload, context) -> MinigameSyncPayload.clientReceiver.accept(payload.json()), ProtocolPolicy.OPTIONAL);
        // mryt233 改（2026-11-19）：表现通道可选，旧端按玩家回退原版事件。
        network.registerS2C(PotBreakEffectPayload.ID, PotBreakEffectPayload.CODEC,
            (payload, context) -> PotBreakEffectPayload.clientReceiver.accept(payload), ProtocolPolicy.OPTIONAL);
    }

    /** mryt233 改（2026-11-19）：一次效果只发给本维度区块观察者，状态在拆锅前捕获。 */
    public static void potBroken(net.minecraft.server.level.ServerLevel level,
                                 net.minecraft.core.BlockPos pos,
                                 net.minecraft.world.level.block.state.BlockState state,
                                 net.minecraft.world.level.block.state.BlockState potState) {
        var network = Framework.platform().network();
        var payload = new PotBreakEffectPayload(pos, net.minecraft.world.level.block.Block.getId(state));
        var legacyPos = net.minecraft.core.BlockPos.containing(
            cn.blockforge.generated.orientshotpotchronicles.hotpot.StoveBlock.potDropPoint(pos, state).add(0, -.25, 0));
        for (ServerPlayer player : level.getChunkSource().chunkMap.getPlayers(new net.minecraft.world.level.ChunkPos(pos.getX() >> 4, pos.getZ() >> 4), false)) {
            if (network.canSendTo(player, PotBreakEffectPayload.ID)) {
                network.sendToPlayer(player, payload);
            } else {
                player.connection.send(new net.minecraft.network.protocol.game.ClientboundLevelEventPacket(
                    net.minecraft.world.level.block.LevelEvent.PARTICLES_DESTROY_BLOCK,
                    legacyPos, net.minecraft.world.level.block.Block.getId(potState), false));
            }
        }
    }

    private static void acceptClient(ConfigPayload payload) {
        try {
            var parsed = JsonParser.parseString(payload.json());
            if (parsed.isJsonObject()) {
                Config.acceptServer(parsed.getAsJsonObject());
            } else {
                HotPot.LOGGER.warn("[hotpot] 客户端收到的配置不是 JSON 对象");
            }
        } catch (RuntimeException error) {
            HotPot.LOGGER.warn("[hotpot] 客户端收到的数值配置解析失败", error);
        }
        RecipeSync.accept(payload.recipes());
    }

    public static void sendConfig(ServerPlayer player) {
        MinecraftServer server = player.level().getServer();
        sendSnapshot(player, new ConfigPayload(Config.clientSyncSnapshot().toString(),
                server != null ? RecipeSync.snapshot(server) : List.of()));
    }

    // mryt233 改：登录和重载共用一次协商判断。按收件人选择，不能让整服跟随第一个玩家。
    private static void sendSnapshot(ServerPlayer player, ConfigPayload snapshot) {
        var network = Framework.platform().network();
        network.sendToPlayer(player, selectPayload(snapshot, network.canSendTo(player, FramedConfigPayload.ID)));
    }

    static CustomPacketPayload selectPayload(ConfigPayload snapshot, boolean supportsFrames) {
        return supportsFrames ? new FramedConfigPayload(snapshot) : snapshot;
    }

    public static void broadcast(MinecraftServer server) {
        if (server == null || server.getPlayerList() == null) return;
        ConfigPayload.resetWarnings(); // mryt233 改：重载后重新记录不兼容的配方。
        broadcastSnapshot(server.getPlayerList().getPlayers(), () -> RecipeSync.snapshot(server),
            HotPotNetwork::sendSnapshot);
    }

    static <T> void broadcastSnapshot(List<T> players,
            java.util.function.Supplier<List<net.minecraft.world.item.crafting.RecipeHolder<?>>> committedRecipes,
            java.util.function.BiConsumer<T,ConfigPayload> send) {
        if (players.isEmpty()) return;
        var payload = new ConfigPayload(Config.clientSyncSnapshot().toString(), List.copyOf(committedRecipes.get()));
        players.forEach(player -> send.accept(player, payload));
    }

    public static void sendRackRules(ServerPlayer player) {
        var network = Framework.platform().network();
        if (network.canSendTo(player, SyncRackRulesPayload.ID)) {
            network.sendToPlayer(player, new SyncRackRulesPayload(RackRules.wireSnapshot()));
        }
    }

    public static void broadcastRackRules(MinecraftServer server) {
        var players = server.getPlayerList(); // 首次标签装载早于专用服玩家列表初始化。
        if (players != null) players.getPlayers().forEach(HotPotNetwork::sendRackRules);
    }

    public static void sendTracks(ServerPlayer player) {
        if (player != null) {
            Framework.platform().network().sendToPlayer(player, new SyncTracksPayload(HotPotTracks.toNetworkJson()));
        }
    }

    public static void broadcastTracks(MinecraftServer server) {
        var players = server == null ? null : server.getPlayerList();
        if (players == null) return;
        var payload = new SyncTracksPayload(HotPotTracks.toNetworkJson());
        var net = Framework.platform().network();
        players.getPlayers().forEach(player -> net.sendToPlayer(player, payload));
    }

    public static void sendMinigameSync(ServerPlayer player, String json) {
        if (player != null && json != null) {
            Framework.platform().network().sendToPlayer(player, new MinigameSyncPayload(json));
        }
    }
}
