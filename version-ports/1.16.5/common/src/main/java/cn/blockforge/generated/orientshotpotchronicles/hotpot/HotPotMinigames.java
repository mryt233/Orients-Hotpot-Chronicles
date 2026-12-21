// mryt233 改：0.4.3-beta 适配 1.16.5。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import cn.blockforge.generated.orientshotpotchronicles.network.HotPotNetwork;
import cn.blockforge.generated.orientshotpotchronicles.network.MinigameActionPayload.Action;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * 火锅即时小游戏总控状态机与服务端会话（连打吃菜 + 4 轨音游多人对战）。作者：mryt233
 */
public final class HotPotMinigames {
    private static final Gson GSON = new GsonBuilder().create();
    private static final MinigameAuthority.Rooms<Invite, Session> ROOMS = new MinigameAuthority.Rooms<>();
    private static final Map<String, Integer> BEST_SCORES = new HashMap<>();
    private static int nextId = 1;
    private static long serverTicks = 0L;

    private HotPotMinigames() { }

    private static final class Invite {
        final int id;
        final UUID hostId;
        final String hostName;
        final ServerLevel level;
        final BlockPos potPos;
        final HotPotBlockEntity pot;
        final HotPotMinigameLogic.Mode mode;
        final boolean virtualPlate;
        final ResourceLocation trackId;
        final long createdTick;
        final long expiresTick;
        final MinigameAuthority.Replies replies;

        Invite(int id, ServerPlayer host, ServerLevel level, HotPotBlockEntity pot,
               HotPotMinigameLogic.Mode mode, boolean virtualPlate, ResourceLocation trackId, long now) {
            this.id = id;
            this.hostId = host.getUUID();
            this.hostName = host.getGameProfile().getName();
            this.level = level;
            this.pot = pot;
            this.potPos = pot.getBlockPos().immutable();
            this.mode = mode;
            this.virtualPlate = virtualPlate;
            this.trackId = trackId;
            this.createdTick = now;
            this.expiresTick = now + Config.minigameInviteTimeoutTicks();
            this.replies = new MinigameAuthority.Replies(id, hostId);
        }
    }

    private static final class Participant {
        final UUID uuid;
        final String name;
        int score;
        int combo;
        int maxCombo;
        int bites;
        int rushHits;
        int rateLimitedHits;
        long nextRateNotice;
        int perfects;
        int goods;
        int misses;
        boolean finishedRhythm;
        final Deque<Long> recentPressTicks = new ArrayDeque<>();
        final Set<Integer> judgedNotes = new HashSet<>();

        Participant(ServerPlayer player) {
            this.uuid = player.getUUID();
            this.name = player.getGameProfile().getName();
        }
    }

    private static final class Session {
        final int id;
        final UUID hostId;
        final ServerLevel level;
        final BlockPos potPos;
        final HotPotBlockEntity pot;
        final HotPotMinigameLogic.Mode mode;
        final boolean virtualPlate;
        final HotPotTracks.HotPotTrack track;
        // mryt233 改：已开局的判定窗口、速度限制与连击计分不受配置变化影响。
        final int maxCps = Config.minigameRushMaxCps(), hitsPerBite = Config.minigameRushHitsPerBite();
        final int perfect = Config.minigameRhythmPerfectMs(), good = Config.minigameRhythmGoodMs();
        final int miss = Config.minigameRhythmMissMs();
        final float comboMultiplier = Config.minigameRhythmComboMultiplier();
        final long startTick;
        final long endTick;
        final Map<UUID, Participant> players = new LinkedHashMap<>();
        boolean finished;
        boolean potCleared;
        long lastSyncTick;

        Session(int id, UUID hostId, ServerLevel level, HotPotBlockEntity pot, HotPotMinigameLogic.Mode mode,
                boolean virtualPlate, HotPotTracks.HotPotTrack track, long startTick) {
            this.id = id;
            this.hostId = hostId;
            this.level = level;
            this.pot = pot;
            this.potPos = pot.getBlockPos().immutable();
            this.mode = mode;
            this.virtualPlate = virtualPlate;
            this.track = track;
            this.startTick = startTick;
            long durTicks = mode == HotPotMinigameLogic.Mode.RUSH
                ? Config.minigameRushDurationTicks()
                : Math.max(80L, (long) Math.ceil((track != null ? track.durationMs() : 16000) / 50.0) + 10L);
            this.endTick = startTick + durTicks;
            this.lastSyncTick = startTick;
        }
    }

    public static void clearAll() {
        ROOMS.clear();
        BEST_SCORES.clear();
        nextId = 1;
        serverTicks = 0L;
    }

