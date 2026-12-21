package cn.blockforge.generated.orientshotpotchronicles.hotpot;

// mryt233 改（2026-11-11）：限定类名改用 import，逻辑不变。
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.IntSupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;

import java.util.Optional;

/**
 * 熔炉式烹饪工具：食材在锅里加热，熟了就变成对应的熟食
 * （能进熔炉的走熔炉配方，煮不了的原样端出）。汤底只影响加热速度，
 * 产物与原版熟食保持一致，因此不同类型汤底煮出的同种食物也能正常堆叠。
 */
public final class HotPotCooking {
    /** 熟度千分比上限（结构性常量，不进配置文件）。 */
    public static final int FULL_DONE = 1000;
    /** 没有熔炉配方的食材（焯熟蔬菜等）的兜底耗时与经验：这里是默认值，配置文件里的 cooking.* 可以覆盖。 */
    public static final int DEFAULT_FALLBACK_TICKS = 200;
    public static final float DEFAULT_FALLBACK_XP = 0.15F;
    /** 采用适用加热配方的经验时，每份经验的默认下限；不覆盖锅内配方显式经验。mryt233 改。 */
    public static final float DEFAULT_XP_PER_ITEM = 0.7F;

    /**
     * mryt233 改（2026-11-05）：本模组各类生食材在火锅里的默认涮煮刻数（20 tick = 1 秒）。
     * 快煮快涮、慢煮慢涮，按食材特性区分；登记进配置 cooking.items.&lt;物品注册路径&gt;，
     * 以后直接改 config/orients_hotpot_chronicles.json，不用去改数据包熔炉配方。
     * 整块冷豆腐不在这里（它走 cooking.tofu_cook_ticks，见 cookTicks）。
     */
    private static final FrozenRegistry<String, Integer> DEFAULT_ITEM_COOK_TICKS = new FrozenRegistry<>(
        "默认涮煮时间表", "默认涮煮时间是启动期数据，加食材时在 registerDefaultItemCookTicks() 里登记。");

    static {
        // 默认值记进配置模板
        Config.rememberCooking(DEFAULT_FALLBACK_TICKS, DEFAULT_FALLBACK_XP, DEFAULT_XP_PER_ITEM);
        registerDefaultItemCookTicks();
        DEFAULT_ITEM_COOK_TICKS.view().forEach(Config::rememberItemCookTicks);
    }

    /** 任务单定的四档默认涮煮时间：极快熟 50、快熟 100、中等 150、慢熟 200。 */
    private static void registerDefaultItemCookTicks() {
        // 极快熟：吊龙、毛肚、金针菇、青菜（2.5 秒；后两样 mryt233 2026-11-06 加，r137）
        putItemCookTicks(50, "beef_loin_slice", "tripe", "enoki_mushroom", "greens");
        // 快熟：肥牛卷、羊肉卷、土豆片、冷豆腐块、火腿肠片、虾仁（5 秒）
        // r137 追加藕片、鱿鱼卷、腐竹、苕皮
        putItemCookTicks(100, "fatty_beef_roll", "mutton_roll", "potato_slice", "cold_tofu_cube",
            "ham_sausage_slice", "peeled_shrimp", "filefish", "peeled_filefish", "crab", "crab_meat",
            "lotus_root_slice", "squid_roll", "tofu_skin", "sweet_potato_skin",
            "boneless_chicken_feet");
        // 中等：带壳虾、虾滑、生火腿肠（7.5 秒）；r137 追加豆干、宽粉、生酥肉、酥肉；鸡爪 7.5 秒
        putItemCookTicks(150, "shrimp", "shrimp_paste", "raw_ham_sausage",
            "dried_tofu", "wide_noodles", "raw_crispy_pork", "crispy_pork",
            "chicken_feet");
        // 慢熟：整块牛脊肉 + 8 种丸子（10 秒）
        putItemCookTicks(200, "beef_loin", "beef_meatball", "pork_meatball", "mutton_meatball", "fish_ball",
            "cilantro_beef_meatball", "cilantro_pork_meatball", "cilantro_mutton_meatball", "cilantro_fish_ball",
            // mryt233 改（2026-11-06，r139）：折耳根段 10 秒（腥气煮掉大半）
            "zhe_er_gen_slice");
    }

