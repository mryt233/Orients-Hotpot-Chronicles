// 作者：mryt233
package cn.blockforge.orient.framework.platform.fabric;

import cn.blockforge.orient.framework.loader.Framework;
import net.fabricmc.fabric.api.loot.v1.event.LootTableLoadingCallback;

/** 框架自己的战利品消费端，不依赖任何内容模组。 */
final class FabricLootEvents {
    static void install() {
        LootTableLoadingCallback.EVENT.register((resourceManager, lootManager, key, builder, source) -> {
            boolean builtin = "minecraft".equals(key.getNamespace());
            for (cn.blockforge.orient.framework.loader.LootEventBridge.Modification modification : Framework.lootEvents().all()) {
                modification.apply(key, builder, builtin);
            }
        });
        Framework.lootEvents().markPlatformManaged();
    }

    private FabricLootEvents() { }
}
