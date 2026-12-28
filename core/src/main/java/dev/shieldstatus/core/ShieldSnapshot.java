package dev.shieldstatus.core;

/**
 * What the client can see about the local player's shield on one tick.
 * cooldownProgress is the vanilla item cooldown fraction: 1 right after a disable, 0 when ready.
 */
public record ShieldSnapshot(
        boolean present,
        boolean offhand,
        boolean blocking,
        float cooldownProgress,
        int damage,
        int maxDamage) {

    public static final ShieldSnapshot NONE = new ShieldSnapshot(false, false, false, 0f, 0, 0);

    public int remainingDurability() {
        return Durability.remaining(damage, maxDamage);
    }
}