    private static void putItemCookTicks(int ticks, String... ids) {
        for (String id : ids) {
            DEFAULT_ITEM_COOK_TICKS.put(id, ticks);
        }
    }

    /**
     * 物品的注册路径（命名空间下的 ID），用来查 cooking.items.&lt;路径&gt;；拿不到时返回 null。
     * 用注册表取而不是写死字符串，物品改 ID 时配置键跟着变。
     */
    private static String itemPath(ItemStack stack) {
        ResourceLocation key = BuiltInRegistries.ITEM.getKey(stack.getItem());
        // mryt233 改（2026-11-10）：短键只属于本模组，第三方同名物品按自身配方煮。
        return key != null && HotPot.MOD_ID.equals(key.getNamespace()) ? key.getPath() : null;
    }

    // mryt233 改（2026-11-10）：配置和数据包重载共用修订号，避免每刻逐槽查配方。
    private static final AtomicLong COOK_REVISION = new AtomicLong();

    public static long cookRevision() {
        return COOK_REVISION.get();
    }

    public static void reviseCookTimes() {
        HotPotRecipes.invalidateCookingIndex();
        COOK_REVISION.incrementAndGet();
    }

    /** 数据包可追加或替换不许下锅的名单。mryt233 改（2026-11-11）。 */
    public static final TagKey<Item> NOT_POT_INGREDIENT =
        TagKey.create(Registries.ITEM, HotPot.id("not_pot_ingredient"));
    /** 开口大木桶豆腐点卤剂标签（含卤水瓶及扩展凝固剂，0.3.1-alpha）。 */
    public static final TagKey<Item> TOFU_COAGULANTS =
        TagKey.create(Registries.ITEM, HotPot.id("tofu_coagulants"));

    // mryt233 改：标记跟着物品走，分堆、换锅或重进都不能再次领取涮煮经验。
    static final TagKey<Item> KEEP_ORIGINAL = TagKey.create(Registries.ITEM, HotPot.id("keep_pot_ingredient"));

    static boolean externalFood(ResourceLocation id, ItemStack stack) {
        return id != null && !id.getNamespace().equals("minecraft") && !id.getNamespace().equals(HotPot.MOD_ID)
            && stack.has(DataComponents.FOOD);
    }

    static boolean generic(ItemStack stack) {
        return externalFood(BuiltInRegistries.ITEM.getKey(stack.getItem()), stack);
    }

    static boolean resimmer(ItemStack stack) {
        return HotPotContent.COOKED_IN_SOUP != null && stack.has(HotPotContent.COOKED_IN_SOUP) && generic(stack);
    }

    private HotPotCooking() {
    }