    public static void onPlayerLeave(ServerPlayer player) {
        if (player == null) {
            return;
        }
        UUID id = player.getUUID();
        Integer invId = ROOMS.invited.remove(id);
        if (invId != null) {
            Invite inv = ROOMS.invites.get(invId);
            if (inv != null) {
                if (inv.hostId.equals(id)) {
                    cancelInvite(inv, "房主已离开游戏", player.getServer());
                } else {
                    inv.replies.expire(id);
                    broadcastInvite(inv, player.getServer());
                }
            }
        }
        Integer sessId = ROOMS.playing.remove(id);
        if (sessId != null) {
            Session s = ROOMS.sessions.get(sessId);
            if (s != null && !s.finished) {
                s.players.remove(id);
                if (s.players.isEmpty()) {
                    ROOMS.sessions.remove(sessId);
                } else {
                    broadcastSession(s, "leave", player.getGameProfile().getName());
                }
            }
        }
    }

    public static void tick(MinecraftServer server) {
        if (server == null) {
            return;
        }
        serverTicks++;
        if (!gamesEnabled(server) && ROOMS.sessions.isEmpty()) return;

        // 1. 邀约超时与全员应战检查
        for (Invite inv : new ArrayList<>(ROOMS.invites.values())) {
            if (!validateInvite(inv, server)) continue;
            if (inv.replies.allAnswered() && inv.replies.acceptedCount() >= 2) {
                startFromInvite(inv, server);
                continue;
            }
            if (serverTicks >= inv.expiresTick) {
                if (inv.replies.acceptedCount() >= 2) {
                    startFromInvite(inv, server);
                } else {
                    cancelInvite(inv, "火锅挑战邀约已超时", server);
                }
                continue;
            }
            if ((inv.expiresTick - serverTicks) % 20 == 0) {
                broadcastInvite(inv, server);
            }
        }

        // 2. 进行中会话定时结算与状态广播
        for (Session s : new ArrayList<>(ROOMS.sessions.values())) {
            if (s.finished) {
                ROOMS.sessions.remove(s.id);
                continue;
            }
            if (!pruneSession(s, server)) continue;
            boolean timedOut = serverTicks >= s.endTick;
            boolean allRhythmDone = s.mode == HotPotMinigameLogic.Mode.RHYTHM
                && !s.players.isEmpty()
                && s.players.values().stream().allMatch(p -> p.finishedRhythm);
            if (timedOut || allRhythmDone) {
                finishSession(s, server);
                continue;
            }
            if (serverTicks - s.lastSyncTick >= 5L) {
                s.lastSyncTick = serverTicks;
                broadcastSession(s, "", "");
            }
        }
    }

    public static void handleAction(ServerPlayer player, Action action, BlockPos rawPos, int intArg, String strArg) {
        if (player == null || action == null) {
            return;
        }
        if (!validPlayer(player)) return;
        if ((action == Action.ACCEPT_INVITE || action == Action.DECLINE_INVITE || action == Action.START_INVITE_NOW)
            && !gamesEnabled(player.getServer())) return;
        ServerLevel level = player.getLevel();
        switch (action) {
            case START_SOLO : { startSoloOrInvite(player, level, rawPos, intArg, strArg, false); break; }
            case SEND_INVITE : { startSoloOrInvite(player, level, rawPos, intArg, strArg, true); break; }
            case ACCEPT_INVITE : { respondInvite(player, intArg, true); break; }
            case DECLINE_INVITE : { respondInvite(player, intArg, false); break; }
            case START_INVITE_NOW : { startInviteEarly(player, intArg); break; }
            case CANCEL : { cancelByPlayer(player, intArg); break; }
            case RUSH_PRESS : { handleRushPress(player, intArg); break; }
            case RHYTHM_HIT : { handleRhythmHit(player, intArg, strArg, true); break; }
            case RHYTHM_MISS : { handleRhythmHit(player, intArg, strArg, false); break; }
            case FORFEIT : { forfeitSession(player, intArg); break; }
        }
    }

    public static boolean startCommandChallenge(ServerPlayer player, BlockPos pos, HotPotMinigameLogic.Mode mode,
                                                boolean virtualPlate, ResourceLocation trackId, boolean invite) {
        return validPlayer(player) && mode != null && startSoloOrInvite(player, ((ServerLevel)player.level), pos, mode.ordinal(),
            (virtualPlate ? "v|" : "r|") + (trackId == null ? HotPotTracks.DEFAULT_TRACK_ID : trackId), invite);
    }

    public static boolean respondPendingInvite(ServerPlayer player, boolean accept) {
        if (!validPlayer(player) || !gamesEnabled(player.getServer())) return false;
        Integer invId = ROOMS.invited.get(player.getUUID());
        if (invId == null) {
            return false;
        }
        return respondInvite(player, invId, accept);
    }

    public static String statusSummary(ServerPlayer player) {
        if (player != null) {
            Integer sid = ROOMS.playing.get(player.getUUID());
            if (sid != null && ROOMS.sessions.containsKey(sid)) {
                Session s = ROOMS.sessions.get(sid);
                Participant p = s.players.get(player.getUUID());
                return "session#" + s.id + " mode=" + s.mode.id() + " virtual=" + s.virtualPlate
                    + " score=" + (p != null ? p.score : 0) + " bites=" + (p != null ? p.bites : 0)
                    + " remainingTicks=" + Math.max(0L, s.endTick - serverTicks);
            }
            Integer iid = ROOMS.invited.get(player.getUUID());
            if (iid != null && ROOMS.invites.containsKey(iid)) {
                Invite inv = ROOMS.invites.get(iid);
                return "invite#" + inv.id + " mode=" + inv.mode.id() + " accepted=" + inv.replies.acceptedCount()
                    + " remainingTicks=" + Math.max(0L, inv.expiresTick - serverTicks);
            }
        }
        return "idle (sessions=" + ROOMS.sessions.size() + ", invites=" + ROOMS.invites.size() + ")";
    }

