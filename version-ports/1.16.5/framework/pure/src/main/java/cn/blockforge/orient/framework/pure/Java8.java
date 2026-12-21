// 作者：mryt233
package cn.blockforge.orient.framework.pure;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** 以 Java 8 API 保留共有代码的空值、只读集合与迭代规则。 */
public final class Java8 {
    private Java8() {}

    public static <T> T evaluate(Supplier<T> operation) { return operation.get(); }

    @SafeVarargs public static <T> List<T> list(T... values) {
        return copyList(Arrays.asList(values));
    }
    public static <T> List<T> copyList(Collection<? extends T> values) {
        List<T> result = new ArrayList<>(values.size());
        for (T value : values) result.add(Objects.requireNonNull(value));
        return Collections.unmodifiableList(result);
    }
    public static <T> List<T> toList(Stream<T> values) {
        return Collections.unmodifiableList(values.collect(Collectors.toList()));
    }
    @SafeVarargs public static <T> Set<T> set(T... values) {
        Set<T> result = new LinkedHashSet<>();
        for (T value : values) {
            if (!result.add(Objects.requireNonNull(value))) throw new IllegalArgumentException("Duplicate value: " + value);
        }
        return Collections.unmodifiableSet(result);
    }
    public static <T> Set<T> copySet(Collection<? extends T> values) {
        Set<T> result = new LinkedHashSet<>();
        for (T value : values) result.add(Objects.requireNonNull(value));
        return Collections.unmodifiableSet(result);
    }
    public static <K,V> Map.Entry<K,V> entry(K key, V value) {
        return new AbstractMap.SimpleImmutableEntry<>(Objects.requireNonNull(key), Objects.requireNonNull(value));
    }
    public static <K,V> Map<K,V> copyMap(Map<? extends K, ? extends V> values) {
        Map<K,V> result = new LinkedHashMap<>();
        for (Map.Entry<? extends K, ? extends V> entry : values.entrySet()) insert(result, entry.getKey(), entry.getValue());
        return Collections.unmodifiableMap(result);
    }
    @SafeVarargs public static <K,V> Map<K,V> mapEntries(Map.Entry<? extends K, ? extends V>... values) {
        Map<K,V> result = new LinkedHashMap<>();
        for (Map.Entry<? extends K, ? extends V> entry : values) insert(result, entry.getKey(), entry.getValue());
        return Collections.unmodifiableMap(result);
    }
    private static <K,V> void insert(Map<K,V> map, K key, V value) {
        if (map.putIfAbsent(Objects.requireNonNull(key), Objects.requireNonNull(value)) != null) {
            throw new IllegalArgumentException("Duplicate key: " + key);
        }
    }
    public static <K,V> Map<K,V> map() { return Collections.emptyMap(); }
    public static <K,V> Map<K,V> map(K a, V av) { return mapEntries(entry(a, av)); }
    public static <K,V> Map<K,V> map(K a, V av, K b, V bv) { return mapEntries(entry(a, av), entry(b, bv)); }
    public static <K,V> Map<K,V> map(K a, V av, K b, V bv, K c, V cv) { return mapEntries(entry(a, av), entry(b, bv), entry(c, cv)); }
    public static <K,V> Map<K,V> map(K a, V av, K b, V bv, K c, V cv, K d, V dv) { return mapEntries(entry(a, av), entry(b, bv), entry(c, cv), entry(d, dv)); }
    public static <K,V> Map<K,V> map(K a, V av, K b, V bv, K c, V cv, K d, V dv, K e, V ev) { return mapEntries(entry(a, av), entry(b, bv), entry(c, cv), entry(d, dv), entry(e, ev)); }
    public static <K,V> Map<K,V> map(K a, V av, K b, V bv, K c, V cv, K d, V dv, K e, V ev, K f, V fv) { return mapEntries(entry(a, av), entry(b, bv), entry(c, cv), entry(d, dv), entry(e, ev), entry(f, fv)); }
    public static <K,V> Map<K,V> map(K a, V av, K b, V bv, K c, V cv, K d, V dv, K e, V ev, K f, V fv, K g, V gv) { return mapEntries(entry(a, av), entry(b, bv), entry(c, cv), entry(d, dv), entry(e, ev), entry(f, fv), entry(g, gv)); }
    public static <K,V> Map<K,V> map(K a, V av, K b, V bv, K c, V cv, K d, V dv, K e, V ev, K f, V fv, K g, V gv, K h, V hv) { return mapEntries(entry(a, av), entry(b, bv), entry(c, cv), entry(d, dv), entry(e, ev), entry(f, fv), entry(g, gv), entry(h, hv)); }
    public static <K,V> Map<K,V> map(K a, V av, K b, V bv, K c, V cv, K d, V dv, K e, V ev, K f, V fv, K g, V gv, K h, V hv, K i, V iv) { return mapEntries(entry(a, av), entry(b, bv), entry(c, cv), entry(d, dv), entry(e, ev), entry(f, fv), entry(g, gv), entry(h, hv), entry(i, iv)); }
    public static <K,V> Map<K,V> map(K a, V av, K b, V bv, K c, V cv, K d, V dv, K e, V ev, K f, V fv, K g, V gv, K h, V hv, K i, V iv, K j, V jv) { return mapEntries(entry(a, av), entry(b, bv), entry(c, cv), entry(d, dv), entry(e, ev), entry(f, fv), entry(g, gv), entry(h, hv), entry(i, iv), entry(j, jv)); }

