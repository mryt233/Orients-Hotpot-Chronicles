// 作者：mryt233
package cn.blockforge.orient.framework.client;

import net.minecraft.world.item.Item;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Objects;

/** 仅记录确实登记了自定义衣甲模型的物品。 */
public final class LegacyArmorRenderers {
    private static final Map<Item, ClientContent.ArmorModel> MODELS = new IdentityHashMap<>();
    private LegacyArmorRenderers() {}
    public static void register(ClientContent.ArmorModel factory, Item... items) {
        Objects.requireNonNull(factory);
        for (Item item : items) MODELS.put(Objects.requireNonNull(item), factory);
    }
    public static ClientContent.ArmorModel find(Item item) { return MODELS.get(item); }
}
