package com.reborn.shinobicore.character.gui;

import com.reborn.shinobicore.ShinobiCore;
import com.reborn.shinobicore.character.Affinity;
import com.reborn.shinobicore.character.ChakraAffinity;
import com.reborn.shinobicore.character.CharacterDisplay;
import com.reborn.shinobicore.character.CharacterManager;
import com.reborn.shinobicore.character.Clan;
import com.reborn.shinobicore.character.LevelTable;
import com.reborn.shinobicore.character.NinjaArt;
import com.reborn.shinobicore.character.RencontrerManager;
import com.reborn.shinobicore.character.ShinobiCharacter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.InventoryHolder;

import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Routes clicks inside ShinobiCore GUIs.
 *
 * <p>The four text/number slots (Name, Clan, Age, Size) close the GUI and use
 * {@link ChatInputManager} to prompt the player in chat, then re-open the
 * editor with the new value applied.
 *
 * <p>The Leaf Test button opens its own dedicated {@link LeafTestGui}, which
 * rolls random elemental affinities into up to three slots per character.
 */
public class GuiListener implements Listener {

    private final ShinobiCore plugin;

    public GuiListener(ShinobiCore plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        InventoryHolder holder = e.getInventory().getHolder();

        if (holder instanceof CharacterListGui list) {
            handleListClick(e, list);
            return;
        }
        if (holder instanceof CharacterEditGui edit) {
            handleEditInventoryClick(e, edit);
            return;
        }
        if (holder instanceof LeafTestGui leaf) {
            handleLeafClick(e, leaf);
            return;
        }
        if (holder instanceof ClanPickerGui clanPicker) {
            handleClanPickerClick(e, clanPicker);
            return;
        }
        if (holder instanceof RencontrerRootGui root) {
            handleRencontrerRoot(e, root);
            return;
        }
        if (holder instanceof GiveNameGui give) {
            handleGiveName(e, give);
            return;
        }
        if (holder instanceof GiveNickPickerGui picker) {
            handleGiveNickPicker(e, picker);
            return;
        }
        if (holder instanceof GiveTargetGui target) {
            handleGiveTarget(e, target);
            return;
        }
        if (holder instanceof NameRequestGui req) {
            handleNameRequest(e, req);
            return;
        }
        if (holder instanceof com.reborn.shinobicore.ko.gui.KoActionGui koAction) {
            handleKoAction(e, koAction);
            return;
        }
        if (holder instanceof com.reborn.shinobicore.ko.gui.EtatGui etat) {
            // Read-only view — cancel everything, no exit handling
            // beyond closing.
            e.setCancelled(true);
            if (e.getRawSlot() == com.reborn.shinobicore.ko.gui.EtatGui.SLOT_CLOSE
                    && e.getWhoClicked() instanceof Player vw) {
                vw.closeInventory();
            }
            return;
        }
        if (holder instanceof com.reborn.shinobicore.ko.gui.FouillerGui fouille) {
            handleFouiller(e, fouille);
            return;
        }
        if (holder instanceof com.reborn.shinobicore.medic.gui.SoignerGui soigner) {
            handleSoignerClick(e, soigner);
            return;
        }
        if (holder instanceof com.reborn.shinobicore.medic.gui.BodyPartInjuryListGui list) {
            handleInjuryListClick(e, list);
            return;
        }
        if (holder instanceof com.reborn.shinobicore.medic.gui.TreatmentGui treat) {
            handleTreatmentClick(e, treat);
            return;
        }
        // (Jutsu GUI click handlers removed — owned by ShinobiAbilities.)
    }

    /* ============================================================ /soigner */

    private void handleSoignerClick(InventoryClickEvent e,
                                    com.reborn.shinobicore.medic.gui.SoignerGui gui) {
        e.setCancelled(true);
        if (!(e.getWhoClicked() instanceof Player viewer)) return;
        int slot = e.getRawSlot();
        if (slot == com.reborn.shinobicore.medic.gui.SoignerGui.SLOT_CLOSE) {
            viewer.closeInventory();
            return;
        }
        com.reborn.shinobicore.ko.injury.BodyPart part = gui.bodyPartAt(slot);
        if (part == null) return; // empty / decorative slot

        // Re-fetch injuries on this body part live so we don't act on
        // a stale snapshot. The list is sorted worst-first.
        java.util.List<com.reborn.shinobicore.ko.injury.Injury> partInjuries =
                injuriesOnPart(gui.target(), gui.targetId(), part);
        if (partInjuries.isEmpty()) return;

        // Single injury → straight to TreatmentGui (skip the list).
        if (partInjuries.size() == 1) {
            openTreatmentOrError(viewer, gui.target(), gui.targetId(),
                    partInjuries.get(0));
            return;
        }
        // Multiple → list view so the medic can pick.
        com.reborn.shinobicore.medic.gui.BodyPartInjuryListGui.open(
                viewer, gui.target(), gui.targetId(), part, partInjuries);
    }

    private void handleInjuryListClick(InventoryClickEvent e,
                                       com.reborn.shinobicore.medic.gui.BodyPartInjuryListGui gui) {
        e.setCancelled(true);
        if (!(e.getWhoClicked() instanceof Player viewer)) return;
        int slot = e.getRawSlot();
        // Close button is the last slot in the chest portion.
        int chestSize = e.getInventory().getSize();
        if (slot == chestSize - 1) {
            viewer.closeInventory();
            return;
        }
        UUID injuryId = gui.injuryAt(slot);
        if (injuryId == null) return; // empty / filler

        com.reborn.shinobicore.ko.injury.Injury injury = lookupInjury(
                gui.target(), gui.targetId(), injuryId);
        if (injury == null) {
            viewer.sendMessage(Component.text(
                    "Cette blessure n'existe plus.", NamedTextColor.RED));
            return;
        }
        openTreatmentOrError(viewer, gui.target(), gui.targetId(), injury);
    }

