// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** 玩法只读本模组聚合标签，不直接依赖填充社区标签的模组。 */
public final class IngredientTags {
    public static final TagKey<Item> TOMATO = own("ingredients/tomato");
    public static final TagKey<Item> CHILI_PEPPER = own("ingredients/chili_pepper");
    // mryt233 改：默认空表，只在数据包显式排除时限制葱花用途。
    public static final TagKey<Item> NOT_SCALLION = own("not_scallion");
    public static final TagKey<Item> SCALLION = own("ingredients/scallion");
    public static final TagKey<Item> CILANTRO = own("ingredients/cilantro");
    public static final TagKey<Item> SOYBEAN = own("ingredients/soybean");
    public static final TagKey<Item> TOFU = own("ingredients/tofu");
    public static final TagKey<Item> LOTUS_ROOT = own("ingredients/lotus_root");
    public static final TagKey<Item> SHRIMP = own("ingredients/shrimp");
    public static final TagKey<Item> CRAB = own("ingredients/crab");
    public static final TagKey<Item> ZHE_ER_GEN = own("ingredients/zhe_er_gen");
    public static final TagKey<Item> KNIVES = own("tools/knives");

    // mryt233 改：平铺及分组标签都可能标注甜椒/黑胡椒，兼顾单复数和已加工的 ID。
    private static final Set<String> NOT_CHILI = Set.of("bellpepper", "bell_pepper", "blackpepper", "black_pepper", "peppercorn");
    private static final Pattern NOT_CHILI_PATH = Pattern.compile("(?:^|[/_])(?:bell_?pepper|black_?pepper|peppercorn)s?(?=$|[/_])");
    private static final List<TagKey<Item>> NOT_CHILI_TAGS = List.of("", "crops/", "vegetables/", "foods/", "spices/").stream()
        .flatMap(prefix -> NOT_CHILI.stream().flatMap(path -> java.util.stream.Stream.of(path, path + "s"))
            .flatMap(path -> java.util.stream.Stream.of("c", "forge").map(namespace ->
                TagKey.create(Registries.ITEM, new ResourceLocation(namespace, prefix + path)))))
        .toList();

    private IngredientTags() { }

    private static TagKey<Item> own(String id) { return TagKey.create(Registries.ITEM, HotPot.id(id)); }

    public static boolean isChili(ItemStack stack) {
        if (!stack.is(CHILI_PEPPER)) return false;
        var path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        return !isExcludedChiliPath(path) && NOT_CHILI_TAGS.stream().noneMatch(stack::is);
    }

    static boolean isExcludedChiliPath(String path) {
        return NOT_CHILI_PATH.matcher(path).find();
    }
}
