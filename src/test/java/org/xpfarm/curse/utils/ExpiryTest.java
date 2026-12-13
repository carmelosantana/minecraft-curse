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

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExpiryTest {

    @Test
    void expiredCooldownDeadlinesAreDropped() {
        UUID gone = UUID.randomUUID();
        UUID active = UUID.randomUUID();
        Map<UUID, Long> deadlines = new HashMap<>(Map.of(gone, 1_000L, active, 5_000L));
        Expiry.removeExpiredDeadlines(deadlines, 2_000L);
        assertEquals(1, deadlines.size());
        assertTrue(deadlines.containsKey(active));
    }

    @Test
    void staleQuitTimesAreDropped() {
        UUID old = UUID.randomUUID();
        UUID recent = UUID.randomUUID();
        Map<UUID, Long> quits = new HashMap<>(Map.of(old, 0L, recent, 9_000L));
        Expiry.removeOlderThan(quits, 10_000L, 5_000L);
        assertEquals(1, quits.size());
        assertTrue(quits.containsKey(recent));
    }
}