    /** Open {@link com.reborn.shinobicore.medic.gui.TreatmentGui} for
     *  {@code injury}, or send the cooldown / missing message and
     *  bail. Used by both the silhouette click (single-injury path)
     *  and the list-row click. */
    private void openTreatmentOrError(Player viewer,
                                      com.reborn.shinobicore.medic.gui.SoignerGui.Target target,
                                      UUID targetId,
                                      com.reborn.shinobicore.ko.injury.Injury injury) {
        if (!injury.isHealable()) {
            viewer.sendMessage(Component.text(
                    "Cette blessure est encore en convalescence. "
                            + "Reviens dans "
                            + formatCooldownFr(injury.cooldownRemainingMillis())
                            + ".",
                    NamedTextColor.RED));
            return;
        }
        com.reborn.shinobicore.medic.gui.TreatmentGui.open(
                viewer, plugin, target, targetId, injury);
    }

    /** Live read of every <em>visible</em> injury on {@code part}
     *  for the given target. Hidden injuries are skipped so the
     *  click-routing matches what the medic sees in the silhouette. */
    private java.util.List<com.reborn.shinobicore.ko.injury.Injury> injuriesOnPart(
            com.reborn.shinobicore.medic.gui.SoignerGui.Target target,
            UUID targetId,
            com.reborn.shinobicore.ko.injury.BodyPart part) {
        java.util.List<com.reborn.shinobicore.ko.injury.Injury> out =
                new java.util.ArrayList<>();
        if (target == com.reborn.shinobicore.medic.gui.SoignerGui.Target.PLAYER) {
            ShinobiCharacter c = plugin.characters().getActive(targetId);
            if (c != null) {
                for (var i : c.injuries()) {
                    if (i.hidden()) continue;
                    if (i.bodyPart() == part) out.add(i);
                }
            }
        } else {
            for (var d : plugin.dummies().all()) {
                if (!d.id().equals(targetId)) continue;
                for (var i : d.injuries()) {
                    if (i.hidden()) continue;
                    if (i.bodyPart() == part) out.add(i);
                }
                break;
            }
        }
        return out;
    }

    /** Live lookup of one injury by id across player or dummy. */
    private com.reborn.shinobicore.ko.injury.Injury lookupInjury(
            com.reborn.shinobicore.medic.gui.SoignerGui.Target target,
            UUID targetId, UUID injuryId) {
        if (target == com.reborn.shinobicore.medic.gui.SoignerGui.Target.PLAYER) {
            ShinobiCharacter c = plugin.characters().getActive(targetId);
            if (c == null) return null;
            for (var i : c.injuries()) if (i.id().equals(injuryId)) return i;
            return null;
        }
        for (var d : plugin.dummies().all()) {
            if (!d.id().equals(targetId)) continue;
            for (var i : d.injuries()) if (i.id().equals(injuryId)) return i;
            return null;
        }
        return null;
    }

    private static String formatCooldownFr(long millis) {
        long secs = millis / 1000L;
        if (secs >= 3600) {
            long h  = secs / 3600;
            long mm = (secs % 3600) / 60;
            return mm == 0 ? h + " h" : h + " h " + mm + " min";
        }
        if (secs >= 60) {
            long mm = secs / 60;
            long ss = secs % 60;
            return ss == 0 ? mm + " min" : mm + " min " + ss + " s";
        }
        return secs + " s";
    }

    /* =========================================================== /soigner: treat */

    private void handleTreatmentClick(InventoryClickEvent e,
                                      com.reborn.shinobicore.medic.gui.TreatmentGui gui) {
        if (!(e.getWhoClicked() instanceof Player viewer)) return;
        int slot = e.getRawSlot();
        int chestSize = e.getInventory().getSize();

        // Player's own inventory rows (raw slot >= chestSize) — full
        // pass-through so shift-click + drag from inventory works.
        if (slot >= chestSize) return;

        // Drop area (rows 0+1) — fully free movement.
        if (slot >= com.reborn.shinobicore.medic.gui.TreatmentGui.DROP_FROM
                && slot <= com.reborn.shinobicore.medic.gui.TreatmentGui.DROP_TO) {
            return;
        }

        // Bottom-row buttons + decorative fillers.
        switch (slot) {
            case com.reborn.shinobicore.medic.gui.TreatmentGui.SLOT_CANCEL -> {
                e.setCancelled(true);
                org.bukkit.inventory.ItemStack[] strip = gui.snapshotDropStrip();
                gui.clearDropStrip();
                gui.markStripConsumed();
                viewer.closeInventory();
                refundStrip(viewer, strip);
            }
            case com.reborn.shinobicore.medic.gui.TreatmentGui.SLOT_VALIDATE -> {
                e.setCancelled(true);
                org.bukkit.inventory.ItemStack[] strip = gui.snapshotDropStrip();
                gui.clearDropStrip();
                gui.markStripConsumed();
                viewer.closeInventory();
                plugin.medicApplier().run(viewer, gui.target(),
                        gui.targetId(), gui.injuryId(), strip);
            }
            default -> e.setCancelled(true); // fillers
        }
    }

    private static void refundStrip(Player viewer,
                                    org.bukkit.inventory.ItemStack[] strip) {
        for (org.bukkit.inventory.ItemStack s : strip) {
            if (s == null) continue;
            var leftover = viewer.getInventory().addItem(s);
            for (org.bukkit.inventory.ItemStack stuck : leftover.values()) {
                viewer.getWorld().dropItemNaturally(
                        viewer.getLocation(), stuck);
            }
        }
    }

    /* ======================================================== KO action menu */

