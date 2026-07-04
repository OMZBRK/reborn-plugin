package com.reborn.shinobicore.ko.gui;

import com.reborn.shinobicore.character.ShinobiCharacter;
import com.reborn.shinobicore.character.gui.GuiBuilder;
import com.reborn.shinobicore.character.gui.GuiIcons;
import com.reborn.shinobicore.character.gui.GuiTitles;
import com.reborn.shinobicore.dummy.Dummy;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import java.util.UUID;

/**
 * Right-click on a KO body opens this menu.
 *
 * <p>Four center-packed buttons:
 * <ul>
 *   <li>{@link #SLOT_ETAT}     — opens {@link EtatGui} on the target.</li>
 *   <li>{@link #SLOT_FOUILLER} — opens the loot view.</li>
 *   <li>{@link #SLOT_PORTER}   — mounts the KO body on the viewer.</li>
 *   <li>{@link #SLOT_TUER}     — fires the staff approval flow.</li>
 * </ul>
 *
 * <p>Two target kinds are supported via {@link Target}:
 * <ul>
 *   <li>{@link Target#PLAYER} — a real player who is currently KO.
 *       The {@link #targetId targetId} is their account UUID; click
 *       handlers route through {@code KoManager}, {@code KillRequestManager},
 *       {@code FouillerGui}, and {@code PorterManager}.</li>
 *   <li>{@link Target#DUMMY} — a training NPC. The {@link #targetId targetId}
 *       is the dummy's stable {@link Dummy#id} (NOT the entity UUID,
 *       so a chunk reload doesn't break the click-route). Tuer /
 *       Fouiller emit "non applicable" messages on dummies; État
 *       and Porter still work.</li>
 * </ul>
 */
public final class KoActionGui implements GuiBuilder.HolderInventoryBound {

    public static final int SLOT_ETAT     = 1;
    public static final int SLOT_TUER     = 3;
    public static final int SLOT_FOUILLER = 5;
    public static final int SLOT_PORTER   = 7;
    public static final int SLOT_CLOSE    = 8;

    public enum Target { PLAYER, DUMMY }

    private final Target target;
    private final UUID   targetId;
    private Inventory inventory;

    private KoActionGui(Target target, UUID targetId) {
        this.target = target;
        this.targetId = targetId;
    }

    public Target target()                    { return target; }
    public UUID targetId()                    { return targetId; }
    /** Backwards-compat alias for the player path. */
    public UUID targetPlayerId()              { return targetId; }
    @Override public Inventory getInventory() { return inventory; }
    @Override public void bindInventory(Inventory inv) { this.inventory = inv; }

    /** Open the menu against a real KO player. */
    public static void open(Player viewer, UUID targetPlayerId,
                            ShinobiCharacter targetChar) {
        KoActionGui holder = new KoActionGui(Target.PLAYER, targetPlayerId);
        String title = targetChar != null
                ? "KO — " + targetChar.name()
                : "KO";
        renderInto(viewer, holder, title, /*porterTip=*/"Mets la personne sur tes épaules.",
                /*fouillerTip=*/"Ouvre l'inventaire et le sac de la personne.",
                /*tuerTip=*/"Demande aux Staff à proximité de valider la mort.");
    }

    /** Open the menu against a training dummy. */
    public static void openForDummy(Player viewer, Dummy dummy) {
        KoActionGui holder = new KoActionGui(Target.DUMMY, dummy.id());
        String title = "Dummy — " + dummy.name();
        renderInto(viewer, holder, title,
                /*porterTip=*/"Mets la dummy sur tes épaules.",
                /*fouillerTip=*/"&7(Une dummy n'a pas d'inventaire.)",
                /*tuerTip=*/"&7(Pas applicable. Utilise /dummy delete.)");
    }

    /* ----------------------------------------------------------- internal */

    private static void renderInto(Player viewer, KoActionGui holder, String title,
                                   String porterTip, String fouillerTip, String tuerTip) {
        GuiBuilder.of(holder, 1)
                .title(GuiTitles.framed(title))
                .item(SLOT_ETAT, GuiIcons.info(Material.PAPER,
                        "État",
                        "&bExaminer les blessures",
                        "et leur gravité."))
                .item(SLOT_TUER, GuiIcons.destructive(Material.IRON_SWORD,
                        "Tuer",
                        tuerTip))
                .item(SLOT_FOUILLER, GuiIcons.secondary(Material.CHEST,
                        "Fouiller",
                        fouillerTip))
                .item(SLOT_PORTER, GuiIcons.primary(Material.LEAD,
                        "Porter",
                        "&a" + porterTip,
                        "Re-clique pour la déposer."))
                .item(SLOT_CLOSE, GuiIcons.closeButton())
                .fillEmpty()
                .open(viewer);
    }
}
