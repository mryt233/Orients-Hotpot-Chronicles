// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.network;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPot;
import cn.blockforge.orient.framework.compat.BlockPosCodecs;
import cn.blockforge.orient.framework.compat.ByteBufCodecs;
import cn.blockforge.orient.framework.compat.CustomPacketPayload;
import cn.blockforge.orient.framework.compat.RegistryFriendlyByteBuf;
import cn.blockforge.orient.framework.compat.StreamCodec;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;

/** 破坏前的灶台状态快照；只负责客户端表现，不携带扣物或修改世界的指令（1.20.1 适配）。 */
public final class PotBreakEffectPayload implements CustomPacketPayload {
        private final net.minecraft.core.BlockPos pos;
        private final int stoveStateId;
        public net.minecraft.core.BlockPos pos() { return pos; }
        public int stoveStateId() { return stoveStateId; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            PotBreakEffectPayload value = (PotBreakEffectPayload) other;
            return true && java.util.Objects.equals(pos, value.pos) && java.util.Objects.equals(stoveStateId, value.stoveStateId);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(pos);
            hash = 31 * hash + java.util.Objects.hashCode(stoveStateId);
            return hash;
        }
        @Override public String toString() { return "PotBreakEffectPayload[" + "pos=" + pos + ", stoveStateId=" + stoveStateId + "]"; }

    public static final Type<PotBreakEffectPayload> ID = new Type<>(HotPot.id("pot_break_effect"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PotBreakEffectPayload> CODEC = StreamCodec.composite(
        BlockPosCodecs.STREAM_CODEC.cast(), PotBreakEffectPayload::pos,
        ByteBufCodecs.VAR_INT, PotBreakEffectPayload::stoveStateId, PotBreakEffectPayload::new);
    public static Consumer<PotBreakEffectPayload> clientReceiver = payload -> { };

    public PotBreakEffectPayload (net.minecraft.core.BlockPos pos, int stoveStateId) {
        pos = pos.immutable();
    
            this.pos = pos;
            this.stoveStateId = stoveStateId;
        }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}
