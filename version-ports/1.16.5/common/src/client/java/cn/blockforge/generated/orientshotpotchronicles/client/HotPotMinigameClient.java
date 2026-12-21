// mryt233 改：0.4.3-beta 适配 1.16.5。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.Config;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPot;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotBlockEntity;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotMinigameLogic;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotTracks;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.SeatEntity;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.StoveTopBlock;
import cn.blockforge.generated.orientshotpotchronicles.network.MinigameActionPayload;
import cn.blockforge.generated.orientshotpotchronicles.network.MinigameActionPayload.Action;
import cn.blockforge.orient.framework.client.ClientNetwork;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import cn.blockforge.orient.framework.client.LegacyGui;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.BlockHitResult;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** 客户端火锅小游戏 HUD 弹窗、音序音效播放与网络状态管理。作者：mryt233 */
public final class HotPotMinigameClient {
    public static final class PlayerRow {
        private final java.lang.String name;
        private final int score;
        private final int combo;
        private final int maxCombo;
        private final int bites;
        private final int perfects;
        private final int goods;
        private final int misses;
        private final int rateLimitedHits;
        public PlayerRow(java.lang.String name, int score, int combo, int maxCombo, int bites, int perfects, int goods, int misses, int rateLimitedHits) {
            this.name = name;
            this.score = score;
            this.combo = combo;
            this.maxCombo = maxCombo;
            this.bites = bites;
            this.perfects = perfects;
            this.goods = goods;
            this.misses = misses;
            this.rateLimitedHits = rateLimitedHits;
        }
        public java.lang.String name() { return name; }
        public int score() { return score; }
        public int combo() { return combo; }
        public int maxCombo() { return maxCombo; }
        public int bites() { return bites; }
        public int perfects() { return perfects; }
        public int goods() { return goods; }
        public int misses() { return misses; }
        public int rateLimitedHits() { return rateLimitedHits; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            PlayerRow value = (PlayerRow) other;
            return true && java.util.Objects.equals(name, value.name) && java.util.Objects.equals(score, value.score) && java.util.Objects.equals(combo, value.combo) && java.util.Objects.equals(maxCombo, value.maxCombo) && java.util.Objects.equals(bites, value.bites) && java.util.Objects.equals(perfects, value.perfects) && java.util.Objects.equals(goods, value.goods) && java.util.Objects.equals(misses, value.misses) && java.util.Objects.equals(rateLimitedHits, value.rateLimitedHits);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(name);
            hash = 31 * hash + java.util.Objects.hashCode(score);
            hash = 31 * hash + java.util.Objects.hashCode(combo);
            hash = 31 * hash + java.util.Objects.hashCode(maxCombo);
            hash = 31 * hash + java.util.Objects.hashCode(bites);
            hash = 31 * hash + java.util.Objects.hashCode(perfects);
            hash = 31 * hash + java.util.Objects.hashCode(goods);
            hash = 31 * hash + java.util.Objects.hashCode(misses);
            hash = 31 * hash + java.util.Objects.hashCode(rateLimitedHits);
            return hash;
        }
        @Override public String toString() { return "PlayerRow[" + "name=" + name + ", score=" + score + ", combo=" + combo + ", maxCombo=" + maxCombo + ", bites=" + bites + ", perfects=" + perfects + ", goods=" + goods + ", misses=" + misses + ", rateLimitedHits=" + rateLimitedHits + "]"; }
 }

