// mryt233 改：0.4.3-beta 适配 1.16.5。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.network;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPot;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStationBlock;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStationBlockEntity;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.api.HotpotScreens;
import net.minecraft.core.BlockPos;
import cn.blockforge.orient.framework.compat.RegistryFriendlyByteBuf;
import cn.blockforge.orient.framework.compat.StreamCodec;
import cn.blockforge.orient.framework.compat.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStorageMenu;

/** 只允许打开当前维度、可交互距离内仍在原位的蘸料台；不为请求读取未加载区块。 */
public final class OpenSauceStoragePayload implements CustomPacketPayload {
        private final net.minecraft.core.BlockPos pos;
        public OpenSauceStoragePayload(net.minecraft.core.BlockPos pos) {
            this.pos = pos;
        }
        public net.minecraft.core.BlockPos pos() { return pos; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            OpenSauceStoragePayload value = (OpenSauceStoragePayload) other;
            return true && java.util.Objects.equals(pos, value.pos);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(pos);
            return hash;
        }
        @Override public String toString() { return "OpenSauceStoragePayload[" + "pos=" + pos + "]"; }

    public static final Type<OpenSauceStoragePayload> ID = new Type<>(HotPot.id("open_sauce_storage"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenSauceStoragePayload> CODEC =
        cn.blockforge.orient.framework.compat.BlockPosCodecs.STREAM_CODEC.<RegistryFriendlyByteBuf>cast().map(OpenSauceStoragePayload::new, OpenSauceStoragePayload::pos);

    @Override
    public Type<? extends CustomPacketPayload> type() { return ID; }

    public void handle(ServerPlayer player) {
        SauceStationBlockEntity station = stationAt(player, pos);
        if (station != null) HotpotScreens.openSauceStorage(player, station);
    }

    static SauceStationBlockEntity stationAt(ServerPlayer player, BlockPos pos) {
        if (!KitchenAccess.allowed(player, pos)) return null;
        net.minecraft.server.level.ServerLevel level = player.getLevel();
        if (!(level.getBlockState(pos).getBlock() instanceof SauceStationBlock)
            || !(level.getBlockEntity(pos) instanceof SauceStationBlockEntity)) return null;
        SauceStationBlockEntity station = (SauceStationBlockEntity) level.getBlockEntity(pos);
        return SauceStorageMenu.validStation(station, player) ? station : null;
    }
}
