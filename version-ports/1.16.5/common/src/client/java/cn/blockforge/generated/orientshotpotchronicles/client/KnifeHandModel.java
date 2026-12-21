// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPot;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotContent;
import net.minecraft.client.renderer.block.model.ItemTransforms.TransformType;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemStack;

/** 旧版模型谓词拿不到显示场景。仅以私有查询栈选取手持模型，实际渲染仍使用原物品栈。 */
public final class KnifeHandModel {
    private KnifeHandModel() {}
    private static ItemStack handKey;

    static void register() {
        handKey = new ItemStack(HotPotContent.KITCHEN_KNIFE);
        cn.blockforge.generated.orientshotpotchronicles.mixin.ItemPropertyInvoker.hotpot$register(HotPotContent.KITCHEN_KNIFE, HotPot.id("knife_in_hand"),
            (stack, level, entity) -> stack == handKey ? 1F : 0F);
    }

    public static BakedModel select(BakedModel base, ItemStack stack, TransformType context) {
        if (handKey == null || stack.getItem() != HotPotContent.KITCHEN_KNIFE) return base;
        if (context != TransformType.FIRST_PERSON_LEFT_HAND && context != TransformType.FIRST_PERSON_RIGHT_HAND
            && context != TransformType.THIRD_PERSON_LEFT_HAND && context != TransformType.THIRD_PERSON_RIGHT_HAND) return base;
        // 从当前烘焙结果解析，材质重载后不持有旧模型。不写组件、耐久或存档。
        BakedModel hand = base.getOverrides().resolve(base, handKey, null, null);
        return hand == null ? base : hand;
    }
}
