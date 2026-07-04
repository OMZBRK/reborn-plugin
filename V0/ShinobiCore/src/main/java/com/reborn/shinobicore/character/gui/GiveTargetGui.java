package com.reborn.shinobicore.character.gui;

import com.reborn.shinobicore.character.ShinobiCharacter;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

/**
 * Fourth screen of the give-name flow. Picks <em>who</em> receives the
 * identity the giver just configured (real name or nickname).
 *
 * <ul>
 *   <li><b>Player in front of you</b> — ray-traces entities from the
 *       giver's eye up to 10 blocks, reveals to the first hit player.</li>
 *   <li><b>People around you</b> — reveals to every other player within
 *       a 10-block radius (horizontal + vertical).</li>
 *   <li><b>Back</b> — returns to {@link GiveNameGui}.</li>
 *   <li><b>Close</b> — abandons the give-name flow.</li>
 * </ul>
 *
 * <p>Title varies with what's staged on the draft — "(real name)" or the
 * pending nickname — so the giver can see what they're about to share
 * without scrolling back.
 */
public class GiveTargetGui implements GuiBuilder.HolderInventoryBound {

    private static final int ROWS = 1;

    // Compile-time literals — see RencontrerRootGui for the constraint.
    /** Left of the center pair — col 3 (= {@code GuiLayout.pair(0)[0]}). */
    public static final int SLOT_FRONT  = 3;
    /** Right of the center pair — col 5 (= {@code GuiLayout.pair(0)[1]}). */
    public static final int SLOT_AROUND = 5;
    /** Bottom-left — col 0 (= {@code GuiLayout.back(1)}). */
    public static final int SLOT_BACK   = 0;
    /** Bottom-right — col 8 (= {@code GuiLayout.close(1)}). */
    public static final int SLOT_CLOSE  = 8;

    private Inventory inventory;

    @Override public Inventory getInventory() { return inventory; }
    @Override public void bindInventory(Inventory inv) { this.inventory = inv; }

    public static void open(Player viewer, ShinobiCharacter giverChar, String pendingNickname) {
        GiveTargetGui holder = new GiveTargetGui();
        String subtitle = pendingNickname == null ? "vrai nom" : "\"" + pendingNickname + "\"";

        GuiBuilder.of(holder, ROWS)
                .titleWithCharacter("Révéler comme " + subtitle, giverChar)
                .border()
                .item(SLOT_BACK, GuiIcons.backButton())
                .item(SLOT_FRONT, GuiIcons.info(Material.SPYGLASS,
                        "Joueur en face de toi",
                        "&eCible jusqu'à 10 blocs depuis ton œil.",
                        "Seul le joueur visé est révélé."))
                .item(SLOT_AROUND, GuiIcons.coloured(Material.ENDER_EYE,
                        "Personnes autour de toi", net.kyori.adventure.text.format.NamedTextColor.LIGHT_PURPLE,
                        "&dRévèle à tous les joueurs dans un rayon de 10 blocs.",
                        "Idéal pour une présentation de groupe."))
                .item(SLOT_CLOSE, GuiIcons.closeButton())
                .fillEmpty()
                .open(viewer);
    }
}
