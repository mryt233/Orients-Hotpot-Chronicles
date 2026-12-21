package cn.blockforge.orient.framework.game;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * 通用钩子容器：优先级排序（大者先，同级按登记顺序）、可注销、单钩子异常隔离。
 * 作者：mryt233
 *
 * <p>mryt233 改（2026-11-01，前置检查 W1）：以前每次 {@link #all()} 都复制再排序，
 * 「能不能下锅」这类高频判断一直在重复排序。现在增删时排好一份不可变快照，读的时候直接用。</p>
 */
public final class Hooks<T> {
    public interface Registration {
        void unregister();
    }

    private static final class Entry<T> {
        private final int priority;
        private final long sequence;
        private final T listener;
        private Entry(int priority, long sequence, T listener) {
            this.priority = priority;
            this.sequence = sequence;
            this.listener = listener;
        }
        public int priority() { return priority; }
        public long sequence() { return sequence; }
        public T listener() { return listener; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            Entry value = (Entry) other;
            return true && java.util.Objects.equals(priority, value.priority) && java.util.Objects.equals(sequence, value.sequence) && java.util.Objects.equals(listener, value.listener);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(priority);
            hash = 31 * hash + java.util.Objects.hashCode(sequence);
            hash = 31 * hash + java.util.Objects.hashCode(listener);
            return hash;
        }
        @Override public String toString() { return "Entry[" + "priority=" + priority + ", sequence=" + sequence + ", listener=" + listener + "]"; }

    }

    private static final Comparator<Entry<?>> ORDER =
        Comparator.<Entry<?>>comparingInt(Entry::priority).reversed().thenComparingLong(Entry::sequence);

    private final List<Entry<T>> entries = new ArrayList<>();
    private long sequence;
    private volatile List<T> sorted = cn.blockforge.orient.framework.pure.Java8.list();

    public Registration add(T listener) {
        return add(0, listener);
    }

    public synchronized Registration add(int priority, T listener) {
        Entry<T> entry = new Entry<>(priority, sequence++, listener);
        entries.add(entry);
        rebuild();
        return () -> {
            synchronized (this) {
                if (entries.remove(entry)) {
                    rebuild();
                }
            }
        };
    }

    public synchronized boolean remove(T listener) {
        boolean removed = entries.removeIf(entry -> entry.listener() == listener);
        if (removed) {
            rebuild();
        }
        return removed;
    }

    private void rebuild() {
        List<Entry<T>> copy = new ArrayList<>(entries);
        copy.sort(ORDER);
        List<T> result = new ArrayList<>(copy.size());
        for (Entry<T> entry : copy) {
            result.add(entry.listener());
        }
        sorted = cn.blockforge.orient.framework.pure.Java8.copyList(result);
    }

    /** 按优先级从高到低的不可变快照（不复制、不排序，可在热路径上直接遍历）。 */
    public List<T> all() {
        return sorted;
    }

    public int size() {
        return sorted.size();
    }

    public boolean isEmpty() {
        return sorted.isEmpty();
    }

    /** 依次调用；单钩子抛错只记录并继续（异常隔离）。 */
    public void forEach(Consumer<T> action, BiConsumer<T, Throwable> onError) {
        for (T listener : sorted) {
            try {
                action.accept(listener);
            } catch (Throwable error) {
                onError.accept(listener, error);
            }
        }
    }
}
