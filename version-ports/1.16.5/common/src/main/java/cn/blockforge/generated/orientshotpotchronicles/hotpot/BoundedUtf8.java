// mryt233 改：0.4.3-beta 适配 1.16.5。
// 作者：mryt233
// mryt233 改：旧版独立底本无此接口，仅限内容侧使用。
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/** 严格解码一条有字节上限的资源，不拥有输入流。 */
final class BoundedUtf8 {
    private BoundedUtf8() {}

    static final class Decoded {
        private final String text;
        private final int bytesRead;
        Decoded(String text, int bytesRead) { this.text = text; this.bytesRead = bytesRead; }
        String text() { return text; }
        int bytesRead() { return bytesRead; }
    }

    /**
     * 最多消耗有效预算加一字节（探测超限）。提前 EOF 合法，返回实际字节数给调用方扣减累计预算。
     * 不关闭输入流，失败也不关闭；路径、条数和总预算由调用方管理。
     */
    public static Decoded read(InputStream input, int maxEntryBytes, long remainingTotalBytes) throws IOException {
        Objects.requireNonNull(input, "input");
        if (maxEntryBytes < 0 || remainingTotalBytes < 0) {
            throw new IllegalArgumentException("negative UTF-8 byte budget");
        }
        int limit = (int) Math.min(maxEntryBytes, remainingTotalBytes);
        byte[] block = new byte[Math.min(8192, limit)];
        ByteArrayOutputStream data = new ByteArrayOutputStream(block.length);
        while (data.size() < limit) {
            int count = input.read(block, 0, Math.min(block.length, limit - data.size()));
            if (count < 0) return decode(data);
            if (count == 0) { // 保护异常流实现，保证每轮推进或结束。
                int next = input.read();
                if (next < 0) return decode(data);
                data.write(next);
            } else {
                data.write(block, 0, count);
            }
        }
        // 不计算 limit + 1；Integer.MAX_VALUE 也不会回绕。
        if (input.read() != -1) throw new IOException("UTF-8 byte budget exceeded: " + limit);
        return decode(data);
    }

    private static Decoded decode(ByteArrayOutputStream data) throws IOException {
        String text = StandardCharsets.UTF_8.newDecoder()
            .onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT)
            .decode(ByteBuffer.wrap(data.toByteArray())).toString();
        return new Decoded(text, data.size());
    }
}
