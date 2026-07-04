package com.reborn.shinobicore.character.gui;

import com.reborn.shinobicore.character.ChakraAffinity;
import com.reborn.shinobicore.character.ShinobiCharacter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Head-per-character picker.
 *
 * <p>Two use cases flow through this class via the {@link Action} enum:
 * selecting your own character to play, or an admin picking which of a
 * target player's characters to edit. The grid auto-sizes — 1 row for
 * up to 9 characters, stepping up to 6 rows (54 slots) for larger
 * rosters.
 *
 * <p>Visual language follows the rest of the plugin:
 * {@link GuiTitles#framed} title, {@link GuiIcons#head} tiles, and a
 * {@link GuiBuilder#borderTop decorative header strip} for 2+ rows so the
 * roster feels like a framed "characters" screen rather than a bare
 * chest. The interior fills row by row in roster order; trailing slots
 * fall back to {@link GuiIcons#filler} via {@code fillEmpty}.
 */
public class CharacterListGui implements GuiBuilder.HolderInventoryBound {

    public enum Action { SELECT, EDIT }

    private final UUID viewer;
    private final UUID owner;
    private final Action action;
    private final List<UUID> characterIdsBySlot = new ArrayList<>();
    private Inventory inventory;

    private CharacterListGui(UUID viewer, UUID owner, Action action) {
        this.viewer = viewer;
        this.owner = owner;
        this.action = action;
    }

    public UUID viewer() { return viewer; }
    public UUID ownerId()  { return owner; }
    public Action action() { return action; }

    public UUID characterIdAt(int slot) {
        if (slot < 0 || slot >= characterIdsBySlot.size()) return null;
        return characterIdsBySlot.get(slot);
    }

    @Override public Inventory getInventory() { return inventory; }
    @Override public void bindInventory(Inventory inv) { this.inventory = inv; }

    /* -------------------------------------------------------------- build */

    public static void open(Player viewer, UUID targetOwner, List<ShinobiCharacter> chars, Action action) {
        CharacterListGui holder = new CharacterListGui(
                viewer.getUniqueId(), targetOwner, action);

        // Size so every character head + a header strip fit; cap at 6 rows.
        int needed = chars.size() + GuiLayout.ROW;         // +1 row for the header
        int rows = Math.max(1, Math.min(6, (needed + 8) / GuiLayout.ROW));
        int size = GuiLayout.size(rows);

        GuiBuilder builder = GuiBuilder.of(holder, rows)
                .title(action == Action.SELECT ? "Sélectionner un Personnage" : "Édition — Personnages");
        if (rows >= 2) builder.borderTop();

        // Character heads start after the header strip for 2+ rows, or at
        // slot 0 for a single-row roster.
        int headStart = rows >= 2 ? GuiLayout.ROW : 0;
        for (int i = 0; i < headStart; i++) holder.characterIdsBySlot.add(null);

        int placed = 0;
        for (ShinobiCharacter c : chars) {
            int slot = headStart + placed;
            if (slot >= size) break;
            // Dead characters get a red "Mort" tag in the lore. SELECT
            // mode still lists them so the player understands why they
            // can't be picked; the click handler in GuiListener refuses
            // the swap with a French explanation.
            String hint;
            if (c.dead()) {
                hint = action == Action.SELECT
                        ? "&cMort — sélection impossible"
                        : "&cMort — clique pour modifier (édition staff)";
            } else {
                hint = action == Action.SELECT
                        ? "&aClique pour jouer ce personnage"
                        : "&eClique pour modifier ce personnage";
            }
            ItemStack head = GuiIcons.head(
                    Bukkit.getOfflinePlayer(c.ownerId()),
                    (c.dead() ? "✖ " : "") + c.name(),
                    "&eClan : " + c.clan(),
                    "Niv " + c.level() + "  " + c.ninjaArt().displayName(),
                    "Affinité : " + c.affinity().displayName(),
                    "Éléments Chakra : " + joinAffinities(c),
                    "&aPV : " + format(c.currentHp()) + " / " + format(c.maxHp()),
                    "&bChakra : " + format(c.chakra().current()) + " / " + format(c.chakra().max()),
                    " ",
                    hint
            );
            builder.item(slot, head);
            holder.characterIdsBySlot.add(c.id());
            placed++;
        }
        // Pad the slot-index bookkeeping so characterIdAt() returns null
        // for filler / empty slots without an out-of-bounds.
        for (int i = holder.characterIdsBySlot.size(); i < size; i++) {
            holder.characterIdsBySlot.add(null);
        }
        builder.fillEmpty().open(viewer);
    }

    private static String format(double v) {
        if (v == Math.floor(v)) return String.valueOf((long) v);
        return String.format("%.1f", v);
    }

    private static String joinAffinities(ShinobiCharacter c) {
        if (c.chakraAffinities().isEmpty()) return "None";
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (ChakraAffinity a : c.chakraAffinities()) {
            if (!first) sb.append(", ");
            sb.append(a.displayName());
            first = false;
        }
        return sb.toString();
    }
}
