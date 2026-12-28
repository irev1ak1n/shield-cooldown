package dev.shieldstatus.core;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

class OpponentTrackerTest {
    @Test
    void timerStartsAfterHitAndDisable() {
        OpponentTracker t = new OpponentTracker();
        t.recordHit(5, 100);
        assertTrue(t.onShieldDisabled(5, "Bob", 101, 100));
        assertEquals(100, t.get(5, 101).remainingTicks(101));
        assertEquals(50, t.get(5, 151).remainingTicks(151));
        assertNull(t.get(5, 201));
    }

    @Test
    void disableWithoutOurHitIsIgnored() {
        OpponentTracker t = new OpponentTracker();
        assertFalse(t.onShieldDisabled(5, "Bob", 101, 100));
        assertEquals(0, t.size());
    }

    @Test
    void staleHitIsIgnored() {
        OpponentTracker t = new OpponentTracker();
        t.recordHit(5, 100);
        assertFalse(t.onShieldDisabled(5, "Bob", 100 + OpponentTracker.HIT_WINDOW_TICKS + 1, 100));
    }

    @Test
    void hitOnOtherEntityDoesNotStartTimer() {
        OpponentTracker t = new OpponentTracker();
        t.recordHit(6, 100);
        assertFalse(t.onShieldDisabled(5, "Bob", 101, 100));
    }

    @Test
    void duplicateEventDoesNotRestartTimer() {
        OpponentTracker t = new OpponentTracker();
        t.recordHit(5, 100);
        assertTrue(t.onShieldDisabled(5, "Bob", 101, 100));
        t.recordHit(5, 102);
        assertFalse(t.onShieldDisabled(5, "Bob", 102, 100));
        assertEquals(201, t.get(5, 102).endTick());
    }

    @Test
    void canRestartAfterExpiry() {
        OpponentTracker t = new OpponentTracker();
        t.recordHit(5, 100);
        t.onShieldDisabled(5, "Bob", 101, 100);
        t.recordHit(5, 300);
        assertTrue(t.onShieldDisabled(5, "Bob", 301, 100));
        assertEquals(401, t.get(5, 301).endTick());
    }

    @Test
    void multipleOpponentsAreIndependentAndSorted() {
        OpponentTracker t = new OpponentTracker();
        t.recordHit(1, 10);
        t.onShieldDisabled(1, "A", 10, 100);
        t.recordHit(2, 40);
        t.onShieldDisabled(2, "B", 40, 100);
        List<OpponentTracker.Entry> list = t.active(50, 5);
        assertEquals(2, list.size());
        assertEquals("A", list.get(0).name());
        assertEquals(60, list.get(0).remainingTicks(50));
        assertEquals(90, list.get(1).remainingTicks(50));
        assertEquals(1, t.active(50, 1).size());
    }

    @Test
    void pruneRemovesExpired() {
        OpponentTracker t = new OpponentTracker();
        t.recordHit(1, 0);
        t.onShieldDisabled(1, "A", 0, 20);
        t.prune(10);
        assertEquals(1, t.size());
        t.prune(20);
        assertEquals(0, t.size());
    }

    @Test
    void retainAliveDropsGoneEntities() {
        OpponentTracker t = new OpponentTracker();
        t.recordHit(1, 0);
        t.onShieldDisabled(1, "A", 0, 100);
        t.recordHit(2, 0);
        t.onShieldDisabled(2, "B", 0, 100);
        t.retainAlive(id -> id == 2);
        assertNull(t.get(1, 1));
        assertNotNull(t.get(2, 1));
    }

    @Test
    void sizeIsBounded() {
        OpponentTracker t = new OpponentTracker();
        for (int i = 0; i < 100; i++) {
            t.recordHit(i, 0);
            t.onShieldDisabled(i, "p" + i, 0, 1000);
        }
        assertEquals(OpponentTracker.MAX_ENTRIES, t.size());
    }

    @Test
    void zeroDurationIgnoredAndClearWorks() {
        OpponentTracker t = new OpponentTracker();
        t.recordHit(1, 0);
        assertFalse(t.onShieldDisabled(1, "A", 0, 0));
        t.recordHit(1, 0);
        t.onShieldDisabled(1, "A", 0, 10);
        t.clear();
        assertEquals(0, t.size());
    }
}
