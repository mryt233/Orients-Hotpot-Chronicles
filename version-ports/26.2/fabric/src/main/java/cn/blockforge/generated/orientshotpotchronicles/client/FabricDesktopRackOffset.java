// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.PrepRackBlock;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.TableDecor;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelModifier;
import net.fabricmc.fabric.api.client.model.loading.v1.wrapper.WrapperBlockStateModel;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.client.renderer.v1.model.FabricBlockStateModel;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

/** Fabric 的区块几何由模型发射四边形，可能不经过原版 tesselateBlock；仅调整桌面架。 */
final class FabricDesktopRackOffset extends WrapperBlockStateModel {
    private FabricDesktopRackOffset(BlockStateModel wrapped) {
        super(wrapped);
    }

    static void install() {
        ModelLoadingPlugin.register(ctx -> ctx.modifyBlockModelAfterBake().register(ModelModifier.WRAP_PHASE, (model, context) -> {
            if (model != null && context.state().getBlock() instanceof PrepRackBlock rack
                && rack.kind() == PrepRackBlock.Kind.DESKTOP && rack.hasDynamicShape()) {
                return new FabricDesktopRackOffset(model);
            }
            return model;
        }));
    }

    @Override
    public void emitQuads(QuadEmitter emitter, BlockAndTintGetter level, BlockPos pos, BlockState state,
                          RandomSource random, Predicate<Direction> cullTest) {
        float lift = (float) TableDecor.liftOf(level, pos, state);
        if (lift == 0) {
            super.emitQuads(emitter, level, pos, state, random, cullTest);
            return;
        }
        emitter.pushTransform(quad -> {
            for (int i = 0; i < 4; i++) quad.pos(i, quad.x(i), quad.y(i) + lift, quad.z(i));
            return true;
        });
        try {
            // 保留原模型的材质更换和光照，也不改变物品模型或其方块实体帧提取。
            super.emitQuads(emitter, level, pos, state, random, cullTest);
        } finally {
            emitter.popTransform();
        }
    }

    @Override
    public Object createGeometryKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
        Object key = super.createGeometryKey(level, pos, state, random);
        return key == null ? null : new RaisedGeometry(key, (float) TableDecor.liftOf(level, pos, state));
    }

    @Override
    public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random) {
        return ((FabricBlockStateModel) wrapped).materialFlags(level, pos, state, random);
    }

    private record RaisedGeometry(Object base, float lift) { }
}