    public static final class InviteState {
        private final int inviteId;
        private final java.lang.String hostName;
        private final boolean isHost;
        private final boolean acceptedBySelf;
        private final net.minecraft.core.BlockPos potPos;
        private final cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotMinigameLogic.Mode mode;
        private final boolean virtualPlate;
        private final net.minecraft.resources.ResourceLocation trackId;
        private final int remainingTicks;
        private final int totalTicks;
        private final java.util.List<java.lang.String> acceptedNames;
        private final java.util.List<java.lang.String> targetNames;
        private final long receivedMs;
        public InviteState(int inviteId, java.lang.String hostName, boolean isHost, boolean acceptedBySelf, net.minecraft.core.BlockPos potPos, cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotMinigameLogic.Mode mode, boolean virtualPlate, net.minecraft.resources.ResourceLocation trackId, int remainingTicks, int totalTicks, java.util.List<java.lang.String> acceptedNames, java.util.List<java.lang.String> targetNames, long receivedMs) {
            this.inviteId = inviteId;
            this.hostName = hostName;
            this.isHost = isHost;
            this.acceptedBySelf = acceptedBySelf;
            this.potPos = potPos;
            this.mode = mode;
            this.virtualPlate = virtualPlate;
            this.trackId = trackId;
            this.remainingTicks = remainingTicks;
            this.totalTicks = totalTicks;
            this.acceptedNames = acceptedNames;
            this.targetNames = targetNames;
            this.receivedMs = receivedMs;
        }
        public int inviteId() { return inviteId; }
        public java.lang.String hostName() { return hostName; }
        public boolean isHost() { return isHost; }
        public boolean acceptedBySelf() { return acceptedBySelf; }
        public net.minecraft.core.BlockPos potPos() { return potPos; }
        public cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotMinigameLogic.Mode mode() { return mode; }
        public boolean virtualPlate() { return virtualPlate; }
        public net.minecraft.resources.ResourceLocation trackId() { return trackId; }
        public int remainingTicks() { return remainingTicks; }
        public int totalTicks() { return totalTicks; }
        public java.util.List<java.lang.String> acceptedNames() { return acceptedNames; }
        public java.util.List<java.lang.String> targetNames() { return targetNames; }
        public long receivedMs() { return receivedMs; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            InviteState value = (InviteState) other;
            return true && java.util.Objects.equals(inviteId, value.inviteId) && java.util.Objects.equals(hostName, value.hostName) && java.util.Objects.equals(isHost, value.isHost) && java.util.Objects.equals(acceptedBySelf, value.acceptedBySelf) && java.util.Objects.equals(potPos, value.potPos) && java.util.Objects.equals(mode, value.mode) && java.util.Objects.equals(virtualPlate, value.virtualPlate) && java.util.Objects.equals(trackId, value.trackId) && java.util.Objects.equals(remainingTicks, value.remainingTicks) && java.util.Objects.equals(totalTicks, value.totalTicks) && java.util.Objects.equals(acceptedNames, value.acceptedNames) && java.util.Objects.equals(targetNames, value.targetNames) && java.util.Objects.equals(receivedMs, value.receivedMs);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(inviteId);
            hash = 31 * hash + java.util.Objects.hashCode(hostName);
            hash = 31 * hash + java.util.Objects.hashCode(isHost);
            hash = 31 * hash + java.util.Objects.hashCode(acceptedBySelf);
            hash = 31 * hash + java.util.Objects.hashCode(potPos);
            hash = 31 * hash + java.util.Objects.hashCode(mode);
            hash = 31 * hash + java.util.Objects.hashCode(virtualPlate);
            hash = 31 * hash + java.util.Objects.hashCode(trackId);
            hash = 31 * hash + java.util.Objects.hashCode(remainingTicks);
            hash = 31 * hash + java.util.Objects.hashCode(totalTicks);
            hash = 31 * hash + java.util.Objects.hashCode(acceptedNames);
            hash = 31 * hash + java.util.Objects.hashCode(targetNames);
            hash = 31 * hash + java.util.Objects.hashCode(receivedMs);
            return hash;
        }
        @Override public String toString() { return "InviteState[" + "inviteId=" + inviteId + ", hostName=" + hostName + ", isHost=" + isHost + ", acceptedBySelf=" + acceptedBySelf + ", potPos=" + potPos + ", mode=" + mode + ", virtualPlate=" + virtualPlate + ", trackId=" + trackId + ", remainingTicks=" + remainingTicks + ", totalTicks=" + totalTicks + ", acceptedNames=" + acceptedNames + ", targetNames=" + targetNames + ", receivedMs=" + receivedMs + "]"; }
 }

