package dev.shieldstatus.core;

/**
 * Turns per-tick snapshots into a shield status. The cooldown itself comes from the
 * game's own item cooldown; this only converts its fraction into remaining ticks.
 */
public final class LocalShieldTracker {
    public static final int DEFAULT_COOLDOWN_TICKS = 100;
    private static final int MAX_COOLDOWN_TICKS = 6000;

    private ShieldStatus status = ShieldStatus.HIDDEN;
    private ShieldSnapshot last = ShieldSnapshot.NONE;
    private float prevProgress;
    private float estimatedTotal = DEFAULT_COOLDOWN_TICKS;
    private boolean slopeKnown;
    private boolean becameReady;

    public void update(ShieldSnapshot snap) {
        becameReady = false;
        ShieldStatus prev = status;
        float progress = clamp01(snap.cooldownProgress());

        if (progress > 0f) {
            if (prevProgress <= 0f) {
                estimatedTotal = DEFAULT_COOLDOWN_TICKS;
                slopeKnown = false;
            } else if (!slopeKnown && progress < prevProgress) {
                float total = 1f / (prevProgress - progress);
                estimatedTotal = Math.max(1f, Math.min(MAX_COOLDOWN_TICKS, Math.round(total)));
                slopeKnown = true;
            } else if (progress > prevProgress) {
                // a new, longer cooldown replaced the old one
                estimatedTotal = DEFAULT_COOLDOWN_TICKS;
                slopeKnown = false;
            }
        }

        if (!snap.present()) {
            status = ShieldStatus.HIDDEN;
        } else if (progress > 0f) {
            status = ShieldStatus.DISABLED;
        } else if (snap.blocking()) {
            status = ShieldStatus.BLOCKING;
        } else {
            status = ShieldStatus.READY;
        }

        if (prev == ShieldStatus.DISABLED && (status == ShieldStatus.READY || status == ShieldStatus.BLOCKING)) {
            becameReady = true;
        }
        prevProgress = progress;
        last = snap;
    }

    public ShieldStatus status() {
        return status;
    }

    public ShieldSnapshot snapshot() {
        return last;
    }

    /** True for exactly one update after the cooldown ran out while a shield was held. */
    public boolean consumeBecameReady() {
        boolean r = becameReady;
        becameReady = false;
        return r;
    }

    public int remainingCooldownTicks() {
        if (status != ShieldStatus.DISABLED) {
            return 0;
        }
        return Math.max(1, (int) Math.ceil(clamp01(prevProgress) * estimatedTotal - 0.01));
    }

    public float cooldownFraction() {
        return status == ShieldStatus.DISABLED ? clamp01(prevProgress) : 0f;
    }

    public void reset() {
        status = ShieldStatus.HIDDEN;
        last = ShieldSnapshot.NONE;
        prevProgress = 0f;
        estimatedTotal = DEFAULT_COOLDOWN_TICKS;
        slopeKnown = false;
        becameReady = false;
    }

    private static float clamp01(float v) {
        if (Float.isNaN(v)) {
            return 0f;
        }
        return Math.max(0f, Math.min(1f, v));
    }
}
