package com.reborn.shinobicore.ko.gui;

import com.reborn.shinobicore.ShinobiCore;
import com.reborn.shinobicore.backpack.Backpack;
import com.reborn.shinobicore.backpack.BackpackItem;
import com.reborn.shinobicore.character.gui.GuiBuilder;
import com.reborn.shinobicore.character.gui.GuiIcons;
import com.reborn.shinobicore.character.gui.GuiTitles;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

import java.util.UUID;

/**
 * Loot UI for a KO target.
 *
 * <p>Layout (6 rows, 54 slots):
 * <pre>
 * row 0 |  hotbar 0..8                                   (slots 0..8)
 * rows 1-3 | main inventory 9..35                        (slots 9..35)
 * row 4 |  helm chest legs boots offhand   |  sac slot   (slots 36..44)
 * row 5 |  decoration / close                            (slots 45..53)
 * </pre>
 *
 * <p>The looter can freely take, swap, or insert items. When the GUI
 * closes, every slot that maps to a target source (main, armor,
 * offhand) is written straight back to the target's
 * {@link PlayerInventory}.
 *
 * <p>The "Sac" slot at column 5 of row 4 is special: clicking it
 * opens the existing {@code BackpackGui} on the target's equipped
 * backpack (if any). Backpack persistence is handled by
 * {@code BackpackListener} on its own close-sync, so we don't need to
 * round-trip the contents through this GUI.
 *
 * <p>Click handling lives in {@code GuiListener}. This class is just
 * the holder + open() factory.
 */
public final class FouillerGui implements GuiBuilder.HolderInventoryBound {

    /** Where the equipped sac icon sits. Click it to dive into the sac. */
    public static final int SLOT_SAC   = 41; // row 4, col 5
    public static final int SLOT_CLOSE = 53; // bottom-right

    /** Maps GUI slot 0..35 → target inventory slot 0..35 (main). */
    public static final int MAIN_OFFSET = 0;

    /** Armor slot positions in our chest layout. */
    public static final int SLOT_HELM  = 36;
    public static final int SLOT_CHEST = 37;
    public static final int SLOT_LEGS  = 38;
    public static final int SLOT_BOOTS = 39;
    public static final int SLOT_OFFH  = 40;

    private final UUID targetPlayerId;
    private Inventory inventory;

    private FouillerGui(UUID targetPlayerId) {
        this.targetPlayerId = targetPlayerId;
    }

    public UUID targetPlayerId()              { return targetPlayerId; }
    @Override public Inventory getInventory() { return inventory; }
    @Override public void bindInventory(Inventory inv) { this.inventory = inv; }

    public static void open(Player viewer, ShinobiCore plugin, UUID targetPlayerId) {
        Player target = Bukkit.getPlayer(targetPlayerId);
        if (target == null) {
            viewer.sendMessage(net.kyori.adventure.text.Component.text(
                    "La cible n'est plus connectée.",
                    net.kyori.adventure.text.format.NamedTextColor.RED));
            return;
        }
        FouillerGui holder = new FouillerGui(targetPlayerId);
        PlayerInventory inv = target.getInventory();
        ItemStack[] storage = inv.getStorageContents();

        GuiBuilder b = GuiBuilder.of(holder, 6)
                .title(GuiTitles.framed("Fouiller — " + target.getName()));

        // Main + hotbar.
        for (int i = 0; i < 36 && i < storage.length; i++) {
            if (storage[i] != null && !storage[i].getType().isAir()) {
                b.item(i, storage[i].clone());
            }
        }

        // Armor.
        ItemStack[] armor = inv.getArmorContents();
        // getArmorContents(): [boots, legs, chest, helm].
        if (armor.length > 0 && armor[0] != null && !armor[0].getType().isAir()) b.item(SLOT_BOOTS, armor[0].clone());
        if (armor.length > 1 && armor[1] != null && !armor[1].getType().isAir()) b.item(SLOT_LEGS,  armor[1].clone());
        if (armor.length > 2 && armor[2] != null && !armor[2].getType().isAir()) b.item(SLOT_CHEST, armor[2].clone());
        if (armor.length > 3 && armor[3] != null && !armor[3].getType().isAir()) b.item(SLOT_HELM,  armor[3].clone());

        // Offhand.
        ItemStack off = inv.getItemInOffHand();
        if (off != null && !off.getType().isAir()) {
            b.item(SLOT_OFFH, off.clone());
        }

        // Sac indicator. The chest piece IS the equipped backpack
        // (we store it in the chest armor slot when the player equips
        // a sac), so we show a pretty icon next to it that opens the
        // BackpackGui when clicked.
        ItemStack chest = (armor.length > 2) ? armor[2] : null;
        UUID equippedBp = chest != null ? BackpackItem.idOf(plugin, chest) : null;
        if (equippedBp != null) {
            Backpack bp = plugin.backpacks().get(equippedBp);
            if (bp != null) {
                b.item(SLOT_SAC, GuiIcons.secondary(Material.CHEST,
                        "Ouvrir le sac",
                        "&e" + bp.size().displayName() + " — " + equippedBp.toString().substring(0, 6),
                        "&7Clique pour fouiller le contenu."));
            }
        } else {
            b.item(SLOT_SAC, GuiIcons.nav(Material.STRUCTURE_VOID,
                    "Pas de sac",
                    "&7La cible ne porte pas de sac."));
        }

        b.item(SLOT_CLOSE, GuiIcons.closeButton())
         .open(viewer);
    }

    /* ----------------------------------------- write-back on close */

    /** Called by GuiListener.onInventoryClose. Walks every mapped slot
     *  and pushes the current contents back to the target's inventory.
     *  Items the looter has taken (now absent here) are removed from
     *  the source by this overwrite, items inserted are added. */
    public void writeBackTo(Player target) {
        if (target == null || !target.isOnline() || inventory == null) return;
        PlayerInventory inv = target.getInventory();

        // Main + hotbar.
        ItemStack[] main = new ItemStack[36];
        for (int i = 0; i < 36; i++) {
            ItemStack s = inventory.getItem(i);
            main[i] = (s != null && !s.getType().isAir()) ? s.clone() : null;
        }
        inv.setStorageContents(main);

        // Armor — getArmorContents expects [boots, legs, chest, helm].
        ItemStack[] armor = new ItemStack[4];
        armor[0] = nullIfAir(inventory.getItem(SLOT_BOOTS));
        armor[1] = nullIfAir(inventory.getItem(SLOT_LEGS));
        armor[2] = nullIfAir(inventory.getItem(SLOT_CHEST));
        armor[3] = nullIfAir(inventory.getItem(SLOT_HELM));
        inv.setArmorContents(armor);

        // Offhand.
        inv.setItemInOffHand(nullIfAir(inventory.getItem(SLOT_OFFH)));
    }

    private static ItemStack nullIfAir(ItemStack s) {
        return (s == null || s.getType().isAir()) ? null : s.clone();
    }
}
