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

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;

import java.util.ArrayList;
import java.util.List;

/**
 * Creates and identifies The Curse's special potions.
 *
 * <p>Each potion is tagged in its persistent data container under {@link #KEY}. A potion
 * made before tagging existed is still accepted when both its name <em>and</em> its lore
 * match exactly: an anvil can rename an ordinary potion but cannot give it lore, so the
 * legacy path doesn't reopen the rename exploit.
 */
public final class CursePotions {

    /** The plugin's namespace is its lower-cased name, {@code TheCurse}. */
    public static final NamespacedKey KEY = NamespacedKey.fromString("thecurse:curse_potion");

    public enum Kind {
        TRIGGER("Curse Trigger", List.of("Drink at night to start The Curse", "Beware the undead plague!")),
        ANTIDOTE("Curse Antidote", List.of("Ends the current curse", "Use wisely!")),
        UNDO("Undo Potion", List.of("Reverses damage from last round", "Very rare!"));

        final String displayName;
        final List<String> lore;

        Kind(String displayName, List<String> lore) {
            this.displayName = displayName;
            this.lore = lore;
        }

        String tag() {
            return name().toLowerCase();
        }
    }

    private CursePotions() {
    }

    /** Maps a PDC tag value to its kind, or null when absent or unknown. */
    static Kind fromTag(String tag) {
        if (tag == null) {
            return null;
        }
        for (Kind kind : Kind.values()) {
            if (kind.tag().equals(tag)) {
                return kind;
            }
        }
        return null;
    }

    /** Recognises an untagged potion made by an older version: exact name and lore. */
    static Kind fromLegacy(String plainName, List<String> plainLore) {
        if (plainName == null || plainLore == null) {
            return null;
        }
        for (Kind kind : Kind.values()) {
            if (kind.displayName.equals(plainName) && kind.lore.equals(plainLore)) {
                return kind;
            }
        }
        return null;
    }

    /** Identifies a curse potion, or returns null for anything else. */
    public static Kind identify(ItemStack item) {
        if (item == null || item.getType() != Material.POTION || !item.hasItemMeta()) {
            return null;
        }
        ItemMeta meta = item.getItemMeta();
        String tag = meta.getPersistentDataContainer().get(KEY, PersistentDataType.STRING);
        if (tag != null) {
            return fromTag(tag);
        }
        Component name = meta.displayName();
        List<Component> lore = meta.lore();
        if (name == null || lore == null) {
            return null;
        }
        PlainTextComponentSerializer plain = PlainTextComponentSerializer.plainText();
        List<String> plainLore = new ArrayList<>(lore.size());
        for (Component line : lore) {
            plainLore.add(plain.serialize(line));
        }
        return fromLegacy(plain.serialize(name), plainLore);
    }

    public static ItemStack create(Kind kind) {
        ItemStack potion = new ItemStack(Material.POTION);
        PotionMeta meta = (PotionMeta) potion.getItemMeta();
        NamedTextColor nameColor = switch (kind) {
            case TRIGGER -> NamedTextColor.DARK_RED;
            case ANTIDOTE -> NamedTextColor.GREEN;
            case UNDO -> NamedTextColor.BLUE;
        };
        NamedTextColor secondLoreColor = switch (kind) {
            case TRIGGER -> NamedTextColor.RED;
            case ANTIDOTE -> NamedTextColor.YELLOW;
            case UNDO -> NamedTextColor.GOLD;
        };
        meta.displayName(Component.text(kind.displayName, nameColor));
        meta.lore(List.of(
            Component.text(kind.lore.get(0), NamedTextColor.GRAY),
            Component.text(kind.lore.get(1), secondLoreColor)));
        if (kind == Kind.TRIGGER) {
            meta.setBasePotionType(PotionType.AWKWARD);
            meta.addCustomEffect(new PotionEffect(PotionEffectType.BAD_OMEN, 1, 0), true);
        } else {
            meta.setBasePotionType(PotionType.HEALING);
        }
        meta.getPersistentDataContainer().set(KEY, PersistentDataType.STRING, kind.tag());
        potion.setItemMeta(meta);
        return potion;
    }
}
