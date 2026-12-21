// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.compat.modules;

import cn.blockforge.orient.framework.game.CompatModule;
import cn.blockforge.generated.orientshotpotchronicles.compat.HotPotCompat;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotFuel;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.SoupBase;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * 农夫乐事兼容（从 ModCompat 拆出来）。
 * 番茄酱倒番茄锅底，大骨汤倒高汤，卷心菜叶可当柴；生番茄留在食材规则内。
 * mryt233 改：不再把生番茄登记成汤底来源。
 * 作者：mryt233 */
public final class FarmersDelightCompat implements CompatModule {
    @Override
    public List<String> modIds() {
        return cn.blockforge.orient.framework.pure.Java8.list("farmersdelight");
    }

    @Override
    public void register() {
        int n = registerSources(path -> HotPotCompat.itemOf("farmersdelight", path),
            (item, base) -> SoupBase.registerSource(item, base, Items.BOWL), HotPotCompat::registerFuel);
        if (n > 0) {
            HotPotCompat.info("检测到农夫乐事，已接入 " + n + " 种汤底来源。");
        }
    }

    static int registerSources(Function<String, Item> item, BiConsumer<Item, SoupBase> base,
                               BiConsumer<Item, HotPotFuel> fuel) {
        int sources = 0;
        Item tomatoSauce = item.apply("tomato_sauce");
        if (tomatoSauce != null) {
            base.accept(tomatoSauce, SoupBase.TOMATO);
            sources++;
        }
        Item richSoup = item.apply("rich_soup");
        if (richSoup != null) {
            base.accept(richSoup, SoupBase.MUSHROOM);
            sources++;
        }
        Item boneBroth = item.apply("bone_broth");
        if (boneBroth != null) {
            base.accept(boneBroth, SoupBase.RICH_STOCK);
            sources++;
        }
        Item cabbage = item.apply("cabbage_leaf");
        if (cabbage != null) fuel.accept(cabbage, HotPotFuel.WOOD);
        return sources;
    }
}
