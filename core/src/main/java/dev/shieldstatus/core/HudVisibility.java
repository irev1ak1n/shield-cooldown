package dev.shieldstatus.core;

public final class HudVisibility {
    private HudVisibility() {
    }

    public static boolean showLocal(ShieldConfig c, ShieldStatus s) {
        if (!c.enabled) {
            return false;
        }
        return switch (s) {
            case HIDDEN -> !c.hideWhenNoShield;
            case READY -> !c.hideWhenReady;
            default -> true;
        };
    }

    public static boolean showCrosshair(ShieldConfig c, ShieldStatus s) {
        return c.crosshairIndicator && showLocal(c, s) && s != ShieldStatus.HIDDEN;
    }

    public static boolean showPanel(ShieldConfig c, ShieldStatus s) {
        return showLocal(c, s) && s != ShieldStatus.HIDDEN;
    }

    public static boolean showDurability(ShieldConfig c, ShieldStatus s) {
        return c.enabled && c.durability && s != ShieldStatus.HIDDEN && (!c.hideWhenReady || s != ShieldStatus.READY || c.durabilityWhenReady);
    }

    public static boolean showOpponents(ShieldConfig c) {
        return c.enabled && c.opponentTracking;
    }
}
