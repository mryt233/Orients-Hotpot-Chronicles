// mryt233 改：0.4.3-beta 适配 1.16.5。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;

final class MinigameAuthority {
    private MinigameAuthority() { }

    /** 位置权限和方块实体只允许在玩家、维度、距离和区块检查通过后查询。 */
    static <T> T accessible(boolean valid, boolean sameLevel, boolean reachable,
                            BooleanSupplier loaded, BooleanSupplier allowed, Supplier<T> lookup) {
        return valid && sameLevel && reachable && loaded.getAsBoolean() && allowed.getAsBoolean()
            ? lookup.get() : null;
    }

    static final class Rooms<I, S> {
        final Map<Integer, I> invites = new LinkedHashMap<>();
        final Map<Integer, S> sessions = new LinkedHashMap<>();
        final Map<UUID, Integer> invited = new HashMap<>(), playing = new HashMap<>();

        boolean reserve(UUID player, int id) {
            return !playing.containsKey(player) && invited.putIfAbsent(player, id) == null;
        }

        void clear() {
            invites.clear(); sessions.clear(); invited.clear(); playing.clear();
        }

        boolean enabled(boolean enabled, Consumer<UUID> notify) {
            if (!enabled && !(invites.isEmpty() && invited.isEmpty())) {
                Set<UUID> recipients = new HashSet<>(invited.keySet());
                recipients.removeAll(playing.keySet());
                invites.clear();
                invited.clear();
                recipients.forEach(notify);
            }
            return enabled;
        }
    }

    static final class Replies {
        private enum State { PENDING, ACCEPTED, DECLINED, EXPIRED }
        private final Map<UUID, State> states = new LinkedHashMap<>();
        private final int id;
        Replies(int id, UUID host) { this.id = id; states.put(host, State.ACCEPTED); }
        void offer(UUID uid) { states.putIfAbsent(uid, State.PENDING); }
        boolean reply(UUID uid, Integer currentRoom, boolean accept) {
            return currentRoom != null && currentRoom == id
                && states.replace(uid, State.PENDING, accept ? State.ACCEPTED : State.DECLINED);
        }
        void expire(UUID uid) { states.replace(uid, State.EXPIRED); }
        Set<UUID> members() { return states.keySet(); }
        boolean accepted(UUID uid) { return states.get(uid) == State.ACCEPTED; }
        boolean active(UUID uid) { return accepted(uid) || states.get(uid) == State.PENDING; }
        boolean pending(UUID uid) { return states.get(uid) == State.PENDING; }
        long acceptedCount() { return states.values().stream().filter(s -> s == State.ACCEPTED).count(); }
        boolean allAnswered() { return states.size() > 1 && !states.containsValue(State.PENDING); }
    }
}
