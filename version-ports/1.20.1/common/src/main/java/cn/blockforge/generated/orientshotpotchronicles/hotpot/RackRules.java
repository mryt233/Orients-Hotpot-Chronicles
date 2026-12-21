// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import cn.blockforge.generated.orientshotpotchronicles.network.HotPotNetwork;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.RackRuleDef.Category;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.RackRuleDef.Layout;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.RackRuleDef.Patch;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** 服务端事务编译标签，客户端只消费服务端映射。独立快照避免单人退出再进串档。 */
public final class RackRules {
    public static final int MAX_WIRE_BYTES = 256 * 1024;
    // mryt233 改：原有输入总预算与编码后的网络上限分别校验，不互相抵扣。
    private static final int MAX_INPUT_BYTES = 256 * 1024;
    private static final int MAX_FILES = 512, MAX_FILE_BYTES = 8192, MAX_ITEMS = 4096;
    private static final FileToIdConverter FILES = FileToIdConverter.json("prep_rack_rules");
    private static final Map<ResourceLocation,RackRuleDef> REGISTERED = new LinkedHashMap<>();
    private static final Comparator<RackRuleDef> ORDER = Comparator
        .comparing(RackRuleDef::target).thenComparing(Comparator.comparingInt(RackRuleDef::priority).reversed())
        .thenComparing(RackRuleDef::id);
    private static final Snapshot EMPTY = new Snapshot(0, List.of(), Map.of(), Map.of());
    // mryt233 改：编码也可能失败，规则与待发送文本必须作为同一代一次发布。
    static final class Generation {
        final Snapshot snapshot;
        final String wire;

        Generation(Snapshot snapshot) {
            this.snapshot = snapshot;
            this.wire = snapshot.toJson();
        }
    }
    private static final Generation INITIAL = new Generation(EMPTY);
    private static volatile Generation server = INITIAL;
    private static volatile Snapshot client = EMPTY;
    private static volatile MinecraftServer owner;
    private static boolean frozen;
    private static long revision;
    private RackRules() {}

    static synchronized void register(RackRuleDef def) {
        if (frozen) throw new IllegalStateException("prep rack rule registry frozen");
        if (REGISTERED.size() >= MAX_FILES || REGISTERED.putIfAbsent(def.id(),def) != null) {
            throw new IllegalArgumentException("duplicate or too many rack rules: " + def.id());
        }
    }

    static synchronized void freeze() { frozen = true; }
    static synchronized boolean frozen() { return frozen; }

    static void start(MinecraftServer instance) {
        owner = instance;
        server = INITIAL;
        reload(instance);
    }

    static void stop(MinecraftServer instance) {
        if (owner == instance) {
            owner = null;
            server = INITIAL;
        }
    }

    /** mryt233 改：只在原版成功提交并绑定标签后，在服务端线程提交规则。 */
    public static CompletableFuture<Void> afterDataReload(CompletableFuture<Void> data, Executor serverThread,
                                                          Runnable refreshRules) {
        return data.thenRunAsync(refreshRules, serverThread);
    }

    static long serverRevision() { return server.snapshot.revision; }

    /** 只在原版成功提交资源和标签后执行；所有失败路径均保留上一整代。 */
    public static void reload(MinecraftServer instance) {
        if (instance != owner) return;
        Generation previous = server;
        Generation next = loadOrKeep(previous, revision + 1, () -> FILES.listMatchingResources(instance.getResourceManager()));
        if (next == previous) return;
        server = next;
        revision = next.snapshot.revision;
        HotPot.LOGGER.info("[hotpot] prep rack rules loaded at {} ({} files, {} matched items)",
            revision, next.snapshot.profiles.size(), next.snapshot.byItem.size());
        HotPotNetwork.broadcastRackRules(instance);
    }

    static Generation loadOrKeep(Generation previous, long nextRevision, Supplier<Map<ResourceLocation,Resource>> source) {
        return loadOrKeep(previous, nextRevision, source,
            id -> BuiltInRegistries.ITEM.getTag(TagKey.create(Registries.ITEM, id))
                .stream().flatMap(set -> set.stream()).map(Holder::value).map(BuiltInRegistries.ITEM::getKey)
                .limit(MAX_ITEMS+1L).toList());
    }

