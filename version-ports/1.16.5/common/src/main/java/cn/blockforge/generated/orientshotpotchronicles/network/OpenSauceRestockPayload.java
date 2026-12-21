// mryt233 改：0.4.3-beta 适配 1.16.5。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.network;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPot;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStationBlockEntity;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.api.HotpotScreens;
import net.minecraft.core.BlockPos;
import cn.blockforge.orient.framework.compat.RegistryFriendlyByteBuf;
import cn.blockforge.orient.framework.compat.StreamCodec;
import cn.blockforge.orient.framework.compat.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/** 从总览请求打开蘸料补货菜单，两平台共用服务端校验。作者：mryt233 */
public final class OpenSauceRestockPayload implements CustomPacketPayload {
        private final net.minecraft.core.BlockPos pos;
        public OpenSauceRestockPayload(net.minecraft.core.BlockPos pos) {
            this.pos = pos;
        }
        public net.minecraft.core.BlockPos pos() { return pos; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            OpenSauceRestockPayload value = (OpenSauceRestockPayload) other;
            return true && java.util.Objects.equals(pos, value.pos);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(pos);
            return hash;
        }
        @Override public String toString() { return "OpenSauceRestockPayload[" + "pos=" + pos + "]"; }

    public static final Type<OpenSauceRestockPayload> ID = new Type<>(HotPot.id("open_sauce_restock"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenSauceRestockPayload> CODEC =
        cn.blockforge.orient.framework.compat.BlockPosCodecs.STREAM_CODEC.<RegistryFriendlyByteBuf>cast().map(OpenSauceRestockPayload::new, OpenSauceRestockPayload::pos);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }

    public void handle(ServerPlayer player) {
        SauceStationBlockEntity be = OpenSauceStoragePayload.stationAt(player, pos);
        if (be != null) HotpotScreens.openSauce(player, be);
    }
}
