// mryt233 改：0.4.3-beta 适配 1.16.5。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

// mryt233 改（2026-11-11）：限定类名改用 import，逻辑不变。
import net.minecraft.network.chat.Component;

import cn.blockforge.orient.framework.game.ConfigBase;
import cn.blockforge.orient.framework.pure.ConfigStore;
import cn.blockforge.orient.framework.pure.ConfigWarning;
import cn.blockforge.orient.framework.pure.NumericConfig;
import com.google.gson.JsonObject;
import net.minecraft.server.MinecraftServer;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 火锅的数值配置门面：键、默认值、范围规则和说明留在内容层；
 * 解析/校验/快照/文件补全由框架 {@link ConfigStore} + {@link ConfigBase} 完成（P1 第四批）。
 * 配置格式、文件名与字段含义保持不变。
 * mryt233 改（2026-11-07）：取值改成查 {@link ConfigStore} 的扁平数值快照（一条路径一次哈希查找），
 * 不再每次按 `.` 拆路径逐层走 JsonObject；快照与扁平表在 load / reload / 应用同步包 / 恢复默认时成对重建，
 * 单人游戏里集成服线程与渲染线程并发读取也安全。作者：mryt233 */
public final class Config {
    private static final String NOTE = "之晗的火锅物语 · 数值配置\n手改玩法参数后由管理员执行 /orientshotpot reload config。营养与蘸料在食用时读取，火力和汤底倍率在下次计算时读取。\n基础时长下次下锅生效，磨制、木桶加工和小游戏从下一次任务生效。烹饪经验在煮熟时确定，取出时结算。\n钓鱼权重下次抽取生效。打草模式及草、睡莲、蘑菇、牛、鸡的掉率改后用 /orientshotpot reload；只改数据包用 /reload。\n粒子强度和备菜架显示数量只改本机。缺项使用默认值；单项无效时回退并警告；运行中重载失败保留上次有效配置。";

    /** 一次重载的结果；警告带语言键（前置检查 W5，mryt233 改 2026-11-01），用 {@link #describe} 显示。 */
    // mryt233 改（2026-11-10）：保留原有构造入口，同时携带保存回执。
    public static final class Loaded {
        private final com.google.gson.JsonObject data;
        private final java.util.List<cn.blockforge.orient.framework.pure.ConfigWarning> warnings;
        private final cn.blockforge.orient.framework.pure.ConfigStore.SaveStatus saveStatus;
        private final java.lang.String reason;
        private final java.nio.file.Path backup;
        public com.google.gson.JsonObject data() { return data; }
        public java.util.List<cn.blockforge.orient.framework.pure.ConfigWarning> warnings() { return warnings; }
        public cn.blockforge.orient.framework.pure.ConfigStore.SaveStatus saveStatus() { return saveStatus; }
        public java.lang.String reason() { return reason; }
        public java.nio.file.Path backup() { return backup; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            Loaded value = (Loaded) other;
            return true && java.util.Objects.equals(data, value.data) && java.util.Objects.equals(warnings, value.warnings) && java.util.Objects.equals(saveStatus, value.saveStatus) && java.util.Objects.equals(reason, value.reason) && java.util.Objects.equals(backup, value.backup);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(data);
            hash = 31 * hash + java.util.Objects.hashCode(warnings);
            hash = 31 * hash + java.util.Objects.hashCode(saveStatus);
            hash = 31 * hash + java.util.Objects.hashCode(reason);
            hash = 31 * hash + java.util.Objects.hashCode(backup);
            return hash;
        }
        @Override public String toString() { return "Loaded[" + "data=" + data + ", warnings=" + warnings + ", saveStatus=" + saveStatus + ", reason=" + reason + ", backup=" + backup + "]"; }

        public Loaded(JsonObject data, List<ConfigWarning> warnings) {
            this(data, warnings, null, "", null);
        }

        public Loaded (com.google.gson.JsonObject data, java.util.List<cn.blockforge.orient.framework.pure.ConfigWarning> warnings, cn.blockforge.orient.framework.pure.ConfigStore.SaveStatus saveStatus, java.lang.String reason, java.nio.file.Path backup) {
            warnings = cn.blockforge.orient.framework.pure.Java8.copyList(warnings);
        
            this.data = data;
            this.warnings = warnings;
            this.saveStatus = saveStatus;
            this.reason = reason;
            this.backup = backup;
        }

        // mryt233 改：写盘异常只留在日志；字段冲突等由本类给出的说明照常显示。
        public Component saveReason() {
            return WRITE_RETRY.equals(reason) ? new net.minecraft.network.chat.TranslatableComponent(WRITE_RETRY) : new net.minecraft.network.chat.TextComponent(reason);
        }
    }

    /** 一条配置警告按玩家语言显示；没有翻译时显示英文。 */
    public static Component describe(ConfigWarning warning) {
        return cn.blockforge.orient.framework.compat.LegacyGame.translatableWithFallback(
            warning.key(), warning.fallback(), warning.args().toArray());
    }

    private static final String FILE_NAME = HotPot.MOD_ID + ".json";
    private static final long MAX_BYTES = 65536;
    private static final String WILD_CROPS_ENABLED = "worldgen.wild_crops_enabled";
    private static final String WILD_CROP_DENSITY = "wild_crop_density_multiplier";
    public static final String WILD_CROP_DENSITY_KEY = "worldgen." + WILD_CROP_DENSITY;
    private static final double DEFAULT_WILD_CROP_DENSITY = 1.0;
    static final List<String> WILD_CROP_IDS = cn.blockforge.orient.framework.pure.Java8.list("scallion", "cilantro", "soybean", "garlic", "tomato",
        "chili_pepper", "peanut", "greens", "zhe_er_gen");
    private static final Map<String, String> WILD_CROP_PATHS = WILD_CROP_IDS.stream()
        .collect(Collectors.toMap(Function.identity(), crop -> "worldgen.wild_crops." + crop));

    private static ConfigStore newStore() {
        return new ConfigStore(FILE_NAME, 1, MAX_BYTES, NOTE, Config::rule, Config::typedRule, Config::fieldHelp,
            message -> HotPot.LOGGER.warn("[hotpot] {}", message));
    }
    private static final ConfigStore STORE = newStore();
    private static final ConfigBase BASE = new ConfigBase(STORE);

    static {
        // mryt233 改（2026-11-05，r135e）：客户端项必须在 load() 之前登记进模板，
        // 否则 client.particle_intensity 会被判成 unknown_key。这里放在静态初始化块最稳妥：
        // SoupBase / Seasoning 的静态块虽然也会调 rememberXxx，但都晚于 Config 类自身的初始化。
        rememberClientDefaults();
        com.google.gson.JsonObject scald = ConfigStore.make(STORE.defaults(), "scald");
        scald.addProperty("damage", 1.0);
        scald.addProperty("cooldown_ticks", 20);
        rememberModeDefaults();
        com.google.gson.JsonObject worldgen = ConfigStore.make(STORE.defaults(), "worldgen");
        worldgen.addProperty("wild_crops_enabled", true);
        worldgen.addProperty(WILD_CROP_DENSITY, DEFAULT_WILD_CROP_DENSITY);
        com.google.gson.JsonObject wildCrops = ConfigStore.make(worldgen, "wild_crops");
        for (String crop : WILD_CROP_IDS) wildCrops.addProperty(crop, true);
        // mryt233 改（第四批 4I / 4J / 4K）：围锅回血、冷锅反胃、干杯、辣度递增与战利品默认值一并进入模板，
        // mryt233 改：这些默认值只在这里登记。HotPotRuntime 在 init 前另行触发 HotPotCooking 登记烹饪兜底与物品时长。
        rememberGameplayDefaults();
        // mryt233 改：只控制第三方通用涮煮，不关闭已有专用配方。
        JsonObject cooking = ConfigStore.make(STORE.defaults(), "cooking");
        cooking.addProperty("generic_food_enabled", true);
        cooking.addProperty("allow_resimmer", true);
    }

    /** mryt233 改（2026-11-05，r134b）：记住配置目录，读文件前先做旧键迁移（见 {@link ConfigMigration}）。 */
    private static volatile Path directory;

    /**
     * mryt233 改（2026-11-05，r135e）：粒子强度永远以本机为准，不受服务端快照覆盖，
     * 所以单独存一份本地值（0～100 的整数百分比）。
     */
    private static volatile int localParticleIntensity = 100;

    /** 粒子强度在扁平快照里的路径（mryt233 改 2026-11-07：取值走扁平表，路径只写这一处）。 */
    private static final String PARTICLE_INTENSITY = "client.particle_intensity";

    /** mryt233 改（2026-11-05，r135e）：当前运行中的服务端（单人集成服用来就地重载）。 */
    private static volatile MinecraftServer activeServer;

    /** 模板默认数值扁平缓存（4F-2 区分「配置显式修改」与「自动补全的模板默认值」）。 */
    private static volatile java.util.Map<String, Double> defaultNumbers;
    /** 快照代次：重载、保存、同步包或模式切换时递增，供指南等客户端缓存检测配置变化。 */
    private static volatile long configRevision = 1L;

    public static long revision() {
        return configRevision;
    }

    private static void bumpRevision() {
        configRevision++;
    }

    private Config() {
    }

    public static void init(Path directory, boolean dedicated) {
        Config.directory = directory;
        defaultNumbers = null;
        migrateLegacyKeys();
        BASE.init(directory, dedicated);
        // mryt233 改（2026-11-05，r135e）：读完本地文件后把客户端粒子强度取回来
        readLocalParticleIntensity();
        bumpRevision();
    }

    public static void load() {
        defaultNumbers = null;
        migrateLegacyKeys();
        BASE.load();
        // mryt233 改（2026-11-05，r135e）：同上，load 之后本地文件里的值才是准的
        readLocalParticleIntensity();
        bumpRevision();
    }

    // mryt233 改：运行中先只读校验；启动仍由独立前置按原有规则兜底。
    private static boolean invalidDocument(ConfigStore.Loaded candidate) {
        return candidate.details().stream().anyMatch(w -> java.util.Arrays.asList("orient_framework.config.too_large", "orient_framework.config.read_failed",
                 "orient_framework.config.json_invalid", "orient_framework.config.root_not_object",
                 "orient_framework.config.format_unsupported", "orient_framework.config.format_invalid").contains(w.key()));
    }

    private static boolean inconsistent(JsonObject data) {
        int perfect = STORE.integer(data, "minigame.rhythm_perfect_ms", 60);
        int good = STORE.integer(data, "minigame.rhythm_good_ms", 130);
        int miss = STORE.integer(data, "minigame.rhythm_miss_ms", 220);
        return perfect > good || good > miss
            || STORE.integer(data, "cooking.tofu_cook_ticks", 200) >= STORE.integer(data, "cooking.tofu_overcook_ticks", 600);
    }

    private static final String WRITE_RETRY = "text." + HotPot.MOD_ID + ".config.msg.write_retry";

    private static Loaded reject(String reason) {
        return new Loaded(cn.blockforge.orient.framework.pure.LegacyJson.copy(STORE.serverData()), cn.blockforge.orient.framework.pure.Java8.list(), ConfigStore.SaveStatus.FAILED, reason, null);
    }

    public static synchronized Loaded reload() {
        if (directory == null) return reject("配置目录未初始化");
        migrateLegacyKeys();
        Path file = directory.resolve(FILE_NAME);
        ConfigStore.Loaded loaded = STORE.read(file);
        if (!java.nio.file.Files.isRegularFile(file) || invalidDocument(loaded) || inconsistent(loaded.data())) {
            String reason = !java.nio.file.Files.isRegularFile(file) ? "找不到配置文件"
                : invalidDocument(loaded) ? "配置文件损坏或不可读" : "久煮时间或节奏判定窗口冲突";
            reason += "，已保留原有设置";
            HotPot.LOGGER.warn("[hotpot] {} ({})", reason, loaded.details().stream().map(ConfigWarning::key).collect(java.util.stream.Collectors.toList()));
            return new Loaded(cn.blockforge.orient.framework.pure.LegacyJson.copy(STORE.serverData()), loaded.details(), ConfigStore.SaveStatus.FAILED, reason, null);
        }
        loaded.details().forEach(w -> HotPot.LOGGER.warn("[hotpot] {}", w.text()));
        if (STORE.serverData().equals(loaded.data())) return new Loaded(loaded.data(), loaded.details());
        defaultNumbers = null;
        STORE.replaceServer(loaded.data());
        // mryt233 改（2026-11-05，r135e）：热重载也要刷新本地粒子强度
        readLocalParticleIntensity();
        HotPotMinigames.onConfigChanged(activeServer);
        HotPotCooking.reviseCookTimes(); // mryt233 改（2026-11-10）：已下锅食材保留基础时长。
        bumpRevision();
        return new Loaded(loaded.data(), loaded.details());
    }

