package cn.blockforge.generated.orientshotpotchronicles.network;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPot;
import cn.blockforge.orient.framework.compat.RegistryFriendlyByteBuf;
import cn.blockforge.orient.framework.compat.ByteBufCodecs;
import cn.blockforge.orient.framework.compat.StreamCodec;
import cn.blockforge.orient.framework.compat.CustomPacketPayload;

/** 服务端配置快照；注册和传输留在加载器侧。作者：mryt233 */
public final class ConfigPayload implements CustomPacketPayload {
        private final java.lang.String json;
        public ConfigPayload(java.lang.String json) {
            this.json = json;
        }
        public java.lang.String json() { return json; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            ConfigPayload value = (ConfigPayload) other;
            return true && java.util.Objects.equals(json, value.json);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(json);
            return hash;
        }
        @Override public String toString() { return "ConfigPayload[" + "json=" + json + "]"; }

    public static final Type<ConfigPayload> ID = new Type<>(HotPot.id("config"));
    /** 同步的配置 JSON 最长字符数（配置文件本身上限 64KB，这里留足余量）。 */
    public static final int MAX_JSON = 262144;
    public static final StreamCodec<RegistryFriendlyByteBuf, ConfigPayload> CODEC = StreamCodec.composite(
        // 原版 STRING_UTF8 上限 32767 字符，配置文件允许保留未知键，写大了玩家进服会被踢；放宽到 256K（代码检查 W9，mryt233 2026-11-01）。
        // 长度前缀格式不变，只是上限，两端都是同一个模组版本。
        ByteBufCodecs.stringUtf8(MAX_JSON), ConfigPayload::json, ConfigPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}