    public static final class SessionState {
        private final int sessionId;
        private final net.minecraft.core.BlockPos potPos;
        private final cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotMinigameLogic.Mode mode;
        private final boolean virtualPlate;
        private final net.minecraft.resources.ResourceLocation trackId;
        private final int elapsedTicks;
        private final int remainingTicks;
        private final int totalTicks;
        private final int cookedRemaining;
        private final java.lang.String feedbackType;
        private final java.lang.String feedbackPlayer;
        private final java.util.List<cn.blockforge.generated.orientshotpotchronicles.client.HotPotMinigameClient.PlayerRow> leaderboard;
        public SessionState(int sessionId, net.minecraft.core.BlockPos potPos, cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotMinigameLogic.Mode mode, boolean virtualPlate, net.minecraft.resources.ResourceLocation trackId, int elapsedTicks, int remainingTicks, int totalTicks, int cookedRemaining, java.lang.String feedbackType, java.lang.String feedbackPlayer, java.util.List<cn.blockforge.generated.orientshotpotchronicles.client.HotPotMinigameClient.PlayerRow> leaderboard) {
            this.sessionId = sessionId;
            this.potPos = potPos;
            this.mode = mode;
            this.virtualPlate = virtualPlate;
            this.trackId = trackId;
            this.elapsedTicks = elapsedTicks;
            this.remainingTicks = remainingTicks;
            this.totalTicks = totalTicks;
            this.cookedRemaining = cookedRemaining;
            this.feedbackType = feedbackType;
            this.feedbackPlayer = feedbackPlayer;
            this.leaderboard = leaderboard;
        }
        public int sessionId() { return sessionId; }
        public net.minecraft.core.BlockPos potPos() { return potPos; }
        public cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotMinigameLogic.Mode mode() { return mode; }
        public boolean virtualPlate() { return virtualPlate; }
        public net.minecraft.resources.ResourceLocation trackId() { return trackId; }
        public int elapsedTicks() { return elapsedTicks; }
        public int remainingTicks() { return remainingTicks; }
        public int totalTicks() { return totalTicks; }
        public int cookedRemaining() { return cookedRemaining; }
        public java.lang.String feedbackType() { return feedbackType; }
        public java.lang.String feedbackPlayer() { return feedbackPlayer; }
        public java.util.List<cn.blockforge.generated.orientshotpotchronicles.client.HotPotMinigameClient.PlayerRow> leaderboard() { return leaderboard; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            SessionState value = (SessionState) other;
            return true && java.util.Objects.equals(sessionId, value.sessionId) && java.util.Objects.equals(potPos, value.potPos) && java.util.Objects.equals(mode, value.mode) && java.util.Objects.equals(virtualPlate, value.virtualPlate) && java.util.Objects.equals(trackId, value.trackId) && java.util.Objects.equals(elapsedTicks, value.elapsedTicks) && java.util.Objects.equals(remainingTicks, value.remainingTicks) && java.util.Objects.equals(totalTicks, value.totalTicks) && java.util.Objects.equals(cookedRemaining, value.cookedRemaining) && java.util.Objects.equals(feedbackType, value.feedbackType) && java.util.Objects.equals(feedbackPlayer, value.feedbackPlayer) && java.util.Objects.equals(leaderboard, value.leaderboard);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(sessionId);
            hash = 31 * hash + java.util.Objects.hashCode(potPos);
            hash = 31 * hash + java.util.Objects.hashCode(mode);
            hash = 31 * hash + java.util.Objects.hashCode(virtualPlate);
            hash = 31 * hash + java.util.Objects.hashCode(trackId);
            hash = 31 * hash + java.util.Objects.hashCode(elapsedTicks);
            hash = 31 * hash + java.util.Objects.hashCode(remainingTicks);
            hash = 31 * hash + java.util.Objects.hashCode(totalTicks);
            hash = 31 * hash + java.util.Objects.hashCode(cookedRemaining);
            hash = 31 * hash + java.util.Objects.hashCode(feedbackType);
            hash = 31 * hash + java.util.Objects.hashCode(feedbackPlayer);
            hash = 31 * hash + java.util.Objects.hashCode(leaderboard);
            return hash;
        }
        @Override public String toString() { return "SessionState[" + "sessionId=" + sessionId + ", potPos=" + potPos + ", mode=" + mode + ", virtualPlate=" + virtualPlate + ", trackId=" + trackId + ", elapsedTicks=" + elapsedTicks + ", remainingTicks=" + remainingTicks + ", totalTicks=" + totalTicks + ", cookedRemaining=" + cookedRemaining + ", feedbackType=" + feedbackType + ", feedbackPlayer=" + feedbackPlayer + ", leaderboard=" + leaderboard + "]"; }
 }

    public static final class ResultState {
        private final int sessionId;
        private final cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotMinigameLogic.Mode mode;
        private final boolean virtualPlate;
        private final net.minecraft.resources.ResourceLocation trackId;
        private final boolean potCleared;
        private final boolean multiplayer;
        private final boolean isNewBest;
        private final int bestScore;
        private final java.lang.String winnerName;
        private final java.util.List<cn.blockforge.generated.orientshotpotchronicles.client.HotPotMinigameClient.PlayerRow> leaderboard;
        private final long shownUntilMs;
        public ResultState(int sessionId, cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotMinigameLogic.Mode mode, boolean virtualPlate, net.minecraft.resources.ResourceLocation trackId, boolean potCleared, boolean multiplayer, boolean isNewBest, int bestScore, java.lang.String winnerName, java.util.List<cn.blockforge.generated.orientshotpotchronicles.client.HotPotMinigameClient.PlayerRow> leaderboard, long shownUntilMs) {
            this.sessionId = sessionId;
            this.mode = mode;
            this.virtualPlate = virtualPlate;
            this.trackId = trackId;
            this.potCleared = potCleared;
            this.multiplayer = multiplayer;
            this.isNewBest = isNewBest;
            this.bestScore = bestScore;
            this.winnerName = winnerName;
            this.leaderboard = leaderboard;
            this.shownUntilMs = shownUntilMs;
        }
        public int sessionId() { return sessionId; }
        public cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotMinigameLogic.Mode mode() { return mode; }
        public boolean virtualPlate() { return virtualPlate; }
        public net.minecraft.resources.ResourceLocation trackId() { return trackId; }
        public boolean potCleared() { return potCleared; }
        public boolean multiplayer() { return multiplayer; }
        public boolean isNewBest() { return isNewBest; }
        public int bestScore() { return bestScore; }
        public java.lang.String winnerName() { return winnerName; }
        public java.util.List<cn.blockforge.generated.orientshotpotchronicles.client.HotPotMinigameClient.PlayerRow> leaderboard() { return leaderboard; }
        public long shownUntilMs() { return shownUntilMs; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            ResultState value = (ResultState) other;
            return true && java.util.Objects.equals(sessionId, value.sessionId) && java.util.Objects.equals(mode, value.mode) && java.util.Objects.equals(virtualPlate, value.virtualPlate) && java.util.Objects.equals(trackId, value.trackId) && java.util.Objects.equals(potCleared, value.potCleared) && java.util.Objects.equals(multiplayer, value.multiplayer) && java.util.Objects.equals(isNewBest, value.isNewBest) && java.util.Objects.equals(bestScore, value.bestScore) && java.util.Objects.equals(winnerName, value.winnerName) && java.util.Objects.equals(leaderboard, value.leaderboard) && java.util.Objects.equals(shownUntilMs, value.shownUntilMs);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(sessionId);
            hash = 31 * hash + java.util.Objects.hashCode(mode);
            hash = 31 * hash + java.util.Objects.hashCode(virtualPlate);
            hash = 31 * hash + java.util.Objects.hashCode(trackId);
            hash = 31 * hash + java.util.Objects.hashCode(potCleared);
            hash = 31 * hash + java.util.Objects.hashCode(multiplayer);
            hash = 31 * hash + java.util.Objects.hashCode(isNewBest);
            hash = 31 * hash + java.util.Objects.hashCode(bestScore);
            hash = 31 * hash + java.util.Objects.hashCode(winnerName);
            hash = 31 * hash + java.util.Objects.hashCode(leaderboard);
            hash = 31 * hash + java.util.Objects.hashCode(shownUntilMs);
            return hash;
        }
        @Override public String toString() { return "ResultState[" + "sessionId=" + sessionId + ", mode=" + mode + ", virtualPlate=" + virtualPlate + ", trackId=" + trackId + ", potCleared=" + potCleared + ", multiplayer=" + multiplayer + ", isNewBest=" + isNewBest + ", bestScore=" + bestScore + ", winnerName=" + winnerName + ", leaderboard=" + leaderboard + ", shownUntilMs=" + shownUntilMs + "]"; }
 }

