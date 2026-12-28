package dev.shieldstatus;

import dev.shieldstatus.core.Durability;
import dev.shieldstatus.core.LocalShieldTracker;
import dev.shieldstatus.core.OpponentTracker;
import dev.shieldstatus.core.ShieldConfig;
import dev.shieldstatus.core.ShieldStatus;
import java.util.List;

/** Text and numbers the HUD draws, rebuilt once per client tick so rendering allocates nothing. */
public final class HudModel {
    public static final int MAX_OPPONENTS = 3;

    public ShieldStatus status = ShieldStatus.HIDDEN;
    public String countdown = "";
    public float fraction;
    public String durabilityText = "";
    public boolean durabilityLow;
    public boolean offhand;
    public boolean offhandOnRight;
    public int hotbarSlot;
    public int opponentCount;
    public final String[] opponentText = new String[MAX_OPPONENTS];

    private int lastCountdownTicks = -1;
    private long lastOpponentSig = Long.MIN_VALUE;

    public void update(LocalShieldTracker local, OpponentTracker opp, ShieldConfig cfg, long tick) {
        status = local.status();
        offhand = local.snapshot().offhand();
        fraction = local.cooldownFraction();

        int ticks = local.remainingCooldownTicks();
        if (ticks != lastCountdownTicks) {
            lastCountdownTicks = ticks;
            countdown = ticks > 0 ? formatTicks(ticks) : "";
        }

        if (status == ShieldStatus.HIDDEN) {
            durabilityText = "";
            durabilityLow = false;
        } else {
            int dmg = local.snapshot().damage();
            int max = local.snapshot().maxDamage();
            durabilityText = Durability.format(dmg, max, cfg.durabilityPercent);
            durabilityLow = Durability.isLow(dmg, max, cfg.lowDurabilityPercent);
        }

        if (!cfg.enabled || !cfg.opponentTracking) {
            opponentCount = 0;
            return;
        }
        List<OpponentTracker.Entry> list = opp.active(tick, MAX_OPPONENTS);
        long sig = list.size();
        for (OpponentTracker.Entry e : list) {
            sig = sig * 31 + e.entityId() * 7919L + e.remainingTicks(tick);
        }
        if (sig != lastOpponentSig) {
            lastOpponentSig = sig;
            for (int i = 0; i < list.size(); i++) {
                OpponentTracker.Entry e = list.get(i);
                opponentText[i] = e.name() + " ~" + formatTicks(e.remainingTicks(tick));
            }
        }
        opponentCount = list.size();
    }

    public static String formatTicks(int ticks) {
        int tenths = (ticks * 5 + 1) / 10;
        return (tenths / 10) + "." + (tenths % 10) + "s";
    }
}
