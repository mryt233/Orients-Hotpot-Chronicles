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
import net.minecraft.world.Container;

/** 只允许打开当前维度、可交互距离内仍在原位的蘸料台；不为请求读取未加载区块。 */
public record OpenSauceStoragePayload(BlockPos pos) implements CustomPacketPayload {
    public static final Type<OpenSauceStoragePayload> ID = new Type<>(HotPot.id("open_sauce_storage"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenSauceStoragePayload> CODEC =
        cn.blockforge.orient.framework.compat.BlockPosCodecs.STREAM_CODEC.<RegistryFriendlyByteBuf>cast().map(OpenSauceStoragePayload::new, OpenSauceStoragePayload::pos);

    @Override
    public Type<? extends CustomPacketPayload> type() { return ID; }

    public void handle(ServerPlayer player) {
        var station = stationAt(player, pos);
        if (station != null) HotpotScreens.openSauceStorage(player, station);
    }

    static SauceStationBlockEntity stationAt(ServerPlayer player, BlockPos pos) {
        if (!KitchenAccess.allowed(player, pos)) return null;
        var level = player.serverLevel();
        var state = level.getBlockState(pos);
        if (state.getBlock() instanceof SauceStationBlock
            && level.getBlockEntity(pos) instanceof SauceStationBlockEntity station
            && !station.isRemoved() && station.getBlockState().is(state.getBlock())
            && Container.stillValidBlockEntity(station, player)) {
            return station;
        }
        return null;
    }
}
