// mryt233 改：0.4.3-beta 适配 1.16.5。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** 数据包驱动的火锅 4 轨音游谱面（data/<ns>/hotpot_tracks/*.json）；服务端重载并 S2C 同步。作者：mryt233 */
public final class HotPotTracks {
    public static final String FOLDER = "hotpot_tracks";
    public static final ResourceLocation DEFAULT_TRACK_ID = HotPot.id("midnight_boil");
    private static final Gson GSON = new GsonBuilder().create();
    private static final List<String> BUILTIN_NAMES = cn.blockforge.orient.framework.pure.Java8.list("midnight_boil", "bamboo_chopsticks", "red_soup_rush");

    private static final Map<ResourceLocation, HotPotTrack> BUILTINS = loadBuiltinFallback();
    private static volatile Map<ResourceLocation, HotPotTrack> serverTracks = BUILTINS;
    private static volatile Map<ResourceLocation, HotPotTrack> clientTracks = null;
    private static final java.util.concurrent.atomic.AtomicLong REVISION = new java.util.concurrent.atomic.AtomicLong(1L);

    private HotPotTracks() { }

    public static final class TrackNote {
        private final int timeMs;
        private final int lane;
        private final java.lang.String sound;
        private final float pitch;
        public TrackNote(int timeMs, int lane, java.lang.String sound, float pitch) {
            this.timeMs = timeMs;
            this.lane = lane;
            this.sound = sound;
            this.pitch = pitch;
        }
        public int timeMs() { return timeMs; }
        public int lane() { return lane; }
        public java.lang.String sound() { return sound; }
        public float pitch() { return pitch; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            TrackNote value = (TrackNote) other;
            return true && java.util.Objects.equals(timeMs, value.timeMs) && java.util.Objects.equals(lane, value.lane) && java.util.Objects.equals(sound, value.sound) && java.util.Objects.equals(pitch, value.pitch);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(timeMs);
            hash = 31 * hash + java.util.Objects.hashCode(lane);
            hash = 31 * hash + java.util.Objects.hashCode(sound);
            hash = 31 * hash + java.util.Objects.hashCode(pitch);
            return hash;
        }
        @Override public String toString() { return "TrackNote[" + "timeMs=" + timeMs + ", lane=" + lane + ", sound=" + sound + ", pitch=" + pitch + "]"; }
 }

    public static final class HotPotTrack {
        private final net.minecraft.resources.ResourceLocation id;
        private final java.lang.String title;
        private final java.lang.String titleKey;
        private final java.lang.String author;
        private final int bpm;
        private final int leadInMs;
        private final int durationMs;
        private final java.lang.String difficulty;
        private final java.util.List<cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotTracks.TrackNote> notes;
        public HotPotTrack(net.minecraft.resources.ResourceLocation id, java.lang.String title, java.lang.String titleKey, java.lang.String author, int bpm, int leadInMs, int durationMs, java.lang.String difficulty, java.util.List<cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotTracks.TrackNote> notes) {
            this.id = id;
            this.title = title;
            this.titleKey = titleKey;
            this.author = author;
            this.bpm = bpm;
            this.leadInMs = leadInMs;
            this.durationMs = durationMs;
            this.difficulty = difficulty;
            this.notes = notes;
        }
        public net.minecraft.resources.ResourceLocation id() { return id; }
        public java.lang.String title() { return title; }
        public java.lang.String titleKey() { return titleKey; }
        public java.lang.String author() { return author; }
        public int bpm() { return bpm; }
        public int leadInMs() { return leadInMs; }
        public int durationMs() { return durationMs; }
        public java.lang.String difficulty() { return difficulty; }
        public java.util.List<cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotTracks.TrackNote> notes() { return notes; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            HotPotTrack value = (HotPotTrack) other;
            return true && java.util.Objects.equals(id, value.id) && java.util.Objects.equals(title, value.title) && java.util.Objects.equals(titleKey, value.titleKey) && java.util.Objects.equals(author, value.author) && java.util.Objects.equals(bpm, value.bpm) && java.util.Objects.equals(leadInMs, value.leadInMs) && java.util.Objects.equals(durationMs, value.durationMs) && java.util.Objects.equals(difficulty, value.difficulty) && java.util.Objects.equals(notes, value.notes);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(id);
            hash = 31 * hash + java.util.Objects.hashCode(title);
            hash = 31 * hash + java.util.Objects.hashCode(titleKey);
            hash = 31 * hash + java.util.Objects.hashCode(author);
            hash = 31 * hash + java.util.Objects.hashCode(bpm);
            hash = 31 * hash + java.util.Objects.hashCode(leadInMs);
            hash = 31 * hash + java.util.Objects.hashCode(durationMs);
            hash = 31 * hash + java.util.Objects.hashCode(difficulty);
            hash = 31 * hash + java.util.Objects.hashCode(notes);
            return hash;
        }
        @Override public String toString() { return "HotPotTrack[" + "id=" + id + ", title=" + title + ", titleKey=" + titleKey + ", author=" + author + ", bpm=" + bpm + ", leadInMs=" + leadInMs + ", durationMs=" + durationMs + ", difficulty=" + difficulty + ", notes=" + notes + "]"; }

