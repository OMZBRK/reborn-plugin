package com.reborn.shinobicore.character.gui;

import com.reborn.shinobicore.character.ShinobiCharacter;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import java.util.UUID;

/**
 * GUI shown to the TARGET of a name-request — i.e. someone who ran
 * {@code /rencontrer → Ask for a name} pointed at them. Three center-packed
 * buttons:
 * <ul>
 *   <li><b>Accept</b> — reveals the target's real {@code Name Clan} to
 *       the requester's active character's contact book.</li>
 *   <li><b>Accept with nickname</b> — closes the GUI, prompts in chat
 *       for the nickname text, then reveals under that nickname.</li>
 *   <li><b>Decline</b> — dismisses the request without a reveal; the
 *       requester is notified.</li>
 * </ul>
 *
 * <p>The holder remembers who asked (their Minecraft UUID) so the click
 * handler knows whose contact book to write to. Lookups go through
 * {@link com.reborn.shinobicore.character.RencontrerManager} to survive
 * a disconnect — the manager keeps the request keyed by the target and
 * we fall back to the holder only if the manager has been wiped.
 */
public class NameRequestGui implements GuiBuilder.HolderInventoryBound {

    private static final int ROWS = 1;

    // Compile-time literals — see RencontrerRootGui for the constraint.
    /** Left of the center triple — col 2 (= {@code GuiLayout.triple(0)[0]}). */
    public static final int SLOT_ACCEPT      = 2;
    /** Middle of the center triple — col 4 (= {@code GuiLayout.triple(0)[1]}). */
    public static final int SLOT_ACCEPT_NICK = 4;
    /** Right of the center triple — col 6 (= {@code GuiLayout.triple(0)[2]}). */
    public static final int SLOT_DECLINE     = 6;

    private final UUID requesterMc;
    private Inventory inventory;

    private NameRequestGui(UUID requesterMc) {
        this.requesterMc = requesterMc;
    }

    public UUID requesterMc() { return requesterMc; }

    @Override public Inventory getInventory() { return inventory; }
    @Override public void bindInventory(Inventory inv) { this.inventory = inv; }

    public static void open(Player target, ShinobiCharacter targetChar,
                            UUID requesterMc, String requesterDisplay) {
        NameRequestGui holder = new NameRequestGui(requesterMc);
        GuiBuilder.of(holder, ROWS)
                .titleWithCharacter("Demande de " + requesterDisplay, targetChar)
                .border()
                .item(SLOT_ACCEPT, GuiIcons.primary(Material.LIME_DYE,
                        "Accepter — révéler le vrai nom",
                        "&aElle verra ton vrai Nom + Clan à partir de maintenant."))
                .item(SLOT_ACCEPT_NICK, GuiIcons.secondary(Material.NAME_TAG,
                        "Accepter — donner un surnom",
                        "&eFerme le menu et te demande de taper le",
                        "surnom dans le chat. Elle te connaîtra sous ce nom."))
                .item(SLOT_DECLINE, GuiIcons.destructive(Material.BARRIER,
                        "Refuser",
                        "&cElle n'apprendra pas ton nom.",
                        "Le demandeur est notifié."))
                .fillEmpty()
                .open(target);
    }
}
