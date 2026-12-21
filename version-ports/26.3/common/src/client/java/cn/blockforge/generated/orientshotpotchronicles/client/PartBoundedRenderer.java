// mryt233 改：0.4.2-beta 适配 26.3。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client;

import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;

/** 有限世界框；泛型擦除签名与 NeoForge 扩展一致，公共客户端不依赖加载器。 */
public interface PartBoundedRenderer<T extends BlockEntity>  {
    AABB getRenderBoundingBox(T entity);
}