    private void handleKoAction(InventoryClickEvent e,
                                com.reborn.shinobicore.ko.gui.KoActionGui gui) {
        e.setCancelled(true);
        if (!(e.getWhoClicked() instanceof Player viewer)) return;
        if (gui.target() == com.reborn.shinobicore.ko.gui.KoActionGui.Target.DUMMY) {
            handleKoActionDummy(e, gui, viewer);
            return;
        }
        // Player path.
        UUID targetId = gui.targetPlayerId();
        Player target = plugin.getServer().getPlayer(targetId);
        if (target == null || !plugin.ko().isKo(targetId)) {
            viewer.sendMessage(Component.text(
                    "La cible n'est plus KO.", NamedTextColor.RED));
            viewer.closeInventory();
            return;
        }
        ShinobiCharacter targetChar = plugin.characters().getActive(targetId);

        String tName = targetChar != null ? targetChar.name() : target.getName();
        switch (e.getRawSlot()) {
            case com.reborn.shinobicore.ko.gui.KoActionGui.SLOT_ETAT -> {
                viewer.closeInventory();
                com.reborn.shinobicore.ko.gui.EtatGui.open(viewer, targetId, targetChar);
                com.reborn.shinobicore.character.AutoMe.broadcast(plugin, viewer,
                        "examine attentivement la silhouette de " + tName + ".");
            }
            case com.reborn.shinobicore.ko.gui.KoActionGui.SLOT_FOUILLER -> {
                viewer.closeInventory();
                com.reborn.shinobicore.ko.gui.FouillerGui.open(viewer, plugin, targetId);
                com.reborn.shinobicore.character.AutoMe.broadcast(plugin, viewer,
                        "fouille les affaires de " + tName + ".");
            }
            case com.reborn.shinobicore.ko.gui.KoActionGui.SLOT_PORTER -> {
                viewer.closeInventory();
                if (!plugin.porter().carry(viewer, target)) {
                    viewer.sendMessage(Component.text(
                            "Impossible de porter cette personne maintenant.",
                            NamedTextColor.RED));
                }
            }
            case com.reborn.shinobicore.ko.gui.KoActionGui.SLOT_TUER -> {
                viewer.closeInventory();
                plugin.killRequests().request(viewer, target);
            }
            case com.reborn.shinobicore.ko.gui.KoActionGui.SLOT_CLOSE ->
                    viewer.closeInventory();
            default -> { /* filler */ }
        }
    }

    /** Click handlers when the target is a training dummy. État opens
     *  the silhouette directly off the dummy's injury list; Porter
     *  mounts the Villager on the viewer; Tuer + Fouiller emit
     *  "non applicable" since dummies have no kill flow / no inventory. */
    private void handleKoActionDummy(InventoryClickEvent e,
                                     com.reborn.shinobicore.ko.gui.KoActionGui gui,
                                     Player viewer) {
        com.reborn.shinobicore.dummy.Dummy d = null;
        for (com.reborn.shinobicore.dummy.Dummy candidate : plugin.dummies().all()) {
            if (candidate.id().equals(gui.targetId())) {
                d = candidate;
                break;
            }
        }
        if (d == null) {
            viewer.sendMessage(Component.text(
                    "Cette dummy n'existe plus.", NamedTextColor.RED));
            viewer.closeInventory();
            return;
        }
        switch (e.getRawSlot()) {
            case com.reborn.shinobicore.ko.gui.KoActionGui.SLOT_ETAT -> {
                viewer.closeInventory();
                com.reborn.shinobicore.ko.gui.EtatGui.openForDummy(viewer, d);
                com.reborn.shinobicore.character.AutoMe.broadcast(plugin, viewer,
                        "examine attentivement la silhouette de " + d.name() + ".");
            }
            case com.reborn.shinobicore.ko.gui.KoActionGui.SLOT_PORTER -> {
                viewer.closeInventory();
                org.bukkit.entity.Entity ent =
                        d.entityId() != null
                                ? plugin.getServer().getEntity(d.entityId()) : null;
                if (ent == null) {
                    viewer.sendMessage(Component.text(
                            "L'entité de cette dummy n'est pas chargée.",
                            NamedTextColor.RED));
                    return;
                }
                // Mount the dummy entity on the viewer. Same shape as
                // PorterManager.carry but accepting any LivingEntity
                // — sneak to drop is handled by PorterManager's
                // existing PlayerToggleSneakEvent, but that lookup
                // is keyed by carrier UUID so we still need to
                // de-mount on demand. Simpler: do a direct passenger
                // attach here; PlayerQuitEvent / DummyListener will
                // pop it on world unload.
                if (viewer.getPassengers().contains(ent)) {
                    viewer.removePassenger(ent);
                    viewer.sendMessage(Component.text(
                            "Tu déposes la dummy.", NamedTextColor.GRAY));
                } else {
                    viewer.addPassenger(ent);
                    viewer.sendMessage(Component.text(
                            "Tu portes la dummy. Shift ou /sc drop pour la déposer.",
                            NamedTextColor.GRAY));
                }
            }
            case com.reborn.shinobicore.ko.gui.KoActionGui.SLOT_FOUILLER -> {
                viewer.sendMessage(Component.text(
                        "Une dummy n'a pas d'inventaire.", NamedTextColor.GRAY));
                viewer.closeInventory();
            }
            case com.reborn.shinobicore.ko.gui.KoActionGui.SLOT_TUER -> {
                viewer.sendMessage(Component.text(
                        "Pour supprimer une dummy : /dummy delete " + d.name(),
                        NamedTextColor.GRAY));
                viewer.closeInventory();
            }
            case com.reborn.shinobicore.ko.gui.KoActionGui.SLOT_CLOSE ->
                    viewer.closeInventory();
            default -> { /* filler */ }
        }
    }

    /* ============================================================ Fouiller */

