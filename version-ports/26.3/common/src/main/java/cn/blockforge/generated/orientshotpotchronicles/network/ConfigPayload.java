package cn.blockforge.generated.orientshotpotchronicles.network;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPot;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** 服务端配置快照；注册和传输留在加载器侧。作者：mryt233 */
public record ConfigPayload(String json, List<RecipeHolder<?>> recipes) implements CustomPacketPayload {
    public static final Type<ConfigPayload> ID = new Type<>(HotPot.id("config"));
    /** 同步的配置 JSON 最长字符数（配置文件本身上限 64KB，这里留足余量）。 */
    public static final int MAX_JSON = 262144;
    private static final int MAX_RECIPES = 16384;
    private static final Set<net.minecraft.resources.Identifier> WARNED = ConcurrentHashMap.newKeySet();
    private static final StreamCodec<RegistryFriendlyByteBuf, List<RecipeHolder<?>>> LIST =
        RecipeHolder.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_RECIPES));
    private static final StreamCodec<RegistryFriendlyByteBuf, List<RecipeHolder<?>>> SAFE_LIST =
        StreamCodec.of((buf, rows) -> writeRecipes(buf, rows, RecipeHolder.STREAM_CODEC), LIST::decode);
    public static final StreamCodec<RegistryFriendlyByteBuf, ConfigPayload> CODEC = StreamCodec.composite(
        // 原版 STRING_UTF8 上限 32767 字符，配置文件允许保留未知键，写大了玩家进服会被踢；放宽到 256K（代码检查 W9，mryt233 2026-11-01）。
        // 长度前缀格式不变，只是上限，两端都是同一个模组版本。
        ByteBufCodecs.stringUtf8(MAX_JSON), ConfigPayload::json,
        SAFE_LIST,
        ConfigPayload::recipes, ConfigPayload::new);

    public ConfigPayload {
        recipes = List.copyOf(recipes);
    }

    static void resetWarnings() {
        WARNED.clear();
    }

    // mryt233 改：保留当前连接的注册表和发包上下文，不能用离线试编码替代实际发送。
    static void writeRecipes(RegistryFriendlyByteBuf buf, List<RecipeHolder<?>> rows,
                             StreamCodec<RegistryFriendlyByteBuf, RecipeHolder<?>> codec) {
        if (rows.size() > MAX_RECIPES) {
            throw new io.netty.handler.codec.EncoderException("Too many recipes: " + rows.size());
        }
        int prefix = buf.writerIndex();
        buf.writeVarInt(rows.size());
        int start = buf.writerIndex();
        int skipped = 0;
        boolean report = false;
        for (RecipeHolder<?> row : rows) {
            int mark = buf.writerIndex();
            try {
                codec.encode(buf, row);
            } catch (IllegalStateException failure) {
                // StreamCodec.unit 的实例不匹配。注册表、连接及缓冲区错误仍向上传递。
                String message = failure.getMessage();
                if (message == null || !message.startsWith("Can't encode '") || !message.contains("', expected '")) {
                    throw failure;
                }
                buf.writerIndex(mark);
                skipped++;
                var id = row.id().identifier();
                if (WARNED.size() < 128 && WARNED.add(id)) {
                    report = true;
                    var serializer = BuiltInRegistries.RECIPE_SERIALIZER.getKey(row.value().getSerializer());
                    var logger = HotPot.MOD_ID.equals(id.getNamespace()) ? HotPot.LOGGER.atError() : HotPot.LOGGER.atWarn();
                    logger.log("[hotpot] Skipped recipe {} (serializer {}): {}", id, serializer, message);
                }
            }
        }
        if (skipped == 0) return;
        if (report) HotPot.LOGGER.warn("[hotpot] Skipped {} of {} recipes in client snapshot", skipped, rows.size());
        int end = buf.writerIndex();
        buf.writerIndex(prefix);
        buf.writeVarInt(rows.size() - skipped);
        // 仅跨 VarInt 长度边界时前移，分块处理重叠区，避免复制整个大包。
        int gap = start - buf.writerIndex();
        if (gap > 0 && end > start) {
            byte[] chunk = new byte[Math.min(8192, end - start)];
            for (int pos = start; pos < end; ) {
                int n = Math.min(chunk.length, end - pos);
                buf.getBytes(pos, chunk, 0, n);
                buf.writeBytes(chunk, 0, n);
                pos += n;
            }
        }
        buf.writerIndex(end - gap);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return ID;
    }
}
