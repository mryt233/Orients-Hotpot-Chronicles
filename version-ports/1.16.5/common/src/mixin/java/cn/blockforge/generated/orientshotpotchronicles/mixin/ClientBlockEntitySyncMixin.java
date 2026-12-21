// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.mixin;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.SyncedBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 1.16.5 原版只读取固定的内建实体编号。本模组复用编号 0，仅同步本模组实体。 */
@Mixin(ClientPacketListener.class)
public abstract class ClientBlockEntitySyncMixin {
    @Inject(method = "handleBlockEntityData", at = @At("TAIL"))
    private void hotpot$applyOwnUpdate(ClientboundBlockEntityDataPacket packet, CallbackInfo ci) {
        // 走到尾部已由原版调到主线程；不读取未跟踪的区块，也不覆盖别的实体数据。
        if (packet.getType() != 0 || packet.getTag() == null) return;
        ClientLevel level = Minecraft.getInstance().level;
        BlockPos pos = packet.getPos();
        if (level == null || !level.hasChunkAt(pos)) return;
        BlockEntity entity = level.getBlockEntity(pos);
        if (!(entity instanceof SyncedBlockEntity) || entity.isRemoved()) return;
        CompoundTag tag = packet.getTag();
        ResourceLocation type = Registry.BLOCK_ENTITY_TYPE.getKey(entity.getType());
        if (type == null || !type.toString().equals(tag.getString("id"))
                || pos.getX() != tag.getInt("x") || pos.getY() != tag.getInt("y") || pos.getZ() != tag.getInt("z")) return;
        entity.load(level.getBlockState(pos), tag);
    }
}
