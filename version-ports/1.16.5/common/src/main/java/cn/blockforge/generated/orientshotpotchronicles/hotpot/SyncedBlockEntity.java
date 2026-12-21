// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** 1.16.5 由原版给实体设置世界坐标，存档字段仍由各具体实体写入。 */
public abstract class SyncedBlockEntity extends BlockEntity {
    protected SyncedBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type);
        setPosition(pos);
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return new ClientboundBlockEntityDataPacket(getBlockPos(), 0, getUpdateTag());
    }

    @Override public CompoundTag getUpdateTag() { return save(new CompoundTag()); }

    @Override public CompoundTag save(CompoundTag tag) {
        super.save(tag);
        saveAdditional(tag);
        return tag;
    }

    protected void saveAdditional(CompoundTag tag) {}
    protected CompoundTag saveWithoutMetadata() {
        CompoundTag result = new CompoundTag();
        saveAdditional(result);
        return result;
    }
}