    /**
     * 该食材能否下锅：可食用的东西都能涮；汤底原料与筷子除外。
     * mryt233 改（2026-11-05）：辣椒（r136a）只参与红汤辣度调节，不当下锅煮的食材——拿着辣椒右键红汤锅
     * 是加辣，不能被当成生食材塞进锅槽。
     */
    public static boolean acceptable(Level world, ItemStack stack) {
        // mryt233 改：标签与桌面物拒绝优先；同一次判定只取一次原料对应的烹饪配方。
        if (stack.isEmpty() || stack.is(NOT_POT_INGREDIENT)
                || Soups.fromStack(stack) != null || TableObjects.item(stack) != null) return false;
        CookingRecipeIndex index = world == null ? null : HotPotRecipes.cooking(world);
        var item = stack.getItem();
        // mryt233 改：专用输入优先，专用产物不兜底；通用回锅只覆盖外来普通食物。
        if (index != null && index.boiling(stack) != null) return true;
        boolean food = foodFurnaceInput(stack);
        if (POT_RESULTS.containsKey(item)) {
            // 旧 Java 登记只指定产物，不能把非食物无条件变为可食材。
            return food || stack.is(IngredientTags.TOMATO) || HotPotHooks.extraCookable(stack)
                || (index != null && index.heating(world, stack, false).isPresent());
        }
        if (POT_RESULTS.containsValue(item) || (index != null && index.potOutput(item))) return false;
        if (generic(stack)) {
            if (resimmer(stack)) return Config.genericFoodEnabled() && Config.allowResimmer()
                && !canOvercook(world, item);
            if (Config.genericFoodEnabled()) return true;
            // 关闭通用分支不影响真实配方、已有番茄和明确的扩展入口。
            return stack.is(IngredientTags.TOMATO) || HotPotHooks.extraCookable(stack)
                || (index != null && index.heating(world, stack, food).isPresent());
        }
        boolean heatChecked = index != null && index.vanillaOutput(item);
        if (heatChecked && index.heating(world, stack, food).isEmpty()) return false;
        // 热源可支持没有 FOOD 组件的营火原料；熔炉仍只能作为食物分支的后备。
        return stack.is(IngredientTags.TOMATO) || food || heatChecked
            || (index != null && index.heating(world, stack, false).isPresent()) || HotPotHooks.extraCookable(stack);
    }

    static boolean foodFurnaceInput(ItemStack stack) {
        return stack.has(DataComponents.FOOD) || stack.is(ItemTags.MEAT) || stack.is(ItemTags.FISHES);
    }

    /** 烟熏、营火、食物熔炉按原版同类顺序选择，不扫描无关物品配方。 */
    public static Optional<RecipeHolder<? extends AbstractCookingRecipe>> smeltingRecipe(Level world, ItemStack stack) {
        return world == null || stack.isEmpty() ? Optional.empty()
            : HotPotRecipes.cooking(world).heating(world, stack, foodFurnaceInput(stack));
    }

    public static boolean isCookedFood(Level world, ItemStack stack) {
        var item = stack.getItem();
        var index = world == null ? null : HotPotRecipes.cooking(world);
        if ((index != null && !stack.isEmpty() && index.boiling(stack) != null) || POT_RESULTS.containsKey(item)) return false;
        if (POT_RESULTS.containsValue(item) || (index != null && index.potOutput(item))) return true;
        return index != null && !stack.isEmpty() && index.vanillaOutput(item)
            && index.heating(world, stack, foodFurnaceInput(stack)).isEmpty();
    }

    /**
     * 只在锅里才有的产物（2026-10-25 用户：海带在火锅里煮成「熟海带」，原版熔炉 / 烟熏炉照旧出干海带）：
     * mryt233 改（2026-11-11）：内置条目迁到 pot_boiling 配方；本表仅保留子模组 Java 登记兼容。
     */
    // mryt233 改（2026-11-10，r147）：改成冻结登记表（见 FrozenRegistry / HotPotHooks.freezeRegistries）
    private static final FrozenRegistry<Item, Item> POT_RESULTS = new FrozenRegistry<>(
        "锅专用产物表", "锅专用煮法要在启动期登记（子模组在自己的兼容模块里调 potResult），冻结后不再接受登记。");

    /** mryt233 改（2026-11-11）：保留启动期登记；同原料数据包配方优先，3B 冻结规则不变。 */
    public static void potResult(Item raw, Item cooked) {
        POT_RESULTS.put(raw, cooked);
    }

    /**
     * mryt233 改（2026-11-04）：煮熟之后继续煮会换掉的产物（豆腐改造用）。
     * 生食材 → 熟食的转换在 {@link #finish}；「熟食 → 煮过头产物」在这里登记，锅格到计时后换成 newItem。
     * 做成通用的表，别把豆腐写死在锅里：以后别的食材要「煮过头就碎」也加一行。
     */
    // mryt233 改（2026-11-10，r147）：改成冻结登记表
    private static final FrozenRegistry<Item, Item> OVERCOOK = new FrozenRegistry<>(
        "煮过头产物表", "煮过头的玩法要在启动期登记（子模组在自己的兼容模块里调 overcook），冻结后不再接受登记。");