    public static void setServer(MinecraftServer value) {
        // 进服时框架会重读一次文件，同样先迁移（mryt233 改，r134b）
        if (value != null) {
            migrateLegacyKeys();
        }
        // mryt233 改（2026-11-05，r135e）：记住服务端实例，单人集成服存盘后要就地重载
        activeServer = value;
        BASE.setServer(value);
        if (value == null) {
            // mryt233 改（2026-11-10）：关服后不再持有玩家或配方管理器。
            CuttingBoardBlock.clearCache();
            ClothApronProtection.clearCache();
        }
        if (value != null) {
            // 断线（value == null）时快照会退回默认值，此时不要去覆盖玩家本机的粒子强度
            readLocalParticleIntensity();
        }
        bumpRevision();
    }

    /**
     * mryt233 改（2026-11-04，r134b）：豆腐改 ID 后玩家旧配置里的键自动改名（food.tofu → food.cold_tofu 等），
     * 免得每次 reload 都报「不支持的配置项」。有改动才写回；文件无效时不动，交给原来的读取流程。
     */
    private static synchronized void migrateLegacyKeys() {
        Path dir = directory;
        if (dir == null) {
            return;
        }
        List<String> moved = ConfigMigration.migrate(dir.resolve(FILE_NAME), MAX_BYTES, STORE::isValidDocument,
            message -> HotPot.LOGGER.warn("[hotpot] {}", message));
        if (!moved.isEmpty()) {
            HotPot.LOGGER.info("[hotpot] Renamed legacy config keys: {}", String.join(", ", moved));
        }
    }

    public static JsonObject serverSnapshot() {
        return BASE.serverSnapshot();
    }

    /** mryt233 改：只同步供界面展示的倍率，世界生成开关仍只在服务端保留。 */
    public static JsonObject clientSyncSnapshot() {
        com.google.gson.JsonObject data = serverSnapshot();
        com.google.gson.JsonElement worldgen = data.remove("worldgen");
        if (worldgen instanceof JsonObject && ((JsonObject) worldgen).has(WILD_CROP_DENSITY)) {
            ConfigStore.make(data, "worldgen").add(WILD_CROP_DENSITY, ((JsonObject) worldgen).get(WILD_CROP_DENSITY));
        }
        data.remove("client");
        final Object[] orient$subject1 = new Object[1];
if ((orient$subject1[0] = data.get("rack")) instanceof JsonObject) ((JsonObject) orient$subject1[0]).remove("rack_max_visual_items");
        return data;
    }

    public static boolean localPreference(String key) {
        return PARTICLE_INTENSITY.equals(key) || "rack.rack_max_visual_items".equals(key);
    }

    public static JsonObject localChanges(JsonObject changes) {
        JsonObject local = new JsonObject();
        for (String group : cn.blockforge.orient.framework.pure.Java8.list("client", "rack")) {
            if (changes.get(group) instanceof JsonObject) {
                JsonObject fields = changes.getAsJsonObject(group);
                fields.entrySet().forEach(e -> {
                    if (localPreference(group + "." + e.getKey())) ConfigStore.make(local, group).add(e.getKey(), cn.blockforge.orient.framework.pure.LegacyJson.copy(e.getValue()));
                });
            }
        }
        return local;
    }

    public static JsonObject remoteView(JsonObject local) {
        return ConfigStore.merge(ConfigStore.merge(STORE.defaults(), STORE.clientData()), localChanges(local));
    }

    public static boolean hasAuthorityChanges(JsonObject changes) {
        return changes.entrySet().stream().anyMatch(e -> { switch (e.getKey()) {
            case "client" : return  false;
            case "rack" : return  cn.blockforge.orient.framework.pure.LegacyJson.keys(e.getValue().getAsJsonObject()).stream().anyMatch(k -> !k.equals("rack_max_visual_items"));
            default : return  true;
        } });
    }

    public static boolean wildCropEnabled(String crop) {
        return wildCropMultiplier(crop) > 0F;
    }

    static float wildCropMultiplier(String crop) {
        String path = WILD_CROP_PATHS.get(crop);
        if (path == null) return 0F;
        // mryt233 改：三个值必须从同一代服务端快照取，不按工作线程选择客户端快照。
        JsonObject server = STORE.serverData();
        if (!STORE.flag(server, WILD_CROPS_ENABLED, true) || !STORE.flag(server, path, true)) return 0F;
        return (float) STORE.real(server, WILD_CROP_DENSITY_KEY, DEFAULT_WILD_CROP_DENSITY);
    }

    /** 只覆盖界面副本里的远程只读值；世界生成从不读这份客户端数据。 */
    public static void displaySyncedWildCropDensity(JsonObject view) {
        double multiplier = STORE.real(STORE.clientData(), WILD_CROP_DENSITY_KEY, DEFAULT_WILD_CROP_DENSITY);
        ConfigStore.make(view, "worldgen").addProperty(WILD_CROP_DENSITY, multiplier);
    }

    // mryt233 改：界面只显示新一代服主的耗儿鱼配置，绝不写回当前机器。
    public static void displaySyncedFilefish(JsonObject view) {
        JsonObject remote = STORE.clientData();
        JsonObject pair = ConfigStore.make(view, "filefish");
        pair.addProperty("red_broth_enabled", STORE.flag(remote, FILEFISH_PAIRING_ENABLED, true));
        pair.addProperty("red_broth_regen_ticks", STORE.integer(remote, FILEFISH_PAIRING_TICKS, DEFAULT_FILEFISH_REGEN_TICKS));
        pair.addProperty("red_broth_regen_level", STORE.integer(remote, FILEFISH_PAIRING_LEVEL, DEFAULT_FILEFISH_REGEN_LEVEL));
        ConfigStore.make(view, "loot", "filefish_fishing").addProperty("weight",
            STORE.integer(remote, FILEFISH_FISHING_WEIGHT, DEFAULT_FILEFISH_WEIGHT));
        ConfigStore.make(view, "loot", "shrimp_fishing").addProperty("weight",
            STORE.integer(remote, SHRIMP_FISHING_WEIGHT, DEFAULT_LOOT_SHRIMP_FISHING_WEIGHT));
        ConfigStore.make(view, "loot", "crab_fishing").addProperty("weight",
            STORE.integer(remote, CRAB_FISHING_WEIGHT, DEFAULT_CRAB_WEIGHT));
    }

    public static boolean filefishAuthorityKey(String path) {
        return SHRIMP_FISHING_WEIGHT.equals(path) || FILEFISH_FISHING_WEIGHT.equals(path)
            || CRAB_FISHING_WEIGHT.equals(path) || path.startsWith("filefish.");
    }

    public static void keepLocalFilefishSettings(JsonObject changes) {
        changes.remove("filefish");
        final Object[] orient$subject2 = new Object[1];
if ((orient$subject2[0] = changes.get("loot")) instanceof JsonObject) {
            ((JsonObject) orient$subject2[0]).remove("filefish_fishing");
            ((JsonObject) orient$subject2[0]).remove("shrimp_fishing");
            ((JsonObject) orient$subject2[0]).remove("crab_fishing");
            if (((JsonObject) orient$subject2[0]).size() == 0) changes.remove("loot");
        }
    }

    public static void acceptServer(JsonObject data) {
        BASE.acceptServer(data);
        bumpRevision();
    }

    public static void clearClient() {
        // mryt233 改（2026-11-10）：退服释放客户端缓存。
        CuttingBoardBlock.clearCache();
        ClothApronProtection.clearCache();
        BASE.clearClient();
        bumpRevision();
    }

    public static void saveDefaultsIfNeeded() {
        STORE.saveDefaultsIfNeeded();
    }

    // ------------------------------------------------------------------ 客户端粒子强度（r135e）

    /**
     * mryt233 改（2026-11-05，r135e）：客户端粒子强度的默认值，必须在 {@link ConfigStore#load()} 之前登记进模板，
     * 否则读文件时 client.particle_intensity 会被判成 unknown_key。由静态初始化块调用。
     */
    private static void rememberClientDefaults() {
        ConfigStore.make(STORE.defaults(), "client").addProperty("particle_intensity", 100);
    }

    /**
     * mryt233 改（2026-11-05，r135e）：从本地文件解析结果里取回粒子强度，缺项 / 写错都保持 100。
     * mryt233 改（2026-11-07）：改成扁平查表，不再逐层取 client 子对象再判类型。
     */
    private static void readLocalParticleIntensity() {
        localRackVisual = STORE.integer(STORE.serverData(), "rack.rack_max_visual_items", DEFAULT_RACK_VISUAL);
        JsonObject server = STORE.serverData();
        if (!STORE.contains(server, PARTICLE_INTENSITY)) {
            // 没有这一项、或者写成了非数字：继续用上一份本地值（配置解析那边已经报过警告）
            return;
        }
        localParticleIntensity = Math.max(0, Math.min(100,
            STORE.integer(server, PARTICLE_INTENSITY, localParticleIntensity)));
    }

    /** mryt233 改（2026-11-05，r135e）：本机粒子强度百分比 0～100（0=关闭粒子）。 */
    public static int particleIntensity() {
        return localParticleIntensity;
    }

    /** mryt233 改（2026-11-05，r135e）：粒子强度折算成 0.0F～1.0F 的缩放系数。 */
    public static float particleScale() {
        return Math.max(0F, Math.min(1F, localParticleIntensity / 100F));
    }

    /** mryt233 改（2026-11-05，r135e）：设置本机粒子强度，超出 0～100 自动夹紧；只改内存，存盘走 {@link #saveAndReload}。 */
    public static void setParticleIntensity(int percent) {
        localParticleIntensity = Math.max(0, Math.min(100, percent));
    }

    /**
     * mryt233 改（2026-11-05，r135e）：给游戏内设置界面用的可编辑副本（进界面时读它）。
     * 本地文件存在就用它解析出的快照，否则用默认值；client.particle_intensity 同步成本机当前值。
     */
    public static JsonObject editableCopy() {
        Path file = directory == null ? null : directory.resolve(FILE_NAME);
        JsonObject copy = activeServer == null && file != null
            ? STORE.read(file).data() : cn.blockforge.orient.framework.pure.LegacyJson.copy(STORE.serverData());
        ConfigStore.make(copy, "client").addProperty("particle_intensity", localParticleIntensity);
        return copy;
    }

    /** 只提交编辑者真正改过的叶子；菜单打开期间的其他热重载不由旧副本覆盖。 */
    public static JsonObject editedChanges(JsonObject before, JsonObject after) {
        com.google.gson.JsonObject changes = new JsonObject();
        after.entrySet().forEach(entry -> {
            String key = entry.getKey();
            com.google.gson.JsonElement value = entry.getValue(); com.google.gson.JsonElement old = before.get(key);
            if (value.isJsonObject() && old != null && old.isJsonObject()) {
                com.google.gson.JsonObject child = editedChanges(old.getAsJsonObject(), value.getAsJsonObject());
                if (child.size() != 0) changes.add(key, child);
            } else if (!value.equals(old)) changes.add(key, cn.blockforge.orient.framework.pure.LegacyJson.copy(value));
        });
        return changes;
    }

    /** mryt233 改（2026-11-05，r135e）：默认值副本，供设置界面的「恢复默认」按钮使用。 */
    public static JsonObject defaultsCopy() {
        return cn.blockforge.orient.framework.pure.LegacyJson.copy(STORE.defaults());
    }

    /** mryt233 改（2026-11-10）：保存结果如实回传；文件备份和安全写入统一交给 ConfigStore。 */
    public static synchronized Loaded saveAndReload(JsonObject edited) {
        return saveChanges(null, edited);
    }

