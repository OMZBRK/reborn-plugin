package com.reborn.shinobicore.medic.gui;

import com.reborn.shinobicore.character.gui.GuiBuilder;
import com.reborn.shinobicore.character.gui.GuiIcons;
import com.reborn.shinobicore.character.gui.GuiTitles;
import com.reborn.shinobicore.ko.injury.BodyPart;
import com.reborn.shinobicore.ko.injury.Injury;
import com.reborn.shinobicore.ko.injury.Severity;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Sub-menu opened when a body part has more than one injury — lets
 * the medic pick exactly which wound to treat next.
 *
 * <h2>Layout</h2>
 * Auto-sized 1-to-3 row chest. Each injury occupies one slot, sorted
 * worst-severity first so URGENT wounds rise to the top of the list.
 * Each item shows the type, severity, origin, and timestamp. Wounds
 * in their post-treatment cooldown are tinted gray and refuse clicks.
 *
 * <p>Clicks are dispatched in {@code GuiListener.handleInjuryListClick}
 * — they route to the {@link TreatmentGui} for that specific injury.
 * After the treatment closes, the medic can re-open the list (or the
 * silhouette refreshes naturally on the next {@code /soigner}).
 */
public final class BodyPartInjuryListGui implements GuiBuilder.HolderInventoryBound {

    private final SoignerGui.Target target;
    private final UUID              targetId;
    private final BodyPart          bodyPart;
    /** GUI slot → injury UUID for click-time resolution. */
    private final Map<Integer, UUID> injuryAt = new HashMap<>();
    private Inventory inventory;

    private BodyPartInjuryListGui(SoignerGui.Target target, UUID targetId,
                                  BodyPart bodyPart) {
        this.target   = target;
        this.targetId = targetId;
        this.bodyPart = bodyPart;
    }

    public SoignerGui.Target target()           { return target; }
    public UUID              targetId()         { return targetId; }
    public BodyPart          bodyPart()         { return bodyPart; }
    public UUID              injuryAt(int slot) { return injuryAt.get(slot); }
    @Override public Inventory getInventory()   { return inventory; }
    @Override public void bindInventory(Inventory inv) { this.inventory = inv; }

    /* ----------------------------------------------------------- open */

    public static void open(Player viewer, SoignerGui.Target target,
                            UUID targetId, BodyPart bodyPart,
                            List<Injury> partInjuries) {
        BodyPartInjuryListGui holder = new BodyPartInjuryListGui(
                target, targetId, bodyPart);

        // Sort worst-first; hidden injuries are filtered out so the
        // medic only sees the wounds they can act on. The reveal
        // happens through TreatmentApplier when a parent injury is
        // healed.
        List<Injury> sorted = new ArrayList<>();
        for (Injury i : partInjuries) if (!i.hidden()) sorted.add(i);
        sorted.sort(Comparator.comparing(Injury::severity).reversed());

        // Auto-size: 1 row up to 8 wounds, 2 rows up to 17, 3 rows for
        // 18+ (cap at 26 displayed; >26 wounds on a single body part
        // would mean the patient should be in a hospital, not a GUI).
        int needed = sorted.size() + 1; // +1 for close button
        int rows = needed <= 9 ? 1 : (needed <= 18 ? 2 : 3);
        int closeSlot = rows * 9 - 1;

        GuiBuilder b = GuiBuilder.of(holder, rows)
                .title(GuiTitles.framed(bodyPart.label() + " — "
                        + sorted.size() + " blessures"));

        int placed = 0;
        for (Injury inj : sorted) {
            int slot = placed++;
            if (slot >= closeSlot) break;
            holder.injuryAt.put(slot, inj.id());
            b.item(slot, iconFor(inj));
        }
        b.item(closeSlot, GuiIcons.closeButton());
        b.fillEmpty().open(viewer);
    }

    /* --------------------------------------------------- per-injury icon */

    private static ItemStack iconFor(Injury inj) {
        boolean healable = inj.isHealable();
        Material mat = healable ? materialFor(inj.severity()) : Material.GRAY_DYE;
        ItemStack it = new ItemStack(mat);
        ItemMeta m = it.getItemMeta();
        if (m == null) return it;

        m.displayName(Component.text(
                inj.severity().label() + " — " + inj.type().label(),
                healable ? inj.severity().color() : NamedTextColor.GRAY)
                .decoration(TextDecoration.BOLD, true)
                .decoration(TextDecoration.ITALIC, false));

        List<Component> lore = new ArrayList<>();
        lore.add(Component.text("Origine : " + inj.origin().label(),
                NamedTextColor.GRAY)
                .decoration(TextDecoration.ITALIC, false));
        SimpleDateFormat fmt = new SimpleDateFormat("dd/MM HH:mm");
        lore.add(Component.text("Reçu : "
                + fmt.format(new Date(inj.createdAtMillis())),
                NamedTextColor.DARK_GRAY)
                .decoration(TextDecoration.ITALIC, false));
        lore.add(Component.empty());
        if (!healable) {
            lore.add(Component.text(
                    "En convalescence — " + formatRemaining(
                            inj.cooldownRemainingMillis()),
                    NamedTextColor.GRAY)
                    .decoration(TextDecoration.ITALIC, true));
        } else {
            lore.add(Component.text("Clique pour soigner.",
                    NamedTextColor.GREEN)
                    .decoration(TextDecoration.ITALIC, false));
        }
        m.lore(lore);
        it.setItemMeta(m);
        return it;
    }

    private static Material materialFor(Severity s) {
        return switch (s) {
            case URGENT    -> Material.RED_DYE;
            case IMPORTANT -> Material.GOLD_NUGGET;
            case MOYEN     -> Material.YELLOW_DYE;
            case FAIBLE    -> Material.GREEN_DYE;
        };
    }

    private static String formatRemaining(long millis) {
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
}
