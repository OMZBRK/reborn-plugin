package com.reborn.shinobicore.character.gui;

import com.reborn.shinobicore.character.ShinobiCharacter;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import java.util.ArrayList;
import java.util.List;

/**
 * Third screen of the give-name flow (nickname branch). 27-slot chest
 * framed with a decorative border:
 * <ul>
 *   <li>Row 0: header border.</li>
 *   <li>Row 1: up to seven saved nicknames as paper tiles in the interior
 *       columns (cols 1-7). Clicking picks the nickname and jumps to
 *       {@link GiveTargetGui}.</li>
 *   <li>Row 2: bottom controls — <b>Back</b> (left), <b>Type new</b>
 *       (center) and <b>Close</b> (right). Type-new closes the GUI and
 *       prompts via {@link ChatInputManager}, then re-opens
 *       {@link GiveTargetGui} with the typed text stashed on the draft.</li>
 * </ul>
 *
 * <p>Only seven saved nicknames fit in the framed interior — plenty for
 * the expected workflow, and keeps the frame visually continuous instead
 * of punching through the side columns. A future redesign could bump the
 * chest to 36/45 slots for wider pools.
 */
public class GiveNickPickerGui implements GuiBuilder.HolderInventoryBound {

    private static final int ROWS = 3;
    public static final int SIZE = 27;  // = GuiLayout.size(3)

    // Compile-time literals — see RencontrerRootGui for the constraint.
    /** Bottom-left — slot 18 (= {@code GuiLayout.back(3)}). */
    public static final int SLOT_BACK  = 18;
    /** Bottom-center — slot 22 (= {@code GuiLayout.home(3)}). */
    public static final int SLOT_TYPE  = 22;
    /** Bottom-right — slot 26 (= {@code GuiLayout.close(3)}). */
    public static final int SLOT_CLOSE = 26;

    /** Row used for saved-nickname tiles (row 1 of the 3-row chest). */
    private static final int NICK_ROW = 1;
    /** How many nickname tiles the framed interior accommodates (cols 1-7). */
    private static final int MAX_VISIBLE_NICKS = 7;

    private Inventory inventory;
    /** slot index → nickname string, or {@code null} if the slot isn't a tile. */
    private final List<String> nicksBySlot = new ArrayList<>(SIZE);

    @Override public Inventory getInventory() { return inventory; }
    @Override public void bindInventory(Inventory inv) { this.inventory = inv; }

    /** Nickname at slot {@code raw}, or {@code null} if the click wasn't
     *  on a saved-nickname tile. */
    public String nickAt(int raw) {
        if (raw < 0 || raw >= nicksBySlot.size()) return null;
        return nicksBySlot.get(raw);
    }

    public static void open(Player viewer, ShinobiCharacter giverChar) {
        GiveNickPickerGui holder = new GiveNickPickerGui();
        for (int i = 0; i < SIZE; i++) holder.nicksBySlot.add(null);

        List<String> saved = giverChar == null ? List.of() : giverChar.savedNicknames();
        int max = Math.min(saved.size(), MAX_VISIBLE_NICKS);

        GuiBuilder builder = GuiBuilder.of(holder, ROWS)
                .titleWithCharacter("Choisir un surnom", giverChar)
                .border();

        // Saved nicks in row 1, cols 1-7 (the framed interior).
        int base = GuiLayout.rowStart(NICK_ROW);
        for (int i = 0; i < max; i++) {
            String nick = saved.get(i);
            int slot = base + 1 + i;  // cols 1..7
            builder.item(slot, GuiIcons.secondary(Material.PAPER, nick,
                    "&eCliquer pour donner ce surnom",
                    "à ta prochaine cible."));
            holder.nicksBySlot.set(slot, nick);
        }

        builder
                .item(SLOT_BACK, GuiIcons.backButton())
                .item(SLOT_TYPE, GuiIcons.primary(Material.WRITABLE_BOOK,
                        "Taper un nouveau surnom",
                        "&aFerme le menu et te demande",
                        "de taper le surnom dans le chat."))
                .item(SLOT_CLOSE, GuiIcons.closeButton())
                .fillEmpty()
                .open(viewer);
    }
}