    private static boolean conflict(JsonObject opening, JsonObject disk, JsonObject edited) {
        for (java.util.Map.Entry<String, com.google.gson.JsonElement> e : edited.entrySet()) {
            com.google.gson.JsonElement base = opening.get(e.getKey());
            com.google.gson.JsonElement now = disk.get(e.getKey());
            if (base instanceof JsonObject && now instanceof JsonObject && e.getValue() instanceof JsonObject) {
                JsonObject before=base.getAsJsonObject(), current=now.getAsJsonObject(), child=e.getValue().getAsJsonObject();
                if (conflict(before, current, child)) return true;
            } else if (!java.util.Objects.equals(base, now) && !e.getValue().equals(now)) return true;
        }
        return false;
    }

    public static synchronized Loaded saveChanges(JsonObject opening, JsonObject edited) {
        migrateLegacyKeys();
        // 前置 0.2.4 写盘失败也会发布内存值。临时实例仅负责校验、原子写盘和备份，成功才发布。
        if (directory == null) return reject("配置目录未初始化");
        ConfigStore staging = newStore();
        cn.blockforge.orient.framework.pure.LegacyJson.copy(STORE.defaults()).entrySet().forEach(e -> staging.defaults().add(e.getKey(), e.getValue()));
        staging.init(directory);
        ConfigStore.Loaded disk = staging.read(directory.resolve(FILE_NAME));
        JsonObject patch = edited == null ? new JsonObject() : edited;
        if (invalidDocument(disk)) {
            if (opening != null && !hasAuthorityChanges(patch)) return reject("原配置不可读，请先修复，未覆盖本地文件");
            patch = ConfigStore.merge(STORE.serverData(), patch);
        } else if (opening != null && conflict(opening, disk.data(), patch)) {
            return reject("同一设置已在别处修改，请重新打开设置页");
        }
        ConfigStore.Loaded preview = staging.parse(ConfigStore.merge(disk.data(), patch).toString());
        if (invalidDocument(preview) || inconsistent(preview.data())) return reject("配置字段冲突，请核对久煮时间和节奏判定窗口");
        ConfigStore.Saved saved = staging.saveEdited(patch);
        if (saved.status() != ConfigStore.SaveStatus.WRITTEN) {
            HotPot.LOGGER.warn("[hotpot] {}", saved.reason());
            return new Loaded(cn.blockforge.orient.framework.pure.LegacyJson.copy(STORE.serverData()), saved.loaded().details(),
                ConfigStore.SaveStatus.FAILED, WRITE_RETRY, saved.backup());
        }
        if (!STORE.serverData().equals(saved.loaded().data())) {
            defaultNumbers = null;
            STORE.replaceServer(saved.loaded().data());
            readLocalParticleIntensity();
            HotPotCooking.reviseCookTimes();
            HotPotMinigames.onConfigChanged(activeServer);
            if (activeServer != null && !activeServer.isDedicatedServer()) {
                BASE.acceptServer(saved.loaded().data());
            }
            bumpRevision();
        }
        return new Loaded(saved.loaded().data(), saved.loaded().details(),
            saved.status(), saved.reason(), saved.backup());
    }

    // ------------------------------------------------------------------ 取值（mryt233 改 2026-11-07：全部走扁平快照）

    /**
     * mryt233 改（2026-11-07）：所有取值都是一次哈希查找，不再「拆路径 + 逐层遍历 JsonObject」。
     * 路径拼在调用处（`food.` + id + `.hunger`），和原来 ConfigStore.read(...) 的层级完全对应，行为不变。
     * 每次现读快照，改完配置 /orientshotpot reload 立即生效；单人游戏里集成服线程与渲染线程并发读也安全。
     */
    private static JsonObject snapshot() {
        return BASE.current();
    }

    /** mryt233 改（2026-11-07）：读取一条数值配置（小数），一次哈希查找；没有这一项就用 fallback。 */
    public static double real(String path, double fallback) {
        return STORE.real(snapshot(), path, fallback);
    }

    /** mryt233 改（2026-11-07）：读取一条数值配置（整数），一次哈希查找；没有这一项就用 fallback。 */
    public static int integer(String path, int fallback) {
        return STORE.integer(snapshot(), path, fallback);
    }

    /** mryt233 改（2026-11-07）：这一条配置在不在（用来区分「没配」与「配成默认值」）。 */
    public static boolean has(String path) {
        return STORE.contains(snapshot(), path);
    }

    /** 读取布尔配置项（一次哈希查找）。 */
    public static boolean flag(String path, boolean fallback) {
        return STORE.flag(snapshot(), path, fallback);
    }

    /** 读取字符串配置项（一次哈希查找）。 */
    public static String text(String path, String fallback) {
        return STORE.text(snapshot(), path, fallback);
    }

    /**
     * 仅当配置文件中显式存在且数值与模板默认值不同时才覆盖 {@code fallback}，
     * 用于实现「配置文件显式修改 &gt; 数据包 &gt; 代码默认值」优先级（4F-2 拍板 12）。
     */
    public static float overriddenReal(String path, float fallback) {
        if (!has(path)) {
            return fallback;
        }
        double current = real(path, fallback);
        Double def = defaultsNumbers().get(path);
        return (def == null || Math.abs(current - def) > 1e-6) ? (float) current : fallback;
    }

    /** {@link #overriddenReal} 的整数版本。 */
    public static int overriddenInt(String path, int fallback) {
        if (!has(path)) {
            return fallback;
        }
        int current = integer(path, fallback);
        Double def = defaultsNumbers().get(path);
        return (def == null || current != (int) (double) def) ? current : fallback;
    }

    private static java.util.Map<String, Double> defaultsNumbers() {
        java.util.Map<String, Double> cached = defaultNumbers;
        if (cached != null) {
            return cached;
        }
        synchronized (Config.class) {
            if (defaultNumbers != null) {
                return defaultNumbers;
            }
            java.util.Map<String, Double> built = new java.util.HashMap<>();
            flattenNumbers("", STORE.defaults(), built);
            defaultNumbers = cn.blockforge.orient.framework.pure.Java8.copyMap(built);
            return defaultNumbers;
        }
    }

