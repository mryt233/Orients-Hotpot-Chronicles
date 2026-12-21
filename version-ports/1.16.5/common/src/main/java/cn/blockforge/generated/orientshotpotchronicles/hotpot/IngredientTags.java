// mryt233 改：0.4.3-beta 适配 1.16.5。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.Tag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** 玩法只读本模组聚合标签，不直接依赖填充社区标签的模组。 */
public final class IngredientTags {
    public static final Tag.Named<Item> TOMATO = own("ingredients/tomato");
    public static final Tag.Named<Item> CHILI_PEPPER = own("ingredients/chili_pepper");
    // mryt233 改：默认空表，只在数据包显式排除时限制葱花用途。
    public static final Tag.Named<Item> NOT_SCALLION = own("not_scallion");
    public static final Tag.Named<Item> SCALLION = own("ingredients/scallion");
    public static final Tag.Named<Item> CILANTRO = own("ingredients/cilantro");
    public static final Tag.Named<Item> SOYBEAN = own("ingredients/soybean");
    public static final Tag.Named<Item> TOFU = own("ingredients/tofu");
    public static final Tag.Named<Item> LOTUS_ROOT = own("ingredients/lotus_root");
    public static final Tag.Named<Item> SHRIMP = own("ingredients/shrimp");
    public static final Tag.Named<Item> CRAB = own("ingredients/crab");
    public static final Tag.Named<Item> ZHE_ER_GEN = own("ingredients/zhe_er_gen");
    public static final Tag.Named<Item> KNIVES = own("tools/knives");

    // mryt233 改：平铺及分组标签都可能标注甜椒/黑胡椒，兼顾单复数和已加工的 ID。
    private static final Set<String> NOT_CHILI = cn.blockforge.orient.framework.pure.Java8.set("bellpepper", "bell_pepper", "blackpepper", "black_pepper", "peppercorn");
    private static final Pattern NOT_CHILI_PATH = Pattern.compile("(?:^|[/_])(?:bell_?pepper|black_?pepper|peppercorn)s?(?=$|[/_])");
    private static final List<Tag.Named<Item>> NOT_CHILI_TAGS = cn.blockforge.orient.framework.pure.Java8.toList(cn.blockforge.orient.framework.pure.Java8.list("", "crops/", "vegetables/", "foods/", "spices/").stream()
        .flatMap(prefix -> NOT_CHILI.stream().flatMap(path -> java.util.stream.Stream.of(path, path + "s"))
            .flatMap(path -> java.util.stream.Stream.of("c", "forge").map(namespace ->
                cn.blockforge.orient.framework.compat.LegacyGame.itemTag(new ResourceLocation(namespace, prefix + path))))));

    private IngredientTags() { }

    private static Tag.Named<Item> own(String id) { return cn.blockforge.orient.framework.compat.LegacyGame.itemTag(HotPot.id(id)); }

    public static boolean isChili(ItemStack stack) {
        if (!cn.blockforge.orient.framework.compat.LegacyGame.is(stack, CHILI_PEPPER)) return false;
        java.lang.String path = Registry.ITEM.getKey(stack.getItem()).getPath();
        return !isExcludedChiliPath(path) && NOT_CHILI_TAGS.stream().noneMatch(tag -> cn.blockforge.orient.framework.compat.LegacyGame.is(stack, tag));
    }

    static boolean isExcludedChiliPath(String path) {
        return NOT_CHILI_PATH.matcher(path).find();
    }
}