    private void handleFouiller(InventoryClickEvent e,
                                com.reborn.shinobicore.ko.gui.FouillerGui gui) {
        // Looter can freely move items between their inventory and the
        // KO body's; only the SLOT_SAC tile and SLOT_CLOSE need special
        // handling. The write-back to the target's inventory happens
        // on the InventoryCloseEvent (see onInventoryClose below).
        if (!(e.getWhoClicked() instanceof Player viewer)) return;
        int raw = e.getRawSlot();
        if (raw == com.reborn.shinobicore.ko.gui.FouillerGui.SLOT_SAC) {
            e.setCancelled(true);
            // Open the equipped backpack of the KO target via the
            // existing BackpackGui — keep the loot model unified.
            UUID targetId = gui.targetPlayerId();
            Player target = plugin.getServer().getPlayer(targetId);
            if (target == null) return;
            org.bukkit.inventory.ItemStack chest =
                    target.getInventory().getChestplate();
            if (chest == null) return;
            UUID bpId = com.reborn.shinobicore.backpack.BackpackItem
                    .idOf(plugin, chest);
            if (bpId == null) return;
            com.reborn.shinobicore.backpack.Backpack bp = plugin.backpacks().get(bpId);
            if (bp != null) {
                // Sync the in-memory write-back BEFORE we leave this
                // GUI, so the looter doesn't lose the items they
                // already shuffled here.
                gui.writeBackTo(target);
                com.reborn.shinobicore.backpack.BackpackGui.open(viewer, plugin, bp);
            }
            return;
        }
        if (raw == com.reborn.shinobicore.ko.gui.FouillerGui.SLOT_CLOSE) {
            e.setCancelled(true);
            viewer.closeInventory();
            return;
        }
        // Otherwise allow free shuffling. If the click pulls an item
        // OUT of the chest portion (slot < chest size, action takes
        // the item), emit an auto /me so onlookers see the medic
        // grab something off the body.
        int chestSize = e.getInventory().getSize();
        if (raw < chestSize) {
            org.bukkit.inventory.ItemStack picked = e.getCurrentItem();
            org.bukkit.event.inventory.InventoryAction act = e.getAction();
            boolean isPickup = act == org.bukkit.event.inventory.InventoryAction.MOVE_TO_OTHER_INVENTORY
                    || act == org.bukkit.event.inventory.InventoryAction.PICKUP_ALL
                    || act == org.bukkit.event.inventory.InventoryAction.PICKUP_HALF
                    || act == org.bukkit.event.inventory.InventoryAction.PICKUP_ONE
                    || act == org.bukkit.event.inventory.InventoryAction.PICKUP_SOME
                    || act == org.bukkit.event.inventory.InventoryAction.HOTBAR_SWAP
                    || act == org.bukkit.event.inventory.InventoryAction.HOTBAR_MOVE_AND_READD;
            if (isPickup && picked != null && !picked.getType().isAir()) {
                Player tgt = plugin.getServer().getPlayer(gui.targetPlayerId());
                String tgtName;
                if (tgt != null) {
                    ShinobiCharacter tc = plugin.characters().getActive(tgt.getUniqueId());
                    tgtName = tc != null ? tc.name() : tgt.getName();
                } else {
                    tgtName = "la cible";
                }
                String itemName = readableItemName(picked);
                com.reborn.shinobicore.character.AutoMe.broadcast(plugin, viewer,
                        "prend " + itemName + " dans les affaires de " + tgtName + ".");
            }
        }
    }

    /** Best-effort French label for an arbitrary item — uses the
     *  custom display name when set, falls back to the material's
     *  enum name lower-cased and underscore-stripped. */
    private static String readableItemName(org.bukkit.inventory.ItemStack item) {
        if (item == null) return "un objet";
        if (item.hasItemMeta() && item.getItemMeta().hasDisplayName()) {
            net.kyori.adventure.text.Component dn = item.getItemMeta().displayName();
            if (dn != null) {
                String plain = net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer
                        .plainText().serialize(dn).trim();
                if (!plain.isEmpty()) return plain;
            }
        }
        return item.getType().name().toLowerCase().replace('_', ' ');
    }


    /* ------------------------------------------------------- select / edit list */

    private void handleListClick(InventoryClickEvent e, CharacterListGui list) {
        e.setCancelled(true);
        if (!(e.getWhoClicked() instanceof Player viewer)) return;
        UUID charId = list.characterIdAt(e.getRawSlot());
        if (charId == null) return;

        Optional<ShinobiCharacter> opt = plugin.characters().findById(list.ownerId(), charId);
        if (opt.isEmpty()) return;
        ShinobiCharacter c = opt.get();

        switch (list.action()) {
            case SELECT -> {
                if (c.dead()) {
                    viewer.sendMessage(Component.text(
                            "Ce personnage est mort. Demande à un staff de le ressusciter via /character edit.",
                            NamedTextColor.RED));
                    return;
                }
                viewer.closeInventory();
                plugin.characters().setActive(viewer, c);
                viewer.sendMessage(Component.text("Tu joues maintenant " + c.name() + ".", NamedTextColor.GREEN));
            }
            case EDIT -> CharacterEditGui.open(viewer, c);
        }
    }

    /* --------------------------------------------------------------- editor */

    private void handleEditInventoryClick(InventoryClickEvent e, CharacterEditGui edit) {
        e.setCancelled(true);
        if (!(e.getWhoClicked() instanceof Player viewer)) return;
        Optional<ShinobiCharacter> opt = plugin.characters()
                .findById(edit.ownerId(), edit.characterId());
        if (opt.isEmpty()) { viewer.closeInventory(); return; }
        handleEditClick(viewer, edit, opt.get(), e.getRawSlot(), e.getClick());
    }

