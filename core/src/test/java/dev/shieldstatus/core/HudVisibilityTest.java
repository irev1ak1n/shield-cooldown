package dev.shieldstatus.core;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class HudVisibilityTest {
    @Test
    void hiddenWhenNoShieldByDefault() {
        ShieldConfig c = new ShieldConfig();
        assertFalse(HudVisibility.showLocal(c, ShieldStatus.HIDDEN));
        c.hideWhenNoShield = false;
        assertTrue(HudVisibility.showLocal(c, ShieldStatus.HIDDEN));
        assertFalse(HudVisibility.showCrosshair(c, ShieldStatus.HIDDEN));
        assertFalse(HudVisibility.showPanel(c, ShieldStatus.HIDDEN));
    }

    @Test
    void hideWhenReadyOption() {
        ShieldConfig c = new ShieldConfig();
        assertTrue(HudVisibility.showLocal(c, ShieldStatus.READY));
        c.hideWhenReady = true;
        assertFalse(HudVisibility.showLocal(c, ShieldStatus.READY));
        assertTrue(HudVisibility.showLocal(c, ShieldStatus.BLOCKING));
        assertTrue(HudVisibility.showLocal(c, ShieldStatus.DISABLED));
    }

    @Test
    void durabilityStaysWhenReadyUnlessTurnedOff() {
        ShieldConfig c = new ShieldConfig();
        c.hideWhenReady = true;
        assertTrue(HudVisibility.showDurability(c, ShieldStatus.READY));
        c.durabilityWhenReady = false;
        assertFalse(HudVisibility.showDurability(c, ShieldStatus.READY));
        assertTrue(HudVisibility.showDurability(c, ShieldStatus.DISABLED));
        assertFalse(HudVisibility.showDurability(c, ShieldStatus.HIDDEN));
    }

    @Test
    void masterSwitchAndComponentToggles() {
        ShieldConfig c = new ShieldConfig();
        c.enabled = false;
        assertFalse(HudVisibility.showLocal(c, ShieldStatus.READY));
        assertFalse(HudVisibility.showOpponents(c));
        assertFalse(HudVisibility.showDurability(c, ShieldStatus.READY));
        c.enabled = true;
        c.crosshairIndicator = false;
        assertFalse(HudVisibility.showCrosshair(c, ShieldStatus.READY));
        c.opponentTracking = false;
        assertFalse(HudVisibility.showOpponents(c));
    }
}
