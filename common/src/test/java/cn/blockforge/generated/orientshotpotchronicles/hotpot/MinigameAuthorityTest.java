// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import cn.blockforge.generated.orientshotpotchronicles.network.MinigameActionPayload.Action;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MinigameAuthorityTest {
    @Test void invalidTargetsNeverReachBlockLookupOrFood() {
        for (int failed = 0; failed < 6; failed++) {
            final int stop = failed;
            var checks = new ArrayList<Integer>();
            AtomicInteger portions = new AtomicInteger(1);
            var pot = MinigameAuthority.accessible(stop != 0, stop != 1, stop != 2,
                () -> { checks.add(3); return stop != 3; },
                () -> { checks.add(4); return stop != 4; },
                () -> { checks.add(5); return stop == 5 ? null : portions; });
            if (pot != null) pot.decrementAndGet();
            assertEquals(1, portions.get());
            assertEquals(List.of(3, 4, 5).stream().filter(i -> i <= stop).toList(), checks);
        }
        assertEquals("pot", MinigameAuthority.accessible(true, true, true, () -> true, () -> true, () -> "pot"));
    }

    @Test void invitationHasOneOwnerAndOneReplyAndStaleRemovalCannotTouchNewRoom() {
        var rooms = new MinigameAuthority.Rooms<String, String>();
        UUID host = UUID.randomUUID(), guest = UUID.randomUUID(), stranger = UUID.randomUUID();
        var roster = new MinigameAuthority.Replies(17, host);
        assertTrue(rooms.reserve(guest, 17)); roster.offer(guest);
        assertFalse(rooms.reserve(guest, 18));
        assertFalse(roster.reply(stranger, 17, true));
        assertFalse(roster.reply(guest, 18, true));
        assertTrue(roster.reply(guest, rooms.invited.get(guest), true));
        assertFalse(roster.reply(guest, 17, false));
        assertTrue(roster.accepted(guest));
        roster.expire(guest);
        assertFalse(roster.accepted(guest));
        assertFalse(roster.reply(guest, 17, true));
        assertTrue(rooms.invited.remove(guest, 17));
        assertTrue(rooms.reserve(guest, 18));
        assertFalse(rooms.invited.remove(guest, 17));
        rooms.playing.put(host, 40);
        assertFalse(rooms.playing.remove(host, 39));
        assertEquals(40, rooms.playing.get(host));
    }

    @Test void declinedGuestCannotEnterByAnsweringAgain() {
        UUID host = UUID.randomUUID(), guest = UUID.randomUUID();
        var roster = new MinigameAuthority.Replies(1, host); roster.offer(guest);
        assertTrue(roster.reply(guest, 1, false)); assertFalse(roster.reply(guest, 1, true));
        assertFalse(roster.accepted(guest)); assertTrue(roster.allAnswered());
        assertEquals(1, roster.acceptedCount());
    }

    @Test void disablingBeforeSettlementClearsBothGamesAndNotifiesEachPlayerOnce() {
        var rooms = new MinigameAuthority.Rooms<Integer, Runnable>();
        var food = new AtomicInteger(2);
        rooms.sessions.put(1, food::decrementAndGet); rooms.sessions.put(2, food::decrementAndGet);
        rooms.invites.put(3, 3);
        UUID a = UUID.randomUUID(), b = UUID.randomUUID(), c = UUID.randomUUID();
        rooms.playing.put(a, 1); rooms.playing.put(b, 2); rooms.invited.put(c, 3);
        var notices = new ArrayList<UUID>();
        assertFalse(rooms.enabled(false, notices::add));
        assertFalse(rooms.enabled(false, notices::add));
        assertTrue(rooms.enabled(true, notices::add));
        rooms.sessions.values().forEach(Runnable::run);
        assertEquals(2, food.get()); assertEquals(3, notices.size());
        assertEquals(new HashSet<>(List.of(a, b, c)), new HashSet<>(notices));
        assertTrue(rooms.invites.isEmpty()); assertTrue(rooms.sessions.isEmpty());
        assertTrue(rooms.playing.isEmpty()); assertTrue(rooms.invited.isEmpty());
        assertTrue(rooms.reserve(a, 4));
    }

    @Test void unknownActionNeverDefaultsToCancel() {
        assertNull(Action.byOrdinal(-1)); assertNull(Action.byOrdinal(Action.values().length));
        assertSame(Action.CANCEL, Action.byOrdinal(Action.CANCEL.ordinal()));
    }
}