    public static boolean isBlank(String value) { return value.codePoints().allMatch(Character::isWhitespace); }
    public static String strip(String value) {
        int first = 0, last = value.length();
        while (first < last && Character.isWhitespace(value.codePointAt(first))) first += Character.charCount(value.codePointAt(first));
        while (last > first && Character.isWhitespace(value.codePointBefore(last))) last -= Character.charCount(value.codePointBefore(last));
        return value.substring(first, last);
    }
    public static String repeat(String value, int count) {
        if (count < 0) throw new IllegalArgumentException("Negative repeat count: " + count);
        if (value.isEmpty() || count == 0) return "";
        StringBuilder result = new StringBuilder(Math.multiplyExact(value.length(), count));
        for (int i=0; i<count; i++) result.append(value);
        return result.toString();
    }
    public static String readString(Path path) throws IOException { return readString(path, StandardCharsets.UTF_8); }
    public static String readString(Path path, Charset charset) throws IOException {
        return charset.newDecoder().decode(java.nio.ByteBuffer.wrap(Files.readAllBytes(path))).toString();
    }
    public static Path writeString(Path path, CharSequence text, OpenOption... options) throws IOException {
        return writeString(path, text, StandardCharsets.UTF_8, options);
    }
    public static Path writeString(Path path, CharSequence text, Charset charset, OpenOption... options) throws IOException {
        java.nio.ByteBuffer buffer = charset.newEncoder().encode(java.nio.CharBuffer.wrap(text));
        byte[] bytes = new byte[buffer.remaining()]; buffer.get(bytes);
        return Files.write(path, bytes, options);
    }
    public static byte[] readAllBytes(InputStream stream) throws IOException {
        ByteArrayOutputStream result = new ByteArrayOutputStream();
        transferTo(stream, result);
        return result.toByteArray();
    }
    public static byte[] readNBytes(InputStream stream, int length) throws IOException {
        if (length < 0) throw new IllegalArgumentException("Negative byte count");
        ByteArrayOutputStream result = new ByteArrayOutputStream(Math.min(length, 8192));
        byte[] buffer = new byte[Math.min(length, 8192)];
        int remaining = length;
        while (remaining > 0) {
            int read = stream.read(buffer, 0, Math.min(remaining, buffer.length));
            if (read < 0) break;
            result.write(buffer, 0, read);
            remaining -= read;
        }
        return result.toByteArray();
    }
    public static int readNBytes(InputStream stream, byte[] array, int offset, int length) throws IOException {
        if (offset < 0 || length < 0 || offset > array.length - length) throw new IndexOutOfBoundsException();
        int position = 0;
        while (position < length) {
            int read = stream.read(array, offset + position, length - position);
            if (read < 0) break;
            position += read;
        }
        return position;
    }
    public static long transferTo(InputStream stream, OutputStream result) throws IOException {
        byte[] bytes = new byte[8192]; long written = 0L;
        for (int n; (n = stream.read(bytes)) >= 0;) { result.write(bytes, 0, n); written += n; }
        return written;
    }
    public static <T> T requireNonNullElse(T value, T fallback) { return value != null ? value : Objects.requireNonNull(fallback); }
    public static int checkIndex(int index, int size) {
        if (index<0 || index>=size) throw new IndexOutOfBoundsException("Index " + index + " out of bounds for length " + size);
        return index;
    }
}
