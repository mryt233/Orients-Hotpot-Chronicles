// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client;

import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;

/** 有限世界框，沿用 1.16.5 原生渲染基类。 */
public abstract class PartBoundedRenderer<T extends BlockEntity> extends BlockEntityRenderer<T> {
    protected PartBoundedRenderer(BlockEntityRenderDispatcher dispatcher) { super(dispatcher); }
    public abstract AABB getRenderBoundingBox(T entity);
}
