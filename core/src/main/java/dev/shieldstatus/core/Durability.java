package dev.shieldstatus.core;

public final class Durability {
    private Durability() {
    }

    public static int remaining(int damage, int maxDamage) {
        if (maxDamage <= 0) {
            return 0;
        }
        return Math.max(0, Math.min(maxDamage, maxDamage - damage));
    }

    public static int percent(int damage, int maxDamage) {
        if (maxDamage <= 0) {
            return 0;
        }
        int rem = remaining(damage, maxDamage);
        if (rem == 0) {
            return 0;
        }
        // never show 0% while the shield still has durability
        return Math.max(1, Math.round(rem * 100f / maxDamage));
    }

    public static boolean isLow(int damage, int maxDamage, int thresholdPercent) {
        if (maxDamage <= 0) {
            return false;
        }
        return remaining(damage, maxDamage) * 100L <= (long) thresholdPercent * maxDamage;
    }

    public static String format(int damage, int maxDamage, boolean percent) {
        if (maxDamage <= 0) {
            return "";
        }
        return percent ? percent(damage, maxDamage) + "%" : remaining(damage, maxDamage) + "/" + maxDamage;
    }
}