    // mryt233 改：标签展开与规则读取分离，离线复验大标签时不污染全局注册表。
    static Generation loadOrKeep(Generation previous, long nextRevision, Supplier<Map<ResourceLocation,Resource>> source,
                                 Function<ResourceLocation,List<ResourceLocation>> tagItems) {
        try {
            var rules = new LinkedHashMap<>(REGISTERED);
            var resources = source.get();
            if (resources.size() > MAX_FILES) throw new IllegalArgumentException("too many rack rule files");
            int remaining = MAX_INPUT_BYTES;
            for (var e : resources.entrySet()) {
                var id = FILES.fileToId(e.getKey());
                try (var stream = e.getValue().open()) {
                    var data = BoundedUtf8.read(stream, MAX_FILE_BYTES, remaining);
                    remaining -= data.bytesRead();
                    rules.put(id, RackRuleDef.parse(id, JsonParser.parseString(data.text()).getAsJsonObject()));
                } catch (IOException | RuntimeException error) {
                    throw new IllegalArgumentException(id + ": " + error.getMessage(), error);
                }
            }
            Snapshot candidate = compile(nextRevision, new ArrayList<>(rules.values()), BuiltInRegistries.ITEM::containsKey, tagItems);
            return new Generation(candidate);
        } catch (RuntimeException error) {
            HotPot.LOGGER.warn("[hotpot] prep rack rules kept at {}: {}", previous.snapshot.revision, error.getMessage());
            return previous;
        }
    }

    static Snapshot compile(long generation, List<RackRuleDef> input, Predicate<ResourceLocation> registered,
                            Function<ResourceLocation,List<ResourceLocation>> tagItems) {
        if (input.size() > MAX_FILES) throw new IllegalArgumentException("too many rack rules");
        var profiles = new ArrayList<List<Patch>>();
        var byItem = new TreeMap<ResourceLocation,Integer>();
        var byCategory = new EnumMap<Category,Integer>(Category.class);
        var winners = new TreeMap<ResourceLocation,RackRuleDef>();
        for (var r : input.stream().sorted(ORDER).toList()) {
            int next = profiles.size();
            var patches = new ArrayList<Patch>();
            for (var kind : PrepRackBlock.Kind.values()) patches.add(r.base().overlay(r.overrides().get(kind)));
            profiles.add(List.copyOf(patches));
            switch (r.target()) {
                case ITEM -> {
                    var id = RackRuleDef.requireId(r.match());
                    if (registered.test(id)) index(r,next,id,byItem,winners);
                }
                case TAG -> {
                    var ids = tagItems.apply(RackRuleDef.requireId(r.match()));
                    if (ids.size() > MAX_ITEMS) throw new IllegalArgumentException("oversized rack tag: " + r.match());
                    for (var id : ids) index(r,next,id,byItem,winners);
                }
                case CATEGORY -> byCategory.putIfAbsent(Category.valueOf(r.match()),next);
            }
            if (byItem.size() > MAX_ITEMS) throw new IllegalArgumentException("too many resolved rack items");
        }
        return new Snapshot(generation, List.copyOf(profiles), Map.copyOf(byItem), Map.copyOf(byCategory));
    }

    private static void index(RackRuleDef rule, int next, ResourceLocation id,
                              Map<ResourceLocation,Integer> out, Map<ResourceLocation,RackRuleDef> winners) {
        RackRuleDef first = winners.putIfAbsent(id,rule);
        if (first == null) out.put(id,next);
        else if (first.target() == rule.target() && first.priority() == rule.priority()) {
            // 仅匹配少量 ID 时逐个提示会在大标签上刷屏，记录冲突规则的首个匹配。
            if (id.equals(ResourceLocation.tryParse(rule.match()))) {
                HotPot.LOGGER.warn("[hotpot] prep rack rules tie: {} < {}", first.id(),rule.id());
            }
        }
    }