        public JsonObject toJson() {
            JsonObject obj = new JsonObject();
            obj.addProperty("id", id.toString());
            if (!titleKey.isEmpty()) {
                JsonObject t = new JsonObject();
                t.addProperty("translate", titleKey);
                obj.add("title", t);
            } else {
                obj.addProperty("title", title);
            }
            obj.addProperty("author", author);
            obj.addProperty("bpm", bpm);
            obj.addProperty("lead_in_ms", leadInMs);
            obj.addProperty("duration_ms", durationMs);
            obj.addProperty("difficulty", difficulty);
            JsonArray arr = new JsonArray();
            for (TrackNote n : notes) {
                JsonObject no = new JsonObject();
                no.addProperty("time_ms", n.timeMs());
                no.addProperty("lane", n.lane());
                no.addProperty("sound", n.sound());
                no.addProperty("pitch", n.pitch());
                arr.add(no);
            }
            obj.add("notes", arr);
            return obj;
        }
    }

    static void start(ResourceManager manager) {
        stop();
        reload(manager);
    }

    static void stop() {
        if (serverTracks == BUILTINS) return;
        serverTracks = BUILTINS;
        REVISION.incrementAndGet();
    }

    // mryt233 改：是否广播仅取决于这次服务端发布，客户端接包不参与判定。
    static boolean reloadChanged(ResourceManager manager) {
        Map<ResourceLocation, HotPotTrack> before = serverTracks;
        reload(manager);
        return before != serverTracks;
    }

    public static void reload(ResourceManager manager) {
        try {
            readAndPublish(manager);
        } catch (Exception e) {
            HotPot.LOGGER.warn("[hotpot] 曲谱加载失败，保留上一代", e);
        }
    }

    private static void readAndPublish(ResourceManager manager) throws java.io.IOException {
        long remaining = 2L * 1024 * 1024;
        Map<ResourceLocation, HotPotTrack> next = new LinkedHashMap<>();
        if (manager != null) {
            List<ResourceLocation> keys = new ArrayList<>(manager.listResources(FOLDER,
                path -> path.endsWith(".json")));
            keys.sort(Comparator.comparing(ResourceLocation::toString));
            for (ResourceLocation loc : keys) {
                ResourceLocation id = trackIdFromFile(loc);
                if (id == null) {
                    continue;
                }
                try (Resource resource = manager.getResource(loc); java.io.InputStream input = resource.getInputStream()) {
                    BoundedUtf8.Decoded decoded = BoundedUtf8.read(input, 524288, remaining);
                    remaining -= decoded.bytesRead();
                    JsonElement parsed = cn.blockforge.orient.framework.pure.LegacyJson.parse(decoded.text());
                    if (parsed.isJsonObject()) {
                        HotPotTrack track = parseTrack(id, parsed.getAsJsonObject());
                        if (track != null && !track.notes().isEmpty()) {
                            if (GSON.toJson(track.toJson()).getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 96 * 1024) {
                                throw new java.io.IOException("track too large for session: " + id);
                            }
                            next.put(id, track);
                        }
                    }
                    if (!next.containsKey(id)) throw new java.io.IOException("invalid track: " + id);
                }
            }
        }
        if (next.isEmpty()) {
            next = BUILTINS;
        }
        // mryt233 改：先验证实际编码预算；曲谱内容和顺序未变时不重复广播。
        String wire = encode(next);
        if (wire.getBytes(java.nio.charset.StandardCharsets.UTF_8).length >
                cn.blockforge.generated.orientshotpotchronicles.network.SyncTracksPayload.MAX_JSON) {
            throw new java.io.IOException("track payload exceeds sync limit");
        }
        if (wire.equals(toNetworkJson())) return;
        serverTracks = Collections.unmodifiableMap(next);
        REVISION.incrementAndGet();
        HotPot.LOGGER.info("[hotpot] 已加载 {} 首火锅音游谱面", serverTracks.size());
    }