    private void handleEditClick(Player viewer, CharacterEditGui gui,
                                 ShinobiCharacter c, int slot, ClickType click) {
        CharacterManager mgr = plugin.characters();

        switch (slot) {
            case CharacterEditGui.SLOT_NAME ->
                    askText(viewer, c, "What should the new name be?", raw -> {
                        String v = raw.trim();
                        if (v.isEmpty()) { msg(viewer, "Name can't be empty.", NamedTextColor.RED); return; }
                        if (mgr.findByName(c.ownerId(), v).isPresent()) {
                            msg(viewer, "That owner already has a character with that name.", NamedTextColor.RED);
                            return;
                        }
                        c.setName(v); mgr.save(c);
                        refreshNickname(viewer, c);
                        msg(viewer, "Name set to " + v, NamedTextColor.GREEN);
                    });

            case CharacterEditGui.SLOT_CLAN ->
                    // Opens the canonical-clan picker GUI instead of a chat
                    // prompt — prevents typo-fake clan names like "Uchihaa"
                    // from drifting into the save file. The picker also
                    // exposes an "Other..." button that falls back to the
                    // chat prompt, so staff can still type custom minor-clan
                    // names (e.g. Kaguya, Yuki) on a case-by-case basis.
                    ClanPickerGui.open(viewer, c);

            case CharacterEditGui.SLOT_AGE ->
                    askText(viewer, c, "What age should this character be? (whole number)", raw -> {
                        try {
                            int age = Integer.parseInt(raw.trim());
                            if (age < 0 || age > 1000) { msg(viewer, "Age must be 0-1000.", NamedTextColor.RED); return; }
                            c.setAge(age); mgr.save(c);
                            msg(viewer, "Age set to " + age, NamedTextColor.GREEN);
                        } catch (NumberFormatException ex) {
                            msg(viewer, "Not a number: " + raw, NamedTextColor.RED);
                        }
                    });

            case CharacterEditGui.SLOT_SIZE ->
                    askText(viewer, c, "What size? (decimal 0.25 - 4.0, e.g. 1.0 = normal)", raw -> {
                        try {
                            double v = Double.parseDouble(raw.trim());
                            if (v < 0.25 || v > 4.0) { msg(viewer, "Size must be 0.25-4.0.", NamedTextColor.RED); return; }
                            c.setSize(v); mgr.save(c);
                            applyIfActive(c);
                            msg(viewer, "Size set to " + v, NamedTextColor.GREEN);
                        } catch (NumberFormatException ex) {
                            msg(viewer, "Not a number: " + raw, NamedTextColor.RED);
                        }
                    });

            case CharacterEditGui.SLOT_ART -> {
                c.setNinjaArt(c.ninjaArt() == NinjaArt.TAIJUTSU ? NinjaArt.KENJUTSU : NinjaArt.TAIJUTSU);
                mgr.save(c);
                gui.render(c);
            }
            case CharacterEditGui.SLOT_AFFINITY -> {
                Affinity[] values = Affinity.values();
                c.setAffinity(values[(c.affinity().ordinal() + 1) % values.length]);
                mgr.save(c);
                applyIfActive(c);
                gui.render(c);
            }
            case CharacterEditGui.SLOT_ELEMENT -> {
                // Display-only in the editor. Route element edits to the Leaf
                // Test GUI so admins/players go through the same flow.
                LeafTestGui.open(viewer, c);
            }
            case CharacterEditGui.SLOT_RANK -> {
                c.setRank(c.rank().cycle());
                mgr.save(c);
                gui.render(c);
            }
            case CharacterEditGui.SLOT_LVL_UP -> {
                if (c.level() < LevelTable.MAX_LEVEL) {
                    c.setLevel(c.level() + 1);
                    mgr.save(c);
                    applyIfActive(c);
                    gui.render(c);
                }
            }
            case CharacterEditGui.SLOT_LVL_DOWN -> {
                if (c.level() > LevelTable.MIN_LEVEL) {
                    c.setLevel(c.level() - 1);
                    mgr.save(c);
                    applyIfActive(c);
                    gui.render(c);
                }
            }
            case CharacterEditGui.SLOT_LEAFTEST -> LeafTestGui.open(viewer, c);
            case CharacterEditGui.SLOT_ABILITIES -> {
                // (Encyclopedia / abilities GUI removed — the new
                // ShinobiAbilities plugin owns this. ShinobiCore now
                // ignores the click; staff use that plugin's commands.)
                viewer.sendMessage(Component.text(
                        "Géré par ShinobiAbilities (non installé).",
                        NamedTextColor.GRAY));
            }
            case CharacterEditGui.SLOT_DEATH -> {
                // Toggle the dead flag. Reviving also clears any
                // active KO state on the owner (in case the player is
                // still down). Killing forces them out of selection
                // but keeps the character data intact.
                boolean newState = !c.dead();
                c.setDead(newState);
                plugin.characterRepository().save(c);
                if (newState) {
                    plugin.ko().forceClear(c.ownerId());
                    viewer.sendMessage(Component.text(
                            c.name() + " est désormais marqué Mort.",
                            NamedTextColor.RED));
                } else {
                    plugin.ko().forceClear(c.ownerId());
                    viewer.sendMessage(Component.text(
                            c.name() + " est désormais ressuscité.",
                            NamedTextColor.GREEN));
                }
                gui.render(c);
                GuiSounds.accept(viewer);
            }
            case CharacterEditGui.SLOT_DELETE -> {
                if (click.isShiftClick()) {
                    mgr.delete(c.ownerId(), c.id());
                    viewer.closeInventory();
                    viewer.sendMessage(Component.text(c.name() + " supprimé.", NamedTextColor.RED));
                    GuiSounds.destructive(viewer);
                } else {
                    viewer.sendMessage(Component.text("Shift-clic pour confirmer la suppression.", NamedTextColor.YELLOW));
                    GuiSounds.error(viewer);
                }
            }
            default -> { /* filler / unused slots */ }
        }
    }

    /* --------------------------------------------------------------- leaf test */

    private void handleLeafClick(InventoryClickEvent e, LeafTestGui leaf) {
        e.setCancelled(true);
        if (!(e.getWhoClicked() instanceof Player viewer)) return;
        Optional<ShinobiCharacter> opt = plugin.characters()
                .findById(leaf.ownerId(), leaf.characterId());
        if (opt.isEmpty()) { viewer.closeInventory(); return; }
        ShinobiCharacter c = opt.get();

        int raw = e.getRawSlot();

        // Back button always works and always cancels any running spin.
        if (raw == LeafTestGui.SLOT_BACK) {
            leaf.cancelSpin();
            CharacterEditGui.open(viewer, c);
            return;
        }

        // Action slot: context-dependent (roll / stop / reroll).
        if (raw == LeafTestGui.SLOT_ACTION) {
            switch (leaf.state()) {
                case IDLE -> {
                    leaf.startSpin(c);
                    viewer.playSound(viewer.getLocation(),
                            Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 1.8f);
                }
                case SPINNING -> {
                    leaf.stopSpin(c);
                    viewer.playSound(viewer.getLocation(),
                            Sound.BLOCK_GRASS_BREAK, 1.0f, 1.2f);
                }
                case RESULTS -> {
                    if (leaf.canReroll()) {
                        leaf.startSpin(c);
                        viewer.playSound(viewer.getLocation(),
                                Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 1.6f);
                    } else {
                        viewer.sendMessage(Component.text(
                                "No more rerolls — pick one of the results.",
                                NamedTextColor.RED));
                    }
                }
                case LEVEL_LOCKED, COMPLETE -> { /* no-op */ }
            }
            return;
        }

        // Result slot click: only valid in RESULTS state.
        if (leaf.state() == LeafTestGui.State.RESULTS) {
            int reelIndex = switch (raw) {
                case LeafTestGui.SLOT_RESULT_1 -> 0;
                case LeafTestGui.SLOT_RESULT_2 -> 1;
                case LeafTestGui.SLOT_RESULT_3 -> 2;
                default -> -1;
            };
            if (reelIndex >= 0) {
                ChakraAffinity picked = leaf.results()[reelIndex];
                boolean ok = leaf.pickResult(reelIndex, c, () -> plugin.characters().save(c));
                if (ok && picked != null) {
                    viewer.sendMessage(Component.text(
                            "The leaf settles — " + picked.displayName() + " affinity awakened.",
                            NamedTextColor.GREEN));
                    viewer.playSound(viewer.getLocation(),
                            Sound.BLOCK_BEACON_ACTIVATE, 1.0f, 1.4f);
                }
            }
        }
    }