    private static boolean startSoloOrInvite(ServerPlayer host, ServerLevel level, BlockPos rawPos,
                                             int modeOrd, String args, boolean invite) {
        if (!gamesEnabled(host.getServer())) {
            host.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent("text." + HotPot.MOD_ID + ".msg.minigame_disabled")
                .withStyle(ChatFormatting.YELLOW), true);
            return false;
        }
        if (ROOMS.playing.containsKey(host.getUUID()) || ROOMS.invited.containsKey(host.getUUID())) {
            host.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent("text." + HotPot.MOD_ID + ".msg.minigame_busy")
                .withStyle(ChatFormatting.YELLOW), true);
            return false;
        }

        HotPotBlockEntity be = resolvePot(level, host, rawPos);
        if (be == null) {
            host.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent("text." + HotPot.MOD_ID + ".msg.minigame_need_pot")
                .withStyle(ChatFormatting.RED), true);
            return false;
        }

        BlockPos potPos = be.getBlockPos();
        if (modeOrd != 0 && modeOrd != 1) return false;
        HotPotMinigameLogic.Mode mode = modeOrd == 1 ? HotPotMinigameLogic.Mode.RHYTHM : HotPotMinigameLogic.Mode.RUSH;
        boolean virtualPlate = false;
        ResourceLocation trackId = HotPotTracks.DEFAULT_TRACK_ID;
        if (args != null && !args.isEmpty()) {
            int sep = args.indexOf('|');
            if (sep >= 0) {
                virtualPlate = "v".equals(args.substring(0, sep));
                ResourceLocation parsed = ResourceLocation.tryParse(args.substring(sep + 1));
                if (parsed != null) {
                    trackId = parsed;
                }
            }
        }
        if (virtualPlate && !Config.minigameAllowVirtualPlate()) {
            virtualPlate = false;
            host.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent("text." + HotPot.MOD_ID + ".msg.minigame_virtual_disabled")
                .withStyle(ChatFormatting.YELLOW), false);
        }
        if (!virtualPlate && be.countCookedForMinigame() <= 0) {
            host.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent("text." + HotPot.MOD_ID + ".msg.minigame_no_cooked")
                .withStyle(ChatFormatting.RED), true);
            return false;
        }

        HotPotTracks.HotPotTrack track = mode == HotPotMinigameLogic.Mode.RHYTHM
            ? HotPotTracks.get(trackId, false) : null;
        if (mode == HotPotMinigameLogic.Mode.RHYTHM && track == null) {
            host.displayClientMessage(new net.minecraft.network.chat.TextComponent("未找到可用音游谱面"), true);
            return false;
        }

        if (!invite) {
            Session session = createSession(host.getUUID(), level, be, mode, virtualPlate, track, cn.blockforge.orient.framework.pure.Java8.list(host));
            broadcastSession(session, "start", host.getGameProfile().getName());
            return true;
        }

        // 创建 15 秒邀约，通知同桌 / 近距离玩家
        Invite inv = new Invite(nextId++, host, level, be, mode, virtualPlate, trackId, serverTicks);
        if (!ROOMS.reserve(host.getUUID(), inv.id)) return false;
        double range = Config.minigameInviteRange();
        AABB box = new AABB(potPos).inflate(range);
        List<ServerPlayer> nearby = level.getEntitiesOfClass(ServerPlayer.class, box,
            p -> p != host && p.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(potPos)) <= range * range && permittedPot(p, level, potPos) == be
                && !ROOMS.playing.containsKey(p.getUUID())
                && !ROOMS.invited.containsKey(p.getUUID()));
        for (ServerPlayer p : nearby) {
            if (ROOMS.reserve(p.getUUID(), inv.id)) inv.replies.offer(p.getUUID());
        }
        ROOMS.invites.put(inv.id, inv);
        broadcastInvite(inv, host.getServer());
        return true;
    }

    private static boolean respondInvite(ServerPlayer guest, int inviteId, boolean accept) {
        UUID uid = guest.getUUID();
        Invite inv = ROOMS.invites.get(inviteId);
        if (inv == null || !Integer.valueOf(inviteId).equals(ROOMS.invited.get(uid))
            || !inv.replies.pending(uid)) return false;
        if (!validateInvite(inv, guest.getServer()) || !inv.replies.pending(uid)) return false;
        if (accept && !inv.virtualPlate && inv.pot.countCookedForMinigame() <= 0) {
            cancelInvite(inv, "锅内熟食已空，无法开局", guest.getServer());
            return false;
        }
        if (!inv.replies.reply(uid, ROOMS.invited.get(uid), accept)) return false;
        if (!accept && ROOMS.invited.remove(uid, inv.id)) sendClear(guest, "已拒绝火锅挑战邀约");
        broadcastInvite(inv, guest.getServer());
        return true;
    }

    private static void startInviteEarly(ServerPlayer host, int inviteId) {
        Invite inv = ROOMS.invites.get(inviteId);
        if (inv != null && inv.hostId.equals(host.getUUID()) && inv.replies.acceptedCount() >= 2) {
            startFromInvite(inv, host.getServer());
        }
    }

    private static void cancelByPlayer(ServerPlayer player, int inviteId) {
        Invite inv = ROOMS.invites.get(inviteId);
        if (inv != null && inv.hostId.equals(player.getUUID()) && Integer.valueOf(inviteId).equals(ROOMS.invited.get(inv.hostId))) {
            cancelInvite(inv, "房主已取消邀约", player.getServer());
        }
    }

    private static boolean validateInvite(Invite inv, MinecraftServer server) {
        ServerPlayer host = server.getPlayerList().getPlayer(inv.hostId);
        if (!Integer.valueOf(inv.id).equals(ROOMS.invited.get(inv.hostId)) || permittedPot(host, inv.level, inv.potPos) != inv.pot) {
            cancelInvite(inv, "房主或锅已离场", server);
            return false;
        }
        for (UUID uid : inv.replies.members()) {
            if (uid.equals(inv.hostId) || !inv.replies.active(uid)) continue;
            ServerPlayer guest = server.getPlayerList().getPlayer(uid);
            if (!Integer.valueOf(inv.id).equals(ROOMS.invited.get(uid)) || permittedPot(guest, inv.level, inv.potPos) != inv.pot) {
                inv.replies.expire(uid);
                if (ROOMS.invited.remove(uid, inv.id) && guest != null) sendClear(guest, "已离开本次邀约");
            }
        }
        return true;
    }

    private static void startFromInvite(Invite inv, MinecraftServer server) {
        if (!validateInvite(inv, server)) return;
        if (inv.replies.acceptedCount() < 2 || (!inv.virtualPlate && inv.pot.countCookedForMinigame() <= 0)) {
            cancelInvite(inv, "当前没有足够的参与者或熟食", server);
            return;
        }
        ROOMS.invites.remove(inv.id);
        List<ServerPlayer> participants = new ArrayList<>();
        for (UUID uid : inv.replies.members()) {
            if (!ROOMS.invited.remove(uid, inv.id)) continue;
            ServerPlayer player = server.getPlayerList().getPlayer(uid);
            if (player == null) continue;
            if (inv.replies.accepted(uid)) participants.add(player);
            else sendClear(player, "对战已开始");
        }
        HotPotTracks.HotPotTrack track = inv.mode == HotPotMinigameLogic.Mode.RHYTHM
            ? HotPotTracks.get(inv.trackId, false) : null;
        Session session = createSession(inv.hostId, inv.level, inv.pot, inv.mode, inv.virtualPlate, track, participants);
        broadcastSession(session, "start", inv.hostName);
    }

    private static Session createSession(UUID hostId, ServerLevel level, HotPotBlockEntity pot, HotPotMinigameLogic.Mode mode,
                                         boolean virtualPlate, HotPotTracks.HotPotTrack track, List<ServerPlayer> members) {
        Session session = new Session(nextId++, hostId, level, pot, mode, virtualPlate, track, serverTicks);
        for (ServerPlayer sp : members) {
            session.players.put(sp.getUUID(), new Participant(sp));
            ROOMS.playing.put(sp.getUUID(), session.id);
        }
        ROOMS.sessions.put(session.id, session);
        return session;
    }

    private static void handleRushPress(ServerPlayer player, int sessionId) {
        Session s = ownedSession(player, sessionId);
        if (s == null || s.finished || s.mode != HotPotMinigameLogic.Mode.RUSH) {
            return;
        }
        Participant p = s.players.get(player.getUUID());
        if (p == null || !validateMember(s, player)) {
            return;
        }
        int maxCps = s.maxCps;
        if (!HotPotMinigameLogic.acceptRushPress(p.recentPressTicks, serverTicks, maxCps)) {
            p.rateLimitedHits++;
            p.combo = 0;
            if (serverTicks >= p.nextRateNotice) {
                p.nextRateNotice = serverTicks + 20;
                player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent("text." + HotPot.MOD_ID + ".config.help.minigame_rush_max_cps"), true);
            }
            return;
        }

        p.rushHits++;
        p.combo++;
        if (p.combo > p.maxCombo) {
            p.maxCombo = p.combo;
        }
        p.score += HotPotMinigameLogic.rushPressPoints(p.combo);

        int hitsPerBite = s.hitsPerBite;
        String feedback = "press";
        if (p.rushHits % hitsPerBite == 0) {
            p.bites++;
            if (s.virtualPlate) {
                p.score += HotPotMinigameLogic.rushBiteBonus(4);
                spawnPotParticles(s.level, s.potPos, ItemStack.EMPTY);
                s.level.playSound(null, s.potPos, SoundEvents.GENERIC_EAT, SoundSource.PLAYERS, 0.45F, 1.15F);
                feedback = "bite";
            } else {
                HotPotBlockEntity be = s.pot;
                ItemStack eaten = be.consumeOneCookedForMinigame(player);
                if (!eaten.isEmpty()) {
                    int nutrition = consumeFoodForPlayer(s.level, s.potPos, player, eaten);
                    p.score += HotPotMinigameLogic.rushBiteBonus(nutrition);
                    HotPotCriterion.fire(player, "minigame_rush_eat");
                    feedback = "bite";
                    if (be.countCookedForMinigame() <= 0) {
                        p.score += 150;
                        s.potCleared = true;
                        finishSession(s, player.getServer());
                        return;
                    }
                } else {
                    s.potCleared = true;
                    finishSession(s, player.getServer());
                    return;
                }
            }
        }
        broadcastSession(s, feedback, p.name);
    }

    private static void handleRhythmHit(ServerPlayer player, int sessionId, String rawArg, boolean isHit) {
        Session s = ownedSession(player, sessionId);
        if (s == null || s.finished || s.mode != HotPotMinigameLogic.Mode.RHYTHM || s.track == null) {
            return;
        }
        Participant p = s.players.get(player.getUUID());
        if (p == null || p.finishedRhythm || !validateMember(s, player)) {
            return;
        }
        if ("done".equals(rawArg)) {
            p.finishedRhythm = true;
            broadcastSession(s, "rhythm_done", p.name);
            return;
        }
        int noteIdx = -1;
        int clientElapsed = (int) ((serverTicks - s.startTick) * 50L);
        if (rawArg != null && !rawArg.isEmpty()) {
            int bar = rawArg.indexOf('|');
            try {
                if (bar >= 0) {
                    noteIdx = Integer.parseInt(rawArg.substring(0, bar));
                    clientElapsed = Integer.parseInt(rawArg.substring(bar + 1));
                } else {
                    noteIdx = Integer.parseInt(rawArg);
                }
            } catch (NumberFormatException ignored) {
                return;
            }
        }
        List<HotPotTracks.TrackNote> notes = s.track.notes();
        if (noteIdx < 0 || noteIdx >= notes.size() || !p.judgedNotes.add(noteIdx)) {
            return;
        }

        if (!isHit) {
            p.misses++;
            p.combo = 0;
            broadcastSession(s, "miss", p.name);
            return;
        }

        int serverElapsed = (int) ((serverTicks - s.startTick) * 50L);
        // 客户端精度只在与服务端时钟偏差 <= 350ms 时采纳，既允许毫秒级 Perfect 判定，又防止改时间作弊
        int effectiveElapsed = Math.abs(clientElapsed - serverElapsed) <= 350 ? clientElapsed : serverElapsed;
        int absDelta = Math.abs(effectiveElapsed - notes.get(noteIdx).timeMs());
        HotPotMinigameLogic.RhythmJudge judge = HotPotMinigameLogic.judgeTiming(absDelta,
            s.perfect, s.good, s.miss);

        if (judge == HotPotMinigameLogic.RhythmJudge.MISS) {
            p.misses++;
            p.combo = 0;
        } else {
            if (judge == HotPotMinigameLogic.RhythmJudge.PERFECT) {
                p.perfects++;
            } else {
                p.goods++;
            }
            p.combo++;
            if (p.combo > p.maxCombo) {
                p.maxCombo = p.combo;
            }
            int pts = HotPotMinigameLogic.rhythmPoints(judge, p.combo, s.comboMultiplier);
            p.score += pts;

            int totalHit = p.perfects + p.goods;
            if (totalHit == 1 || totalHit % 4 == 0) {
                p.bites++;
                if (s.virtualPlate) {
                    spawnPotParticles(s.level, s.potPos, ItemStack.EMPTY);
                } else {
                    HotPotBlockEntity be = s.pot;
                    ItemStack eaten = be.consumeOneCookedForMinigame(player);
                    if (!eaten.isEmpty()) {
                        consumeFoodForPlayer(s.level, s.potPos, player, eaten);
                        p.score += 30;
                    }
                }
            }
        }
        if (p.judgedNotes.size() >= notes.size()) {
            p.finishedRhythm = true;
        }
        broadcastSession(s, judge.id(), p.name);
    }

    private static void forfeitSession(ServerPlayer player, int sessionId) {
        Session s = ownedSession(player, sessionId);
        if (s == null) {
            return;
        }
        if (!ROOMS.playing.remove(player.getUUID(), s.id)) return;
        s.players.remove(player.getUUID());
        sendClear(player, "已退出本次小游戏");
        if (s.players.isEmpty()) {
            s.finished = true;
            ROOMS.sessions.remove(s.id);
        } else {
            broadcastSession(s, "forfeit", player.getGameProfile().getName());
        }
    }

    private static void finishSession(Session s, MinecraftServer server) {
        if (s.finished || !pruneSession(s, server)) return;
        s.finished = true;
        ROOMS.sessions.remove(s.id);

        List<Participant> ranked = new ArrayList<>(s.players.values());
        ranked.sort(Comparator.comparingInt((Participant p) -> p.score)
            .thenComparingInt((Participant p) -> p.maxCombo)
            .reversed());
        String winnerName = ranked.isEmpty() ? "" : ranked.get(0).name;
        boolean multiplayer = ranked.size() >= 2;
        String trackKey = s.mode == HotPotMinigameLogic.Mode.RUSH
            ? "rush" : (s.track != null ? s.track.id().toString() : "rhythm");

        for (Participant p : ranked) {
            ROOMS.playing.remove(p.uuid, s.id);
            String bestKey = p.uuid + "|" + s.mode.id() + "|" + trackKey + "|" + (s.virtualPlate ? "v" : "r");
            int prevBest = BEST_SCORES.getOrDefault(bestKey, 0);
            boolean isNewBest = p.score > prevBest && p.score > 0;
            if (isNewBest) {
                BEST_SCORES.put(bestKey, p.score);
            }
            int finalBest = Math.max(prevBest, p.score);

            ServerPlayer sp = server == null ? null : server.getPlayerList().getPlayer(p.uuid);
            if (sp != null) {
                if (s.mode == HotPotMinigameLogic.Mode.RUSH && p.score > 0) {
                    HotPotCriterion.fire(sp, "minigame_rush");
                }
                if (s.mode == HotPotMinigameLogic.Mode.RHYTHM && p.score > 0) {
                    HotPotCriterion.fire(sp, "minigame_rhythm");
                }
                if (multiplayer && p.score > 0) {
                    HotPotCriterion.fire(sp, "minigame_table_feast");
                }
                if (sp.getVehicle() instanceof SeatEntity) {
                    HotPotCriterion.fire(sp, "eat_seated");
                    HotPotCriterion.fire(sp, "eat_seated_bench");
                }
                JsonObject env = new JsonObject();
                env.addProperty("kind", "result");
                env.addProperty("sessionId", s.id);
                env.addProperty("mode", s.mode.id());
                env.addProperty("virtualPlate", s.virtualPlate);
                env.addProperty("trackId", s.track != null ? s.track.id().toString() : "");
                env.addProperty("potCleared", s.potCleared);
                env.addProperty("multiplayer", multiplayer);
                env.addProperty("isNewBest", isNewBest);
                env.addProperty("bestScore", finalBest);
                env.addProperty("winnerName", winnerName);
                env.add("leaderboard", serializeLeaderboard(ranked));
                HotPotNetwork.sendMinigameSync(sp, GSON.toJson(env));

                if (multiplayer) {
                    sp.displayClientMessage(new net.minecraft.network.chat.TextComponent(
                        "[火锅对决] 冠军: " + winnerName + " | 你的得分: " + p.score
                            + (s.potCleared ? "（全锅清盘！）" : ""))
                        .withStyle(ChatFormatting.GOLD), false);
                } else {
                    sp.displayClientMessage(new net.minecraft.network.chat.TextComponent(
                        "[火锅挑战] 得分: " + p.score + (isNewBest ? "（新纪录！）" : "（最佳: " + finalBest + "）"))
                        .withStyle(ChatFormatting.GOLD), true);
                }
            }
        }
        s.level.playSound(null, s.potPos, SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.55F, 1.2F);
    }

    private static int consumeFoodForPlayer(ServerLevel level, BlockPos potPos, ServerPlayer player, ItemStack eaten) {
        FoodProperties food = ConfiguredFoodItem.food(eaten);
        boolean fallbackFood = food == null;
        if (fallbackFood) {
            food = new FoodProperties.Builder().nutrition(2).saturationMod(0.3F).build();
        }
        ItemStack copy = eaten.copy();
        DippingSauceItem.dipFromHands(player, copy);
        HotPotHooks.onEating(level, player, copy);
        player.eat(level, copy);
        if (fallbackFood && !eaten.isEdible()) {
            player.getFoodData().eat(food.getNutrition(), food.getSaturationModifier());
        }
        if (!player.abilities.instabuild && eaten.getItem().hasCraftingRemainingItem()) {
            player.inventory.placeItemBackInInventory(level, new ItemStack(eaten.getItem().getCraftingRemainingItem()));
        }
        HotPotCriterion.fire(player, "minigame_eat");
        if (player.getVehicle() instanceof SeatEntity) {
            HotPotCriterion.fire(player, "eat_seated");
            HotPotCriterion.fire(player, "eat_seated_bench");
        }
        spawnPotParticles(level, potPos, eaten);
        level.playSound(null, potPos, SoundEvents.GENERIC_EAT, SoundSource.PLAYERS, 0.45F, 1.1F);
        return food.getNutrition();
    }

    private static void spawnPotParticles(ServerLevel level, BlockPos potPos, ItemStack food) {
        double cx = potPos.getX() + 0.5;
        double cy = potPos.getY() + 0.95;
        double cz = potPos.getZ() + 0.5;
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, cx, cy, cz, 5, 0.22, 0.16, 0.22, 0.03);
        level.sendParticles(ParticleTypes.FLAME, cx, cy - 0.1, cz, 4, 0.2, 0.1, 0.2, 0.015);
        ItemStack icon = food.isEmpty() ? new ItemStack(Items.COOKED_BEEF) : cn.blockforge.orient.framework.compat.LegacyGame.copyCount(food, 1);
        level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, icon), cx, cy + 0.1, cz, 6, 0.18, 0.12, 0.18, 0.05);
    }

    private static void cancelInvite(Invite inv, String reason, MinecraftServer server) {
        ROOMS.invites.remove(inv.id);
        for (UUID uid : inv.replies.members()) {
            if (!ROOMS.invited.remove(uid, inv.id) || server == null) continue;
            ServerPlayer p = server.getPlayerList().getPlayer(uid);
            if (p != null) sendClear(p, reason);
        }
    }

    private static void broadcastInvite(Invite inv, MinecraftServer server) {
        if (server == null) {
            return;
        }
        long remaining = Math.max(0L, inv.expiresTick - serverTicks);
        JsonArray acceptedNames = new JsonArray();
        for (UUID uid : inv.replies.members()) {
            if (!inv.replies.accepted(uid)) continue;
            ServerPlayer p = server.getPlayerList().getPlayer(uid);
            acceptedNames.add(p != null ? p.getGameProfile().getName() : uid.toString().substring(0, 6));
        }
        JsonArray targetNames = new JsonArray();
        for (UUID uid : inv.replies.members()) {
            if (uid.equals(inv.hostId)) continue;
            ServerPlayer p = server.getPlayerList().getPlayer(uid);
            targetNames.add(p != null ? p.getGameProfile().getName() : uid.toString().substring(0, 6));
        }

        for (UUID uid : inv.replies.members()) {
            if (!inv.replies.active(uid) || !Integer.valueOf(inv.id).equals(ROOMS.invited.get(uid))) continue;
            ServerPlayer sp = server.getPlayerList().getPlayer(uid);
            if (sp == null) {
                continue;
            }
            JsonObject obj = new JsonObject();
            obj.addProperty("kind", "invite");
            obj.addProperty("inviteId", inv.id);
            obj.addProperty("hostName", inv.hostName);
            obj.addProperty("isHost", inv.hostId.equals(uid));
            obj.addProperty("acceptedBySelf", inv.replies.accepted(uid));
            obj.addProperty("potX", inv.potPos.getX());
            obj.addProperty("potY", inv.potPos.getY());
            obj.addProperty("potZ", inv.potPos.getZ());
            obj.addProperty("mode", inv.mode.id());
            obj.addProperty("virtualPlate", inv.virtualPlate);
            obj.addProperty("trackId", inv.trackId.toString());
            obj.addProperty("remainingTicks", remaining);
            obj.addProperty("totalTicks", inv.expiresTick - inv.createdTick);
            obj.add("acceptedNames", acceptedNames);
            obj.add("targetNames", targetNames);
            HotPotNetwork.sendMinigameSync(sp, GSON.toJson(obj));
        }
    }

    private static void broadcastSession(Session s, String feedbackType, String feedbackPlayer) {
        MinecraftServer server = s.level.getServer();
        if (server == null || !pruneSession(s, server)) return;
        List<Participant> ranked = new ArrayList<>(s.players.values());
        ranked.sort(Comparator.comparingInt((Participant p) -> p.score)
            .thenComparingInt((Participant p) -> p.maxCombo)
            .reversed());

        JsonObject obj = new JsonObject();
        obj.addProperty("kind", "session");
        obj.addProperty("sessionId", s.id);
        obj.addProperty("potX", s.potPos.getX());
        obj.addProperty("potY", s.potPos.getY());
        obj.addProperty("potZ", s.potPos.getZ());
        obj.addProperty("mode", s.mode.id());
        obj.addProperty("virtualPlate", s.virtualPlate);
        obj.addProperty("trackId", s.track != null ? s.track.id().toString() : "");
        if (s.track != null) {
            // mryt233 改：只在开局首包发送本局曲谱，旧客户端仍可按原 trackId 处理。
            if ("start".equals(feedbackType)) obj.add("track", s.track.toJson());
            obj.addProperty("perfectMs", s.perfect);
            obj.addProperty("goodMs", s.good);
            obj.addProperty("missMs", s.miss);
        }
        obj.addProperty("elapsedTicks", Math.max(0L, serverTicks - s.startTick));
        obj.addProperty("remainingTicks", Math.max(0L, s.endTick - serverTicks));
        obj.addProperty("totalTicks", Math.max(1L, s.endTick - s.startTick));
        obj.addProperty("cookedRemaining", s.virtualPlate ? -1 : s.pot.countCookedForMinigame());
        obj.addProperty("feedbackType", feedbackType == null ? "" : feedbackType);
        obj.addProperty("feedbackPlayer", feedbackPlayer == null ? "" : feedbackPlayer);
        obj.add("leaderboard", serializeLeaderboard(ranked));

        String payload = GSON.toJson(obj);
        for (Participant p : ranked) {
            ServerPlayer sp = server.getPlayerList().getPlayer(p.uuid);
            if (sp != null) {
                HotPotNetwork.sendMinigameSync(sp, payload);
            }
        }
    }

    private static JsonArray serializeLeaderboard(List<Participant> ranked) {
        JsonArray arr = new JsonArray();
        for (Participant p : ranked) {
            JsonObject row = new JsonObject();
            row.addProperty("name", p.name);
            row.addProperty("score", p.score);
            row.addProperty("combo", p.combo);
            row.addProperty("maxCombo", p.maxCombo);
            row.addProperty("bites", p.bites);
            row.addProperty("perfects", p.perfects);
            row.addProperty("goods", p.goods);
            row.addProperty("misses", p.misses);
            row.addProperty("rateLimitedHits", p.rateLimitedHits);
            arr.add(row);
        }
        return arr;
    }

    private static void sendClear(ServerPlayer player, String reason) {
        JsonObject obj = new JsonObject();
        obj.addProperty("kind", "clear");
        obj.addProperty("reason", reason == null ? "" : reason);
        HotPotNetwork.sendMinigameSync(player, GSON.toJson(obj));
    }

    private static Session ownedSession(ServerPlayer player, int expected) {
        return Integer.valueOf(expected).equals(ROOMS.playing.get(player.getUUID())) ? ROOMS.sessions.get(expected) : null;
    }

    public static void onConfigChanged(MinecraftServer server) {
        if (server != null) gamesEnabled(server);
    }

    private static boolean gamesEnabled(MinecraftServer server) {
        return server != null && ROOMS.enabled(Config.minigamesEnabled(), uid -> {
            ServerPlayer player = server.getPlayerList().getPlayer(uid);
            if (player != null) sendClear(player, "小游戏已关闭");
        });
    }

    private static boolean validPlayer(ServerPlayer p) {
        return p != null && p.connection != null && p.connection.connection.isConnected() && p.isAlive()
            && !p.removed && !p.isSpectator() && p.getServer() != null
            && p.getServer().getPlayerList().getPlayer(p.getUUID()) == p;
    }

    private static boolean validateMember(Session s, ServerPlayer p) {
        if (permittedPot(p, s.level, s.potPos) == s.pot) return true;
        removeMember(s, p.getUUID(), p);
        return false;
    }

    private static void removeMember(Session s, UUID uid, ServerPlayer p) {
        s.players.remove(uid);
        if (ROOMS.playing.remove(uid, s.id) && p != null) sendClear(p, "已离开本次小游戏");
        if (s.players.isEmpty()) {
            s.finished = true;
            ROOMS.sessions.remove(s.id);
        }
    }

    private static boolean pruneSession(Session s, MinecraftServer server) {
        for (UUID uid : new ArrayList<>(s.players.keySet())) {
            ServerPlayer p = server.getPlayerList().getPlayer(uid);
            if (!Integer.valueOf(s.id).equals(ROOMS.playing.get(uid)) || permittedPot(p, s.level, s.potPos) != s.pot) {
                removeMember(s, uid, p);
            }
        }
        return !s.players.isEmpty();
    }

    private static <T> T readAt(ServerPlayer p, ServerLevel level, BlockPos pos, Supplier<T> read) {
        if (p == null || pos == null) return null;
        return MinigameAuthority.accessible(validPlayer(p), ((ServerLevel)p.level) == level,
            p.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(pos)) <= 64 && cn.blockforge.orient.framework.compat.PlayerCompat.canInteractWithBlock(p, pos, 1.0),
            () -> level.hasChunkAt(pos), () -> level.mayInteract(p, pos), read);
    }

    private static HotPotBlockEntity permittedPot(ServerPlayer p, ServerLevel level, BlockPos pos) {
        return readAt(p, level, pos, () -> { final Object[] orient$subject1 = new Object[1];
return (orient$subject1[0] = level.getBlockEntity(pos)) instanceof HotPotBlockEntity
            && !((HotPotBlockEntity) orient$subject1[0]).isRemoved() && ((HotPotBlockEntity) orient$subject1[0]).hasPot() ? ((HotPotBlockEntity) orient$subject1[0]) : null; });
    }

    private static HotPotBlockEntity resolvePot(ServerLevel level, ServerPlayer p, BlockPos rawPos) {
        if (rawPos != null && !BlockPos.ZERO.equals(rawPos)) {
            BlockPos base = readAt(p, level, rawPos, () ->
                level.getBlockState(rawPos).getBlock() instanceof StoveTopBlock ? rawPos.below() : rawPos);
            return base == null ? null : permittedPot(p, level, base);
        }
        BlockPos around = new BlockPos(p.getX(), p.getY() + 0.5, p.getZ());
        HotPotBlockEntity nearest = null;
        double best = Double.MAX_VALUE;
        for (BlockPos candidate : BlockPos.betweenClosed(around.offset(-5, -2, -5), around.offset(5, 2, 5))) {
            double d = p.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(candidate));
            if (d >= best) continue;
            HotPotBlockEntity pot = permittedPot(p, level, candidate);
            if (pot != null) { nearest = pot; best = d; }
        }
        return nearest;
    }
}
