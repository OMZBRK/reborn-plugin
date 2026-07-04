package com.reborn.shinobicore.character.gui;

import com.reborn.shinobicore.character.ShinobiCharacter;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

/**
 * Root screen of the {@code /rencontrer} flow. Two center-packed buttons:
 * <ul>
 *   <li><b>Give your name</b> — introduce yourself; opens {@link GiveNameGui}.</li>
 *   <li><b>Ask for a name</b> — ray-traces the player you're looking at
 *       and sends them a confirmation {@link NameRequestGui}.</li>
 * </ul>
 * Close lives at bottom-right. Layout numbers all come from
 * {@link GuiLayout} so future tweaks happen in one place.
 */
public class RencontrerRootGui implements GuiBuilder.HolderInventoryBound {

    private static final int ROWS = 1;

    // Constants must be compile-time literals because GuiListener's switch
    // statements key off them. Values mirror GuiLayout.pair(0) / close(1)
    // so a layout tweak there requires a matching update here.
    /** Left of the center pair — col 3 (= {@code GuiLayout.pair(0)[0]}). */
    public static final int SLOT_GIVE  = 3;
    /** Right of the center pair — col 5 (= {@code GuiLayout.pair(0)[1]}). */
    public static final int SLOT_ASK   = 5;
    /** Bottom-right — col 8 (= {@code GuiLayout.close(1)}). */
    public static final int SLOT_CLOSE = 8;

    private Inventory inventory;

    @Override public Inventory getInventory() { return inventory; }
    @Override public void bindInventory(Inventory inv) { this.inventory = inv; }

    public static void open(Player viewer, ShinobiCharacter viewerChar) {
        RencontrerRootGui holder = new RencontrerRootGui();
        GuiBuilder.of(holder, ROWS)
                .titleWithCharacter("Rencontrer", viewerChar)
                .border()
                .item(SLOT_GIVE, GuiIcons.primary(Material.WRITABLE_BOOK,
                        "Donner ton nom",
                        "&eOffre ton identité à quelqu'un —",
                        "vrai Nom + Clan ou un surnom."))
                .item(SLOT_ASK, GuiIcons.info(Material.COMPASS,
                        "Demander un nom",
                        "&eCible le joueur que tu regardes",
                        "et lui demande de se présenter."))
                .item(SLOT_CLOSE, GuiIcons.closeButton())
                .fillEmpty()
                .open(viewer);
    }
}
