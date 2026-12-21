// mryt233 改：0.4.3-beta 适配 1.16.5。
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
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.Tag;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** 服务端事务编译标签，客户端只消费服务端映射。独立快照避免单人退出再进串档。 */
public final class RackRules {
    public static final int MAX_WIRE_BYTES = 256 * 1024;
    private static final int MAX_FILES = 512, MAX_FILE_BYTES = 8192, MAX_ITEMS = 4096;
    private static final String FOLDER = "prep_rack_rules";
    private static final Map<ResourceLocation,RackRuleDef> REGISTERED = new LinkedHashMap<>();
    private static final Comparator<RackRuleDef> ORDER = Comparator
        .comparing(RackRuleDef::target).thenComparing(Comparator.comparingInt(RackRuleDef::priority).reversed())
        .thenComparing(RackRuleDef::id);
    private static final Snapshot EMPTY = new Snapshot(0, cn.blockforge.orient.framework.pure.Java8.list(), cn.blockforge.orient.framework.pure.Java8.map(), cn.blockforge.orient.framework.pure.Java8.map());
    private static volatile Snapshot client = EMPTY;
    private static final class Generation {
        final Snapshot snapshot;
        final String wire;
        Generation(Snapshot s) { snapshot = s; wire = s.toJson(); }
    }
    private static volatile Generation server = new Generation(EMPTY);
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
        server = new Generation(EMPTY);
        reload(instance);
    }

    static void stop(MinecraftServer instance) {
        if (owner == instance) {
            owner = null;
            server = new Generation(EMPTY);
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
        try {
            java.util.LinkedHashMap<net.minecraft.resources.ResourceLocation, cn.blockforge.generated.orientshotpotchronicles.hotpot.RackRuleDef> rules = new LinkedHashMap<>(REGISTERED);
            net.minecraft.server.packs.resources.ResourceManager manager =
                ((cn.blockforge.orient.framework.compat.mixin.ServerResourcesAccessor) (Object) instance).orient$getServerResources().getResourceManager();
            java.util.Collection<ResourceLocation> resources = manager.listResources(FOLDER, path -> path.endsWith(".json"));
            if (resources.size() > MAX_FILES) throw new IllegalArgumentException("too many rack rule files");
            int remaining = MAX_WIRE_BYTES;
            for (ResourceLocation location : resources) {
                String path = location.getPath();
                ResourceLocation id = new ResourceLocation(location.getNamespace(), path.substring(FOLDER.length()+1, path.length()-5));
                try (net.minecraft.server.packs.resources.Resource resource = manager.getResource(location);
                     java.io.InputStream stream = resource.getInputStream()) {
                    BoundedUtf8.Decoded decoded = BoundedUtf8.read(stream, MAX_FILE_BYTES, remaining);
                    remaining -= decoded.bytesRead();
                    rules.put(id, RackRuleDef.parse(id, cn.blockforge.orient.framework.pure.LegacyJson.parse(decoded.text()).getAsJsonObject()));
                } catch (IOException | RuntimeException error) {
                    throw new IllegalArgumentException(id + ": " + error.getMessage(), error);
                }
            }
            Snapshot candidate = compile(revision+1, new ArrayList<>(rules.values()), Registry.ITEM.keySet()::contains,
                id -> cn.blockforge.orient.framework.pure.Java8.toList(cn.blockforge.orient.framework.compat.LegacyGame.itemTag(id).getValues().stream().map(Registry.ITEM::getKey)
                    .limit(MAX_ITEMS+1L)));
            server = new Generation(candidate);
            revision = candidate.revision;
        } catch (RuntimeException error) {
            HotPot.LOGGER.warn("[hotpot] prep rack rules kept at {}: {}", server.snapshot.revision, error.getMessage());
            return;
        }
        HotPot.LOGGER.info("[hotpot] prep rack rules loaded at {} ({} files, {} matched items)",
            server.snapshot.revision, server.snapshot.profiles.size(), server.snapshot.byItem.size());
        HotPotNetwork.broadcastRackRules(instance);
    }

    static Snapshot compile(long generation, List<RackRuleDef> input, Predicate<ResourceLocation> registered,
                            Function<ResourceLocation,List<ResourceLocation>> tagItems) {
        if (input.size() > MAX_FILES) throw new IllegalArgumentException("too many rack rules");
        java.util.ArrayList<java.util.List<cn.blockforge.generated.orientshotpotchronicles.hotpot.RackRuleDef.Patch>> profiles = new ArrayList<List<Patch>>();
        java.util.TreeMap<net.minecraft.resources.ResourceLocation, java.lang.Integer> byItem = new TreeMap<ResourceLocation,Integer>();
        java.util.EnumMap<cn.blockforge.generated.orientshotpotchronicles.hotpot.RackRuleDef.Category, java.lang.Integer> byCategory = new EnumMap<Category,Integer>(Category.class);
        java.util.TreeMap<net.minecraft.resources.ResourceLocation, cn.blockforge.generated.orientshotpotchronicles.hotpot.RackRuleDef> winners = new TreeMap<ResourceLocation,RackRuleDef>();
        for (cn.blockforge.generated.orientshotpotchronicles.hotpot.RackRuleDef r : cn.blockforge.orient.framework.pure.Java8.toList(input.stream().sorted(ORDER))) {
            int next = profiles.size();
            java.util.ArrayList<cn.blockforge.generated.orientshotpotchronicles.hotpot.RackRuleDef.Patch> patches = new ArrayList<Patch>();
            for (cn.blockforge.generated.orientshotpotchronicles.hotpot.PrepRackBlock.Kind kind : PrepRackBlock.Kind.values()) patches.add(r.base().overlay(r.overrides().get(kind)));
            profiles.add(cn.blockforge.orient.framework.pure.Java8.copyList(patches));
            switch (r.target()) {
                case ITEM : { {
                    net.minecraft.resources.ResourceLocation id = RackRuleDef.requireId(r.match());
                    if (registered.test(id)) index(r,next,id,byItem,winners);
                } break; }
                case TAG : { {
                    java.util.List<net.minecraft.resources.ResourceLocation> ids = tagItems.apply(RackRuleDef.requireId(r.match()));
                    if (ids.size() > MAX_ITEMS) throw new IllegalArgumentException("oversized rack tag: " + r.match());
                    for (net.minecraft.resources.ResourceLocation id : ids) index(r,next,id,byItem,winners);
                } break; }
                case CATEGORY : { byCategory.putIfAbsent(Category.valueOf(r.match()),next); break; }
            }
            if (byItem.size() > MAX_ITEMS) throw new IllegalArgumentException("too many resolved rack items");
        }
        return new Snapshot(generation, cn.blockforge.orient.framework.pure.Java8.copyList(profiles), cn.blockforge.orient.framework.pure.Java8.copyMap(byItem), cn.blockforge.orient.framework.pure.Java8.copyMap(byCategory));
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

    static final class Snapshot {
        private final long revision;
        private final java.util.List<java.util.List<cn.blockforge.generated.orientshotpotchronicles.hotpot.RackRuleDef.Patch>> profiles;
        private final java.util.Map<net.minecraft.resources.ResourceLocation, java.lang.Integer> byItem;
        private final java.util.Map<cn.blockforge.generated.orientshotpotchronicles.hotpot.RackRuleDef.Category, java.lang.Integer> byCategory;
        Snapshot(long revision, java.util.List<java.util.List<cn.blockforge.generated.orientshotpotchronicles.hotpot.RackRuleDef.Patch>> profiles, java.util.Map<net.minecraft.resources.ResourceLocation, java.lang.Integer> byItem, java.util.Map<cn.blockforge.generated.orientshotpotchronicles.hotpot.RackRuleDef.Category, java.lang.Integer> byCategory) {
            this.revision = revision;
            this.profiles = profiles;
            this.byItem = byItem;
            this.byCategory = byCategory;
        }
        public long revision() { return revision; }
        public java.util.List<java.util.List<cn.blockforge.generated.orientshotpotchronicles.hotpot.RackRuleDef.Patch>> profiles() { return profiles; }
        public java.util.Map<net.minecraft.resources.ResourceLocation, java.lang.Integer> byItem() { return byItem; }
        public java.util.Map<cn.blockforge.generated.orientshotpotchronicles.hotpot.RackRuleDef.Category, java.lang.Integer> byCategory() { return byCategory; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            Snapshot value = (Snapshot) other;
            return true && java.util.Objects.equals(revision, value.revision) && java.util.Objects.equals(profiles, value.profiles) && java.util.Objects.equals(byItem, value.byItem) && java.util.Objects.equals(byCategory, value.byCategory);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(revision);
            hash = 31 * hash + java.util.Objects.hashCode(profiles);
            hash = 31 * hash + java.util.Objects.hashCode(byItem);
            hash = 31 * hash + java.util.Objects.hashCode(byCategory);
            return hash;
        }
        @Override public String toString() { return "Snapshot[" + "revision=" + revision + ", profiles=" + profiles + ", byItem=" + byItem + ", byCategory=" + byCategory + "]"; }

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
            com.google.gson.JsonObject root = cn.blockforge.orient.framework.pure.LegacyJson.parse(json).getAsJsonObject();
            if (!new java.util.HashSet<>(cn.blockforge.orient.framework.pure.LegacyJson.keys(root)).equals(cn.blockforge.orient.framework.pure.Java8.set("revision","profiles","items","categories"))) throw new IllegalArgumentException("rack packet schema");
            long generation = root.get("revision").getAsBigDecimal().longValueExact();
            if (generation < 0) throw new IllegalArgumentException("revision");
            com.google.gson.JsonArray entries = root.getAsJsonArray("profiles");
            com.google.gson.JsonObject itemValues = root.getAsJsonObject("items");
            if (entries.size()>MAX_FILES || itemValues.size()>MAX_ITEMS) throw new IllegalArgumentException("rack packet entry limit");
            List<List<Patch>> profiles = new ArrayList<>();
            for (com.google.gson.JsonElement entry : entries) {
                com.google.gson.JsonArray array = entry.getAsJsonArray();
                if (array.size() != PrepRackBlock.Kind.values().length) throw new IllegalArgumentException("rack profile length");
                java.util.ArrayList<cn.blockforge.generated.orientshotpotchronicles.hotpot.RackRuleDef.Patch> row = new ArrayList<Patch>();
                for (com.google.gson.JsonElement p : array) row.add(RackRuleDef.parsePatch(p.getAsJsonObject(), false));
                profiles.add(cn.blockforge.orient.framework.pure.Java8.copyList(row));
            }
            java.util.LinkedHashMap<net.minecraft.resources.ResourceLocation, java.lang.Integer> items = new LinkedHashMap<ResourceLocation,Integer>();
            for (java.util.Map.Entry<java.lang.String, com.google.gson.JsonElement> e : itemValues.entrySet()) {
                if (e.getKey().length()>128) throw new IllegalArgumentException("rack item id length");
                net.minecraft.resources.ResourceLocation id = RackRuleDef.requireId(e.getKey());
                if (items.put(id, checkedIndex(RackRuleDef.integer(e.getValue()), profiles.size())) != null) {
                    throw new IllegalArgumentException("duplicate rack item id");
                }
            }
            java.util.EnumMap<cn.blockforge.generated.orientshotpotchronicles.hotpot.RackRuleDef.Category, java.lang.Integer> categories = new EnumMap<Category,Integer>(Category.class);
            root.getAsJsonObject("categories").entrySet().forEach(e -> categories.put(Category.valueOf(e.getKey()),
                checkedIndex(RackRuleDef.integer(e.getValue()),profiles.size())));
            return new Snapshot(generation,cn.blockforge.orient.framework.pure.Java8.copyList(profiles),cn.blockforge.orient.framework.pure.Java8.copyMap(items),cn.blockforge.orient.framework.pure.Java8.copyMap(categories));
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
        cn.blockforge.generated.orientshotpotchronicles.hotpot.RackRules.Snapshot snapshot = level != null && level.isClientSide ? client : server.snapshot;
        cn.blockforge.generated.orientshotpotchronicles.hotpot.RackRuleDef.Category category = category(stack);
        return snapshot.resolve(Registry.ITEM.getKey(stack.getItem()), category, kind);
    }

    static Category category(ItemStack s) {
        net.minecraft.world.item.Item item = s.getItem();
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
