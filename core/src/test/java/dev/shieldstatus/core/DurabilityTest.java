package dev.shieldstatus.core;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class DurabilityTest {
    @Test
    void remainingAndPercent() {
        assertEquals(336, Durability.remaining(0, 336));
        assertEquals(36, Durability.remaining(300, 336));
        assertEquals(100, Durability.percent(0, 336));
        assertEquals(11, Durability.percent(300, 336));
    }

    @Test
    void neverZeroPercentWhileUsable() {
        assertEquals(1, Durability.percent(335, 336));
        assertEquals(0, Durability.percent(336, 336));
    }

    @Test
    void invalidValuesAreSafe() {
        assertEquals(0, Durability.remaining(5, 0));
        assertEquals(0, Durability.percent(5, -1));
        assertEquals(336, Durability.remaining(-50, 336));
        assertEquals(0, Durability.remaining(9999, 336));
        assertFalse(Durability.isLow(0, 0, 20));
        assertEquals("", Durability.format(0, 0, false));
    }

    @Test
    void lowWarningThreshold() {
        assertFalse(Durability.isLow(200, 336, 20));
        assertTrue(Durability.isLow(270, 336, 20));
        assertTrue(Durability.isLow(335, 336, 20));
        assertFalse(Durability.isLow(260, 336, 20));
    }

    @Test
    void enchantedMaxDurabilityIsHonoured() {
        // max damage comes from the item, so a different max just scales the result
        assertEquals(50, Durability.percent(168, 336));
        assertEquals(50, Durability.percent(500, 1000));
        assertTrue(Durability.isLow(801, 1000, 20));
    }

    @Test
    void formatting() {
        assertEquals("36/336", Durability.format(300, 336, false));
        assertEquals("11%", Durability.format(300, 336, true));
    }
}
