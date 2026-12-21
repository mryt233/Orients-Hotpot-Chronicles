// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.platform;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.FilefishFishing;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.ShrimpFishing;
import cn.blockforge.generated.orientshotpotchronicles.mixin.FishChildrenAccessor;
import cn.blockforge.generated.orientshotpotchronicles.mixin.FishItemAccessor;
import cn.blockforge.generated.orientshotpotchronicles.mixin.LootPoolAccessor;
import java.util.ArrayDeque;
import java.util.List;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;

/** 只读直接条目和组合的孩子，不执行条件或递归加载引用表。 */
public final class FishPoolAccess {
    private FishPoolAccess() { }

    public static ShrimpFishing.Plan inspect(List<LootPool> pools) {
        var plan = new ShrimpFishing.Plan();
        var queue = new ArrayDeque<LootPoolEntryContainer>();
        for (int i = 0; i < pools.size(); i++) {
            java.util.Collections.addAll(queue, ((LootPoolAccessor) pools.get(i)).hotpot$getEntries());
            if (!queue.isEmpty()) plan.nonEmpty(i);
            while (!queue.isEmpty()) {
                var entry = queue.removeFirst();
                if (entry instanceof FilefishFishing dynamic) plan.found(dynamic.kind());
                else if (entry instanceof FishItemAccessor fixed) plan.found(i, fixed.hotpot$fishItem());
                else if (entry instanceof FishChildrenAccessor group) java.util.Collections.addAll(queue, group.hotpot$fishChildren());
            }
        }
        return plan;
    }
}
