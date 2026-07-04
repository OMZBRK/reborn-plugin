package com.reborn.shinobicore.medic.gui;

import com.reborn.shinobicore.ShinobiCore;
import com.reborn.shinobicore.character.gui.GuiBuilder;
import com.reborn.shinobicore.character.gui.GuiIcons;
import com.reborn.shinobicore.character.gui.GuiTitles;
import com.reborn.shinobicore.ko.injury.Injury;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

/**
 * The "drop medicines + validate" screen for one specific injury.
 *
 * <h2>Layout (3-row chest)</h2>
 * <pre>
 * row 0 |  free drop area                  (slots 0..8)
 * row 1 |  free drop area                  (slots 9..17)
 * row 2 |  [Annuler]   ......   [Valider]  (slot 18 + 26)
 * </pre>
 *
 * <p>No recipe ghosts, no help button. The medic must remember (or
 * consult their copy of "Les Blessures Majeures") which medicines to
 * apply. Drop them anywhere in the top 18 slots, click Valider to
 * launch the application minigame.
 *
 * <p>Click filtering lives in {@code GuiListener.handleTreatmentClick}:
 * slots 0-17 (the drop area) and the player's own inventory accept
 * free movement; the bottom row is locked except for the two button
 * slots. ESC-close refunds whatever's in the drop area via
 * {@code GuiListener.onClose}.
 */
public final class TreatmentGui implements GuiBuilder.HolderInventoryBound {

    public static final int SLOT_CANCEL   = 18;
    public static final int SLOT_VALIDATE = 26;
    /** Inclusive range of free-drop slots — rows 0 and 1. */
    public static final int DROP_FROM = 0;
    public static final int DROP_TO   = 17;
    /** Inclusive range of the bottom-row decorative fillers between
     *  Annuler (18) and Valider (26). Cancelled on click. */
    public static final int FILLER_FROM = 19;
    public static final int FILLER_TO   = 25;

    private final SoignerGui.Target target;
    private final UUID              targetId;
    private final UUID              injuryId;
    /** True once Valider or Annuler has consumed the strip; on ESC
     *  close we use this to decide whether to refund. */
    private boolean stripConsumed;
    private Inventory inventory;

    private TreatmentGui(SoignerGui.Target target, UUID targetId, UUID injuryId) {
        this.target   = target;
        this.targetId = targetId;
        this.injuryId = injuryId;
    }

    public SoignerGui.Target target()       { return target; }
    public UUID              targetId()     { return targetId; }
    public UUID              injuryId()     { return injuryId; }
    public boolean           stripConsumed(){ return stripConsumed; }
    public void              markStripConsumed() { this.stripConsumed = true; }
    @Override public Inventory getInventory() { return inventory; }
    @Override public void bindInventory(Inventory inv) { this.inventory = inv; }

    /* ----------------------------------------------------------- open */

    public static void open(Player viewer, ShinobiCore plugin,
                            SoignerGui.Target target, UUID targetId,
                            Injury injury) {
        TreatmentGui holder = new TreatmentGui(target, targetId, injury.id());
        GuiBuilder b = GuiBuilder.of(holder, 3)
                .title(GuiTitles.framed("Soin — " + injury.type().label()));

        b.item(SLOT_CANCEL, GuiIcons.destructive(Material.BARRIER,
                "Annuler",
                "&cFerme la fenêtre et te rend les médicaments."));
        b.item(SLOT_VALIDATE, GuiIcons.primary(Material.LIME_WOOL,
                "Valider",
                "&aLance le rituel d'application."));
        // Visual fillers between the two buttons so the bottom row
        // reads as a contained nav strip rather than empty space.
        for (int s = FILLER_FROM; s <= FILLER_TO; s++) {
            b.item(s, GuiIcons.filler());
        }
        b.open(viewer);
    }

    /* ----------------------------------------------------------- helpers */

    /** Snapshot of the items currently sitting in the drop area, in
     *  slot order. Used by Valider to verify the recipe + by Annuler
     *  / ESC-close to refund. */
    public ItemStack[] snapshotDropStrip() {
        if (inventory == null) return new ItemStack[0];
        ItemStack[] out = new ItemStack[DROP_TO - DROP_FROM + 1];
        for (int i = 0; i < out.length; i++) {
            ItemStack s = inventory.getItem(DROP_FROM + i);
            out[i] = (s == null || s.getType().isAir()) ? null : s.clone();
        }
        return out;
    }

    /** Wipe the drop area — used after the medic has either validated
     *  (items consumed by the applier) or cancelled (we hand items
     *  back via the player's inventory directly). */
    public void clearDropStrip() {
        if (inventory == null) return;
        for (int i = DROP_FROM; i <= DROP_TO; i++) {
            inventory.setItem(i, null);
        }
    }
}
