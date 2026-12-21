// mryt233 改：0.4.3-beta 适配 1.16.5。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.network;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.ChopsticksAim;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPot;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotBlockEntity;
import net.minecraft.core.BlockPos;
import cn.blockforge.orient.framework.compat.RegistryFriendlyByteBuf;
import cn.blockforge.orient.framework.compat.ByteBufCodecs;
import cn.blockforge.orient.framework.compat.StreamCodec;
import cn.blockforge.orient.framework.compat.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/** 客户端报送浮起的食材槽位；两平台共用数据与校验。作者：mryt233 */
public final class ChopsticksAimPayload implements CustomPacketPayload {
        private final net.minecraft.core.BlockPos pos;
        private final int slot;
        public ChopsticksAimPayload(net.minecraft.core.BlockPos pos, int slot) {
            this.pos = pos;
            this.slot = slot;
        }
        public net.minecraft.core.BlockPos pos() { return pos; }
        public int slot() { return slot; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            ChopsticksAimPayload value = (ChopsticksAimPayload) other;
            return true && java.util.Objects.equals(pos, value.pos) && java.util.Objects.equals(slot, value.slot);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(pos);
            hash = 31 * hash + java.util.Objects.hashCode(slot);
            return hash;
        }
        @Override public String toString() { return "ChopsticksAimPayload[" + "pos=" + pos + ", slot=" + slot + "]"; }

    public static final Type<ChopsticksAimPayload> ID = new Type<>(HotPot.id("chopsticks_aim"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ChopsticksAimPayload> CODEC = StreamCodec.composite(
        cn.blockforge.orient.framework.compat.BlockPosCodecs.STREAM_CODEC.cast(), ChopsticksAimPayload::pos,
        ByteBufCodecs.VAR_INT, ChopsticksAimPayload::slot, ChopsticksAimPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }

    public void handle(ServerPlayer player) {
        if (slot < 0 || slot >= HotPotBlockEntity.SLOTS || !KitchenAccess.allowed(player, pos)
            || !(player.level.getBlockEntity(pos) instanceof HotPotBlockEntity)) return;
        HotPotBlockEntity pot = (HotPotBlockEntity) player.level.getBlockEntity(pos);
        if (pot.isRemoved() || !pot.hasPot()) {
            return;
        }
        ChopsticksAim.remember(player, pos, slot);
    }
}
