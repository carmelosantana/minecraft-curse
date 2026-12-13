/*
 * The Curse - a dynamic survival challenge plugin with plague-style siege events.
 * Copyright (C) 2026 Carmelo Santana
 *
 * This program is free software: you can redistribute it and/or modify it under the
 * terms of the GNU Affero General Public License as published by the Free Software
 * Foundation, either version 3 of the License, or (at your option) any later version.
 * See the LICENSE file at the project root for the full license text.
 */
package org.xpfarm.curse.managers;

import org.junit.jupiter.api.Test;
import org.xpfarm.curse.managers.HUDManager.Point;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HUDManagerTest {

    private static final UUID OVERWORLD = UUID.randomUUID();
    private static final UUID NETHER = UUID.randomUUID();

    @Test
    void playerNearAnotherPlagueStaysCovered() {
        Point viewer = new Point(OVERWORLD, 500, 64, 500);
        List<Point> centers = List.of(new Point(OVERWORLD, 0, 64, 0), new Point(OVERWORLD, 510, 64, 500));
        assertTrue(HUDManager.coveredByAny(viewer, centers, 30));
    }

    @Test
    void playerFarFromEveryPlagueIsNotCovered() {
        Point viewer = new Point(OVERWORLD, 500, 64, 500);
        List<Point> centers = List.of(new Point(OVERWORLD, 0, 64, 0), new Point(NETHER, 500, 64, 500));
        assertFalse(HUDManager.coveredByAny(viewer, centers, 30));
    }
}