    /** mryt233 改（2026-11-11）：保留启动期登记；同熟食的数据包煮过头规则优先，冻结后拒绝登记。 */
    public static void overcook(Item cooked, Item overcooked) {
        OVERCOOK.put(cooked, overcooked);
    }

    /** 这样熟食的煮过头产物；没登记过返回 {@code null}（= 不会煮过头，一直留在锅里）。 */
    public static Item overcookProduct(Item cooked) {
        return overcookProduct(HotPotRecipes.currentLevel(), cooked);
    }

    /** 带世界的查询避免客户端与集成服共用配方管理器。mryt233 改（2026-11-11）。 */
    public static Item overcookProduct(Level world, Item cooked) {
        ItemStack result = overcookResult(world, cooked);
        return result.isEmpty() ? null : result.getItem();
    }

    // mryt233 改：索引只收有久煮结果的配方。每次查当前代，旧登记与空物品仍按原规则处理。
    static boolean canOvercook(Level world, Item cooked) {
        if (cooked == null) return false;
        if (HotPotRecipes.overcookingItem(world, cooked) != null) return true;
        Item legacy = OVERCOOK.get(cooked);
        return legacy != null && legacy != net.minecraft.world.item.Items.AIR;
    }

    /** mryt233 改（2026-11-11）：运行期保留配方产物组件，旧 Item 返回入口继续兼容。 */
    public static ItemStack overcookResult(Level world, Item cooked) {
        if (cooked == null) return ItemStack.EMPTY;
        PotBoilingRecipe recipe = HotPotRecipes.overcookingItem(world, cooked);
        if (recipe != null) return recipe.overcookResult();
        Item legacy = OVERCOOK.get(cooked);
        return legacy == null ? ItemStack.EMPTY : new ItemStack(legacy);
    }

    /** 配置里没有「煮过头」这一项时的兜底总刻数（30 秒）。 */
    public static final int DEFAULT_OVERCOOK_TICKS = 600;

    /**
     * 这样熟食在锅里从下锅到煮过头的总刻数（含煮熟那一段）。
     * mryt233 改（2026-11-04）：豆腐走配置 `cooking.tofu_overcook_ticks`（默认 600 = 30 秒；r134b 从 food.tofu 挪来），每次现读、reload 立即生效；
     * mryt233 改（2026-11-11）：新增久煮规则通过配方提供，只有自家豆腐保留原有专属配置键。
     */
    public static int overcookTicks(Level world, Item happyCooked) {
        // mryt233 改（2026-11-11）：自家豆腐配置优先，第三方与未配项目读取配方。
        if (happyCooked == HotPotContent.HOT_TOFU && Config.has("cooking.tofu_overcook_ticks")) {
            return Config.tofuOvercookTicks(DEFAULT_OVERCOOK_TICKS);
        }
        PotBoilingRecipe recipe = HotPotRecipes.overcookingItem(world, happyCooked);
        return recipe == null ? DEFAULT_OVERCOOK_TICKS : recipe.overcookTicks().orElse(DEFAULT_OVERCOOK_TICKS);
    }