    private static volatile InviteState pendingInvite;
    private static volatile SessionState activeSession;
    private static volatile ResultState lastResult;
    private static long sessionAnchorMs;
    private static int activeSoundSessionId = -1;
    private static int forfeitedId = -1;
    private static boolean sentDone;
    private static HotPotTracks.HotPotTrack playingTrack;
    private static int sessionPerfect, sessionGood, sessionMiss;

    static HotPotTracks.HotPotTrack playingTrack(SessionState session) {
        return session.sessionId() == activeSoundSessionId ? playingTrack : null;
    }
    private static int lastBeatIndex = -1;
    private static final Set<Integer> localJudgedNotes = new HashSet<>();
    private static boolean nKeyWasDown = false;
    private static long toastUntilMs = 0L;
    private static String toastText = "";

    private static String localPopup = "";
    private static int localPopupColor = 0xFFFFFFFF;
    private static long localPopupUntilMs = 0L;
    private static final long[] laneFlashMs = new long[4];
    private static long rushPressBounceMs = 0L;

    private HotPotMinigameClient() { }

    public static InviteState pendingInvite() {
        return pendingInvite;
    }

    public static SessionState activeSession() {
        return activeSession;
    }

    public static ResultState lastResult() {
        return lastResult;
    }

    public static String localPopup() {
        return Util.getMillis() <= localPopupUntilMs ? localPopup : "";
    }

    public static int localPopupColor() {
        return localPopupColor;
    }

    public static boolean isLaneFlashing(int lane) {
        return lane >= 0 && lane < 4 && (Util.getMillis() - laneFlashMs[lane]) < 130L;
    }

    public static boolean isNoteLocallyJudged(int idx) {
        return localJudgedNotes.contains(idx);
    }

    public static float rushBounce() {
        long dt = Util.getMillis() - rushPressBounceMs;
        if (dt < 0 || dt > 120L) {
            return 0F;
        }
        return 1F - dt / 120F;
    }

    public static long currentElapsedMs() {
        SessionState s = activeSession;
        if (s == null) {
            return 0L;
        }
        return Math.max(0L, Util.getMillis() - sessionAnchorMs);
    }

    public static void onDisconnect() {
        pendingInvite = null;
        activeSession = null;
        lastResult = null;
        activeSoundSessionId = -1;
        playingTrack = null;
        lastBeatIndex = -1;
        localJudgedNotes.clear();
        forfeitedId = -1;
        sentDone = nKeyWasDown = false;
        sessionAnchorMs = toastUntilMs = localPopupUntilMs = rushPressBounceMs = 0L;
        toastText = localPopup = "";
        java.util.Arrays.fill(laneFlashMs, 0L);
        HotPotTracks.clearClient();
    }

    public static void clearLocalForfeit() {
        if (activeSession != null) forfeitedId = activeSession.sessionId();
        activeSession = null;
        activeSoundSessionId = -1;
        playingTrack = null;
        lastBeatIndex = -1;
        localJudgedNotes.clear();
    }