    /* --------------------------------------------------------------- clan picker */

    private void handleClanPickerClick(InventoryClickEvent e, ClanPickerGui gui) {
        e.setCancelled(true);
        if (!(e.getWhoClicked() instanceof Player viewer)) return;
        Optional<ShinobiCharacter> opt = plugin.characters()
                .findById(gui.ownerId(), gui.characterId());
        if (opt.isEmpty()) { viewer.closeInventory(); return; }
        ShinobiCharacter c = opt.get();
        CharacterManager mgr = plugin.characters();

        int raw = e.getRawSlot();

        // Close / cancel — no edit.
        if (raw == ClanPickerGui.SLOT_CLOSE) {
            CharacterEditGui.open(viewer, c);
            return;
        }

        // "Other..." — fall through to the legacy chat prompt so staff can
        // still type minor-clan names (Kaguya, Yuki, etc.) that aren't in
        // the canonical list.
        if (raw == ClanPickerGui.SLOT_OTHER) {
            askText(viewer, c, "Type the custom clan name in chat "
                            + "(or 'cancel' to abort):",
                    input -> {
                        String v = input.trim();
                        if (v.isEmpty()) {
                            msg(viewer, "Clan can't be empty.", NamedTextColor.RED);
                            return;
                        }
                        // If they typed a canonical clan name by mistake,
                        // normalise to the enum's display name so we don't
                        // store "uchiha" or "UCHIHA" inconsistently.
                        Clan canon = Clan.forName(v);
                        if (canon != null) v = canon.displayName();
                        c.setClan(v); mgr.save(c);
                        refreshNickname(viewer, c);
                        msg(viewer, "Clan set to " + v, NamedTextColor.GREEN);
                    });
            return;
        }

        // Canonical clan click.
        Clan picked = ClanPickerGui.clanAt(raw);
        if (picked == null) return;  // filler / out-of-layout click

        c.setClan(picked.displayName());
        mgr.save(c);
        refreshNickname(viewer, c);
        msg(viewer, "Clan set to " + picked.displayName(), NamedTextColor.GREEN);
        CharacterEditGui.open(viewer, c);
    }

    /** If {@code c} is somebody's ACTIVE character, push the new
     *  nickname to <em>their</em> display/tab/nameplate right away so
     *  name/clan edits land immediately — whether the editor is the
     *  owner or a staff member editing someone else's character. The
     *  target-lookup ensures {@link CharacterDisplay#apply} runs on the
     *  player who owns {@code c}, not on whoever clicked. */
    private void refreshNickname(Player viewer, ShinobiCharacter c) {
        ShinobiCharacter active = plugin.characters().getActive(c.ownerId());
        if (active == null || !active.id().equals(c.id())) return;
        Player target = plugin.getServer().getPlayer(c.ownerId());
        if (target != null && target.isOnline()) {
            com.reborn.shinobicore.character.CharacterDisplay.apply(target, c);
        }
    }

    /* /toggle GUI handler removed alongside the mobility system. */

    /** Inventory-close housekeeping. Two consumers:
     *  <ul>
     *    <li>Leaf Test spin task — cancel so the scheduler doesn't
     *        keep ticking against a dead GUI.</li>
     *    <li>Fouiller GUI — sync the chest contents back to the KO
     *        target's inventory so anything the looter shuffled lands.</li>
     *  </ul>
     */
    @EventHandler
    public void onClose(InventoryCloseEvent e) {
        if (e.getInventory().getHolder() instanceof LeafTestGui leaf) {
            leaf.cancelSpin();
        }
        if (e.getInventory().getHolder()
                instanceof com.reborn.shinobicore.ko.gui.FouillerGui gui) {
            Player target = plugin.getServer().getPlayer(gui.targetPlayerId());
            gui.writeBackTo(target);
        }
        // Treatment GUI: ESC-close refunds whatever is sitting in the
        // drop area, unless Annuler/Valider already consumed it.
        if (e.getInventory().getHolder()
                instanceof com.reborn.shinobicore.medic.gui.TreatmentGui treat) {
            if (!treat.stripConsumed()
                    && e.getPlayer() instanceof Player viewer) {
                org.bukkit.inventory.ItemStack[] strip = treat.snapshotDropStrip();
                treat.clearDropStrip();
                refundStrip(viewer, strip);
            }
        }
    }

    /* ====================================================== /rencontrer */

    private void handleRencontrerRoot(InventoryClickEvent e, RencontrerRootGui gui) {
        e.setCancelled(true);
        if (!(e.getWhoClicked() instanceof Player viewer)) return;
        switch (e.getRawSlot()) {
            case RencontrerRootGui.SLOT_GIVE -> {
                ShinobiCharacter giverChar = plugin.characters().getActive(viewer.getUniqueId());
                if (giverChar == null) {
                    viewer.closeInventory();
                    msg(viewer, "You need an active character to /rencontrer.", NamedTextColor.RED);
                    return;
                }
                plugin.rencontrer().startDraft(viewer.getUniqueId());
                GiveNameGui.open(viewer, giverChar);
            }
            case RencontrerRootGui.SLOT_ASK -> handleAskRayTrace(viewer);
            case RencontrerRootGui.SLOT_CLOSE -> viewer.closeInventory();
            default -> { /* filler */ }
        }
    }

    private void handleGiveName(InventoryClickEvent e, GiveNameGui gui) {
        e.setCancelled(true);
        if (!(e.getWhoClicked() instanceof Player viewer)) return;
        ShinobiCharacter giverChar = plugin.characters().getActive(viewer.getUniqueId());
        if (giverChar == null) { viewer.closeInventory(); return; }

        switch (e.getRawSlot()) {
            case GiveNameGui.SLOT_REAL -> {
                // Real-name give: null nickname on the draft = real name path.
                plugin.rencontrer().draftFor(viewer.getUniqueId()).nickname = null;
                GiveTargetGui.open(viewer, giverChar, null);
            }
            case GiveNameGui.SLOT_NICK -> GiveNickPickerGui.open(viewer, giverChar);
            case GiveNameGui.SLOT_BACK -> RencontrerRootGui.open(viewer, giverChar);
            default -> { /* filler */ }
        }
    }

