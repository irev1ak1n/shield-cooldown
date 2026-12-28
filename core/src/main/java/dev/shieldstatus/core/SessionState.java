package dev.shieldstatus.core;

/** Bundles the trackers so world changes and disconnects clear everything in one call. */
public final class SessionState {
    public final LocalShieldTracker local = new LocalShieldTracker();
    public final OpponentTracker opponents = new OpponentTracker();
    private Object worldKey;

    /** Call every tick with something identifying the current world; returns true if state was cleared. */
    public boolean observeWorld(Object key) {
        if (key == null) {
            boolean had = worldKey != null;
            reset();
            return had;
        }
        if (worldKey != null && worldKey != key) {
            reset();
            worldKey = key;
            return true;
        }
        worldKey = key;
        return false;
    }

    public void reset() {
        local.reset();
        opponents.clear();
        worldKey = null;
    }
}