    public static ResourceLocation trackIdFromFile(ResourceLocation fileLocation) {
        if (fileLocation == null) {
            return null;
        }
        String path = fileLocation.getPath();
        String prefix = FOLDER + "/";
        if (!path.startsWith(prefix) || !path.endsWith(".json")) {
            return null;
        }
        String name = path.substring(prefix.length(), path.length() - 5);
        if (name.isEmpty()) {
            return null;
        }
        return ResourceLocation.tryParse(fileLocation.getNamespace() + ":" + name);
    }

    public static HotPotTrack parseTrack(ResourceLocation id, JsonObject root) {
        if (id == null || root == null) {
            return null;
        }
        String title = "";
        String titleKey = "";
        JsonElement titleEl = root.get("title");
        if (titleEl != null) {
            if (titleEl.isJsonObject() && titleEl.getAsJsonObject().has("translate")) {
                titleKey = titleEl.getAsJsonObject().get("translate").getAsString();
            } else if (titleEl.isJsonPrimitive()) {
                title = titleEl.getAsString();
            }
        }
        if (title.isEmpty() && titleKey.isEmpty()) {
            title = id.getPath();
        }
        String author = stringOr(root, "author", "mryt233");
        int bpm = clampInt(intOr(root, "bpm", 120), 40, 300);
        int leadInMs = clampInt(intOr(root, "lead_in_ms", 1400), 0, 10000);
        String difficulty = stringOr(root, "difficulty", "normal").toLowerCase(Locale.ROOT);

        List<TrackNote> notes = new ArrayList<>();
        int maxNoteTime = leadInMs;
        if (root.has("notes") && root.get("notes").isJsonArray()) {
            for (JsonElement el : root.getAsJsonArray("notes")) {
                if (!el.isJsonObject()) {
                    continue;
                }
                JsonObject no = el.getAsJsonObject();
                int timeMs;
                if (no.has("time_ms")) {
                    timeMs = Math.max(0, no.get("time_ms").getAsInt());
                } else if (no.has("beat")) {
                    double beat = Math.max(0.0, no.get("beat").getAsDouble());
                    timeMs = (int) Math.round(leadInMs + beat * (60000.0 / bpm));
                } else {
                    continue;
                }
                int lane = clampInt(intOr(no, "lane", 0), 0, 3);
                String sound = stringOr(no, "sound", "note_harp");
                float pitch = clampFloat(floatOr(no, "pitch", 1.0F), 0.5F, 2.0F);
                notes.add(new TrackNote(timeMs, lane, sound, pitch));
                if (timeMs > maxNoteTime) {
                    maxNoteTime = timeMs;
                }
            }
        }
        notes.sort(Comparator.comparingInt(TrackNote::timeMs).thenComparingInt(TrackNote::lane));
        int explicitDuration = intOr(root, "duration_ms", 0);
        int durationMs = Math.max(Math.max(explicitDuration, maxNoteTime + 1500), 4000);
        return new HotPotTrack(id, title, titleKey, author, bpm, leadInMs, durationMs, difficulty, cn.blockforge.orient.framework.pure.Java8.copyList(notes));
    }

    public static List<HotPotTrack> all(boolean client) {
        Map<ResourceLocation, HotPotTrack> map = activeMap(client);
        return cn.blockforge.orient.framework.pure.Java8.copyList(map.values());
    }