    /**
     * 标准煮熟耗时（tick），无配方食材用兜底值。
     * mryt233 改（2026-11-04）：整块冷豆腐在锅里煮 200 刻（10 秒，配置 cooking.tofu_cook_ticks），不跟熔炉走。
     * mryt233 改（2026-11-05）：本模组登记过的生食材先看 cooking.items.&lt;物品注册路径&gt;，
     * 现读配置（reload 立即生效），不再受数据包熔炉配方限制；没有登记的原版 / 第三方食材照旧走
     * 烟熏炉、营火、熔炉配方，最后才用 cooking.fallback_ticks。
     */
    public static int cookTicks(Level world, ItemStack stack) {
        // mryt233 改（2026-11-11）：只给自家命名空间读取配置，缺配置才读配方。
        Integer configured = null;
        if (stack.is(HotPotContent.COLD_TOFU) && Config.has("cooking.tofu_cook_ticks")) {
            configured = Config.tofuCookTicks(HotPotContent.TOFU_COOK_TICKS);
        } else {
            String path = itemPath(stack);
            if (path != null && Config.hasItemCookTicks(path)) {
                Integer ticks = DEFAULT_ITEM_COOK_TICKS.get(path);
                configured = Config.itemCookTicks(path, ticks == null ? DEFAULT_FALLBACK_TICKS : ticks);
            }
        }
        var recipe = HotPotRecipes.boiling(world, stack);
        if (recipe == null && !POT_RESULTS.containsKey(stack.getItem()) && (resimmer(stack) || keepOriginal(stack))) {
            return Config.fallbackTicks(DEFAULT_FALLBACK_TICKS);
        }
        return cookingTime(configured, recipe, () -> smeltingRecipe(world, stack)
            .map(e -> e.value().getCookingTime()).orElse(Config.fallbackTicks(DEFAULT_FALLBACK_TICKS)));
    }

    /** 时间优先级与惰性兜底；单测也使用实际查询的选择函数。mryt233 改（2026-11-11）。 */
    static int cookingTime(Integer configured, PotBoilingRecipe recipe, IntSupplier vanilla) {
        if (configured != null) return configured;
        return recipe != null && recipe.cookTicks().isPresent() ? recipe.cookTicks().get() : vanilla.getAsInt();
    }

    /** 旧接口的整数刻增量估计；锅内实际累计还保留不足一个千分点的余数。 */
    public static int progressPerTick(int cookTicks, float power, float soupMul) {
        return Math.max(1, Math.round(FULL_DONE * Math.max(0.1F, power) * Math.max(0.1F, soupMul) / cookTicks));
    }

    /**
     * 煮熟瞬间的产物转换：有熔炉配方则变成对应熟食，否则原样保留。
     *
     * <p>产物保持与原版熟食完全相同的 NBT/Data Component，这样锅煮出来的食物可以
     * 和熔炉、烟熏炉等其它来源的食物正常堆叠（同类型的多份会合并成一组），不会因为
     * 挂在成品身上的汤底效果使组件不一致而“同类的不能堆叠”。</p>
     *
     * <p>mryt233 改（2026-11-05，r136a）：变了——这里只负责换产物；锅把菜煮好后会在成品上写
     * {@code cooked_in_soup}（哪种汤底）和红汤的 {@code spicy_level}（辣度档位），
     * 见 {@link HotPotCookingRun#complete}。所以同一种菜在两种汤里煮出来不会并成一组，
     * 这是汤底风味加成要的：吃的时候按成品上的组件给效果。</p>
     */
    public static ItemStack finish(Level world, ItemStack raw, SoupBase soup) {
        return finishWithSoup(world, raw, soup == null ? null : soup.def());   // mryt233 改（2026-11-11，4B-2）：旧签名保留给联动兼容和探针
    }

    /** 同上，按登记表里的汤底定义。 */
    private static boolean keepOriginal(ItemStack stack) {
        return stack.is(KEEP_ORIGINAL) && Config.genericFoodEnabled() && generic(stack) && !POT_RESULTS.containsKey(stack.getItem());
    }