    private void handleGiveNickPicker(InventoryClickEvent e, GiveNickPickerGui gui) {
        e.setCancelled(true);
        if (!(e.getWhoClicked() instanceof Player viewer)) return;
        ShinobiCharacter giverChar = plugin.characters().getActive(viewer.getUniqueId());
        if (giverChar == null) { viewer.closeInventory(); return; }

        int raw = e.getRawSlot();

        if (raw == GiveNickPickerGui.SLOT_BACK) {
            GiveNameGui.open(viewer, giverChar);
            return;
        }
        if (raw == GiveNickPickerGui.SLOT_CLOSE) {
            viewer.closeInventory();
            plugin.rencontrer().clearDraft(viewer.getUniqueId());
            return;
        }
        if (raw == GiveNickPickerGui.SLOT_TYPE) {
            // Close → chat prompt → on input, stash the nickname and
            // reopen GiveTargetGui. Blank / cancel re-opens the picker.
            plugin.chatInputs().prompt(viewer,
                    "Type the nickname you want to give (or 'cancel').",
                    raw2 -> {
                        String nick = raw2.trim();
                        if (nick.isEmpty()) {
                            msg(viewer, "Nickname can't be empty.", NamedTextColor.RED);
                            GiveNickPickerGui.open(viewer, giverChar);
                            return;
                        }
                        plugin.rencontrer().draftFor(viewer.getUniqueId()).nickname = nick;
                        GiveTargetGui.open(viewer, giverChar, nick);
                    },
                    () -> GiveNickPickerGui.open(viewer, giverChar));
            return;
        }

        String picked = gui.nickAt(raw);
        if (picked == null) return;  // filler
        // Saved-pool pick: stash and jump forward. No save-prompt fires for
        // already-saved nicknames.
        plugin.rencontrer().draftFor(viewer.getUniqueId()).nickname = picked;
        GiveTargetGui.open(viewer, giverChar, picked);
    }

    private void handleGiveTarget(InventoryClickEvent e, GiveTargetGui gui) {
        e.setCancelled(true);
        if (!(e.getWhoClicked() instanceof Player viewer)) return;
        ShinobiCharacter giverChar = plugin.characters().getActive(viewer.getUniqueId());
        if (giverChar == null) { viewer.closeInventory(); return; }

        RencontrerManager.GiveDraft draft = plugin.rencontrer().draftFor(viewer.getUniqueId());
        String pendingNick = draft.nickname;

        switch (e.getRawSlot()) {
            case GiveTargetGui.SLOT_FRONT -> {
                Player hit = rayTracePlayer(viewer, 10.0);
                if (hit == null) {
                    viewer.closeInventory();
                    msg(viewer, "No player in front of you (within 10 blocks).", NamedTextColor.RED);
                    GuiSounds.error(viewer);
                    plugin.rencontrer().clearDraft(viewer.getUniqueId());
                    return;
                }
                revealGive(viewer, giverChar, hit, pendingNick);
                viewer.closeInventory();
                GuiSounds.accept(viewer);
                plugin.rencontrer().clearDraft(viewer.getUniqueId());
            }
            case GiveTargetGui.SLOT_AROUND -> {
                int count = revealAround(viewer, giverChar, pendingNick, 10.0);
                viewer.closeInventory();
                if (count == 0) {
                    msg(viewer, "Nobody within 10 blocks to reveal to.", NamedTextColor.YELLOW);
                    GuiSounds.error(viewer);
                } else {
                    msg(viewer, "Revealed to " + count + " player(s).", NamedTextColor.GREEN);
                    GuiSounds.accept(viewer);
                }
                plugin.rencontrer().clearDraft(viewer.getUniqueId());
            }
            case GiveTargetGui.SLOT_BACK -> GiveNameGui.open(viewer, giverChar);
            case GiveTargetGui.SLOT_CLOSE -> {
                viewer.closeInventory();
                plugin.rencontrer().clearDraft(viewer.getUniqueId());
            }
            default -> { /* filler */ }
        }
    }

    private void handleNameRequest(InventoryClickEvent e, NameRequestGui gui) {
        e.setCancelled(true);
        if (!(e.getWhoClicked() instanceof Player target)) return;
        ShinobiCharacter targetChar = plugin.characters().getActive(target.getUniqueId());
        if (targetChar == null) { target.closeInventory(); return; }

        // Resolve the requester — prefer the manager's pending record so a
        // disconnect doesn't leave the GUI holding a stale UUID.
        RencontrerManager.NameRequest pending = plugin.rencontrer().peekRequest(target.getUniqueId());
        UUID requesterMc = pending != null ? pending.requesterMc() : gui.requesterMc();
        Player requester = requesterMc == null ? null : plugin.getServer().getPlayer(requesterMc);

        switch (e.getRawSlot()) {
            case NameRequestGui.SLOT_ACCEPT -> {
                plugin.rencontrer().consumeRequest(target.getUniqueId());
                target.closeInventory();
                if (requester == null || !requester.isOnline()) {
                    msg(target, "The requester has left.", NamedTextColor.RED);
                    return;
                }
                ShinobiCharacter requesterChar = plugin.characters().getActive(requester.getUniqueId());
                if (requesterChar == null) {
                    msg(target, "The requester has no active character.", NamedTextColor.RED);
                    return;
                }
                String display = CharacterDisplay.realNameString(targetChar);
                // Giver here is the TARGET (they gave their identity); no
                // save-prompt fires because real names aren't nicknames.
                plugin.rencontrer().reveal(targetChar, requesterChar, target, requester, display, false);
                GuiSounds.accept(target);
                GuiSounds.accept(requester);
            }
            case NameRequestGui.SLOT_ACCEPT_NICK -> {
                plugin.rencontrer().consumeRequest(target.getUniqueId());
                if (requester == null || !requester.isOnline()) {
                    target.closeInventory();
                    msg(target, "The requester has left.", NamedTextColor.RED);
                    return;
                }
                // Close GUI, prompt for nickname, then reveal.
                plugin.chatInputs().prompt(target,
                        "Type the nickname you want them to know you by (or 'cancel').",
                        raw -> {
                            String nick = raw.trim();
                            if (nick.isEmpty()) {
                                msg(target, "Nickname can't be empty.", NamedTextColor.RED);
                                return;
                            }
                            if (!requester.isOnline()) {
                                msg(target, "The requester has left.", NamedTextColor.RED);
                                return;
                            }
                            ShinobiCharacter requesterChar = plugin.characters().getActive(requester.getUniqueId());
                            if (requesterChar == null) {
                                msg(target, "The requester has no active character.", NamedTextColor.RED);
                                return;
                            }
                            plugin.rencontrer().reveal(targetChar, requesterChar, target, requester, nick, true);
                            GuiSounds.accept(target);
                            GuiSounds.accept(requester);
                        },
                        null);
            }
            case NameRequestGui.SLOT_DECLINE -> {
                plugin.rencontrer().consumeRequest(target.getUniqueId());
                target.closeInventory();
                msg(target, "Request declined.", NamedTextColor.GRAY);
                GuiSounds.decline(target);
                if (requester != null && requester.isOnline()) {
                    msg(requester, target.getName() + " declined to share their name.",
                            NamedTextColor.RED);
                    GuiSounds.decline(requester);
                }
            }
            default -> { /* filler */ }
        }
    }

