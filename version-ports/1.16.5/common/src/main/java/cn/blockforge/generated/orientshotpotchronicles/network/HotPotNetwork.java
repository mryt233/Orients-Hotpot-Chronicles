// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.network;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.Config;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPot;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotTracks;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.RackRules;
import cn.blockforge.orient.framework.loader.Framework;
import cn.blockforge.orient.framework.loader.ProtocolPolicy;
import com.google.gson.JsonParser;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/** 网络通道及配置、谱面、小游戏收发的唯一登记处。 */
public final class HotPotNetwork {
    private HotPotNetwork() { }

    public static void register() {
        cn.blockforge.orient.framework.loader.NetworkApi network = Framework.platform().network();
        // mryt233 改：规则快照独立走可选单向通道，不改变原协议或阻拦服务端存取。
        network.registerS2C(SyncRackRulesPayload.ID, SyncRackRulesPayload.CODEC,
            (payload, context) -> RackRules.acceptClient(payload.json()), ProtocolPolicy.OPTIONAL);
        network.registerS2C(ConfigPayload.ID, ConfigPayload.CODEC,
            (payload, context) -> acceptClient(payload), ProtocolPolicy.OPTIONAL);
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
        cn.blockforge.orient.framework.loader.NetworkApi network = Framework.platform().network();
        cn.blockforge.generated.orientshotpotchronicles.network.PotBreakEffectPayload payload = new PotBreakEffectPayload(pos, net.minecraft.world.level.block.Block.getId(state));
        net.minecraft.core.BlockPos legacyPos = new net.minecraft.core.BlockPos(
            cn.blockforge.generated.orientshotpotchronicles.hotpot.StoveBlock.potDropPoint(pos, state).add(0, -.25, 0));
        level.getChunkSource().chunkMap.getPlayers(new net.minecraft.world.level.ChunkPos(pos), false).forEach(player -> {
            if (network.canSendTo(player, PotBreakEffectPayload.ID)) {
                network.sendToPlayer(player, payload);
            } else {
                player.connection.send(new net.minecraft.network.protocol.game.ClientboundLevelEventPacket(
                    cn.blockforge.orient.framework.compat.LegacyGame.BREAK_PARTICLES,
                    legacyPos, net.minecraft.world.level.block.Block.getId(potState), false));
            }
        });
    }

    private static void acceptClient(ConfigPayload payload) {
        try {
            com.google.gson.JsonElement parsed = cn.blockforge.orient.framework.pure.LegacyJson.parse(payload.json());
            if (parsed.isJsonObject()) Config.acceptServer(parsed.getAsJsonObject());
            else HotPot.LOGGER.warn("[hotpot] 客户端收到的配置不是 JSON 对象");
        } catch (RuntimeException error) {
            HotPot.LOGGER.warn("[hotpot] 客户端收到的数值配置解析失败", error);
        }
    }

    public static void sendConfig(ServerPlayer player) {
        Framework.platform().network().sendToPlayer(player, new ConfigPayload(Config.clientSyncSnapshot().toString()));
    }

    public static void broadcast(MinecraftServer server) {
        // mryt233 改：首次重载可早于专用服的玩家列表初始化。
        net.minecraft.server.players.PlayerList players = server == null ? null : server.getPlayerList();
        if (players == null) return;
        cn.blockforge.generated.orientshotpotchronicles.network.ConfigPayload payload = new ConfigPayload(Config.clientSyncSnapshot().toString());
        cn.blockforge.orient.framework.loader.NetworkApi channel = Framework.platform().network();
        players.getPlayers().forEach(player -> channel.sendToPlayer(player, payload));
    }

    public static void sendRackRules(ServerPlayer player) {
        cn.blockforge.orient.framework.loader.NetworkApi network = Framework.platform().network();
        if (network.canSendTo(player, SyncRackRulesPayload.ID)) {
            network.sendToPlayer(player, new SyncRackRulesPayload(RackRules.wireSnapshot()));
        }
    }

    public static void broadcastRackRules(MinecraftServer server) {
        net.minecraft.server.players.PlayerList players = server.getPlayerList(); // 首次标签加载时玩家列表可能尚未初始化。
        if (players != null) players.getPlayers().forEach(HotPotNetwork::sendRackRules);
    }

    public static void sendTracks(ServerPlayer player) {
        if (player != null) {
            Framework.platform().network().sendToPlayer(player, new SyncTracksPayload(HotPotTracks.toNetworkJson()));
        }
    }

    public static void broadcastTracks(MinecraftServer server) {
        net.minecraft.server.players.PlayerList players = server == null ? null : server.getPlayerList();
        if (players == null) return;
        cn.blockforge.generated.orientshotpotchronicles.network.SyncTracksPayload payload = new SyncTracksPayload(HotPotTracks.toNetworkJson());
        cn.blockforge.orient.framework.loader.NetworkApi net = Framework.platform().network();
        players.getPlayers().forEach(player -> net.sendToPlayer(player, payload));
    }

    public static void sendMinigameSync(ServerPlayer player, String json) {
        if (player != null && json != null) {
            Framework.platform().network().sendToPlayer(player, new MinigameSyncPayload(json));
        }
    }
}