    public static void acceptServerJson(String rawJson) {
        if (rawJson == null || cn.blockforge.orient.framework.pure.Java8.isBlank(rawJson)) {
            return;
        }
        try {
            JsonObject obj = cn.blockforge.orient.framework.pure.LegacyJson.parse(rawJson).getAsJsonObject();
            String kind = str(obj, "kind", "");
            switch (kind) {
                case "invite" : { {
                    BlockPos pos = new BlockPos(num(obj, "potX", 0), num(obj, "potY", 0), num(obj, "potZ", 0));
                    InviteState inv = new InviteState(
                        num(obj, "inviteId", 0),
                        str(obj, "hostName", ""),
                        bool(obj, "isHost", false),
                        bool(obj, "acceptedBySelf", false),
                        pos,
                        HotPotMinigameLogic.Mode.fromId(str(obj, "mode", "rush")),
                        bool(obj, "virtualPlate", false),
                        ResourceLocation.tryParse(str(obj, "trackId", HotPotTracks.DEFAULT_TRACK_ID.toString())),
                        num(obj, "remainingTicks", 300),
                        Math.max(1, num(obj, "totalTicks", 300)),
                        strList(obj.getAsJsonArray("acceptedNames")),
                        strList(obj.getAsJsonArray("targetNames")),
                        Util.getMillis());
                    pendingInvite = inv;
                    activeSession = null;
                } break; }
                case "session" : { {
                    int sid = num(obj, "sessionId", 0);
                    Minecraft mc = Minecraft.getInstance();
                    // mryt233 改：退出请求在途时忽略旧局，不覆盖死亡界面。
                    if (sid == forfeitedId || mc.level == null || mc.player == null || !mc.player.isAlive()
                            || mc.screen instanceof net.minecraft.client.gui.screens.DeathScreen) return;
                    int elapsedTicks = num(obj, "elapsedTicks", 0);
                    BlockPos pos = new BlockPos(num(obj, "potX", 0), num(obj, "potY", 0), num(obj, "potZ", 0));
                    String fb = str(obj, "feedbackType", "");
                    SessionState s = new SessionState(
                        sid, pos,
                        HotPotMinigameLogic.Mode.fromId(str(obj, "mode", "rush")),
                        bool(obj, "virtualPlate", false),
                        ResourceLocation.tryParse(str(obj, "trackId", "")),
                        elapsedTicks,
                        num(obj, "remainingTicks", 0),
                        Math.max(1, num(obj, "totalTicks", 1)),
                        num(obj, "cookedRemaining", -1),
                        fb,
                        str(obj, "feedbackPlayer", ""),
                        parseRows(obj.getAsJsonArray("leaderboard")));
                    pendingInvite = null;
                    lastResult = null;
                    activeSession = s;
                    if (activeSoundSessionId != sid) {
                        activeSoundSessionId = sid;
                        sentDone = false;
                    playingTrack = s.mode() == HotPotMinigameLogic.Mode.RHYTHM
                            ? HotPotTracks.sessionTrack(s.trackId(), obj) : null;
                    sessionPerfect = num(obj, "perfectMs", Config.minigameRhythmPerfectMs());
                    sessionGood = num(obj, "goodMs", Config.minigameRhythmGoodMs());
                    sessionMiss = num(obj, "missMs", Config.minigameRhythmMissMs());
                        lastBeatIndex = -1;
                        localJudgedNotes.clear();
                        sessionAnchorMs = Util.getMillis() - elapsedTicks * 50L;
                    }
                    if ("rate_limited".equals(fb)) {
                        localPopup = "手速过快已触发防宏限制！";
                        localPopupColor = 0xFFFF8844;
                        localPopupUntilMs = Util.getMillis() + 900L;
                    }
                    if (!(mc.screen instanceof MinigamePlayScreen)) {
                        mc.setScreen(new MinigamePlayScreen());
                    }
                } break; }
                case "result" : { {
                    pendingInvite = null;
                    activeSession = null;
                    activeSoundSessionId = -1;
                    playingTrack = null;
                    lastBeatIndex = -1;
                    localJudgedNotes.clear();
                    lastResult = new ResultState(
                        num(obj, "sessionId", 0),
                        HotPotMinigameLogic.Mode.fromId(str(obj, "mode", "rush")),
                        bool(obj, "virtualPlate", false),
                        ResourceLocation.tryParse(str(obj, "trackId", "")),
                        bool(obj, "potCleared", false),
                        bool(obj, "multiplayer", false),
                        bool(obj, "isNewBest", false),
                        num(obj, "bestScore", 0),
                        str(obj, "winnerName", ""),
                        parseRows(obj.getAsJsonArray("leaderboard")),
                        Util.getMillis() + 5000L);
                } break; }
                case "clear" : { {
                    pendingInvite = null;
                    activeSession = null;
                    activeSoundSessionId = -1;
                    playingTrack = null;
                    lastBeatIndex = -1;
                    localJudgedNotes.clear();
                    String reason = str(obj, "reason", "");
                    if (!reason.isEmpty()) {
                        toastText = reason;
                        toastUntilMs = Util.getMillis() + 3000L;
                    }
                    Minecraft mc = Minecraft.getInstance();
                    if (mc.screen instanceof MinigamePlayScreen) {
                        mc.setScreen(null);
                    }
                } break; }
                default : { { } break; }
            }
        } catch (RuntimeException error) {
            HotPot.LOGGER.warn("[hotpot] 客户端解析小游戏状态失败", error);
        }
    }

