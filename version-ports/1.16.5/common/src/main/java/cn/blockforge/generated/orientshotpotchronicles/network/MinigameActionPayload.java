// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.network;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPot;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotMinigames;
import cn.blockforge.orient.framework.compat.BlockPosCodecs;
import cn.blockforge.orient.framework.compat.ByteBufCodecs;
import cn.blockforge.orient.framework.compat.CustomPacketPayload;
import cn.blockforge.orient.framework.compat.RegistryFriendlyByteBuf;
import cn.blockforge.orient.framework.compat.StreamCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;

/** 客户端上行火锅小游戏动作包：开局、应战、敲击判定。作者：mryt233 */
public final class MinigameActionPayload implements CustomPacketPayload {
        private final int actionOrd;
        private final net.minecraft.core.BlockPos potPos;
        private final int intArg;
        private final java.lang.String strArg;
        public MinigameActionPayload(int actionOrd, net.minecraft.core.BlockPos potPos, int intArg, java.lang.String strArg) {
            this.actionOrd = actionOrd;
            this.potPos = potPos;
            this.intArg = intArg;
            this.strArg = strArg;
        }
        public int actionOrd() { return actionOrd; }
        public net.minecraft.core.BlockPos potPos() { return potPos; }
        public int intArg() { return intArg; }
        public java.lang.String strArg() { return strArg; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            MinigameActionPayload value = (MinigameActionPayload) other;
            return true && java.util.Objects.equals(actionOrd, value.actionOrd) && java.util.Objects.equals(potPos, value.potPos) && java.util.Objects.equals(intArg, value.intArg) && java.util.Objects.equals(strArg, value.strArg);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(actionOrd);
            hash = 31 * hash + java.util.Objects.hashCode(potPos);
            hash = 31 * hash + java.util.Objects.hashCode(intArg);
            hash = 31 * hash + java.util.Objects.hashCode(strArg);
            return hash;
        }
        @Override public String toString() { return "MinigameActionPayload[" + "actionOrd=" + actionOrd + ", potPos=" + potPos + ", intArg=" + intArg + ", strArg=" + strArg + "]"; }

    public static final Type<MinigameActionPayload> ID = new Type<>(HotPot.id("minigame_action"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MinigameActionPayload> CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, MinigameActionPayload::actionOrd,
        BlockPosCodecs.STREAM_CODEC.cast(), MinigameActionPayload::potPos,
        ByteBufCodecs.VAR_INT, MinigameActionPayload::intArg,
        ByteBufCodecs.stringUtf8(1024), MinigameActionPayload::strArg,
        MinigameActionPayload::new);

    public enum Action {
        START_SOLO,
        SEND_INVITE,
        ACCEPT_INVITE,
        DECLINE_INVITE,
        START_INVITE_NOW,
        CANCEL,
        RUSH_PRESS,
        RHYTHM_HIT,
        RHYTHM_MISS,
        FORFEIT;

        private static final Action[] BY_ID = values();

        public static Action byOrdinal(int ord) {
            return ord >= 0 && ord < BY_ID.length ? BY_ID[ord] : null;
        }
    }

    public static MinigameActionPayload of(Action action, BlockPos potPos, int intArg, String strArg) {
        return new MinigameActionPayload(
            action.ordinal(),
            potPos == null ? BlockPos.ZERO : potPos,
            intArg,
            strArg == null ? "" : strArg);
    }

    public void handle(ServerPlayer player) {
        HotPotMinigames.handleAction(player, Action.byOrdinal(actionOrd), potPos, intArg, strArg);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}
