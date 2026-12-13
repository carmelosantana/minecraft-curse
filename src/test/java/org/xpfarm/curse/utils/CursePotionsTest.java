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
import org.xpfarm.curse.utils.CursePotions.Kind;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class CursePotionsTest {

    @Test
    void tagIdentifiesEachKind() {
        assertEquals(Kind.TRIGGER, CursePotions.fromTag("trigger"));
        assertEquals(Kind.ANTIDOTE, CursePotions.fromTag("antidote"));
        assertEquals(Kind.UNDO, CursePotions.fromTag("undo"));
        assertNull(CursePotions.fromTag("something_else"));
        assertNull(CursePotions.fromTag(null));
    }

    @Test
    void anvilRenamedPotionWithoutLoreIsNotACursePotion() {
        assertNull(CursePotions.fromLegacy("Undo Potion", List.of()));
        assertNull(CursePotions.fromLegacy("My Undo Potion!", List.of("Reverses damage from last round", "Very rare!")));
        assertNull(CursePotions.fromLegacy("Bad Omen", List.of()));
    }

    @Test
    void untaggedPotionFromAnOlderVersionStillWorks() {
        assertEquals(Kind.UNDO, CursePotions.fromLegacy("Undo Potion",
            List.of("Reverses damage from last round", "Very rare!")));
        assertEquals(Kind.ANTIDOTE, CursePotions.fromLegacy("Curse Antidote",
            List.of("Ends the current curse", "Use wisely!")));
        assertEquals(Kind.TRIGGER, CursePotions.fromLegacy("Curse Trigger",
            List.of("Drink at night to start The Curse", "Beware the undead plague!")));
    }

    @Test
    void keyUsesThePluginNamespace() {
        assertEquals("thecurse:curse_potion", CursePotions.KEY.toString());
    }
}
