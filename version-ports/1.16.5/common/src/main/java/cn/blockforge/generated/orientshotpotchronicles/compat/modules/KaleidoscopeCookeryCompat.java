// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.compat.modules;

import cn.blockforge.generated.orientshotpotchronicles.compat.HotPotCompat;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.SoupBase;
import cn.blockforge.orient.framework.game.CompatModule;
import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/** 森罗厨艺：炉灶和切配按公共资源接入；仅对确实存在的便携番茄汤增加倒汤来源。 */
public final class KaleidoscopeCookeryCompat implements CompatModule {
    @Override public List<String> modIds() { return cn.blockforge.orient.framework.pure.Java8.list("kaleidoscope_cookery"); }

    @Override public void register() {
        // 1.21.1 Fabric 仍有这份便携汤；另一端没有此物品时不以名字相近的整锅代替。
        Item tomatoSoup = HotPotCompat.itemOf("kaleidoscope_cookery", "tomato_beef_brisket_soup");
        if (tomatoSoup != null) SoupBase.registerSource(tomatoSoup, SoupBase.TOMATO, Items.BOWL);
    }
}
