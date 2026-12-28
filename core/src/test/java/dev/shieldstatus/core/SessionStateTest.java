package dev.shieldstatus.core;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class SessionStateTest {
    private static void populate(SessionState s) {
        s.local.update(new ShieldSnapshot(true, false, false, 0.5f, 0, 336));
        s.opponents.recordHit(1, 0);
        s.opponents.onShieldDisabled(1, "A", 0, 100);
    }

    @Test
    void worldChangeClearsState() {
        SessionState s = new SessionState();
        Object w1 = new Object();
        Object w2 = new Object();
        assertFalse(s.observeWorld(w1));
        populate(s);
        assertFalse(s.observeWorld(w1));
        assertEquals(1, s.opponents.size());
        assertTrue(s.observeWorld(w2));
        assertEquals(0, s.opponents.size());
        assertEquals(ShieldStatus.HIDDEN, s.local.status());
    }

    @Test
    void disconnectClearsState() {
        SessionState s = new SessionState();
        s.observeWorld(new Object());
        populate(s);
        assertTrue(s.observeWorld(null));
        assertEquals(0, s.opponents.size());
        assertEquals(ShieldStatus.HIDDEN, s.local.status());
        assertFalse(s.observeWorld(null));
    }

    @Test
    void respawnStyleReset() {
        SessionState s = new SessionState();
        populate(s);
        s.reset();
        assertEquals(0, s.local.remainingCooldownTicks());
        assertEquals(0, s.opponents.size());
    }
}
