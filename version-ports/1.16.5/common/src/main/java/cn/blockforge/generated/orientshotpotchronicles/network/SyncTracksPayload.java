// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.network;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPot;
import cn.blockforge.orient.framework.compat.ByteBufCodecs;
import cn.blockforge.orient.framework.compat.CustomPacketPayload;
import cn.blockforge.orient.framework.compat.RegistryFriendlyByteBuf;
import cn.blockforge.orient.framework.compat.StreamCodec;

/** 服务端下发 hotpot_tracks 音游谱面列表快照。作者：mryt233 */
public final class SyncTracksPayload implements CustomPacketPayload {
        private final java.lang.String json;
        public SyncTracksPayload(java.lang.String json) {
            this.json = json;
        }
        public java.lang.String json() { return json; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            SyncTracksPayload value = (SyncTracksPayload) other;
            return true && java.util.Objects.equals(json, value.json);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(json);
            return hash;
        }
        @Override public String toString() { return "SyncTracksPayload[" + "json=" + json + "]"; }

    public static final Type<SyncTracksPayload> ID = new Type<>(HotPot.id("sync_tracks"));
    public static final int MAX_JSON = 524288;
    public static final StreamCodec<RegistryFriendlyByteBuf, SyncTracksPayload> CODEC = StreamCodec.composite(
        ByteBufCodecs.stringUtf8(MAX_JSON), SyncTracksPayload::json, SyncTracksPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}
