// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.SeatEntity;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.resources.ResourceLocation;

/** 座位实体只承载乘客，不提交模型。 */
final class SeatRenderer extends EntityRenderer<SeatEntity> {
    SeatRenderer(EntityRenderDispatcher dispatcher) { super(dispatcher); }
    @Override public ResourceLocation getTextureLocation(SeatEntity seat) {
        return new ResourceLocation("minecraft", "textures/misc/white.png");
    }
}