    /* ----------------------------------------- /rencontrer helpers */

    /** Fire the "Ask for a name" flow: ray-trace a player in front of
     *  {@code viewer}, stash the request, and open the confirm GUI on them. */
    private void handleAskRayTrace(Player viewer) {
        ShinobiCharacter requesterChar = plugin.characters().getActive(viewer.getUniqueId());
        if (requesterChar == null) {
            viewer.closeInventory();
            msg(viewer, "You need an active character to /rencontrer.", NamedTextColor.RED);
            return;
        }
        Player target = rayTracePlayer(viewer, 10.0);
        viewer.closeInventory();
        if (target == null) {
            msg(viewer, "No player in front of you (within 10 blocks).", NamedTextColor.RED);
            return;
        }
        if (target.getUniqueId().equals(viewer.getUniqueId())) {
            msg(viewer, "That's you.", NamedTextColor.YELLOW);
            return;
        }
        ShinobiCharacter targetChar = plugin.characters().getActive(target.getUniqueId());
        if (targetChar == null) {
            msg(viewer, target.getName() + " has no active character.", NamedTextColor.YELLOW);
            return;
        }
        plugin.rencontrer().openRequest(viewer.getUniqueId(), target.getUniqueId());
        NameRequestGui.open(target, targetChar, viewer.getUniqueId(), viewer.getName());
        msg(viewer, "Request sent to " + target.getName() + ".", NamedTextColor.GREEN);
        // Target hears a bell — they're the one being asked to look up.
        target.playSound(target.getLocation(), Sound.BLOCK_NOTE_BLOCK_BELL, 0.7f, 1.6f);
        GuiSounds.navigate(viewer);
    }

    /** Ray-trace entities up to {@code maxDist} blocks from the player's
     *  eye along their look direction. Returns the first hit <b>player</b>
     *  (self-ignoring), or {@code null} if nothing qualifying is there. */
    private Player rayTracePlayer(Player viewer, double maxDist) {
        Location eye = viewer.getEyeLocation();
        var trace = viewer.getWorld().rayTraceEntities(
                eye, eye.getDirection(), maxDist,
                /* raySize */ 0.25,
                entity -> entity instanceof Player other
                        && !other.getUniqueId().equals(viewer.getUniqueId()));
        if (trace == null) return null;
        Entity hit = trace.getHitEntity();
        return hit instanceof Player p ? p : null;
    }

    /** Reveal the giver's identity to a single receiver. {@code nickname}
     *  null = real-name reveal. Updates the receiver's contact book,
     *  notifies both sides, optionally fires the save-prompt. */
    private void revealGive(Player giver, ShinobiCharacter giverChar,
                            Player receiver, String nickname) {
        if (receiver == null || !receiver.isOnline()) return;
        ShinobiCharacter receiverChar = plugin.characters().getActive(receiver.getUniqueId());
        if (receiverChar == null) {
            msg(giver, receiver.getName() + " has no active character.", NamedTextColor.YELLOW);
            return;
        }
        if (nickname == null) {
            String display = CharacterDisplay.realNameString(giverChar);
            plugin.rencontrer().reveal(giverChar, receiverChar, giver, receiver, display, false);
        } else {
            plugin.rencontrer().reveal(giverChar, receiverChar, giver, receiver, nickname, true);
        }
    }

    /** Reveal the giver's identity to every other player within
     *  {@code radius} blocks. Returns the number of reveals made. */
    private int revealAround(Player giver, ShinobiCharacter giverChar,
                             String nickname, double radius) {
        int count = 0;
        double r2 = radius * radius;
        Location origin = giver.getLocation();
        for (Player other : giver.getWorld().getPlayers()) {
            if (other.getUniqueId().equals(giver.getUniqueId())) continue;
            if (other.getLocation().distanceSquared(origin) > r2) continue;
            revealGive(giver, giverChar, other, nickname);
            count++;
        }
        return count;
    }

    /**
     * Close the GUI, prompt in chat, apply the update via {@code apply}, then
     * re-open the editor with the fresh state (or reopen on cancel).
     */
    private void askText(Player viewer, ShinobiCharacter c,
                         String prompt, Consumer<String> apply) {
        plugin.chatInputs().prompt(
                viewer,
                prompt,
                raw -> {
                    apply.accept(raw);
                    ShinobiCharacter latest = plugin.characters()
                            .findById(c.ownerId(), c.id()).orElse(null);
                    if (latest != null) CharacterEditGui.open(viewer, latest);
                },
                () -> {
                    ShinobiCharacter latest = plugin.characters()
                            .findById(c.ownerId(), c.id()).orElse(null);
                    if (latest != null) CharacterEditGui.open(viewer, latest);
                }
        );
    }

    private void msg(Player p, String text, NamedTextColor colour) {
        p.sendMessage(Component.text(text, colour));
    }

    private void applyIfActive(ShinobiCharacter c) {
        ShinobiCharacter active = plugin.characters().getActive(c.ownerId());
        if (active != null && active.id().equals(c.id())) {
            Player online = plugin.getServer().getPlayer(c.ownerId());
            if (online != null) plugin.characters().applyStats(online, c);
        }
    }
}
