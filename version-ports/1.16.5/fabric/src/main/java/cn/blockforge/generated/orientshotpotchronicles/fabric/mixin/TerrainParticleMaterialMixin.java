// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.fabric.mixin;

import cn.blockforge.generated.orientshotpotchronicles.client.BlockPartParticles;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 仅 Fabric：为源位置明确的桌架粒子补上实际材质，不覆盖其他方块或 Forge 的 ModelData。 */
@Mixin(TerrainParticle.class)
abstract class TerrainParticleMaterialMixin extends TextureSheetParticle {
    protected TerrainParticleMaterialMixin(ClientLevel level, double x, double y, double z) {
        super(level, x, y, z);
    }

    @org.spongepowered.asm.mixin.Shadow @org.spongepowered.asm.mixin.Final
    private BlockState blockState;

    @Inject(method = "init(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/client/particle/TerrainParticle;", at = @At("TAIL"))
    private void hotpot$materialSprite(BlockPos pos,
        org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<TerrainParticle> callback) {
        net.minecraft.client.renderer.texture.TextureAtlasSprite sprite = BlockPartParticles.materialSprite(level, pos, blockState);
        if (sprite != null) setSprite(sprite);
    }
}
