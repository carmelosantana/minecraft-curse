/*
 * The Curse - a dynamic survival challenge plugin with plague-style siege events.
 * Copyright (C) 2026 Carmelo Santana
 *
 * This program is free software: you can redistribute it and/or modify it under the
 * terms of the GNU Affero General Public License as published by the Free Software
 * Foundation, either version 3 of the License, or (at your option) any later version.
 * See the LICENSE file at the project root for the full license text.
 */
package org.xpfarm.curse.utils;

import java.util.Map;

/** Prunes time-stamped map entries so state for players who never return doesn't pile up. */
public final class Expiry {

    private Expiry() {
    }

    /** Removes entries whose value (a deadline in epoch millis) is at or before {@code now}. */
    public static <K> void removeExpiredDeadlines(Map<K, Long> deadlines, long now) {
        deadlines.values().removeIf(deadline -> deadline <= now);
    }

    /** Removes entries whose value (a timestamp in epoch millis) is older than {@code maxAgeMillis}. */
    public static <K> void removeOlderThan(Map<K, Long> timestamps, long now, long maxAgeMillis) {
        timestamps.values().removeIf(stamp -> now - stamp > maxAgeMillis);
    }
}
