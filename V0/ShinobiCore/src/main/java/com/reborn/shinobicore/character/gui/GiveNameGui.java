package com.reborn.shinobicore.character.gui;

import com.reborn.shinobicore.character.CharacterDisplay;
import com.reborn.shinobicore.character.ShinobiCharacter;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

/**
 * Second screen of the give-name flow. Center-packed pair:
 * <ul>
 *   <li><b>Give real name</b> — reveals the character's canonical
 *       {@code Name Clan} to whoever the giver picks next.</li>
 *   <li><b>Give nickname</b> — opens {@link GiveNickPickerGui} so the
 *       giver can pick a saved nickname or type a new one.</li>
 *   <li><b>Back</b> — bottom-left, returns to {@link RencontrerRootGui}.</li>
 * </ul>
 *
 * <p>The real-name button's label displays the character's own Name+Clan
 * so the giver can confirm what they're about to share (handy when the
 * account owns multiple characters).
 */
public class GiveNameGui implements GuiBuilder.HolderInventoryBound {

    private static final int ROWS = 1;

    // Compile-time literals — see RencontrerRootGui for the constraint.
    /** Left of the center pair — col 3 (= {@code GuiLayout.pair(0)[0]}). */
    public static final int SLOT_REAL = 3;
    /** Right of the center pair — col 5 (= {@code GuiLayout.pair(0)[1]}). */
    public static final int SLOT_NICK = 5;
    /** Bottom-left — col 0 (= {@code GuiLayout.back(1)}). */
    public static final int SLOT_BACK = 0;

    private Inventory inventory;

    @Override public Inventory getInventory() { return inventory; }
    @Override public void bindInventory(Inventory inv) { this.inventory = inv; }

    public static void open(Player viewer, ShinobiCharacter giverChar) {
        GiveNameGui holder = new GiveNameGui();
        String realName = giverChar == null
                ? viewer.getName()
                : CharacterDisplay.realNameString(giverChar);

        GuiBuilder.of(holder, ROWS)
                .titleWithCharacter("Donner ton nom", giverChar)
                .border()
                .item(SLOT_BACK, GuiIcons.backButton())
                .item(SLOT_REAL, GuiIcons.primary(Material.PLAYER_HEAD,
                        "Vrai nom : " + realName,
                        "&aL'autre verra ton vrai Nom + Clan",
                        "en chat, /me, tab — partout."))
                .item(SLOT_NICK, GuiIcons.secondary(Material.NAME_TAG,
                        "Donner un surnom",
                        "&eElle te connaîtra uniquement sous ce surnom.",
                        "Choisis-en un sauvegardé ou tape-en un nouveau."))
                .fillEmpty()
                .open(viewer);
    }
}