    private static void flattenNumbers(String prefix, JsonObject obj, java.util.Map<String, Double> out) {
        for (java.util.Map.Entry<java.lang.String, com.google.gson.JsonElement> entry : obj.entrySet()) {
            String key = prefix.isEmpty() ? entry.getKey() : prefix + "." + entry.getKey();
            com.google.gson.JsonElement value = entry.getValue();
            if (value.isJsonObject()) {
                flattenNumbers(key, value.getAsJsonObject(), out);
            } else if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isNumber()) {
                out.put(key, value.getAsDouble());
            }
        }
    }

    public static int foodHunger(String id, int fallback) {
        return integer("food." + id + ".hunger", fallback);
    }

    public static float foodSaturation(String id, float fallback) {
        return (float) real("food." + id + ".saturation", fallback);
    }

    public static float soupSpeed(String id, float fallback) {
        return (float) real("soup_speed." + id, fallback);
    }

    /** 4F-2：配置显式修改 > 数据包 > 代码默认值（仅对内置汤底使用）。 */
    public static float overriddenSoupSpeed(String id, float fallback) {
        return overriddenReal("soup_speed." + id, fallback);
    }

    /**
     * mryt233 改（2026-11-05）：汤碗分组里的整数项，路径 soup_bowl.&lt;汤底&gt;.&lt;键&gt;
     * （hunger / duration / amplifier / second_duration / second_amplifier / fire_duration / fire_amplifier /
     * hunger_duration / hunger_amplifier；r139 起用 second_* 取代原来的 slow_*）。
     * 每次现读快照，改完配置 /orientshotpot reload 立即生效。
     */
    public static int soupBowlInt(String id, String key, int fallback) {
        return integer("soup_bowl." + id + "." + key, fallback);
    }

    /** 4F-2：配置显式修改 > 数据包 > 代码默认值。 */
    public static int overriddenSoupBowlInt(String id, String key, int fallback) {
        return overriddenInt("soup_bowl." + id + "." + key, fallback);
    }

    /** mryt233 改（2026-11-05）：汤碗的小数项（目前只有 saturation），路径 soup_bowl.&lt;汤底&gt;.&lt;键&gt;。 */
    public static float soupBowlFloat(String id, String key, float fallback) {
        return (float) real("soup_bowl." + id + "." + key, fallback);
    }

    /** 4F-2：配置显式修改 > 数据包 > 代码默认值。 */
    public static float overriddenSoupBowlFloat(String id, String key, float fallback) {
        return overriddenReal("soup_bowl." + id + "." + key, fallback);
    }

    public static float fuelPower(String id, float fallback) {
        return (float) real("fuel." + id + ".power", fallback);
    }

    public static int fuelTicks(String id, int fallback) {
        return integer("fuel." + id + ".burn_ticks", fallback);
    }

    public static int seasoningTicks(String id, int fallback) {
        return integer("seasoning." + id + ".duration", fallback);
    }

    /** 4F-2：配置显式修改 > 数据包 > 代码默认值。 */
    public static int overriddenSeasoningTicks(String id, int fallback) {
        return overriddenInt("seasoning." + id + ".duration", fallback);
    }

    public static int seasoningAmplifier(String id, int fallback) {
        return integer("seasoning." + id + ".amplifier", fallback);
    }

    /** 4F-2：配置显式修改 > 数据包 > 代码默认值。 */
    public static int overriddenSeasoningAmplifier(String id, int fallback) {
        return overriddenInt("seasoning." + id + ".amplifier", fallback);
    }

    public static int seasoningHunger(String id, int fallback) {
        return integer("seasoning." + id + ".hunger", fallback);
    }

    /** 4F-2：配置显式修改 > 数据包 > 代码默认值。 */
    public static int overriddenSeasoningHunger(String id, int fallback) {
        return overriddenInt("seasoning." + id + ".hunger", fallback);
    }

    public static int drinkHunger(int fallback) {
        return integer("drink.sip.hunger", fallback);
    }

    public static float drinkSaturation(float fallback) {
        return (float) real("drink.sip.saturation", fallback);
    }

    /**
     * mryt233 改（2026-11-05）：某种饮料每口正面效果的整数项，路径 drink.&lt;饮料&gt;.&lt;键&gt;
     * （duration / amplifier）。与 drink.sip.&lt;键&gt;（每口回多少饥饿值）是两组不同的键。
     */
    public static int drinkInt(String id, String key, int fallback) {
        return integer("drink." + id + "." + key, fallback);
    }

    public static int fallbackTicks(int fallback) {
        return integer("cooking.fallback_ticks", fallback);
    }

    public static float fallbackXp(float fallback) {
        return (float) real("cooking.fallback_xp", fallback);
    }

    /**
     * mryt233 改（2026-11-04）：整块冷豆腐在锅里煮成热豆腐的刻数。
     * 路径 `cooking.tofu_cook_ticks`（r134b 从 `food.tofu.cook_ticks` 挪到 cooking 组，旧键自动迁移），
     * 锅那边现读，reload 立即生效。
     */
    public static int tofuCookTicks(int fallback) {
        return integer("cooking.tofu_cook_ticks", fallback);
    }

    /** 豆腐从下锅到煮过头的总刻数（含煮熟那段），路径 `cooking.tofu_overcook_ticks`。 */
    public static int tofuOvercookTicks(int fallback) {
        return integer("cooking.tofu_overcook_ticks", fallback);
    }

    public static float xpPerItem(float fallback) {
        return (float) real("cooking.xp_per_item", fallback);
    }

    /**
     * mryt233 改（2026-11-05）：某种生食材在火锅里的涮煮刻数，路径 cooking.items.&lt;物品注册路径&gt;。
     * 值就是刻数本身（不是对象）。登记过的食材不再问数据包熔炉配方，直接在配置里改、reload 立即生效。
     * 没登记过返回 fallback，让锅那边照旧走熔炉配方 / 兜底。
     */
    public static int itemCookTicks(String id, int fallback) {
        return integer("cooking.items." + id, fallback);
    }

    /**
     * mryt233 改（2026-11-05）：这个物品有没有单独的涮煮时间（决定锅要不要绕过熔炉配方）。
     * mryt233 改（2026-11-07）：与 {@link #itemCookTicks} 共用同一张扁平表，调用方「先问有没有、再问多少」
     * 不会再各走一遍 JsonObject 树。
     */
    public static boolean hasItemCookTicks(String id) {
        return has("cooking.items." + id);
    }

    // ------------------------------------------------------------------ 4I / 4J / 4K 新增默认值常量与访问器（mryt233 改）

    static final int DEFAULT_WARMTH_INTERVAL_TICKS = 80;
    static final int DEFAULT_WARMTH_RANGE = 6;
    static final int DEFAULT_WARMTH_DURATION = 200;
    static final int DEFAULT_WARMTH_AMPLIFIER = 0;

    static final float DEFAULT_COLD_POT_NAUSEA_CHANCE = 0.3F;
    static final int DEFAULT_COLD_POT_NAUSEA_DURATION = 300;

    static final int DEFAULT_CHEERS_COOLDOWN_TICKS = 20;
    static final int DEFAULT_CHEERS_LUCK_DURATION = 600;
    static final int DEFAULT_CHEERS_LUCK_AMPLIFIER = 0;
    static final int DEFAULT_CHEERS_REGEN_DURATION = 100;
    static final int DEFAULT_CHEERS_REGEN_AMPLIFIER = 0;
    static final int DEFAULT_CHEERS_BONUS_HUNGER = 1;
    static final float DEFAULT_CHEERS_BONUS_SATURATION = 0.4F;

    static final int DEFAULT_SPICY_LEVEL_DURATION_STEP = 60;
    static final int DEFAULT_SPICY_LEVEL_AMPLIFIER_FROM = 1;
    static final int DEFAULT_SPICY_SECOND_BONUS_L1 = 60;
    static final int DEFAULT_SPICY_SECOND_BONUS_L2 = 80;
    static final int DEFAULT_SPICY_SECOND_BONUS_L3 = 120;
    static final int DEFAULT_SPICY_FIRE_FROM_LEVEL = 2;
    static final int DEFAULT_SPICY_FIRE_TOP_MULTIPLIER = 2;
    static final int DEFAULT_SPICY_HUNGER_TOP_BONUS = 40;
    static final int DEFAULT_SPICY_MOUTH_FIRE_FROM_LEVEL = 3;
    static final int DEFAULT_SPICY_MOUTH_FIRE_TICKS = 40;

    static final int DEFAULT_LOOT_SHRIMP_FISHING_WEIGHT = 20;
    private static final int DEFAULT_CRAB_WEIGHT = 8;
    public static final String SHRIMP_FISHING_WEIGHT = "loot.shrimp_fishing.weight";
    public static final String CRAB_FISHING_WEIGHT = "loot.crab_fishing.weight";
    // mryt233 改：耗儿鱼和原有虾池的配置相互独立。
    public static final String FILEFISH_FISHING_WEIGHT = "loot.filefish_fishing.weight";
    public static final String FILEFISH_PAIRING_ENABLED = "filefish.red_broth_enabled";
    public static final String FILEFISH_PAIRING_TICKS = "filefish.red_broth_regen_ticks";
    public static final String FILEFISH_PAIRING_LEVEL = "filefish.red_broth_regen_level";
    private static final int DEFAULT_FILEFISH_WEIGHT = 8;
    private static final int DEFAULT_FILEFISH_REGEN_TICKS = 100;
    private static final int DEFAULT_FILEFISH_REGEN_LEVEL = 1;
    static final float DEFAULT_LOOT_LILY_PAD_LOTUS_ROOT_CHANCE = 0.5F;
    static final float DEFAULT_LOOT_MUSHROOM_ENOKI_CHANCE = 0.5F;
    static final float DEFAULT_LOOT_COW_BEEF_LOIN_CHANCE = 0.25F;
    static final float DEFAULT_LOOT_COW_BEEF_LOIN_LOOTING_BONUS = 0.1F;
    static final float DEFAULT_LOOT_CHICKEN_FEET_CHANCE = 0.5F;
    static final float DEFAULT_LOOT_CHICKEN_FEET_LOOTING_BONUS = 0.1F;

    public static final String MODE_FULL = "full";
    public static final String MODE_SIMPLE = "simple";
    static final String DEFAULT_MODE_PRESET = MODE_FULL;
    static final boolean DEFAULT_MODE_DETAILED_TOFU_PROCESSING = true;
    static final boolean DEFAULT_MODE_PENALTIES_ENABLED = true;
    static final boolean DEFAULT_MODE_CROPS_REPLACE_GRASS = true;
    static final boolean DEFAULT_MODE_MINIGAMES_ENABLED = true;
    static final boolean DEFAULT_MODE_RACK_SWAP_MATERIALS = true;
    static final boolean DEFAULT_MODE_SIMPLE_UI_COLLAPSE = false;

    static final float DEFAULT_CROPS_GROWTH_RATE = 1.0F;
    static final int MAX_CROPS_GROWTH_RATE = 10; // mryt233 改：校验与随机刻共用。
    static final boolean DEFAULT_CROPS_BONEMEAL_ENABLED = true;

    static final float DEFAULT_MILL_TURNS_MULTIPLIER = 1.0F;
    static final float DEFAULT_VAT_TIME_MULTIPLIER = 1.0F;
    static final int DEFAULT_MILL_WATER_USES = 3;
    public static final String TABLE_MAT_ANY_SOLID = "any_solid";
    public static final String TABLE_MAT_TAG_ONLY = "tag_only";
    public static final String TABLE_MAT_OFF = "off";
    public static final String DEFAULT_TABLE_MATERIALS_MODE = TABLE_MAT_ANY_SOLID;

    static final boolean DEFAULT_MINIGAME_ALLOW_VIRTUAL_PLATE = true;
    static final int DEFAULT_MINIGAME_INVITE_TIMEOUT_TICKS = 300;
    static final int DEFAULT_MINIGAME_INVITE_RANGE = 8;
    static final int DEFAULT_MINIGAME_RUSH_DURATION_TICKS = 200;
    static final int DEFAULT_MINIGAME_RUSH_MAX_CPS = 16;
    static final int DEFAULT_MINIGAME_RUSH_HITS_PER_BITE = 5;
    static final int DEFAULT_MINIGAME_RHYTHM_PERFECT_MS = 60;
    static final int DEFAULT_MINIGAME_RHYTHM_GOOD_MS = 130;
    static final int DEFAULT_MINIGAME_RHYTHM_MISS_MS = 220;
    static final float DEFAULT_MINIGAME_RHYTHM_COMBO_MULTIPLIER = 1.0F;

    public static int warmthIntervalTicks() {
        return integer("warmth.interval_ticks", DEFAULT_WARMTH_INTERVAL_TICKS);
    }

    public static int warmthRange() {
        return integer("warmth.range", DEFAULT_WARMTH_RANGE);
    }

    public static int warmthDuration() {
        return integer("warmth.duration", DEFAULT_WARMTH_DURATION);
    }

    public static int warmthAmplifier() {
        return integer("warmth.amplifier", DEFAULT_WARMTH_AMPLIFIER);
    }

    public static float coldPotNauseaChance() {
        return (float) real("cold_pot.nausea_chance", DEFAULT_COLD_POT_NAUSEA_CHANCE);
    }

    public static int coldPotNauseaDuration() {
        return integer("cold_pot.nausea_duration", DEFAULT_COLD_POT_NAUSEA_DURATION);
    }

    public static int cheersCooldownTicks() {
        return integer("cheers.cooldown_ticks", DEFAULT_CHEERS_COOLDOWN_TICKS);
    }

    public static int cheersLuckDuration() {
        return integer("cheers.luck_duration", DEFAULT_CHEERS_LUCK_DURATION);
    }

    public static int cheersLuckAmplifier() {
        return integer("cheers.luck_amplifier", DEFAULT_CHEERS_LUCK_AMPLIFIER);
    }

    public static int cheersRegenDuration() {
        return integer("cheers.regen_duration", DEFAULT_CHEERS_REGEN_DURATION);
    }

    public static int cheersRegenAmplifier() {
        return integer("cheers.regen_amplifier", DEFAULT_CHEERS_REGEN_AMPLIFIER);
    }

    public static int cheersBonusHunger() {
        return integer("cheers.bonus.hunger", DEFAULT_CHEERS_BONUS_HUNGER);
    }

    public static float cheersBonusSaturation() {
        return (float) real("cheers.bonus.saturation", DEFAULT_CHEERS_BONUS_SATURATION);
    }

    public static int spicyLevelDurationStep() {
        return integer("spicy.level_duration_step", DEFAULT_SPICY_LEVEL_DURATION_STEP);
    }

    public static int spicyLevelAmplifierFrom() {
        return integer("spicy.level_amplifier_from", DEFAULT_SPICY_LEVEL_AMPLIFIER_FROM);
    }

    public static int spicySecondBonusL1() {
        return integer("spicy.second_bonus_l1", DEFAULT_SPICY_SECOND_BONUS_L1);
    }

    public static int spicySecondBonusL2() {
        return integer("spicy.second_bonus_l2", DEFAULT_SPICY_SECOND_BONUS_L2);
    }

    public static int spicySecondBonusL3() {
        return integer("spicy.second_bonus_l3", DEFAULT_SPICY_SECOND_BONUS_L3);
    }

    public static int spicyFireFromLevel() {
        return integer("spicy.fire_from_level", DEFAULT_SPICY_FIRE_FROM_LEVEL);
    }

    public static int spicyFireTopMultiplier() {
        return integer("spicy.fire_top_multiplier", DEFAULT_SPICY_FIRE_TOP_MULTIPLIER);
    }

    public static int spicyHungerTopBonus() {
        return integer("spicy.hunger_top_bonus", DEFAULT_SPICY_HUNGER_TOP_BONUS);
    }

    public static int spicyMouthFireFromLevel() {
        return integer("spicy.mouth_fire_from_level", DEFAULT_SPICY_MOUTH_FIRE_FROM_LEVEL);
    }

    public static int spicyMouthFireTicks() {
        return integer("spicy.mouth_fire_ticks", DEFAULT_SPICY_MOUTH_FIRE_TICKS);
    }

    public static boolean genericFoodEnabled() { return flag("cooking.generic_food_enabled", true); }
    public static boolean allowResimmer() { return flag("cooking.allow_resimmer", true); }

    public static int lootFilefishFishingWeight() {
        return STORE.integer(STORE.serverData(), FILEFISH_FISHING_WEIGHT, DEFAULT_FILEFISH_WEIGHT);
    }

    public static boolean filefishPairingEnabled() { return flag(FILEFISH_PAIRING_ENABLED, true); }
    public static int filefishPairingTicks() { return integer(FILEFISH_PAIRING_TICKS, DEFAULT_FILEFISH_REGEN_TICKS); }
    public static int filefishPairingLevel() { return integer(FILEFISH_PAIRING_LEVEL, DEFAULT_FILEFISH_REGEN_LEVEL); }

    public static int lootShrimpFishingWeight() {
        return STORE.integer(STORE.serverData(), SHRIMP_FISHING_WEIGHT, DEFAULT_LOOT_SHRIMP_FISHING_WEIGHT);
    }

    public static int lootCrabFishingWeight() {
        return STORE.integer(STORE.serverData(), CRAB_FISHING_WEIGHT, DEFAULT_CRAB_WEIGHT);
    }

    // mryt233 改：战利品表的工作线程并非客户端，不等待配置包回送。
    public static float lootGarnishChance(String id, float fallback) {
        return (float) STORE.real(STORE.serverData(), "loot.garnish." + id + ".chance", fallback);
    }

    public static float lootLilyPadLotusRootChance() {
        return (float) STORE.real(STORE.serverData(), "loot.lily_pad.lotus_root.chance", DEFAULT_LOOT_LILY_PAD_LOTUS_ROOT_CHANCE);
    }

    public static float lootMushroomEnokiChance() {
        return (float) STORE.real(STORE.serverData(), "loot.mushroom.enoki.chance", DEFAULT_LOOT_MUSHROOM_ENOKI_CHANCE);
    }

    public static float lootCowBeefLoinChance() {
        return (float) STORE.real(STORE.serverData(), "loot.cow.beef_loin.chance", DEFAULT_LOOT_COW_BEEF_LOIN_CHANCE);
    }

    public static float lootCowBeefLoinLootingBonus() {
        return (float) STORE.real(STORE.serverData(), "loot.cow.beef_loin.looting_bonus", DEFAULT_LOOT_COW_BEEF_LOIN_LOOTING_BONUS);
    }

    public static float lootChickenFeetChance() {
        return (float) STORE.real(STORE.serverData(), "loot.chicken.chicken_feet.chance", DEFAULT_LOOT_CHICKEN_FEET_CHANCE);
    }

    public static float lootChickenFeetLootingBonus() {
        return (float) STORE.real(STORE.serverData(), "loot.chicken.chicken_feet.looting_bonus", DEFAULT_LOOT_CHICKEN_FEET_LOOTING_BONUS);
    }

    // ------------------------------------------------------------------ 精简 / 完整模式开关组

    public static String modePreset() {
        return text("mode.preset", DEFAULT_MODE_PRESET);
    }

    public static boolean isSimpleMode() {
        return MODE_SIMPLE.equals(modePreset());
    }

    public static boolean detailedTofuProcessing() {
        return flag("mode.detailed_tofu_processing", DEFAULT_MODE_DETAILED_TOFU_PROCESSING);
    }

    public static boolean penaltiesEnabled() {
        return flag("mode.penalties_enabled", DEFAULT_MODE_PENALTIES_ENABLED);
    }

    public static boolean cropsReplaceGrass() {
        return STORE.flag(STORE.serverData(), "mode.crops_replace_grass", DEFAULT_MODE_CROPS_REPLACE_GRASS);
    }

    public static boolean minigamesEnabled() {
        return flag("mode.minigames_enabled", DEFAULT_MODE_MINIGAMES_ENABLED);
    }

    // mryt233 改：仅通用平衡兜底和展示预算进配置；每物品规则在数据包里。
    public static final int DEFAULT_RACK_STACK = 12;
    public static final int DEFAULT_RACK_VISUAL = 8;

    public static final String RACK_RULES = "rules", RACK_OVERRIDE = "override";
    private static volatile int localRackVisual = DEFAULT_RACK_VISUAL;

    public static boolean rackCapacityOverride() { return RACK_OVERRIDE.equals(text("rack.capacity_policy", RACK_RULES)); }
    public static int rackOverrideMaxStack() { return integer("rack.override_max_stack", DEFAULT_RACK_STACK); }
    public static boolean rackAutoOverflow() { return flag("rack.auto_overflow_to_adjacent", true); }
    public static int rackDefaultMaxStack() { return integer("rack.rack_default_max_stack", DEFAULT_RACK_STACK); }
    public static int rackMaxVisualItems() { return localRackVisual; }

    public static boolean rackSwapMaterials() {
        return flag("mode.rack_swap_materials", DEFAULT_MODE_RACK_SWAP_MATERIALS);
    }

    public static boolean simpleUiCollapse() {
        return flag("mode.simple_ui_collapse", DEFAULT_MODE_SIMPLE_UI_COLLAPSE);
    }

    public static float cropsGrowthRate() {
        return (float) real("crops.growth_rate", DEFAULT_CROPS_GROWTH_RATE);
    }

    public static boolean cropsBonemealEnabled() {
        return flag("crops.bonemeal_enabled", DEFAULT_CROPS_BONEMEAL_ENABLED);
    }

    public static float millTurnsMultiplier() {
        return (float) real("processing.mill_turns_multiplier", DEFAULT_MILL_TURNS_MULTIPLIER);
    }

    public static float vatTimeMultiplier() {
        return (float) real("processing.vat_time_multiplier", DEFAULT_VAT_TIME_MULTIPLIER);
    }

    public static int millWaterUses() {
        return Math.max(1, integer("processing.mill_water_uses", DEFAULT_MILL_WATER_USES));
    }

    /** 桌架可换材质判定模式：any_solid / tag_only / off。 */
    public static String tableMaterialsMode() {
        return text("table_materials.mode", DEFAULT_TABLE_MATERIALS_MODE);
    }

    public static boolean minigameAllowVirtualPlate() {
        return flag("minigame.allow_virtual_plate", DEFAULT_MINIGAME_ALLOW_VIRTUAL_PLATE);
    }

    public static int minigameInviteTimeoutTicks() {
        return integer("minigame.invite_timeout_ticks", DEFAULT_MINIGAME_INVITE_TIMEOUT_TICKS);
    }

    public static int minigameInviteRange() {
        return integer("minigame.invite_range", DEFAULT_MINIGAME_INVITE_RANGE);
    }

    public static int minigameRushDurationTicks() {
        return integer("minigame.rush_duration_ticks", DEFAULT_MINIGAME_RUSH_DURATION_TICKS);
    }

    public static int minigameRushMaxCps() {
        return Math.max(1, integer("minigame.rush_max_cps", DEFAULT_MINIGAME_RUSH_MAX_CPS));
    }

    public static int minigameRushHitsPerBite() {
        return Math.max(1, integer("minigame.rush_hits_per_bite", DEFAULT_MINIGAME_RUSH_HITS_PER_BITE));
    }

    public static int minigameRhythmPerfectMs() {
        return integer("minigame.rhythm_perfect_ms", DEFAULT_MINIGAME_RHYTHM_PERFECT_MS);
    }

    public static int minigameRhythmGoodMs() {
        return Math.max(minigameRhythmPerfectMs(), integer("minigame.rhythm_good_ms", DEFAULT_MINIGAME_RHYTHM_GOOD_MS));
    }

    public static int minigameRhythmMissMs() {
        return Math.max(minigameRhythmGoodMs(), integer("minigame.rhythm_miss_ms", DEFAULT_MINIGAME_RHYTHM_MISS_MS));
    }

    public static float minigameRhythmComboMultiplier() {
        return (float) real("minigame.rhythm_combo_multiplier", DEFAULT_MINIGAME_RHYTHM_COMBO_MULTIPLIER);
    }

    /** 供数据包条件配方等通用逻辑按路径读布尔开关；找不到默认键时退回 {@code false}。 */
    public static boolean modeCondition(String path, boolean expected) {
        boolean def = STORE.flag(STORE.defaults(), path, false);
        return flag(path, def) == expected;
    }

    /** 将一套预设（full / simple）写入可编辑副本中的 {@code mode.*} 节点。 */
    public static JsonObject applyModePreset(JsonObject root, String preset) {
        boolean full = !MODE_SIMPLE.equals(preset);
        JsonObject mode = ConfigStore.make(root, "mode");
        mode.addProperty("preset", full ? MODE_FULL : MODE_SIMPLE);
        mode.addProperty("detailed_tofu_processing", full);
        mode.addProperty("penalties_enabled", full);
        mode.addProperty("crops_replace_grass", full);
        mode.addProperty("minigames_enabled", full);
        mode.addProperty("rack_swap_materials", full);
        mode.addProperty("simple_ui_collapse", !full);
        return root;
    }

    /** 服务端命令或快捷切换使用：套用模式预设并立即持久化与热重载。 */
    public static synchronized Loaded switchMode(String preset) {
        JsonObject edited = new JsonObject();
        applyModePreset(edited, preset);
        return saveAndReload(edited);
    }

    // ------------------------------------------------------------------ 默认值登记

    public static void rememberFood(String id, int hunger, float saturation) {
        JsonObject node = ConfigStore.make(STORE.defaults(), "food", id);
        node.addProperty("hunger", hunger);
        node.addProperty("saturation", saturation);
    }

    public static void rememberSoupSpeed(String id, float speed) {
        defaultNumbers = null;
        ConfigStore.make(STORE.defaults(), "soup_speed").addProperty(id, speed);
    }

    public static void rememberFuel(String id, float power, int ticks) {
        JsonObject node = ConfigStore.make(STORE.defaults(), "fuel", id);
        node.addProperty("power", power);
        node.addProperty("burn_ticks", ticks);
    }

    public static void rememberSeasoning(String id, int duration, int amplifier, int hunger) {
        defaultNumbers = null;
        JsonObject node = ConfigStore.make(STORE.defaults(), "seasoning", id);
        node.addProperty("duration", duration);
        node.addProperty("amplifier", amplifier);
        node.addProperty("hunger", hunger);
    }

    /** 饮料 / 一杯饮料每喝一口回的饥饿值和饱和度（mryt233 2026-11-01，代码检查 W7：以前写死在代码里）。 */
    public static void rememberDrink(int hunger, float saturation) {
        JsonObject node = ConfigStore.make(STORE.defaults(), "drink", "sip");
        node.addProperty("hunger", hunger);
        node.addProperty("saturation", saturation);
    }

    /**
     * mryt233 改（2026-11-05，r139 扩充）：一碗汤的营养与效果默认值，注册 {@link SoupBowlItem} 时记进模板。
     * 路径 soup_bowl.&lt;汤底&gt;：hunger / saturation 是喝完回的营养；
     * duration / amplifier 是主效果（第一条风味），second_duration / second_amplifier 是副效果（第二条风味）；
     * fire_* 是红汤特辣以上的抗火，hunger_* 是红汤的负面饥饿。r139 起不再有 slow_*（高汤不再缓慢）。
     * 每种汤底都写满 10 个键（没有的效果写 0），玩家一眼能看到全部可调项。
     */
    public static void rememberSoupBowl(String id, int hunger, float saturation, int duration, int amplifier,
                                        int secondDuration, int secondAmplifier,
                                        int fireDuration, int fireAmplifier,
                                        int hungerDuration, int hungerAmplifier) {
        defaultNumbers = null;
        JsonObject node = ConfigStore.make(STORE.defaults(), "soup_bowl", id);
        node.addProperty("hunger", hunger);
        node.addProperty("saturation", saturation);
        node.addProperty("duration", duration);
        node.addProperty("amplifier", amplifier);
        node.addProperty("second_duration", secondDuration);
        node.addProperty("second_amplifier", secondAmplifier);
        node.addProperty("fire_duration", fireDuration);
        node.addProperty("fire_amplifier", fireAmplifier);
        node.addProperty("hunger_duration", hungerDuration);
        node.addProperty("hunger_amplifier", hungerAmplifier);
    }

    /** mryt233 改（2026-11-05）：某种饮料每口正面效果的默认时长与等级，路径 drink.&lt;饮料&gt;。 */
    public static void rememberDrinkEffect(String id, int duration, int amplifier) {
        JsonObject node = ConfigStore.make(STORE.defaults(), "drink", id);
        node.addProperty("duration", duration);
        node.addProperty("amplifier", amplifier);
    }

    /**
     * mryt233 改（2026-11-05）：生食材的默认涮煮刻数，路径 cooking.items.&lt;物品注册路径&gt;。
     * 每种食材单独一行，快煮慢煮按食材特性区分（见 {@link HotPotCooking} 的登记表）。
     */
    public static void rememberItemCookTicks(String itemId, int ticks) {
        ConfigStore.make(STORE.defaults(), "cooking", "items").addProperty(itemId, ticks);
    }

    /**
     * mryt233 改（2026-11-04）：豆腐的锅里煮制时间。煮熟 200 刻（10 秒），从下锅到煮过头 600 刻（30 秒）。
     * 跟其他食物数值一样，默认值留在这里、注册时记进模板、用时现读。
     * r134b：和 `cooking.fallback_ticks` 放在同一组（`cooking.tofu_cook_ticks` / `cooking.tofu_overcook_ticks`）。
     */
    public static void rememberTofuCooking(int cookTicks, int overcookTicks) {
        JsonObject node = ConfigStore.make(STORE.defaults(), "cooking");
        node.addProperty("tofu_cook_ticks", cookTicks);
        node.addProperty("tofu_overcook_ticks", overcookTicks);
    }

    public static void rememberCooking(int ticks, float xp, float perItem) {
        JsonObject node = ConfigStore.make(STORE.defaults(), "cooking");
        node.addProperty("fallback_ticks", ticks);
        node.addProperty("fallback_xp", xp);
        node.addProperty("xp_per_item", perItem);
    }

    /** mryt233 改（第四批 4I）：围锅回血默认参数，路径 warmth.*。 */
    public static void rememberWarmth(int intervalTicks, int range, int duration, int amplifier) {
        defaultNumbers = null;
        JsonObject node = ConfigStore.make(STORE.defaults(), "warmth");
        node.addProperty("interval_ticks", intervalTicks);
        node.addProperty("range", range);
        node.addProperty("duration", duration);
        node.addProperty("amplifier", amplifier);
    }

    /** mryt233 改（第四批 4I）：冷锅吃菜反胃默认参数，路径 cold_pot.*。 */
    public static void rememberColdPot(float nauseaChance, int nauseaDuration) {
        defaultNumbers = null;
        JsonObject node = ConfigStore.make(STORE.defaults(), "cold_pot");
        node.addProperty("nausea_chance", nauseaChance);
        node.addProperty("nausea_duration", nauseaDuration);
    }

    /** mryt233 改（第四批 4I）：干杯默认参数，路径 cheers.*。 */
    public static void rememberCheers(int cooldownTicks, int luckDuration, int luckAmplifier,
                                      int regenDuration, int regenAmplifier,
                                      int bonusHunger, float bonusSaturation) {
        defaultNumbers = null;
        JsonObject node = ConfigStore.make(STORE.defaults(), "cheers");
        node.addProperty("cooldown_ticks", cooldownTicks);
        node.addProperty("luck_duration", luckDuration);
        node.addProperty("luck_amplifier", luckAmplifier);
        node.addProperty("regen_duration", regenDuration);
        node.addProperty("regen_amplifier", regenAmplifier);
        JsonObject bonus = ConfigStore.make(node, "bonus");
        bonus.addProperty("hunger", bonusHunger);
        bonus.addProperty("saturation", bonusSaturation);
    }

    /** mryt233 改（第四批 4J）：红汤辣度递增与嘴上冒火默认参数，路径 spicy.*。 */
    public static void rememberSpicy(int levelDurationStep, int levelAmplifierFrom,
                                     int secondBonusL1, int secondBonusL2, int secondBonusL3,
                                     int fireFromLevel, int fireTopMultiplier, int hungerTopBonus,
                                     int mouthFireFromLevel, int mouthFireTicks) {
        defaultNumbers = null;
        JsonObject node = ConfigStore.make(STORE.defaults(), "spicy");
        node.addProperty("level_duration_step", levelDurationStep);
        node.addProperty("level_amplifier_from", levelAmplifierFrom);
        node.addProperty("second_bonus_l1", secondBonusL1);
        node.addProperty("second_bonus_l2", secondBonusL2);
        node.addProperty("second_bonus_l3", secondBonusL3);
        node.addProperty("fire_from_level", fireFromLevel);
        node.addProperty("fire_top_multiplier", fireTopMultiplier);
        node.addProperty("hunger_top_bonus", hungerTopBonus);
        node.addProperty("mouth_fire_from_level", mouthFireFromLevel);
        node.addProperty("mouth_fire_ticks", mouthFireTicks);
    }

    /** mryt233 改（第四批 4K）：钓鱼出虾、睡莲莲藕、蘑菇金针菇与牛脊肉掉落默认值。 */
    public static void rememberLoot(int shrimpFishingWeight, float lilyPadLotusRootChance,
                                    float mushroomEnokiChance, float cowBeefLoinChance,
                                    float cowBeefLoinLootingBonus) {
        defaultNumbers = null;
        ConfigStore.make(STORE.defaults(), "loot", "shrimp_fishing")
            .addProperty("weight", shrimpFishingWeight);
        ConfigStore.make(STORE.defaults(), "loot", "lily_pad", "lotus_root")
            .addProperty("chance", lilyPadLotusRootChance);
        ConfigStore.make(STORE.defaults(), "loot", "mushroom", "enoki")
            .addProperty("chance", mushroomEnokiChance);
        JsonObject cow = ConfigStore.make(STORE.defaults(), "loot", "cow", "beef_loin");
        cow.addProperty("chance", cowBeefLoinChance);
        cow.addProperty("looting_bonus", cowBeefLoinLootingBonus);
    }

    /** mryt233 改（第四批 4K）：打草掉落配菜的默认概率，路径 loot.garnish.&lt;id&gt;.chance。 */
    public static void rememberGarnishLoot(String id, float chance) {
        defaultNumbers = null;
        ConfigStore.make(STORE.defaults(), "loot", "garnish", id).addProperty("chance", chance);
    }

    /** 成年鸡掉落鸡爪的概率与抢夺加成默认值。 */
    public static void rememberChickenLoot(float chance, float lootingBonus) {
        defaultNumbers = null;
        JsonObject chicken = ConfigStore.make(STORE.defaults(), "loot", "chicken", "chicken_feet");
        chicken.addProperty("chance", chance);
        chicken.addProperty("looting_bonus", lootingBonus);
    }

    /** 精简 / 完整模式总开关与细分项默认值。 */
    public static void rememberModeDefaults() {
        applyModePreset(STORE.defaults(), DEFAULT_MODE_PRESET);
    }

    /** 独立农作物与果树默认值。 */
    public static void rememberCropsDefaults() {
        defaultNumbers = null;
        JsonObject crops = ConfigStore.make(STORE.defaults(), "crops");
        crops.addProperty("growth_rate", DEFAULT_CROPS_GROWTH_RATE);
        crops.addProperty("bonemeal_enabled", DEFAULT_CROPS_BONEMEAL_ENABLED);
    }

    /** 小石磨与开口大木桶食材加工倍率默认值。 */
    public static void rememberProcessingDefaults() {
        defaultNumbers = null;
        JsonObject proc = ConfigStore.make(STORE.defaults(), "processing");
        proc.addProperty("mill_turns_multiplier", DEFAULT_MILL_TURNS_MULTIPLIER);
        proc.addProperty("vat_time_multiplier", DEFAULT_VAT_TIME_MULTIPLIER);
        proc.addProperty("mill_water_uses", DEFAULT_MILL_WATER_USES);
    }

    /** 桌架可换材质开关默认值。 */
    public static void rememberTableMaterialsDefaults() {
        defaultNumbers = null;
        ConfigStore.make(STORE.defaults(), "table_materials")
            .addProperty("mode", DEFAULT_TABLE_MATERIALS_MODE);
    }

    /** mryt233 改：登记备菜架容量与显示预算默认值。 */
    public static void rememberRackDefaults() {
        defaultNumbers = null;
        JsonObject rack = ConfigStore.make(STORE.defaults(), "rack");
        rack.addProperty("capacity_policy", RACK_RULES);
        rack.addProperty("override_max_stack", DEFAULT_RACK_STACK);
        rack.addProperty("auto_overflow_to_adjacent", true);
        rack.addProperty("rack_default_max_stack", DEFAULT_RACK_STACK);
        rack.addProperty("rack_max_visual_items", DEFAULT_RACK_VISUAL);
    }

    /** 即时小游戏（连打吃菜 + 4 轨音游）默认值。 */
    public static void rememberMinigameDefaults() {
        defaultNumbers = null;
        JsonObject mg = ConfigStore.make(STORE.defaults(), "minigame");
        mg.addProperty("allow_virtual_plate", DEFAULT_MINIGAME_ALLOW_VIRTUAL_PLATE);
        mg.addProperty("invite_timeout_ticks", DEFAULT_MINIGAME_INVITE_TIMEOUT_TICKS);
        mg.addProperty("invite_range", DEFAULT_MINIGAME_INVITE_RANGE);
        mg.addProperty("rush_duration_ticks", DEFAULT_MINIGAME_RUSH_DURATION_TICKS);
        mg.addProperty("rush_max_cps", DEFAULT_MINIGAME_RUSH_MAX_CPS);
        mg.addProperty("rush_hits_per_bite", DEFAULT_MINIGAME_RUSH_HITS_PER_BITE);
        mg.addProperty("rhythm_perfect_ms", DEFAULT_MINIGAME_RHYTHM_PERFECT_MS);
        mg.addProperty("rhythm_good_ms", DEFAULT_MINIGAME_RHYTHM_GOOD_MS);
        mg.addProperty("rhythm_miss_ms", DEFAULT_MINIGAME_RHYTHM_MISS_MS);
        mg.addProperty("rhythm_combo_multiplier", DEFAULT_MINIGAME_RHYTHM_COMBO_MULTIPLIER);
    }

    private static void rememberGameplayDefaults() {
        rememberCropsDefaults();
        rememberProcessingDefaults();
        rememberTableMaterialsDefaults();
        rememberRackDefaults();
        rememberMinigameDefaults();
        rememberWarmth(DEFAULT_WARMTH_INTERVAL_TICKS, DEFAULT_WARMTH_RANGE,
            DEFAULT_WARMTH_DURATION, DEFAULT_WARMTH_AMPLIFIER);
        rememberColdPot(DEFAULT_COLD_POT_NAUSEA_CHANCE, DEFAULT_COLD_POT_NAUSEA_DURATION);
        rememberCheers(DEFAULT_CHEERS_COOLDOWN_TICKS,
            DEFAULT_CHEERS_LUCK_DURATION, DEFAULT_CHEERS_LUCK_AMPLIFIER,
            DEFAULT_CHEERS_REGEN_DURATION, DEFAULT_CHEERS_REGEN_AMPLIFIER,
            DEFAULT_CHEERS_BONUS_HUNGER, DEFAULT_CHEERS_BONUS_SATURATION);
        rememberSpicy(DEFAULT_SPICY_LEVEL_DURATION_STEP, DEFAULT_SPICY_LEVEL_AMPLIFIER_FROM,
            DEFAULT_SPICY_SECOND_BONUS_L1, DEFAULT_SPICY_SECOND_BONUS_L2, DEFAULT_SPICY_SECOND_BONUS_L3,
            DEFAULT_SPICY_FIRE_FROM_LEVEL, DEFAULT_SPICY_FIRE_TOP_MULTIPLIER, DEFAULT_SPICY_HUNGER_TOP_BONUS,
            DEFAULT_SPICY_MOUTH_FIRE_FROM_LEVEL, DEFAULT_SPICY_MOUTH_FIRE_TICKS);
        rememberLoot(DEFAULT_LOOT_SHRIMP_FISHING_WEIGHT, DEFAULT_LOOT_LILY_PAD_LOTUS_ROOT_CHANCE,
            DEFAULT_LOOT_MUSHROOM_ENOKI_CHANCE, DEFAULT_LOOT_COW_BEEF_LOIN_CHANCE,
            DEFAULT_LOOT_COW_BEEF_LOIN_LOOTING_BONUS);
        rememberChickenLoot(DEFAULT_LOOT_CHICKEN_FEET_CHANCE, DEFAULT_LOOT_CHICKEN_FEET_LOOTING_BONUS);
        ConfigStore.make(STORE.defaults(), "loot", "filefish_fishing").addProperty("weight", DEFAULT_FILEFISH_WEIGHT);
        ConfigStore.make(STORE.defaults(), "loot", "crab_fishing").addProperty("weight", DEFAULT_CRAB_WEIGHT);
        JsonObject filefish = ConfigStore.make(STORE.defaults(), "filefish");
        filefish.addProperty("red_broth_enabled", true);
        filefish.addProperty("red_broth_regen_ticks", DEFAULT_FILEFISH_REGEN_TICKS);
        filefish.addProperty("red_broth_regen_level", DEFAULT_FILEFISH_REGEN_LEVEL);
        rememberGarnishLoot("scallion", GarnishLoot.DEFAULT_CHANCE);
        rememberGarnishLoot("cilantro", GarnishLoot.DEFAULT_CHANCE);
        rememberGarnishLoot("soybean", GarnishLoot.DEFAULT_CHANCE);
        rememberGarnishLoot("garlic", GarnishLoot.DEFAULT_CHANCE);
        rememberGarnishLoot("tomato", GarnishLoot.DEFAULT_CHANCE);
        rememberGarnishLoot("chili_pepper", GarnishLoot.DEFAULT_CHANCE);
        rememberGarnishLoot("peanut", GarnishLoot.DEFAULT_CHANCE);
        rememberGarnishLoot("greens", GarnishLoot.DEFAULT_CHANCE);
        rememberGarnishLoot("zhe_er_gen", GarnishLoot.DEFAULT_CHANCE);
    }

    // ------------------------------------------------------------------ 火锅规则

    static NumericConfig.ValueValidator typedRule(String path) {
        if ("mode.preset".equals(path)) {
            return candidate -> NumericConfig.checkChoice(path, candidate, MODE_FULL, MODE_SIMPLE);
        }
        if ("rack.capacity_policy".equals(path)) {
            return candidate -> NumericConfig.checkChoice(path, candidate, RACK_RULES, RACK_OVERRIDE);
        }
        if ("rack.auto_overflow_to_adjacent".equals(path)) return candidate -> NumericConfig.checkBoolean(path, candidate);
        if ("table_materials.mode".equals(path)) {
            return candidate -> NumericConfig.checkChoice(path, candidate,
                TABLE_MAT_ANY_SOLID, TABLE_MAT_TAG_ONLY, TABLE_MAT_OFF);
        }
        if ("mode.detailed_tofu_processing".equals(path)
            || "mode.penalties_enabled".equals(path)
            || "mode.crops_replace_grass".equals(path)
            || "mode.minigames_enabled".equals(path)
            || "mode.rack_swap_materials".equals(path)
            || "mode.simple_ui_collapse".equals(path)
            || "cooking.generic_food_enabled".equals(path) || "cooking.allow_resimmer".equals(path)
            || "crops.bonemeal_enabled".equals(path)
            || WILD_CROPS_ENABLED.equals(path) || WILD_CROP_PATHS.containsValue(path)
            || "minigame.allow_virtual_plate".equals(path) || FILEFISH_PAIRING_ENABLED.equals(path)) {
            return candidate -> NumericConfig.checkBoolean(path, candidate);
        }
        return null;
    }

    static NumericConfig.Rule rule(String path) {
        if (path.equals("rack.rack_default_max_stack") || path.equals("rack.override_max_stack")) return new NumericConfig.Rule(1, RackRuleDef.STACK_LIMIT, true);
        if (path.equals("rack.rack_max_visual_items")) return new NumericConfig.Rule(1, RackRuleDef.VISUAL_LIMIT, true);
        // mryt233 改（2026-11-05，r135e）：客户端粒子强度百分比 0～100 整数，0=关闭粒子
        if (path.equals("client.particle_intensity")) return new NumericConfig.Rule(0, 100, true);
        if (path.equals("crops.growth_rate")) return new NumericConfig.Rule(0, MAX_CROPS_GROWTH_RATE, false);
        if (path.equals(WILD_CROP_DENSITY_KEY)) return new NumericConfig.Rule(0, 4, false);
        if (path.equals("processing.mill_turns_multiplier")) return new NumericConfig.Rule(0.25, 5, false);
        if (path.equals("processing.vat_time_multiplier")) return new NumericConfig.Rule(0.1, 5, false);
        if (path.equals("processing.mill_water_uses")) return new NumericConfig.Rule(1, 16, true);
        if (path.startsWith("minigame.")) {
            if (path.equals("minigame.invite_timeout_ticks") || path.equals("minigame.rush_duration_ticks")) {
                return new NumericConfig.Rule(60, 1200, true);
            }
            if (path.equals("minigame.invite_range")) return new NumericConfig.Rule(2, 32, true);
            if (path.equals("minigame.rush_max_cps")) return new NumericConfig.Rule(4, 40, true);
            if (path.equals("minigame.rush_hits_per_bite")) return new NumericConfig.Rule(1, 30, true);
            if (path.equals("minigame.rhythm_perfect_ms")) return new NumericConfig.Rule(15, 150, true);
            if (path.equals("minigame.rhythm_good_ms")) return new NumericConfig.Rule(30, 300, true);
            if (path.equals("minigame.rhythm_miss_ms")) return new NumericConfig.Rule(80, 500, true);
            if (path.equals("minigame.rhythm_combo_multiplier")) return new NumericConfig.Rule(0, 5, false);
            return null;
        }
        // mryt233 改（2026-11-05）：生食材涮煮刻数最先接住，路径 cooking.items.<物品注册路径>，值就是刻数本身。
        // 放在最前面是因为食材 ID 由玩家 / 数据包决定，万一有人登记了以 _duration 结尾的 ID 也不会被下面的后缀规则抢走。
        if (path.startsWith("cooking.items.")) return new NumericConfig.Rule(1, 100000, true);
        // mryt233 改（第四批 4K）：loot.* 规则放在后缀规则（.hunger / .saturation 等）之前。
        if (path.startsWith("loot.")) {
            if (path.endsWith(".weight")) return new NumericConfig.Rule(0, 1000, true);
            if (path.endsWith(".chance") || path.endsWith(".looting_bonus")) return new NumericConfig.Rule(0, 1, false);
            return null;
        }
        // mryt233 改（第四批 4I / 4J）：围锅回血、冷锅反胃、干杯、辣度递增的专属校验规则
        if (path.equals("warmth.interval_ticks") || path.equals("cheers.cooldown_ticks")) {
            return new NumericConfig.Rule(1, 1200, true);
        }
        if (path.equals("warmth.range")) return new NumericConfig.Rule(1, 32, true);
        if (path.equals("scald.damage")) return new NumericConfig.Rule(0, 4, false);
        if (path.equals("scald.cooldown_ticks")) return new NumericConfig.Rule(0, 100, true);
        if (path.equals("cold_pot.nausea_chance")) return new NumericConfig.Rule(0, 1, false);
        if (path.equals("spicy.level_duration_step")
            || path.equals("spicy.second_bonus_l1")
            || path.equals("spicy.second_bonus_l2")
            || path.equals("spicy.second_bonus_l3")
            || path.equals("spicy.hunger_top_bonus")) {
            return new NumericConfig.Rule(0, 10000, true);
        }
        if (path.equals("spicy.level_amplifier_from")) return new NumericConfig.Rule(0, 4, true);
        if (path.equals("spicy.fire_from_level") || path.equals("spicy.mouth_fire_from_level")) {
            return new NumericConfig.Rule(1, 4, true);
        }
        if (path.equals("spicy.fire_top_multiplier")) return new NumericConfig.Rule(1, 10, true);
        if (path.equals("spicy.mouth_fire_ticks")) return new NumericConfig.Rule(0, 1200, true);

        if (path.equals(FILEFISH_PAIRING_TICKS)) return new NumericConfig.Rule(0, 600, true);
        if (path.equals(FILEFISH_PAIRING_LEVEL)) return new NumericConfig.Rule(1, 2, true);
        if (path.endsWith(".saturation")) return new NumericConfig.Rule(0, 10, false);
        // 原算法最低速度为 0.1，避免配置 0 却仍烹饪的歧义。
        if (path.startsWith("soup_speed.") || path.endsWith(".power")) return new NumericConfig.Rule(0.1, 10, false);
        if (path.endsWith(".hunger")) return new NumericConfig.Rule(0, 100, true);
        if (path.endsWith(".amplifier")) return new NumericConfig.Rule(0, 9, true);
        if (path.endsWith(".duration") || path.endsWith(".burn_ticks")) return new NumericConfig.Rule(0, 100000, true);
        // mryt233 改（2026-11-05）：汤碗的副效果与红汤专属键是 second_duration / second_amplifier /
        // fire_duration / fire_amplifier / hunger_duration / hunger_amplifier，后缀前面是下划线不是点，
        // 上面的 .hunger / .duration / .amplifier 规则都吃不到，这里单独接住。
        if (path.endsWith("_duration")) return new NumericConfig.Rule(0, 100000, true);
        if (path.endsWith("_amplifier")) return new NumericConfig.Rule(0, 9, true);
        if (path.endsWith(".fallback_ticks")) return new NumericConfig.Rule(1, 100000, true);
        if (path.equals("cooking.tofu_cook_ticks") || path.equals("cooking.tofu_overcook_ticks")) return new NumericConfig.Rule(1, 100000, true);
        if (path.endsWith(".fallback_xp") || path.endsWith(".xp_per_item")) return new NumericConfig.Rule(0, 100, false);
        return null;
    }

    private static JsonObject fieldHelp() {
        JsonObject help = new JsonObject();
        help.addProperty(WILD_CROPS_ENABLED, "是否允许 9 种野生植株在新生成区块中自然放置（布尔，默认 true）");
        help.addProperty(WILD_CROP_DENSITY_KEY, "新区块中 9 种野生植株开簇的机会倍率；0 = 不生成，1 = 默认，最高 4。旧区块、橙树与打草不受影响");
        for (String crop : WILD_CROP_IDS) {
            help.addProperty(WILD_CROP_PATHS.get(crop), "是否允许野生植株 wild_" + crop
                + " 自然放置（布尔，默认 true；总开关关闭时本项不生效）");
        }
        help.addProperty("rack.capacity_policy", "普通架板：rules 按内置或自定义数据包，食物/方块通常有规则上限；override 统一为服主的设定。双钩仍按挂架规则");
        help.addProperty("rack.override_max_stack", "统一策略下的普通架板单格容量，1～64 且不超过物品上限；降容不截断旧库存");
        help.addProperty("rack.auto_overflow_to_adjacent", "为 true 时瞄准格不合适会转放其他格；为 false 时拒绝且不扣手中物品");
        help.addProperty("rack.rack_default_max_stack", "按规则时没有指定容量的格使用此兜底值，1～64；仍受物品原生堆叠上限约束");
        help.addProperty("rack.rack_max_visual_items", "备菜架每格最多绘制几件，范围 1～16；调低可减少绘制，不减少实际库存");
        help.addProperty("food.<物品>.hunger", "吃下去回多少饥饿点数；2 点 = 一个鸡腿图标。范围 0～100");
        help.addProperty("food.<物品>.saturation", "回多少饱和度系数（不是点数），越大越顶饿。范围 0～10");
        help.addProperty("soup_bowl.<汤底>.hunger", "喝完这碗汤回多少饥饿点数；2 点 = 一个鸡腿图标。范围 0～100");
        help.addProperty("soup_bowl.<汤底>.saturation", "这碗汤的饱和度系数（不是点数），越大越顶饿。范围 0～10");
        help.addProperty("soup_bowl.<汤底>.duration", "喝完这碗汤的主效果持续多久，0 = 不加，20 tick = 1 秒（高汤抗性、红汤力量、清汤 / 番茄速度与急迫、三鲜水下呼吸、菌汤生命恢复）。范围 0～100000");
        help.addProperty("soup_bowl.<汤底>.amplifier", "主效果等级：0 = I 级，1 = II 级，最多 9。范围 0～9");
        help.addProperty("soup_bowl.<汤底>.second_duration", "副效果持续多久，0 = 不加，20 tick = 1 秒（高汤伤害吸收、红汤速度、三鲜幸运、清汤饱和）。范围 0～100000");
        help.addProperty("soup_bowl.<汤底>.second_amplifier", "副效果等级：0 = I 级，1 = II 级，最多 9。范围 0～9");
        help.addProperty("soup_bowl.<汤底>.fire_duration", "红汤「抗火」持续多久，0 = 不加；只有红汤用，特辣起生效，变态辣自动翻倍。20 tick = 1 秒，范围 0～100000");
        help.addProperty("soup_bowl.<汤底>.fire_amplifier", "红汤「抗火」的等级：0 = I 级，1 = II 级，最多 9（只有红汤用）。范围 0～9");
        help.addProperty("soup_bowl.<汤底>.hunger_duration", "红汤负面「饥饿」持续多久，0 = 不加；只有红汤用，特辣起生效。20 tick = 1 秒，范围 0～100000");
        help.addProperty("soup_bowl.<汤底>.hunger_amplifier", "红汤负面「饥饿」的等级：0 = I 级，最多 9（只有红汤用）。范围 0～9");
        help.addProperty("soup_speed.<汤底>", "这种汤底把菜涮熟的速度：1 = 标准，1.3 = 快三成，0.5 = 慢一半。范围 0.1～10");
        help.addProperty("fuel.<燃料>.power", "这种燃料的灶火有多旺（影响涮熟快慢）：1 = 标准，越大越快。范围 0.1～10");
        help.addProperty("fuel.<燃料>.burn_ticks", "联动模组登记的燃料能烧多久（20 tick = 1 秒）；原版燃料照原版自己的时长，不受这项影响。范围 0～100000");
        // mryt233 改：区分默认值、配置覆盖与界面可编辑项，不改变蘸料结算。
        help.addProperty("seasoning.<蘸料>.duration", "仅对有主效果的蘸料生效，食用时取值。20 刻 = 1 秒，范围 0～100000 刻；设回模板默认值时沿用蘸料定义");
        help.addProperty("seasoning.<蘸料>.amplifier", "有主效果的蘸料在食用时读取等级：0 = I 级，1 = II 级。范围 0～9");
        help.addProperty("seasoning.<蘸料>.hunger", "食用时额外恢复的饥饿点数，范围 0～100。内置蘸料除味精外默认 0，仅可手改这些项；与模板相同时沿用蘸料定义");
        help.addProperty("seasoning.msg.hunger", "味精默认额外恢复 2 点饥饿（一个鸡腿图标），可在设置页调整。范围 0～100，食用时生效");
        help.addProperty("drink.sip.hunger", "饮料每口回几点饥饿；2 点 = 一个鸡腿图标，水和牛奶不回。范围 0～100");
        help.addProperty("drink.sip.saturation", "饮料每口的饱和度系数（不是点数），越大越顶饿。范围 0～10");
        help.addProperty("drink.<饮料>.duration", "这种饮料每口的效果持续多久，0 = 不加，20 tick = 1 秒。范围 0～100000");
        help.addProperty("drink.<饮料>.amplifier", "这种饮料每口的效果等级：0 = I 级，1 = II 级，最多 9。范围 0～9");
        help.addProperty("cooking.generic_food_enabled", "第三方通用食物可以下锅；不改变专用配方。下次下锅生效");
        help.addProperty("cooking.allow_resimmer", "允许再次涮煮第三方食物；覆盖原汤底且不重复给经验。下次下锅生效");
        help.addProperty("cooking.fallback_ticks", "下次下锅生效。无已配置时长和适用配方时使用，通用保留原物及回锅也使用。20 刻 = 1 秒，范围 1～100000");
        help.addProperty("cooking.fallback_xp", "无适用加热配方或通用保留原物时的每份经验，默认 0.15。煮熟时记入锅槽，取出时结算；专用配方指定的经验优先，通用回锅为 0。范围 0～100");
        help.addProperty("cooking.xp_per_item", "采用加热配方经验时的每份下限，默认 0.7。煮熟时确定，不改已熟锅槽或专用配方指定的经验。范围 0～100");
        help.addProperty("cooking.tofu_cook_ticks", "整块冷豆腐放进锅里煮多久才变成热豆腐，20 tick = 1 秒。范围 1～100000");
        help.addProperty("cooking.tofu_overcook_ticks", "豆腐从下锅到煮碎的总时长，要比 tofu_cook_ticks 大，20 tick = 1 秒。范围 1～100000");
        help.addProperty("cooking.items.<食材>", "这种食材要涮多久才熟，20 tick = 1 秒；改这里不用去动数据包里的熔炉配方。范围 1～100000");
        help.addProperty("warmth.interval_ticks", "围锅回血每隔多少刻给锅边玩家续一次生命恢复，20 tick = 1 秒。范围 1～1200");
        help.addProperty("warmth.range", "围锅回血的作用半径（格）。范围 1～32");
        help.addProperty("warmth.duration", "围锅回血每次赋予生命恢复的持续时长，0 = 关闭围锅回血，20 tick = 1 秒。范围 0～100000");
        help.addProperty("warmth.amplifier", "围锅回血生命恢复的等级：0 = I 级，1 = II 级，最多 9。范围 0～9");
        help.addProperty("scald.damage", "空手从受热分区成功捞菜的伤害，0～4；穿围裙免疫。");
        help.addProperty("scald.cooldown_ticks", "同一玩家两次烫伤的最短间隔，0～100 刻，各口锅共享。");
        help.addProperty("cold_pot.nausea_chance", "用筷子从没加热的冷锅里夹菜吃时触发反胃的概率（0 = 不触发，1 = 必触发）。范围 0～1");
        help.addProperty("cold_pot.nausea_duration", "冷锅吃菜触发反胃的持续时长，0 = 关闭冷锅反胃，20 tick = 1 秒。范围 0～100000");
        help.addProperty("cheers.cooldown_ticks", "两次干杯之间的冷却时间，20 tick = 1 秒。范围 1～1200");
        help.addProperty("cheers.luck_duration", "干杯赋予幸运效果的持续时长，0 = 不加幸运，20 tick = 1 秒。范围 0～100000");
        help.addProperty("cheers.luck_amplifier", "干杯幸运效果的等级：0 = I 级，1 = II 级，最多 9。范围 0～9");
        help.addProperty("cheers.regen_duration", "干杯赋予生命恢复的持续时长，0 = 不加生命恢复，20 tick = 1 秒。范围 0～100000");
        help.addProperty("cheers.regen_amplifier", "干杯生命恢复的等级：0 = I 级，1 = II 级，最多 9。范围 0～9");
        help.addProperty("cheers.bonus.hunger", "干过杯的饮料喝下去额外多回多少饥饿点数；2 点 = 一个鸡腿图标。范围 0～100");
        help.addProperty("cheers.bonus.saturation", "干过杯的饮料喝下去额外增加多少饱和度系数（不是点数）。范围 0～10");
        help.addProperty("spicy.level_duration_step", "红汤辣度每升一档，主效果（力量）额外延长的时长，20 tick = 1 秒。范围 0～10000");
        help.addProperty("spicy.level_amplifier_from", "红汤从第几档辣度起（0 微辣、1 中辣、2 特辣、3 变态辣；4 = 不升级）主效果等级 +1。范围 0～4");
        help.addProperty("spicy.second_bonus_l1", "红汤 1 档（中辣）副效果（速度）额外延长的时长，20 tick = 1 秒。范围 0～10000");
        help.addProperty("spicy.second_bonus_l2", "红汤 2 档（特辣）副效果（速度）额外延长的时长，20 tick = 1 秒。范围 0～10000");
        help.addProperty("spicy.second_bonus_l3", "红汤 3 档（变态辣）副效果（速度）额外延长的时长，20 tick = 1 秒。范围 0～10000");
        help.addProperty("spicy.fire_from_level", "红汤从第几档辣度起附加抗火与负面饥饿（4 = 不附加）。范围 1～4");
        help.addProperty("spicy.fire_top_multiplier", "红汤最高档（3 档变态辣）时抗火时长的倍率。范围 1～10");
        help.addProperty("spicy.hunger_top_bonus", "红汤最高档（3 档变态辣）时负面饥饿额外延长的时长（仅 hunger_duration > 0 时生效），20 tick = 1 秒。范围 0～10000");
        help.addProperty("spicy.mouth_fire_from_level", "红汤从第几档辣度起吃下会在嘴上冒无伤火苗（4 = 不冒火）。范围 1～4");
        help.addProperty("spicy.mouth_fire_ticks", "红汤嘴上冒火苗的持续时长，0 = 关闭，20 tick = 1 秒。范围 0～1200");
        help.addProperty(FILEFISH_FISHING_WEIGHT, "同一原版鱼池中钓得绿鳍马面鲀的权重，0 = 不出。范围 0～1000，配置重载立即生效");
        help.addProperty(FILEFISH_PAIRING_ENABLED, "去皮耗儿鱼在原生麻辣红汤中煮熟时是否获得红汤绝配；关闭后已有成品也不结算彩蛋");
        help.addProperty(FILEFISH_PAIRING_TICKS, "食用红汤绝配成品的再生时长，20 tick = 1 秒。范围 0～600，0 = 不施加再生");
        help.addProperty(FILEFISH_PAIRING_LEVEL, "红汤绝配的再生等级；1 = 再生 I，2 = 再生 II。范围 1～2");
        help.addProperty(SHRIMP_FISHING_WEIGHT, "原版鱼池中带壳虾的权重，0 = 不出。范围 0～1000，配置重载后下次抽取生效");
        help.addProperty(CRAB_FISHING_WEIGHT, "原版鱼池中螃蟹的权重，0 = 不出。范围 0～1000，配置重载后下次抽取生效");
        help.addProperty("loot.garnish.<配菜>.chance", "打草配菜概率，范围 0～1。关闭独立作物替代打草时，默认 0.02 按旧概率处理（小葱、香菜 0.25，其余 0.15）。手改后执行 /orientshotpot reload；保存设置后用 /reload 重建掉落池");
        help.addProperty("loot.lily_pad.lotus_root.chance", "破坏睡莲（非剪刀）掉落莲藕的概率（改后需 /reload 生效）。范围 0～1");
        help.addProperty("loot.mushroom.enoki.chance", "破坏棕色 / 红色蘑菇掉落金针菇的概率（改后需 /reload 生效）。范围 0～1");
        help.addProperty("loot.cow.beef_loin.chance", "击杀牛 / 哞菇掉落牛脊肉的基础概率（改后需 /reload 生效）。范围 0～1");
        help.addProperty("loot.cow.beef_loin.looting_bonus", "抢夺附魔每级为牛脊肉追加的掉落概率（改后需 /reload 生效）。范围 0～1");
        help.addProperty("loot.chicken.chicken_feet.chance", "击杀成年鸡掉落鸡爪的基础概率（改后需 /reload 生效）。范围 0～1");
        help.addProperty("loot.chicken.chicken_feet.looting_bonus", "抢夺附魔每级为鸡爪追加的掉落概率（改后需 /reload 生效）。范围 0～1");
        help.addProperty("mode.preset", "模组游玩模式预设：full = 完整模式（体验全部细化工序与机关），simple = 精简模式（直合、无惩罚、折叠复杂项）");
        help.addProperty("mode.detailed_tofu_processing", "开启后豆腐走细化工序（关闭则开启快捷直合豆干/豆腐）；需配套模式开关与数据包条件配方生效");
        help.addProperty("mode.penalties_enabled", "开启冷锅反胃、特辣饥饿与嘴上冒火等负面反馈；关闭后全部跳过");
        help.addProperty("mode.crops_replace_grass", "打草配菜概率使用默认值时，开启用稀疏兜底，关闭用旧概率。手改后执行 /orientshotpot reload；切换预设或保存设置后用 /reload 重建掉落池");
        help.addProperty("mode.minigames_enabled", "开启多人/单人火锅即时小游戏与加分增益；关闭后不触发小游戏");
        help.addProperty("mode.rack_swap_materials", "开启火锅桌与备菜架换材质功能；关闭后保留已装材质，仍可空手潜行拆回");
        help.addProperty("mode.simple_ui_collapse", "开启后在指南与配方查看中折叠复杂工序，优先展示常用基础用法");
        help.addProperty("crops.growth_rate", "9 种独立作物、橙子树苗与橙叶挂果的自然生长速度倍率；0 = 暂停自然生长（仍可用骨粉）。范围 0～10");
        help.addProperty("crops.bonemeal_enabled", "开启后允许对 9 种火锅作物、橙子树苗与橙叶使用骨粉催熟");
        help.addProperty("processing.mill_turns_multiplier", "小石磨研磨所需推动圈数倍率；调高更偏写实，调低更省力。范围 0.25～5");
        help.addProperty("processing.vat_time_multiplier", "开口大木桶豆腐压制的耗时倍率；越小越快。范围 0.1～5");
        help.addProperty("processing.mill_water_uses", "向小石磨倒入一桶水后可连续用于湿磨的次数（水瓶固定 +1 次）。范围 1～16");
        help.addProperty("table_materials.mode", "火锅桌与备菜架换材质规则：any_solid = 任何完整不透明非容器固体方块（受黑/白名单标签控制），tag_only = 仅允许白名单标签，off = 关闭换材质");
        help.addProperty("minigame.allow_virtual_plate", "开启后允许在开局面板切换「虚拟练习盘」不消耗锅内真实熟食，适合练习音游或空锅娱乐");
        help.addProperty("minigame.invite_timeout_ticks", "多人火锅小游戏邀约弹窗等待应战的最长时长（20 tick = 1 秒，默认 300 = 15 秒）。范围 60～1200");
        help.addProperty("minigame.invite_range", "发起火锅小游戏对战邀约时搜索同桌/近距离玩家的半径（格）。范围 2～32");
        help.addProperty("minigame.rush_duration_ticks", "连打吃菜小游戏的单局总时长（20 tick = 1 秒，默认 200 = 10 秒）。范围 60～1200");
        help.addProperty("minigame.rush_max_cps", "服务端对连打吃菜允许的每秒最高有效敲击次数（防宏/防连点器上限）。范围 4～40");
        help.addProperty("minigame.rush_hits_per_bite", "连打吃菜中每累计多少次有效敲击吃下 1 份熟食并计分。范围 1～30");
        help.addProperty("minigame.rhythm_perfect_ms", "4 轨音游 Perfect 判定的最大毫秒误差（前后各算）。范围 15～150");
        help.addProperty("minigame.rhythm_good_ms", "4 轨音游 Good 判定的最大毫秒误差（前后各算）。范围 30～300");
        help.addProperty("minigame.rhythm_miss_ms", "4 轨音游脱拍或错过音符归为 Miss 的毫秒窗口阈值。范围 80～500");
        help.addProperty("minigame.rhythm_combo_multiplier", "音游连击加成倍率系数（1 = 标准连击得分递增，0 = 关闭连击加分）。范围 0～5");
        help.addProperty("client.particle_intensity", "灶口火苗、火星与汤面热气的浓淡（0 = 关掉粒子，100 = 标准）；只对本机生效。范围 0～100");
        return help;
    }
}
