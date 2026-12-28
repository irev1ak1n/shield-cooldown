package dev.shieldstatus.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.IntPredicate;

/**
 * Estimated shield cooldowns of opponents. A timer only starts when the local player hit
 * the opponent and the game then announced a shield disable for that same entity.
 */
public final class OpponentTracker {
    public static final int HIT_WINDOW_TICKS = 6;
    public static final int DUPLICATE_WINDOW_TICKS = 4;
    public static final int MAX_ENTRIES = 32;

    public record Entry(int entityId, String name, long startTick, long endTick) {
        public int remainingTicks(long now) {
            return (int) Math.max(0, endTick - now);
        }
    }

    private final Map<Integer, Long> recentHits = new HashMap<>();
    private final Map<Integer, Entry> entries = new HashMap<>();

    public void recordHit(int entityId, long tick) {
        if (recentHits.size() >= MAX_ENTRIES * 2) {
            recentHits.values().removeIf(t -> tick - t > HIT_WINDOW_TICKS);
        }
        recentHits.put(entityId, tick);
    }

    /** Returns true if a timer was started. */
    public boolean onShieldDisabled(int entityId, String name, long tick, int durationTicks) {
        Long hit = recentHits.get(entityId);
        if (hit == null || tick - hit > HIT_WINDOW_TICKS || tick < hit) {
            return false;
        }
        recentHits.remove(entityId);
        Entry old = entries.get(entityId);
        if (old != null && old.remainingTicks(tick) > 0 && tick - old.startTick() <= DUPLICATE_WINDOW_TICKS) {
            return false;
        }
        if (durationTicks <= 0) {
            return false;
        }
        if (entries.size() >= MAX_ENTRIES && old == null) {
            prune(tick);
            if (entries.size() >= MAX_ENTRIES) {
                return false;
            }
        }
        entries.put(entityId, new Entry(entityId, name, tick, tick + durationTicks));
        return true;
    }

    public void prune(long now) {
        for (Iterator<Entry> it = entries.values().iterator(); it.hasNext(); ) {
            if (it.next().remainingTicks(now) <= 0) {
                it.remove();
            }
        }
        recentHits.values().removeIf(t -> now - t > HIT_WINDOW_TICKS || now < t);
    }

    /** Drops entries whose entity is gone (died, left the world, unloaded). */
    public void retainAlive(IntPredicate alive) {
        entries.keySet().removeIf(id -> !alive.test(id));
        recentHits.keySet().removeIf(id -> !alive.test(id));
    }

    public Entry get(int entityId, long now) {
        Entry e = entries.get(entityId);
        return e != null && e.remainingTicks(now) > 0 ? e : null;
    }

    /** Active entries, shortest remaining first, at most max. */
    public List<Entry> active(long now, int max) {
        List<Entry> out = new ArrayList<>(entries.size());
        for (Entry e : entries.values()) {
            if (e.remainingTicks(now) > 0) {
                out.add(e);
            }
        }
        out.sort((a, b) -> Long.compare(a.endTick(), b.endTick()));
        return out.size() > max ? new ArrayList<>(out.subList(0, max)) : out;
    }

    public int size() {
        return entries.size();
    }

    public void clear() {
        entries.clear();
        recentHits.clear();
    }
}
