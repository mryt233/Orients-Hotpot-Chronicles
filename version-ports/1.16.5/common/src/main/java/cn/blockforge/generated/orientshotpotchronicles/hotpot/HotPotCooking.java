// mryt233 改：0.4.3-beta 适配 1.16.5。
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

// mryt233 改（2026-11-11）：限定类名改用 import，逻辑不变。
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.IntSupplier;
import net.minecraft.core.Registry;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.Tag;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import java.util.Optional;
import net.minecraft.world.level.Level;

/**
 * 熔炉式烹饪工具：食材在锅里加热，熟了就变成对应的熟食（mryt233 改：1.20.1 适配无 RecipeHolder / SingleRecipeInput / DataComponents.FOOD）。
 * 作者：mryt233 */
public final class HotPotCooking {
    public static final int FULL_DONE = 1000;
    public static final int DEFAULT_FALLBACK_TICKS = 200;
    public static final float DEFAULT_FALLBACK_XP = 0.15F;
    /** 采用适用加热配方的经验时，每份经验的默认下限；不覆盖锅内配方显式经验。mryt233 改。 */
    public static final float DEFAULT_XP_PER_ITEM = 0.7F;

    private static final FrozenRegistry<String, Integer> DEFAULT_ITEM_COOK_TICKS = new FrozenRegistry<>(
        "默认涮煮时间表", "默认涮煮时间是启动期数据，加食材时在 registerDefaultItemCookTicks() 里登记。");

