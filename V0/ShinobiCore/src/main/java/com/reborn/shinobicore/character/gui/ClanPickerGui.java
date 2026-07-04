package com.reborn.shinobicore.character.gui;

import com.reborn.shinobicore.character.Clan;
import com.reborn.shinobicore.character.ShinobiCharacter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Clan picker — replaces the old "type your clan in chat" flow with a
 * canonical list of the supported clans, plus an "Other..." fall-through
 * that re-opens the chat prompt for staff-approved custom clans.
 *
 * <h2>Layout (27-slot, framed)</h2>
 * <pre>
 * Row 0: top-border                     (decorative)
 * Row 1 (10-17): 8 clans in cols 1-8
 * Row 2 (19,21,23): 3 more clans in cols 1,3,5 — symmetric around col 4
 *        (24) Other...  (26) Close
 * </pre>
 *
 * <p>Slots are populated in {@link Clan#values()} order so any future
 * enum additions show up automatically, as long as the total stays ≤ 11.
 */
public class ClanPickerGui implements GuiBuilder.HolderInventoryBound {

    private static final int ROWS = 3;
    public static final int SIZE = 27;  // = GuiLayout.size(3)

    /** "Other..." (custom via chat) — row 2, col 6. */
    public static final int SLOT_OTHER = 24;
    /** Close button — slot 26 (= {@code GuiLayout.close(3)}). */
    public static final int SLOT_CLOSE = 26;

    /**
     * Maps inventory slot → clan. Canonical clans fill row 1 cols 1-8,
     * then spill into row 2 cols 1, 3, 5 (symmetric around col 4). That's
     * 11 slots, exactly matching the current {@link Clan} enum count.
     * If a 12th clan is ever added, extend this layout.
     */
    private static final Clan[] SLOT_TO_CLAN = new Clan[SIZE];
    private static final int[] CLAN_TO_SLOT;
    static {
        int[] layout = {
                10, 11, 12, 13, 14, 15, 16, 17,   // row 1: cols 1-8 (8 clans)
                19, 21, 23                        // row 2: cols 1, 3, 5 (3 clans)
        };
        Clan[] clans = Clan.values();
        CLAN_TO_SLOT = new int[clans.length];
        for (int i = 0; i < clans.length && i < layout.length; i++) {
            int slot = layout[i];
            SLOT_TO_CLAN[slot] = clans[i];
            CLAN_TO_SLOT[i] = slot;
        }
    }

    private final UUID viewer;
    private final UUID ownerId;
    private final UUID characterId;
    private Inventory inventory;

    private ClanPickerGui(UUID viewer, UUID ownerId, UUID characterId) {
        this.viewer = viewer;
        this.ownerId = ownerId;
        this.characterId = characterId;
    }

    public UUID viewer()      { return viewer; }
    public UUID ownerId()     { return ownerId; }
    public UUID characterId() { return characterId; }

    @Override public Inventory getInventory() { return inventory; }
    @Override public void bindInventory(Inventory inv) { this.inventory = inv; }

    /* -------------------------------------------------------------- build */

    public static void open(Player viewer, ShinobiCharacter c) {
        ClanPickerGui holder = new ClanPickerGui(
                viewer.getUniqueId(), c.ownerId(), c.id());
        GuiBuilder.of(holder, ROWS)
                .titleWithCharacter("Choose a Clan", c)
                .borderTop()
                .build();
        holder.render(c);
        viewer.openInventory(holder.inventory);
        GuiSounds.open(viewer);
    }

    /** Return the clan at {@code rawSlot}, or {@code null} if the slot
     *  isn't a clan pick (filler, "Other", close, etc.). */
    public static Clan clanAt(int rawSlot) {
        if (rawSlot < 0 || rawSlot >= SIZE) return null;
        return SLOT_TO_CLAN[rawSlot];
    }

    /* ------------------------------------------------------------- render */

    public void render(ShinobiCharacter c) {
        // Repaint clan tiles + controls; top-border is already on screen
        // from the initial build and survives between renders.
        Clan current = Clan.forName(c.clan());
        for (int i = 0; i < Clan.values().length; i++) {
            Clan clan = Clan.values()[i];
            inventory.setItem(CLAN_TO_SLOT[i], clanIcon(clan, clan == current));
        }

        inventory.setItem(SLOT_OTHER, GuiIcons.secondary(
                org.bukkit.Material.NAME_TAG,
                "Autre...",
                "Tape un nom de clan personnalisé dans le chat.",
                "Pour les clans mineurs validés par le staff",
                "qui ne sont pas dans la liste principale."));

        inventory.setItem(SLOT_CLOSE, GuiIcons.closeButton());

        for (int i = 0; i < SIZE; i++) {
            if (inventory.getItem(i) == null) inventory.setItem(i, GuiIcons.filler());
        }
    }

    /* --------------------------------------------------- icon builders */

    /** Clan tile with the clan's themed colour + flavour text + selection
     *  indicator. Kept inline because the "selected" state and the clan
     *  colour are clan-specific — it doesn't fit the generic GuiIcons
     *  palette. */
    private static ItemStack clanIcon(Clan clan, boolean selected) {
        ItemStack it = new ItemStack(clan.icon());
        ItemMeta m = it.getItemMeta();
        if (m != null) {
            m.displayName(Component.text(clan.displayName(), clan.colour())
                    .decoration(TextDecoration.BOLD, true)
                    .decoration(TextDecoration.ITALIC, false));

            List<Component> lore = new ArrayList<>();
            lore.add(Component.text(clan.flavour(), NamedTextColor.GRAY)
                    .decoration(TextDecoration.ITALIC, false));
            lore.add(Component.empty());
            if (selected) {
                lore.add(Component.text("✔ Sélection actuelle", NamedTextColor.GREEN)
                        .decoration(TextDecoration.ITALIC, false));
            } else {
                lore.add(Component.text("Cliquer pour choisir", NamedTextColor.YELLOW)
                        .decoration(TextDecoration.ITALIC, false));
            }
            m.lore(lore);
            it.setItemMeta(m);
        }
        return it;
    }
}