    public static ItemStack finishWithSoup(Level world, ItemStack raw, SoupDef soup) {
        int portions = Math.max(1, raw.getCount());
        // mryt233 改（2026-11-11）：数据包 > Java 登记 > 烟熏 / 营火 / 食物熔炉 > 原物兜底。
        PotBoilingRecipe recipe = HotPotRecipes.boiling(world, raw);
        if (recipe != null) {
            // mryt233 改：配方访问器已经返回独立副本，不再复制第二次。
            ItemStack result = recipe.result();
            result.setCount(portions);
            return result;
        }
        Item potOnly = POT_RESULTS.get(raw.getItem());
        if (potOnly != null) {
            return new ItemStack(potOnly, portions);
        }
        // 原版 AbstractCookingRecipe#getResult() 返回的是配方自身缓存的 result 实例本身，
        // 不是拷贝（SimpleInventory#setStack 也只存引用）。若把它直接塞进锅格或在上面
        // setCount，所有同配方的熟食就会共用同一个 ItemStack 对象：之后任意一格被
        // copyAndEmpty() 清空，其余同款熟食会跟着变成 0 个——表现为“一键收集只剩一个”。
        // 因此这里必须取一份自有拷贝，绝不持有或改动配方缓存的那个对象。
        if (resimmer(raw) || keepOriginal(raw)) return raw.copy();
        ItemStack result = smeltingRecipe(world, raw)
            .map(entry -> entry.value().getResultItem(world.registryAccess()).copy())
            .orElseGet(() -> raw.copyWithCount(portions));
        result.setCount(portions);
        return result;
    }

    /** 煮熟一份食材应给的经验（熔炉同款：优先取配方经验，没有则兜底）。 */
    public static float xpFor(Level world, ItemStack raw) {
        return xpFor(world, raw, null);
    }

    // mryt233 改：实锅复用本次产物，独立查询才按需解析。改变汤底不是加工成另一种食物。
    static float xpFor(Level world, ItemStack raw, ItemStack cooked) {
        if (HotPotContent.COOKED_IN_SOUP != null && raw.has(HotPotContent.COOKED_IN_SOUP)) {
            ItemStack output = cooked != null ? cooked : finishWithSoup(world, raw, null);
            if (output.is(raw.getItem())) return 0F;
        }
        // mryt233 改（2026-11-11）：显式配方经验直接采用，缺省保留原来的经验下限与兜底。
        PotBoilingRecipe recipe = HotPotRecipes.boiling(world, raw);
        if (recipe != null && recipe.experience().isPresent()) return recipe.experience().get();
        if (recipe == null && keepOriginal(raw)) return Config.fallbackXp(DEFAULT_FALLBACK_XP);
        return smeltingRecipe(world, raw).map(e -> Math.max(e.value().getExperience(), Config.xpPerItem(DEFAULT_XP_PER_ITEM)))
            .orElse(Config.fallbackXp(DEFAULT_FALLBACK_XP));
    }

    /*
     * mryt233 改（2026-11-10，r147）：登记表冻结入口（由 HotPotHooks.freezeRegistries 在服务端启动时统一调）。
     */

    /** 冻结锅专用产物表、煮过头表、默认涮煮时间表（服务端启动时调用，幂等）。 */
    public static void freezeRegistries() {
        POT_RESULTS.freeze();
        OVERCOOK.freeze();
        DEFAULT_ITEM_COOK_TICKS.freeze();
    }

    /** 诊断：三张表是否都已经冻结。 */
    public static boolean registriesFrozen() {
        return POT_RESULTS.isFrozen() && OVERCOOK.isFrozen() && DEFAULT_ITEM_COOK_TICKS.isFrozen();
    }

    /** 诊断：某张表的名字 + 条数（测试与 /hpt 用）。 */
    public static String registrySummary() {
        return "pot_results=" + POT_RESULTS.size() + "/" + POT_RESULTS.isFrozen()
            + " overcook=" + OVERCOOK.size() + "/" + OVERCOOK.isFrozen()
            + " cook_ticks=" + DEFAULT_ITEM_COOK_TICKS.size() + "/" + DEFAULT_ITEM_COOK_TICKS.isFrozen();
    }

    /** 熟度千分比 [0..1]。 */
    public static float ratio(int doneness) {
        return Math.max(0F, Math.min(1F, doneness / (float) FULL_DONE));
    }
}