    record Snapshot(long revision, List<List<Patch>> profiles, Map<ResourceLocation,Integer> byItem,
                    Map<Category,Integer> byCategory) {
        Patch resolve(ResourceLocation item, Category category, PrepRackBlock.Kind kind) {
            Integer i = byItem.get(item);
            if (i == null) i = byCategory.get(category);
            if (i == null) i = byCategory.get(Category.OTHER);
            return i == null ? Patch.EMPTY : profiles.get(i).get(kind.ordinal());
        }

        String toJson() {
            JsonObject root = new JsonObject(), items = new JsonObject(), categories = new JsonObject();
            JsonArray array = new JsonArray();
            for (List<Patch> profile : profiles) {
                JsonArray p = new JsonArray();
                for (Patch patch : profile) p.add(patch.toJson());
                array.add(p);
            }
            byItem.forEach((id,i) -> items.addProperty(id.toString(),i));
            byCategory.forEach((category,i) -> categories.addProperty(category.name(),i));
            root.addProperty("revision",revision);
            root.add("profiles",array); root.add("items",items); root.add("categories",categories);
            String json = root.toString();
            if (json.getBytes(StandardCharsets.UTF_8).length > MAX_WIRE_BYTES) throw new IllegalArgumentException("rack packet too large");
            return json;
        }

        static Snapshot fromJson(String json) {
            if (json.getBytes(StandardCharsets.UTF_8).length > MAX_WIRE_BYTES) throw new IllegalArgumentException("rack packet too large");
            var root = JsonParser.parseString(json).getAsJsonObject();
            if (!root.keySet().equals(Set.of("revision","profiles","items","categories"))) throw new IllegalArgumentException("rack packet schema");
            long generation = root.get("revision").getAsBigDecimal().longValueExact();
            if (generation < 0) throw new IllegalArgumentException("revision");
            var entries = root.getAsJsonArray("profiles");
            var itemValues = root.getAsJsonObject("items");
            if (entries.size()>MAX_FILES || itemValues.size()>MAX_ITEMS) throw new IllegalArgumentException("rack packet entry limit");
            List<List<Patch>> profiles = new ArrayList<>();
            for (var entry : entries) {
                var array = entry.getAsJsonArray();
                if (array.size() != PrepRackBlock.Kind.values().length) throw new IllegalArgumentException("rack profile length");
                var row = new ArrayList<Patch>();
                for (var p : array) row.add(RackRuleDef.parsePatch(p.getAsJsonObject(), false));
                profiles.add(List.copyOf(row));
            }
            var items = new LinkedHashMap<ResourceLocation,Integer>();
            for (var e : itemValues.entrySet()) {
                if (e.getKey().length()>128) throw new IllegalArgumentException("rack item id length");
                var id = RackRuleDef.requireId(e.getKey());
                if (items.put(id, checkedIndex(RackRuleDef.integer(e.getValue()), profiles.size())) != null) {
                    throw new IllegalArgumentException("duplicate rack item id");
                }
            }
            var categories = new EnumMap<Category,Integer>(Category.class);
            root.getAsJsonObject("categories").entrySet().forEach(e -> categories.put(Category.valueOf(e.getKey()),
                checkedIndex(RackRuleDef.integer(e.getValue()),profiles.size())));
            return new Snapshot(generation,List.copyOf(profiles),Map.copyOf(items),Map.copyOf(categories));
        }

        private static int checkedIndex(int index, int size) {
            if (index < 0 || index >= size) throw new IllegalArgumentException("rack profile index");
            return index;
        }
    }

    public static String wireSnapshot() { return server.wire; }

    public static void acceptClient(String json) {
        try {
            Snapshot next = Snapshot.fromJson(json);
            if (next.revision >= client.revision) client = next;
        } catch (RuntimeException error) {
            HotPot.LOGGER.warn("[hotpot] invalid prep rack sync: {}", error.getMessage());
        }
    }

    public static void clearClient() { client = EMPTY; }
    public static boolean clientReady() { return client.revision > 0; }

    public static Patch profile(Level level, ItemStack stack, PrepRackBlock.Kind kind) {
        var snapshot = level != null && level.isClientSide ? client : server.snapshot;
        var category = category(stack);
        return snapshot.resolve(BuiltInRegistries.ITEM.getKey(stack.getItem()), category, kind);
    }

    static Category category(ItemStack s) {
        var item = s.getItem();
        // mryt233 改：饮用营养不改变架板对瓶、杯、整桶的分类。
        if (item instanceof DrinkItem || item instanceof CupItem || item instanceof SoymilkBucketItem) return Category.OTHER;
        if (item.isEdible() || item instanceof ConfigurableFood) return Category.FOOD;
        return item instanceof BlockItem ? Category.BLOCK : Category.OTHER;
    }

    public static int capacity(Level level, ItemStack stack, PrepRackBlock.Kind kind) {
        if (stack.isEmpty()) return 0;
        return capacity(stack, kind, profile(level, stack, kind).maxStack(), Config.rackDefaultMaxStack(),
            Config.rackCapacityOverride(), Config.rackOverrideMaxStack());
    }

    static int capacity(ItemStack stack, PrepRackBlock.Kind kind, Integer rule, int fallback,
                        boolean override, int target) {
        int requested = override && kind != PrepRackBlock.Kind.HANGING ? target : rule == null ? fallback : rule;
        return Math.min(Math.min(RackRuleDef.STACK_LIMIT, stack.getMaxStackSize()), requested);
    }

    public static Layout layout(PrepRackBlock.Kind kind, ItemStack stack, Patch patch) {
        Layout explicit = patch.layout();
        if (kind == PrepRackBlock.Kind.HANGING) return explicit == Layout.HANGING ? explicit : Layout.SINGLE;
        if (explicit != null && explicit != Layout.HANGING) return explicit;
        return category(stack)==Category.BLOCK || stack.getMaxStackSize()==1 ? Layout.SINGLE : Layout.ROW_DEPTH;
    }
}