    public static void onClientTick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return;
        }

        while (HotPotKeybinds.CHALLENGE.consumeClick()) {
            handleChallengeKey(mc);
        }

        // 无界面状态下收到邀约弹窗时，支持按 N 快捷拒绝
        boolean nDown = mc.screen == null && pendingInvite != null
            && InputConstants.isKeyDown(mc.getWindow().getWindow(), GLFW.GLFW_KEY_N);
        if (nDown && !nKeyWasDown) {
            InviteState inv = pendingInvite;
            if (inv != null) {
                ClientNetwork.send(MinigameActionPayload.of(
                    inv.isHost() ? Action.CANCEL : Action.DECLINE_INVITE,
                    inv.potPos(), inv.inviteId(), ""));
            }
        }
        nKeyWasDown = nDown;

        // 4 轨音游节拍音效与自动 Miss 检查
        SessionState s = activeSession;
        if (s != null && s.mode() == HotPotMinigameLogic.Mode.RHYTHM && s.trackId() != null) {
            HotPotTracks.HotPotTrack track = playingTrack(s);
            if (track != null) {
                long elapsed = currentElapsedMs();
                if (elapsed >= track.leadInMs()) {
                    int beat = (int) ((elapsed - track.leadInMs()) * track.bpm() / 60000L);
                    if (beat > lastBeatIndex) {
                        lastBeatIndex = beat;
                        if (beat % 4 == 0) {
                            playSoundToken(mc, "chopsticks", 0.9F, 0.2F);
                        } else {
                            playSoundToken(mc, "boil", 1.0F, 0.16F);
                        }
                    }
                }
                int missWindow = sessionMiss;
                List<HotPotTracks.TrackNote> notes = track.notes();
                for (int i = 0; i < notes.size(); i++) {
                    if (localJudgedNotes.contains(i)) {
                        continue;
                    }
                    if (elapsed > notes.get(i).timeMs() + missWindow) {
                        localJudgedNotes.add(i);
                        localPopup = "MISS";
                        localPopupColor = 0xFFFF6666;
                        localPopupUntilMs = Util.getMillis() + 550L;
                        ClientNetwork.send(MinigameActionPayload.of(
                            Action.RHYTHM_MISS, s.potPos(), s.sessionId(), String.valueOf(i)));
                    }
                }
                if (!sentDone && localJudgedNotes.size() >= notes.size() && elapsed > track.durationMs()) {
                    sentDone = true;
                    ClientNetwork.send(MinigameActionPayload.of(
                        Action.RHYTHM_HIT, s.potPos(), s.sessionId(), "done"));
                }
            }
        }
    }

    public static void handleRushTap() {
        SessionState s = activeSession;
        if (s == null || s.mode() != HotPotMinigameLogic.Mode.RUSH) {
            return;
        }
        rushPressBounceMs = Util.getMillis();
        Minecraft mc = Minecraft.getInstance();
        playSoundToken(mc, "chopsticks", 1.15F, 0.35F);
        ClientNetwork.send(MinigameActionPayload.of(Action.RUSH_PRESS, s.potPos(), s.sessionId(), ""));
    }

    public static void handleRhythmLaneTap(int lane) {
        SessionState s = activeSession;
        if (s == null || s.mode() != HotPotMinigameLogic.Mode.RHYTHM || lane < 0 || lane > 3) {
            return;
        }
        laneFlashMs[lane] = Util.getMillis();
        Minecraft mc = Minecraft.getInstance();
        HotPotTracks.HotPotTrack track = playingTrack(s);
        if (track == null) {
            return;
        }
        long elapsed = currentElapsedMs();
        int perfectMs = sessionPerfect;
        int goodMs = sessionGood;
        int missMs = sessionMiss;

        int bestIdx = -1;
        int bestDist = Integer.MAX_VALUE;
        List<HotPotTracks.TrackNote> notes = track.notes();
        for (int i = 0; i < notes.size(); i++) {
            if (localJudgedNotes.contains(i)) {
                continue;
            }
            HotPotTracks.TrackNote n = notes.get(i);
            if (n.lane() != lane) {
                continue;
            }
            int dist = (int) Math.abs(n.timeMs() - elapsed);
            if (dist <= missMs && dist < bestDist) {
                bestDist = dist;
                bestIdx = i;
            }
        }
        if (bestIdx >= 0) {
            HotPotTracks.TrackNote n = notes.get(bestIdx);
            localJudgedNotes.add(bestIdx);
            HotPotMinigameLogic.RhythmJudge judge = HotPotMinigameLogic.judgeTiming(bestDist, perfectMs, goodMs, missMs);
            localPopup = cn.blockforge.orient.framework.pure.Java8.evaluate(() -> { switch (judge) {
                case PERFECT : return  "PERFECT!";
                case GOOD : return  "GOOD";
                case MISS : return  "MISS";
            default: throw new IllegalStateException("Unhandled value");
} });
            localPopupColor = cn.blockforge.orient.framework.pure.Java8.evaluate(() -> { switch (judge) {
                case PERFECT : return  0xFFFFD84D;
                case GOOD : return  0xFF7CE86B;
                case MISS : return  0xFFFF6666;
            default: throw new IllegalStateException("Unhandled value");
} });
            localPopupUntilMs = Util.getMillis() + 600L;
            if (judge != HotPotMinigameLogic.RhythmJudge.MISS) {
                playSoundToken(mc, n.sound(), n.pitch(), 0.7F);
            } else {
                playSoundToken(mc, "chopsticks", 0.7F, 0.25F);
            }
            ClientNetwork.send(MinigameActionPayload.of(
                Action.RHYTHM_HIT, s.potPos(), s.sessionId(), bestIdx + "|" + elapsed));
        } else {
            playSoundToken(mc, "chopsticks", 0.8F, 0.2F);
        }
    }

    public static void renderHud(LegacyGui g, float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui || mc.player == null) {
            return;
        }
        Font font = mc.font;
        int sw = mc.getWindow().getGuiScaledWidth();
        InviteState inv = pendingInvite;
        if (inv != null) {
            int bw = 246;
            int bh = 46;
            int bx = (sw - bw) / 2;
            int by = 14;
            g.fill(bx, by, bx + bw, by + bh, 0xE81C1007);
            g.fill(bx, by, bx + bw, by + 1, GuiKit.BRASS_HI);
            g.fill(bx, by + bh - 1, bx + bw, by + bh, GuiKit.BRASS_DARK);
            g.fill(bx, by, bx + 1, by + bh, GuiKit.BRASS);
            g.fill(bx + bw - 1, by, bx + bw, by + bh, GuiKit.BRASS);

            int sec = (inv.remainingTicks() + 19) / 20;
            String modeLabel = inv.mode() == HotPotMinigameLogic.Mode.RHYTHM ? "4轨音游" : "连打吃菜";
            String header = inv.isHost()
                ? "火锅对战邀约 · " + modeLabel + " (" + inv.acceptedNames().size() + "人已准备 · " + sec + "s)"
                : inv.hostName() + " 邀请你热锅对决 · " + modeLabel + " (" + sec + "s)";
            GuiKit.fittedText(g, font, new net.minecraft.network.chat.TextComponent(header), bx + bw / 2, by + 6, bw - 16, 0xFFFFE090);

            String keyG = HotPotKeybinds.CHALLENGE.getTranslatedKeyMessage().getString();
            String sub = inv.isHost()
                ? (inv.acceptedNames().size() >= 2 ? "按 [" + keyG + "] 立即开局 | [N] 取消邀约" : "等待同桌玩家应战… | [N] 取消")
                : (inv.acceptedBySelf() ? "已应战，等待房主开局…" : "按 [" + keyG + "] 应战！ | 按 [N] 拒绝");
            GuiKit.fittedText(g, font, new net.minecraft.network.chat.TextComponent(sub), bx + bw / 2, by + 20, bw - 16, 0xFFE8D8C0);

            float ratio = Math.max(0F, Math.min(1F, inv.remainingTicks() / (float) inv.totalTicks()));
            g.fill(bx + 8, by + bh - 8, bx + bw - 8, by + bh - 4, 0xFF0E0804);
            g.fill(bx + 8, by + bh - 8, bx + 8 + Math.round((bw - 16) * ratio), by + bh - 4, 0xFFF0B240);
            return;
        }

        ResultState res = lastResult;
        if (res != null && !(mc.screen instanceof MinigamePlayScreen) && Util.getMillis() <= res.shownUntilMs()) {
            int bw = 240;
            int bx = (sw - bw) / 2;
            int by = 16;
            int score = res.leaderboard().isEmpty() ? res.bestScore() : res.leaderboard().get(0).score();
            g.fill(bx, by, bx + bw, by + 24, 0xDD1A0E06);
            g.fill(bx, by, bx + bw, by + 1, GuiKit.BRASS_HI);
            String msg = "火锅挑战结算 · " + (res.multiplayer() ? "胜者 " + res.winnerName() + " " : "得分 ") + score
                + (res.isNewBest() ? " (新纪录!)" : "");
            GuiKit.fittedText(g, font, new net.minecraft.network.chat.TextComponent(msg), bx + bw / 2, by + 8, bw - 14, 0xFFFFE07D);
            return;
        }

        if (Util.getMillis() <= toastUntilMs && !toastText.isEmpty()) {
            int tw = Math.min(260, font.width(toastText) + 20);
            int tx = (sw - tw) / 2;
            g.fill(tx, 16, tx + tw, 36, 0xDD1A0E06);
            g.fill(tx, 16, tx + tw, 17, GuiKit.BRASS);
            GuiKit.fittedText(g, font, new net.minecraft.network.chat.TextComponent(toastText), sw / 2, 22, tw - 12, 0xFFE8C88A);
        }
    }

    private static void handleChallengeKey(Minecraft mc) {
        InviteState inv = pendingInvite;
        if (inv != null) {
            if (inv.isHost()) {
                if (inv.acceptedNames().size() >= 2) {
                    ClientNetwork.send(MinigameActionPayload.of(
                        Action.START_INVITE_NOW, inv.potPos(), inv.inviteId(), ""));
                }
            } else if (!inv.acceptedBySelf()) {
                ClientNetwork.send(MinigameActionPayload.of(
                    Action.ACCEPT_INVITE, inv.potPos(), inv.inviteId(), ""));
            }
            return;
        }
        if (mc.screen != null) {
            return;
        }
        if (!Config.minigamesEnabled()) {
            mc.player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent("text." + HotPot.MOD_ID + ".msg.minigame_disabled"), true);
            return;
        }
        BlockPos target = findTargetOrNearbyPot(mc);
        if (target == null) {
            mc.player.displayClientMessage(new net.minecraft.network.chat.TranslatableComponent("text." + HotPot.MOD_ID + ".msg.minigame_need_pot"), true);
            return;
        }
        mc.setScreen(new MinigameLobbyScreen(target));
    }

    public static BlockPos findTargetOrNearbyPot(Minecraft mc) {
        if (mc.level == null || mc.player == null) {
            return null;
        }
        final Object[] orient$subject1 = new Object[1];
if ((orient$subject1[0] = mc.hitResult) instanceof BlockHitResult) {
            BlockPos p = ((BlockHitResult) orient$subject1[0]).getBlockPos();
            if (mc.level.getBlockState(p).getBlock() instanceof StoveTopBlock) {
                p = p.below();
            }
            final Object[] orient$subject2 = new Object[1];
if ((orient$subject2[0] = mc.level.getBlockEntity(p)) instanceof HotPotBlockEntity && ((HotPotBlockEntity) orient$subject2[0]).hasPot()) {
                return p.immutable();
            }
        }
        final Object[] orient$subject3 = new Object[1];
BlockPos around = (orient$subject3[0] = mc.player.getVehicle()) instanceof SeatEntity
            ? ((SeatEntity) orient$subject3[0]).anchorPos() : mc.player.blockPosition();
        BlockPos best = null;
        double bestDist = Double.MAX_VALUE;
        for (BlockPos candidate : BlockPos.betweenClosed(around.offset(-5, -2, -5), around.offset(5, 2, 5))) {
            final Object[] orient$subject4 = new Object[1];
if ((orient$subject4[0] = mc.level.getBlockEntity(candidate)) instanceof HotPotBlockEntity && ((HotPotBlockEntity) orient$subject4[0]).hasPot()) {
                double d = candidate.distSqr(around);
                if (d < bestDist) {
                    bestDist = d;
                    best = candidate.immutable();
                }
            }
        }
        return best;
    }

    public static void playSoundToken(Minecraft mc, String token, float pitch, float volume) {
        if (mc == null || mc.level == null || mc.player == null) {
            return;
        }
        SoundEvent sound = cn.blockforge.orient.framework.pure.Java8.evaluate(() -> { switch (token == null ? "" : token) {
            case "note_bass" : return  SoundEvents.NOTE_BLOCK_BASS;
            case "note_bell" : return  SoundEvents.NOTE_BLOCK_BELL;
            case "note_chime" : return  SoundEvents.NOTE_BLOCK_CHIME;
            case "note_xylophone" : return  SoundEvents.NOTE_BLOCK_XYLOPHONE;
            case "note_pling" : return  SoundEvents.NOTE_BLOCK_PLING;
            case "chopsticks" : return  SoundEvents.WOODEN_BUTTON_CLICK_ON;
            case "boil" : return  SoundEvents.BUBBLE_COLUMN_BUBBLE_POP;
            case "sizzle" : return  SoundEvents.FIRE_EXTINGUISH;
            case "note_harp": case "" : return  SoundEvents.NOTE_BLOCK_HARP;
            default : {
                ResourceLocation custom = ResourceLocation.tryParse(token);
                SoundEvent resolved = custom == null ? null : Registry.SOUND_EVENT.get(custom);
                return resolved != null ? resolved : SoundEvents.NOTE_BLOCK_HARP;
            }
        } });
        mc.level.playLocalSound(mc.player.getX(), mc.player.getY(), mc.player.getZ(),
            sound, SoundSource.PLAYERS, volume, pitch, false);
    }

    private static List<PlayerRow> parseRows(JsonArray arr) {
        List<PlayerRow> rows = new ArrayList<>();
        if (arr == null) {
            return rows;
        }
        for (JsonElement el : arr) {
            if (!el.isJsonObject()) {
                continue;
            }
            JsonObject o = el.getAsJsonObject();
            rows.add(new PlayerRow(
                str(o, "name", "?"),
                num(o, "score", 0),
                num(o, "combo", 0),
                num(o, "maxCombo", 0),
                num(o, "bites", 0),
                num(o, "perfects", 0),
                num(o, "goods", 0),
                num(o, "misses", 0),
                num(o, "rateLimitedHits", 0)));
        }
        return rows;
    }

    private static List<String> strList(JsonArray arr) {
        List<String> out = new ArrayList<>();
        if (arr != null) {
            for (JsonElement el : arr) {
                if (el.isJsonPrimitive()) {
                    out.add(el.getAsString());
                }
            }
        }
        return out;
    }

    private static String str(JsonObject o, String k, String def) {
        return o.has(k) && o.get(k).isJsonPrimitive() ? o.get(k).getAsString() : def;
    }

    private static int num(JsonObject o, String k, int def) {
        return o.has(k) && o.get(k).isJsonPrimitive() ? o.get(k).getAsInt() : def;
    }

    private static boolean bool(JsonObject o, String k, boolean def) {
        return o.has(k) && o.get(k).isJsonPrimitive() ? o.get(k).getAsBoolean() : def;
    }
}