    public static HotPotTrack get(ResourceLocation id, boolean client) {
        Map<ResourceLocation, HotPotTrack> map = activeMap(client);
        if (id != null && map.containsKey(id)) {
            return map.get(id);
        }
        if (map.containsKey(DEFAULT_TRACK_ID)) {
            return map.get(DEFAULT_TRACK_ID);
        }
        return map.values().stream().findFirst().orElse(null);
    }

    public static HotPotTrack sessionTrack(ResourceLocation id, JsonObject opening) {
        if (!opening.has("track")) return get(id, true);
        return parseTrack(id, opening.getAsJsonObject("track"));
    }

    public static long revision() {
        return REVISION.get();
    }

    public static String toNetworkJson() { return encode(serverTracks); }

    private static String encode(Map<ResourceLocation, HotPotTrack> tracks) {
        JsonObject envelope = new JsonObject();
        JsonArray arr = new JsonArray();
        for (HotPotTrack track : tracks.values()) {
            arr.add(track.toJson());
        }
        envelope.add("tracks", arr);
        return GSON.toJson(envelope);
    }

    public static void acceptClientJson(String json) {
        if (json == null || cn.blockforge.orient.framework.pure.Java8.isBlank(json)) {
            return;
        }
        try {
            JsonElement el = cn.blockforge.orient.framework.pure.LegacyJson.parse(json);
            if (!el.isJsonObject()) {
                return;
            }
            JsonObject obj = el.getAsJsonObject();
            if (!obj.has("tracks") || !obj.get("tracks").isJsonArray()) {
                return;
            }
            Map<ResourceLocation, HotPotTrack> parsed = new LinkedHashMap<>();
            for (JsonElement item : obj.getAsJsonArray("tracks")) {
                if (!item.isJsonObject()) {
                    continue;
                }
                JsonObject to = item.getAsJsonObject();
                ResourceLocation id = ResourceLocation.tryParse(stringOr(to, "id", ""));
                if (id == null) {
                    continue;
                }
                HotPotTrack track = parseTrack(id, to);
                if (track != null && !track.notes().isEmpty()) {
                    parsed.put(id, track);
                }
            }
            if (!parsed.isEmpty()) {
                clientTracks = Collections.unmodifiableMap(parsed);
                REVISION.incrementAndGet();
            }
        } catch (RuntimeException error) {
            HotPot.LOGGER.warn("[hotpot] 客户端解析音游谱面同步包失败", error);
        }
    }

    public static void clearClient() {
        clientTracks = null;
        REVISION.incrementAndGet();
    }

    private static Map<ResourceLocation, HotPotTrack> activeMap(boolean client) {
        Map<ResourceLocation, HotPotTrack> local = clientTracks;
        if (client && local != null && !local.isEmpty()) return local;
        return serverTracks;
    }

    private static Map<ResourceLocation, HotPotTrack> loadBuiltinFallback() {
        Map<ResourceLocation, HotPotTrack> fallback = new LinkedHashMap<>();
        ClassLoader cl = HotPotTracks.class.getClassLoader();
        for (String name : BUILTIN_NAMES) {
            String path = "data/" + HotPot.MOD_ID + "/" + FOLDER + "/" + name + ".json";
            try (InputStream stream = cl.getResourceAsStream(path)) {
                if (stream == null) {
                    continue;
                }
                try (java.io.InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                    JsonElement el = cn.blockforge.orient.framework.pure.LegacyJson.parse(reader);
                    if (el.isJsonObject()) {
                        HotPotTrack track = parseTrack(HotPot.id(name), el.getAsJsonObject());
                        if (track != null && !track.notes().isEmpty()) {
                            fallback.put(track.id(), track);
                        }
                    }
                }
            } catch (Exception ignored) {
            }
        }
        return Collections.unmodifiableMap(fallback);
    }

    private static String stringOr(JsonObject obj, String key, String def) {
        return obj.has(key) && obj.get(key).isJsonPrimitive() ? obj.get(key).getAsString() : def;
    }

    private static int intOr(JsonObject obj, String key, int def) {
        return obj.has(key) && obj.get(key).isJsonPrimitive() ? obj.get(key).getAsInt() : def;
    }

    private static float floatOr(JsonObject obj, String key, float def) {
        return obj.has(key) && obj.get(key).isJsonPrimitive() ? obj.get(key).getAsFloat() : def;
    }

    private static int clampInt(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static float clampFloat(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