    static {
        Config.rememberCooking(DEFAULT_FALLBACK_TICKS, DEFAULT_FALLBACK_XP, DEFAULT_XP_PER_ITEM);
        registerDefaultItemCookTicks();
        DEFAULT_ITEM_COOK_TICKS.view().forEach(Config::rememberItemCookTicks);
    }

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
            "zhe_er_gen_slice");
    }

    private static void putItemCookTicks(int ticks, String... ids) {
        for (String id : ids) {
            DEFAULT_ITEM_COOK_TICKS.put(id, ticks);
        }
    }

    private static String itemPath(ItemStack stack) {
        ResourceLocation key = Registry.ITEM.getKey(stack.getItem());
        return key != null && HotPot.MOD_ID.equals(key.getNamespace()) ? key.getPath() : null;
    }

    private static final AtomicLong COOK_REVISION = new AtomicLong();

    public static long cookRevision() {
        return COOK_REVISION.get();
    }

    public static void reviseCookTimes() {
        HotPotRecipes.invalidateCookingIndex();
        COOK_REVISION.incrementAndGet();
    }

    public static final Tag.Named<Item> NOT_POT_INGREDIENT =
        cn.blockforge.orient.framework.compat.LegacyGame.itemTag(HotPot.id("not_pot_ingredient"));
    /** 开口大木桶豆腐点卤剂标签（含卤水瓶及扩展凝固剂，0.3.1-alpha）。 */
    public static final Tag.Named<Item> TOFU_COAGULANTS =
        cn.blockforge.orient.framework.compat.LegacyGame.itemTag(HotPot.id("tofu_coagulants"));

    // mryt233 改：标记跟着物品走，分堆、换锅或重进都不能再次领取涮煮经验。
    static final Tag.Named<Item> KEEP_ORIGINAL = cn.blockforge.orient.framework.compat.LegacyGame.itemTag(HotPot.id("keep_pot_ingredient"));

    static boolean externalFood(ResourceLocation id, ItemStack stack) {
        return id != null && !id.getNamespace().equals("minecraft") && !id.getNamespace().equals(HotPot.MOD_ID)
            && stack.isEdible();
    }

    static boolean generic(ItemStack stack) {
        return externalFood(Registry.ITEM.getKey(stack.getItem()), stack);
    }

    static boolean resimmer(ItemStack stack) {
        return HotPotContent.COOKED_IN_SOUP != null && cn.blockforge.orient.framework.compat.ItemData.get(stack, HotPotContent.COOKED_IN_SOUP) != null && generic(stack);
    }

    private HotPotCooking() {
    }

    private static final Tag.Named<Item> MEAT_TAG = cn.blockforge.orient.framework.compat.LegacyGame.itemTag(new ResourceLocation("minecraft", "meat"));

    public static boolean acceptable(Level world, ItemStack stack) {
        // mryt233 改：标签与桌面物拒绝优先；同一次判定只取一次原料对应的烹饪配方。
        if (stack.isEmpty() || stack.getItem() instanceof SoymilkBucketItem || TableObjects.item(stack) != null
                || cn.blockforge.orient.framework.compat.LegacyGame.is(stack, NOT_POT_INGREDIENT) || Soups.fromStack(stack) != null) return false;
        CookingRecipeIndex index = world == null ? null : HotPotRecipes.cooking(world);
        Item item = stack.getItem();
        // mryt233 改：专用输入优先，专用产物不兜底；通用回锅只覆盖外来普通食物。
        if (index != null && index.boiling(stack) != null) return true;
        boolean food = foodFurnaceInput(stack);
        if (POT_RESULTS.containsKey(item)) {
            // 旧 Java 登记只指定产物，不能把非食物无条件变为可食材。
            return food || cn.blockforge.orient.framework.compat.LegacyGame.is(stack, IngredientTags.TOMATO) || HotPotHooks.extraCookable(stack)
                || (index != null && index.heating(world, stack, false).isPresent());
        }
        if (POT_RESULTS.containsValue(item) || (index != null && index.potOutput(item))) return false;
        if (generic(stack)) {
            if (resimmer(stack)) return Config.genericFoodEnabled() && Config.allowResimmer()
                && !canOvercook(world, item);
            if (Config.genericFoodEnabled()) return true;
            // 关闭通用分支不影响真实配方、已有番茄和明确的扩展入口。
            return cn.blockforge.orient.framework.compat.LegacyGame.is(stack, IngredientTags.TOMATO) || HotPotHooks.extraCookable(stack)
                || (index != null && index.heating(world, stack, food).isPresent());
        }
        boolean heatChecked = index != null && index.vanillaOutput(item);
        if (heatChecked && !index.heating(world, stack, food).isPresent()) return false;
        // 热源可支持没有 FOOD 组件的营火原料；熔炉仍只能作为食物分支的后备。
        return cn.blockforge.orient.framework.compat.LegacyGame.is(stack, IngredientTags.TOMATO) || food || heatChecked
            || (index != null && index.heating(world, stack, false).isPresent()) || HotPotHooks.extraCookable(stack);
    }

    static boolean foodFurnaceInput(ItemStack stack) {
        Item item = stack.getItem();
        // mryt233 改：给旧版营养系统的食物属性不是下锅或配方展示资格。
        if (item instanceof DrinkItem || item instanceof CupItem || item instanceof SoymilkBucketItem) return false;
        return item.isEdible() || cn.blockforge.orient.framework.compat.LegacyGame.is(stack, MEAT_TAG) || cn.blockforge.orient.framework.compat.LegacyGame.is(stack, ItemTags.FISHES);
    }

    /** 烟熏、营火、食物熔炉按原版同类顺序选择，不扫描无关物品配方。 */
    public static Optional<? extends AbstractCookingRecipe> smeltingRecipe(Level world, ItemStack stack) {
        return world == null || stack.isEmpty() ? Optional.empty()
            : HotPotRecipes.cooking(world).heating(world, stack, foodFurnaceInput(stack));
    }

    public static boolean isCookedFood(Level world, ItemStack stack) {
        Item item = stack.getItem();
        CookingRecipeIndex index = world == null ? null : HotPotRecipes.cooking(world);
        if ((index != null && !stack.isEmpty() && index.boiling(stack) != null) || POT_RESULTS.containsKey(item)) return false;
        if (POT_RESULTS.containsValue(item) || (index != null && index.potOutput(item))) return true;
        return index != null && !stack.isEmpty() && index.vanillaOutput(item)
            && !index.heating(world, stack, foodFurnaceInput(stack)).isPresent();
    }

    private static final FrozenRegistry<Item, Item> POT_RESULTS = new FrozenRegistry<>(
        "锅专用产物表", "锅专用煮法要在启动期登记（子模组在自己的兼容模块里调 potResult），冻结后不再接受登记。");

    public static void potResult(Item raw, Item cooked) {
        POT_RESULTS.put(raw, cooked);
    }

    private static final FrozenRegistry<Item, Item> OVERCOOK = new FrozenRegistry<>(
        "煮过头产物表", "煮过头的玩法要在启动期登记（子模组在自己的兼容模块里调 overcook），冻结后不再接受登记。");

    public static void overcook(Item cooked, Item overcooked) {
        OVERCOOK.put(cooked, overcooked);
    }

    public static Item overcookProduct(Item cooked) {
        return overcookProduct(HotPotRecipes.currentLevel(), cooked);
    }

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

    public static final int DEFAULT_OVERCOOK_TICKS = 600;

    public static int overcookTicks(Level world, Item happyCooked) {
        if (happyCooked == HotPotContent.HOT_TOFU && Config.has("cooking.tofu_overcook_ticks")) {
            return Config.tofuOvercookTicks(DEFAULT_OVERCOOK_TICKS);
        }
        PotBoilingRecipe recipe = HotPotRecipes.overcookingItem(world, happyCooked);
        return recipe == null ? DEFAULT_OVERCOOK_TICKS : recipe.overcookTicks().orElse(DEFAULT_OVERCOOK_TICKS);
    }

    public static int cookTicks(Level world, ItemStack stack) {
        Integer configured = null;
        if (cn.blockforge.orient.framework.compat.LegacyGame.is(stack, HotPotContent.COLD_TOFU) && Config.has("cooking.tofu_cook_ticks")) {
            configured = Config.tofuCookTicks(HotPotContent.TOFU_COOK_TICKS);
        } else {
            String path = itemPath(stack);
            if (path != null && Config.hasItemCookTicks(path)) {
                Integer ticks = DEFAULT_ITEM_COOK_TICKS.get(path);
                configured = Config.itemCookTicks(path, ticks == null ? DEFAULT_FALLBACK_TICKS : ticks);
            }
        }
        PotBoilingRecipe recipe = HotPotRecipes.boiling(world, stack);
        if (recipe == null && !POT_RESULTS.containsKey(stack.getItem()) && (resimmer(stack) || keepOriginal(stack))) {
            return Config.fallbackTicks(DEFAULT_FALLBACK_TICKS);
        }
        return cookingTime(configured, recipe, () -> smeltingRecipe(world, stack)
            .map(e -> e.getCookingTime()).orElse(Config.fallbackTicks(DEFAULT_FALLBACK_TICKS)));
    }

    static int cookingTime(Integer configured, PotBoilingRecipe recipe, IntSupplier vanilla) {
        if (configured != null) return configured;
        return recipe != null && recipe.cookTicks().isPresent() ? recipe.cookTicks().get() : vanilla.getAsInt();
    }

    /** 旧接口的整数刻增量估计；锅内实际累计还保留不足一个千分点的余数。 */
    public static int progressPerTick(int cookTicks, float power, float soupMul) {
        return Math.max(1, Math.round(FULL_DONE * Math.max(0.1F, power) * Math.max(0.1F, soupMul) / cookTicks));
    }

    public static ItemStack finish(Level world, ItemStack raw, SoupBase soup) {
        return finishWithSoup(world, raw, soup == null ? null : soup.def());
    }

    /** 同上，按登记表里的汤底定义。 */
    private static boolean keepOriginal(ItemStack stack) {
        return cn.blockforge.orient.framework.compat.LegacyGame.is(stack, KEEP_ORIGINAL) && Config.genericFoodEnabled() && generic(stack) && !POT_RESULTS.containsKey(stack.getItem());
    }

    public static ItemStack finishWithSoup(Level world, ItemStack raw, SoupDef soup) {
        int portions = Math.max(1, raw.getCount());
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
            .map(entry -> entry.getResultItem().copy())
            .orElseGet(() -> cn.blockforge.orient.framework.compat.LegacyGame.copyCount(raw, portions));
        result.setCount(portions);
        return result;
    }

    public static float xpFor(Level world, ItemStack raw) {
        return xpFor(world, raw, null);
    }

    // mryt233 改：实锅复用本次产物，独立查询才按需解析。改变汤底不是加工成另一种食物。
    static float xpFor(Level world, ItemStack raw, ItemStack cooked) {
        if (HotPotContent.COOKED_IN_SOUP != null && cn.blockforge.orient.framework.compat.ItemData.get(raw, HotPotContent.COOKED_IN_SOUP) != null) {
            ItemStack output = cooked != null ? cooked : finishWithSoup(world, raw, null);
            if (cn.blockforge.orient.framework.compat.LegacyGame.is(output, raw.getItem())) return 0F;
        }
        // mryt233 改（2026-11-11）：显式配方经验直接采用，缺省保留原来的经验下限与兜底。
        PotBoilingRecipe recipe = HotPotRecipes.boiling(world, raw);
        if (recipe != null && recipe.experience().isPresent()) return recipe.experience().get();
        if (recipe == null && keepOriginal(raw)) return Config.fallbackXp(DEFAULT_FALLBACK_XP);
        return smeltingRecipe(world, raw).map(e -> Math.max(e.getExperience(), Config.xpPerItem(DEFAULT_XP_PER_ITEM)))
            .orElse(Config.fallbackXp(DEFAULT_FALLBACK_XP));
    }

    public static void freezeRegistries() {
        POT_RESULTS.freeze();
        OVERCOOK.freeze();
        DEFAULT_ITEM_COOK_TICKS.freeze();
    }

    public static boolean registriesFrozen() {
        return POT_RESULTS.isFrozen() && OVERCOOK.isFrozen() && DEFAULT_ITEM_COOK_TICKS.isFrozen();
    }

    public static String registrySummary() {
        return "pot_results=" + POT_RESULTS.size() + "/" + POT_RESULTS.isFrozen()
            + " overcook=" + OVERCOOK.size() + "/" + OVERCOOK.isFrozen()
            + " cook_ticks=" + DEFAULT_ITEM_COOK_TICKS.size() + "/" + DEFAULT_ITEM_COOK_TICKS.isFrozen();
    }

    public static float ratio(int doneness) {
        return Math.max(0F, Math.min(1F, doneness / (float) FULL_DONE));
    }
}
