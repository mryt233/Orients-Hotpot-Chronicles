// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.mixin;

import cn.blockforge.generated.orientshotpotchronicles.client.BlockPartParticles;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStationBlock;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStationTopBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 在原版跳过不可见上半截之前处理自家分部挖掘效果，其他方块继续走原版。 */
@Mixin(ParticleEngine.class)
abstract class ParticleEnginePartMixin {
    // mryt233 改：代理上半截不另撒粒子，下半截的正常事件只用原版整块采样。
    @ModifyVariable(method = "destroy", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private BlockState hotpot$sauceStationDestroy(BlockState state) {
        final Object[] orient$subject1 = new Object[1];
if ((orient$subject1[0] = state.getBlock()) instanceof SauceStationBlock) return ((SauceStationBlock) orient$subject1[0]).destroyParticleState();
        if (state.getBlock() instanceof SauceStationTopBlock) return Blocks.AIR.defaultBlockState();
        return state;
    }

    @Inject(method = "crack", at = @At("HEAD"), cancellable = true)
    private void hotpot$partHit(BlockPos pos, Direction face, CallbackInfo callback) {
        if (BlockPartParticles.hit((ParticleEngine) (Object) this, pos, face)) callback.cancel();
    }
}
