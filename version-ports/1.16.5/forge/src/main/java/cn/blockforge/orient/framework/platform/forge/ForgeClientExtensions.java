// 作者：mryt233
package cn.blockforge.orient.framework.platform.forge;

import cn.blockforge.orient.framework.client.ClientItemRenderers;
import net.minecraft.world.item.Item;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Objects;

/** 旧 Forge 的动态物品绘制表由本版本的原版入口消费。 */
public final class ForgeClientExtensions {
    private static final Map<Item, ClientItemRenderers.Renderer> RENDERERS = new IdentityHashMap<>();
    private ForgeClientExtensions() {}
    public static void register(Item item, ClientItemRenderers.Renderer renderer) {
        RENDERERS.put(Objects.requireNonNull(item), Objects.requireNonNull(renderer));
    }
    public static ClientItemRenderers.Renderer renderer(Item item) { return RENDERERS.get(item); }
}
