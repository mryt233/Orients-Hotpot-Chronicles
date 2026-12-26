// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.network;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPot;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.crafting.RecipeHolder;

/**
 * 双方都支持时发送。配置字符串、条数(int)、逐条的长度(int)与原版 RecipeHolder。
 * 单条内容失败不影响下一条。外层长度和条数异常不能用猜测的边界继续读。
 */
public record FramedConfigPayload(ConfigPayload snapshot) implements CustomPacketPayload {
    public static final Type<FramedConfigPayload> ID = new Type<>(HotPot.id("config_v2"));
    public static final StreamCodec<RegistryFriendlyByteBuf, FramedConfigPayload> CODEC = StreamCodec.of(
        (buf, packet) -> {
            ByteBufCodecs.stringUtf8(ConfigPayload.MAX_JSON).encode(buf, packet.snapshot.json());
            writeRows(buf, packet.snapshot.recipes(), RecipeHolder.STREAM_CODEC);
        },
        buf -> new FramedConfigPayload(new ConfigPayload(
            ByteBufCodecs.stringUtf8(ConfigPayload.MAX_JSON).decode(buf),
            readRows(buf, RecipeHolder.STREAM_CODEC))));

    @Override public Type<FramedConfigPayload> type() { return ID; }

    static void writeRows(RegistryFriendlyByteBuf buf, List<RecipeHolder<?>> rows,
                          StreamCodec<RegistryFriendlyByteBuf, RecipeHolder<?>> codec) {
        if (rows.size() > ConfigPayload.MAX_RECIPES) throw new EncoderException("Too many recipes: " + rows.size());
        int countOffset = buf.writerIndex();
        buf.writeInt(0);
        int skipped = 0;
        for (RecipeHolder<?> row : rows) {
            int lengthOffset = buf.writerIndex();
            buf.writeInt(0);
            int start = buf.writerIndex();
            try {
                codec.encode(buf, row);
            } catch (RuntimeException bad) {
                // 仅回滚序列化器写入的这一条，缓冲区自身的容量或生命周期错误照常上抛。
                if (bad instanceof IndexOutOfBoundsException || bad instanceof io.netty.util.IllegalReferenceCountException) throw bad;
                buf.writerIndex(lengthOffset);
                if (++skipped <= 3) HotPot.LOGGER.warn("[hotpot] config_v2 omitted recipe {} on write ({})",
                    row.id().identifier(), bad.getClass().getSimpleName());
                continue;
            }
            int length = buf.writerIndex() - start;
            if (length <= 0) throw new EncoderException("Invalid recipe length: " + length);
            buf.setInt(lengthOffset, length);
        }
        buf.setInt(countOffset, rows.size() - skipped);
        if (skipped > 0) HotPot.LOGGER.warn("[hotpot] config_v2 omitted {} of {} server snapshot entries", skipped, rows.size());
    }

    static List<RecipeHolder<?>> readRows(RegistryFriendlyByteBuf buf,
                                          StreamCodec<RegistryFriendlyByteBuf, RecipeHolder<?>> codec) {
        int count = buf.readInt();
        if (count < 0 || count > ConfigPayload.MAX_RECIPES) throw new DecoderException("Invalid recipe count: " + count);
        var rows = new ArrayList<RecipeHolder<?>>(count);
        int skipped = 0;
        for (int i = 0; i < count; i++) {
            int length = buf.readInt();
            if (length <= 0 || length > buf.readableBytes()) {
                throw new DecoderException("Invalid config_v2 recipe length at " + i + ": " + length);
            }
            int start = buf.readerIndex();
            int end = start + length;
            int savedWriter = buf.writerIndex();
            // 用当前连接的缓冲区，保留注册表及 NeoForge ConnectionType。
            buf.writerIndex(end);
            try {
                var row = codec.decode(buf);
                if (row == null || row.value() == null) throw new DecoderException("Missing recipe");
                if (buf.readerIndex() != end) throw new DecoderException("Unconsumed recipe bytes");
                rows.add(row);
            } catch (RuntimeException bad) {
                if (bad instanceof io.netty.util.IllegalReferenceCountException) throw bad;
                if (++skipped <= 3) {
                    String id = "<unknown>";
                    try {
                        buf.readerIndex(start);
                        id = buf.readIdentifier().toString();
                    } catch (RuntimeException malformedId) {
                        // ID 本身损坏时按序号记日志，下一条仍有明确边界。
                    }
                    HotPot.LOGGER.warn("[hotpot] config_v2 skipped client recipe {} ({}/{}, {})",
                        id, i + 1, count, bad.getClass().getSimpleName());
                }
            } finally {
                buf.setIndex(end, savedWriter);
            }
        }
        if (skipped > 0) HotPot.LOGGER.warn("[hotpot] config_v2 skipped {} of {} client snapshot entries", skipped, count);
        return rows;
    }
}
