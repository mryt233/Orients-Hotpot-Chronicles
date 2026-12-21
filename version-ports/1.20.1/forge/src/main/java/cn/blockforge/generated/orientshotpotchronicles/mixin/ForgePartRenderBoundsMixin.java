// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.mixin;

import cn.blockforge.generated.orientshotpotchronicles.client.PartBoundedRenderer;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.BenchBlockEntity;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotBlockEntity;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStationBlockEntity;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.StoneMillBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;

/** Forge 47 的剔除入口在方块实体，不在渲染器；把已计算的有限框交给它。 */
@Mixin({BenchBlockEntity.class, HotPotBlockEntity.class, SauceStationBlockEntity.class, StoneMillBlockEntity.class})
abstract class ForgePartRenderBoundsMixin {
    @SuppressWarnings("unchecked")
    public AABB getRenderBoundingBox() {
        BlockEntity entity = (BlockEntity)(Object)this;
        var renderer = Minecraft.getInstance().getBlockEntityRenderDispatcher().getRenderer(entity);
        if (renderer instanceof PartBoundedRenderer<?> bounded) {
            return ((PartBoundedRenderer<BlockEntity>)bounded).getRenderBoundingBox(entity);
        }
        return new AABB(entity.getBlockPos());
    }
}
