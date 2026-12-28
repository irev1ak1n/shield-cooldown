package dev.shieldstatus.core;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class LocalShieldTrackerTest {
    private static ShieldSnapshot snap(boolean present, boolean blocking, float cd) {
        return new ShieldSnapshot(present, false, blocking, cd, 0, 336);
    }

    @Test
    void noShieldIsHidden() {
        LocalShieldTracker t = new LocalShieldTracker();
        t.update(ShieldSnapshot.NONE);
        assertEquals(ShieldStatus.HIDDEN, t.status());
        assertEquals(0, t.remainingCooldownTicks());
    }

    @Test
    void readyBlockingDisabledTransitions() {
        LocalShieldTracker t = new LocalShieldTracker();
        t.update(snap(true, false, 0));
        assertEquals(ShieldStatus.READY, t.status());
        t.update(snap(true, true, 0));
        assertEquals(ShieldStatus.BLOCKING, t.status());
        t.update(snap(true, false, 1f));
        assertEquals(ShieldStatus.DISABLED, t.status());
    }

    @Test
    void cooldownBeatsBlocking() {
        LocalShieldTracker t = new LocalShieldTracker();
        t.update(snap(true, true, 0.5f));
        assertEquals(ShieldStatus.DISABLED, t.status());
    }

    @Test
    void countdownMatchesVanillaHundredTicks() {
        LocalShieldTracker t = new LocalShieldTracker();
        int total = 100;
        int expiredAt = -1;
        for (int k = 0; k <= total; k++) {
            float p = (float) (total - k) / total;
            t.update(snap(true, false, p));
            if (k < total) {
                assertEquals(total - k, t.remainingCooldownTicks(), "tick " + k);
            } else {
                expiredAt = k;
                assertEquals(ShieldStatus.READY, t.status());
            }
        }
        assertEquals(total, expiredAt);
    }

    @Test
    void learnsLongerCooldownFromSlope() {
        LocalShieldTracker t = new LocalShieldTracker();
        int total = 160;
        for (int k = 0; k < 5; k++) {
            t.update(snap(true, false, (float) (total - k) / total));
        }
        assertEquals(total - 4, t.remainingCooldownTicks());
    }

    @Test
    void becameReadyFiresOnce() {
        LocalShieldTracker t = new LocalShieldTracker();
        t.update(snap(true, false, 0.02f));
        t.update(snap(true, false, 0f));
        assertTrue(t.consumeBecameReady());
        assertFalse(t.consumeBecameReady());
        t.update(snap(true, false, 0f));
        assertFalse(t.consumeBecameReady());
    }

    @Test
    void droppingShieldDuringCooldownDoesNotChime() {
        LocalShieldTracker t = new LocalShieldTracker();
        t.update(snap(true, false, 0.5f));
        t.update(snap(false, false, 0.5f));
        assertEquals(ShieldStatus.HIDDEN, t.status());
        assertFalse(t.consumeBecameReady());
    }

    @Test
    void invalidProgressIsTreatedSafely() {
        LocalShieldTracker t = new LocalShieldTracker();
        t.update(snap(true, false, Float.NaN));
        assertEquals(ShieldStatus.READY, t.status());
        t.update(snap(true, false, 7f));
        assertEquals(ShieldStatus.DISABLED, t.status());
        assertEquals(100, t.remainingCooldownTicks());
        t.update(snap(true, false, -3f));
        assertEquals(ShieldStatus.READY, t.status());
    }

    @Test
    void offhandShieldIsReported() {
        LocalShieldTracker t = new LocalShieldTracker();
        t.update(new ShieldSnapshot(true, true, false, 0, 10, 336));
        assertEquals(ShieldStatus.READY, t.status());
        assertTrue(t.snapshot().offhand());
    }

    @Test
    void resetClearsEverything() {
        LocalShieldTracker t = new LocalShieldTracker();
        t.update(snap(true, false, 0.5f));
        t.reset();
        assertEquals(ShieldStatus.HIDDEN, t.status());
        assertEquals(0, t.remainingCooldownTicks());
        assertEquals(ShieldSnapshot.NONE, t.snapshot());
    }
}
