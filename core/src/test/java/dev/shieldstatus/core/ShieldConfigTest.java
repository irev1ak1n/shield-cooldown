package dev.shieldstatus.core;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import org.junit.jupiter.api.Test;

class ShieldConfigTest {
    private static ShieldConfig roundTrip(ShieldConfig c) throws IOException {
        StringWriter w = new StringWriter();
        c.save(w);
        return ShieldConfig.load(new StringReader(w.toString()));
    }

    @Test
    void defaultsAreValid() {
        ShieldConfig c = new ShieldConfig();
        ShieldConfig copy = new ShieldConfig();
        copy.validate();
        assertEquals(c.scalePercent, copy.scalePercent);
        assertEquals(c.opacityPercent, copy.opacityPercent);
        assertTrue(c.enabled);
    }

    @Test
    void persistenceRoundTrip() throws IOException {
        ShieldConfig c = new ShieldConfig();
        c.style = ShieldConfig.STYLE_BAR;
        c.offsetX = -40;
        c.offsetY = 75;
        c.scalePercent = 150;
        c.opacityPercent = 55;
        c.readyColor = 0x112233;
        c.hideWhenReady = true;
        c.durabilityPercent = true;
        c.lowDurabilityPercent = 35;
        c.opponentSeconds = 7;
        c.soundNotification = true;
        ShieldConfig r = roundTrip(c);
        assertEquals(ShieldConfig.STYLE_BAR, r.style);
        assertEquals(-40, r.offsetX);
        assertEquals(75, r.offsetY);
        assertEquals(150, r.scalePercent);
        assertEquals(55, r.opacityPercent);
        assertEquals(0x112233, r.readyColor);
        assertTrue(r.hideWhenReady);
        assertTrue(r.durabilityPercent);
        assertEquals(35, r.lowDurabilityPercent);
        assertEquals(7, r.opponentSeconds);
        assertTrue(r.soundNotification);
    }

    @Test
    void outOfRangeValuesAreClamped() {
        ShieldConfig c = new ShieldConfig();
        c.style = 99;
        c.scalePercent = 5000;
        c.opacityPercent = -4;
        c.lowDurabilityPercent = 0;
        c.opponentSeconds = 1000;
        c.offsetX = Integer.MIN_VALUE;
        c.soundVolumePercent = 500;
        c.readyColor = 0xFFAABBCC;
        c.validate();
        assertEquals(2, c.style);
        assertEquals(300, c.scalePercent);
        assertEquals(10, c.opacityPercent);
        assertEquals(1, c.lowDurabilityPercent);
        assertEquals(15, c.opponentSeconds);
        assertEquals(-ShieldConfig.OFFSET_LIMIT, c.offsetX);
        assertEquals(100, c.soundVolumePercent);
        assertEquals(0xAABBCC, c.readyColor);
    }

    @Test
    void garbageFileFallsBackToDefaults() {
        String text = "enabled=maybe\nstyle=abc\nscalePercent=\nreadyColor=zzz\nopacityPercent=9999\nunknown=1\n";
        ShieldConfig c = ShieldConfig.load(new StringReader(text));
        assertTrue(c.enabled);
        assertEquals(new ShieldConfig().style, c.style);
        assertEquals(100, c.scalePercent);
        assertEquals(0x55FF55, c.readyColor);
        assertEquals(100, c.opacityPercent);
    }

    @Test
    void emptyAndBadEscapeFilesDoNotThrow() {
        assertNotNull(ShieldConfig.load(new StringReader("")));
        assertNotNull(ShieldConfig.load(new StringReader("a=\\u12")));
    }

    @Test
    void hashPrefixedColorAccepted() {
        ShieldConfig c = ShieldConfig.load(new StringReader("readyColor=#00FF00\n"));
        assertEquals(0x00FF00, c.readyColor);
    }

    @Test
    void resetRestoresDefaults() {
        ShieldConfig c = new ShieldConfig();
        c.scalePercent = 250;
        c.enabled = false;
        c.readyColor = 0;
        c.resetToDefaults();
        assertEquals(100, c.scalePercent);
        assertTrue(c.enabled);
        assertEquals(0x55FF55, c.readyColor);
    }
}
