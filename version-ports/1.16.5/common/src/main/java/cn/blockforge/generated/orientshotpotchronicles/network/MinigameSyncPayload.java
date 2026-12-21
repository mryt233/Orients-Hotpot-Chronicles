// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.network;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPot;
import cn.blockforge.orient.framework.compat.ByteBufCodecs;
import cn.blockforge.orient.framework.compat.CustomPacketPayload;
import cn.blockforge.orient.framework.compat.RegistryFriendlyByteBuf;
import cn.blockforge.orient.framework.compat.StreamCodec;

import java.util.function.Consumer;

/** 服务端下发小游戏邀约、实时排名与结算结果；具体 HUD 与界面回调在客户端注入。作者：mryt233 */
public final class MinigameSyncPayload implements CustomPacketPayload {
        private final java.lang.String json;
        public MinigameSyncPayload(java.lang.String json) {
            this.json = json;
        }
        public java.lang.String json() { return json; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            MinigameSyncPayload value = (MinigameSyncPayload) other;
            return true && java.util.Objects.equals(json, value.json);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(json);
            return hash;
        }
        @Override public String toString() { return "MinigameSyncPayload[" + "json=" + json + "]"; }

    public static final Type<MinigameSyncPayload> ID = new Type<>(HotPot.id("minigame_sync"));
    public static final int MAX_JSON = 131072;
    public static final StreamCodec<RegistryFriendlyByteBuf, MinigameSyncPayload> CODEC = StreamCodec.composite(
        ByteBufCodecs.stringUtf8(MAX_JSON), MinigameSyncPayload::json, MinigameSyncPayload::new);

    public static Consumer<String> clientReceiver = payload -> { };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}
