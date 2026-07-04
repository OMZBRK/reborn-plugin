package com.reborn.shinobicore.medic.gui;

import com.reborn.shinobicore.character.ShinobiCharacter;
import com.reborn.shinobicore.character.gui.GuiBuilder;
import com.reborn.shinobicore.character.gui.GuiIcons;
import com.reborn.shinobicore.character.gui.GuiTitles;
import com.reborn.shinobicore.dummy.Dummy;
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

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Body silhouette opened by {@code /soigner} — same 16-slot layout
 * as {@link com.reborn.shinobicore.ko.gui.EtatGui} but every body
 * part with at least one injury is <em>clickable</em> and routes the
 * caller to {@link TreatmentGui} for that specific injury.
 *
 * <p>Two target kinds, like the KO action GUI:
 * <ul>
 *   <li>{@link Target#PLAYER} — heal a real character. The
 *       {@link #targetId} is the player UUID; injuries live on
 *       their active {@link ShinobiCharacter}.</li>
 *   <li>{@link Target#DUMMY}  — heal a training NPC. The
 *       {@link #targetId} is the dummy's stable id.</li>
 * </ul>
 *
 * <p>Clicks are dispatched in {@code GuiListener.handleSoignerClick}
 * — empty body parts ignore clicks; injured ones open the
 * {@link TreatmentGui} for the worst injury on that part.
 */
public final class SoignerGui implements GuiBuilder.HolderInventoryBound {

    public static final int SLOT_CLOSE = 53;

    public enum Target { PLAYER, DUMMY }

    private final Target target;
    private final UUID   targetId;
    /** Slot → body part. The click handler reads this + re-fetches
     *  the live injury list at click time so it doesn't rely on a
     *  stale snapshot. */
    private final Map<Integer, BodyPart> bodyPartAt = new java.util.HashMap<>();
    private Inventory inventory;

    private SoignerGui(Target target, UUID targetId) {
        this.target   = target;
        this.targetId = targetId;
    }

    public Target target()                { return target; }
    public UUID   targetId()              { return targetId; }
    public BodyPart bodyPartAt(int slot)  { return bodyPartAt.get(slot); }
    @Override public Inventory getInventory() { return inventory; }
    @Override public void bindInventory(Inventory inv) { this.inventory = inv; }

    /* ------------------------------------------------------------ open */

    public static void openForPlayer(Player viewer, UUID targetPlayerId,
                                     ShinobiCharacter target) {
        SoignerGui holder = new SoignerGui(Target.PLAYER, targetPlayerId);
        renderInto(viewer, holder, target != null ? target.name() : "Inconnu",
                target != null ? target.injuries() : List.of());
    }

    public static void openForDummy(Player viewer, Dummy dummy) {
        SoignerGui holder = new SoignerGui(Target.DUMMY, dummy.id());
        renderInto(viewer, holder, dummy.name(), dummy.injuries());
    }

    private static void renderInto(Player viewer, SoignerGui holder,
                                   String name, List<Injury> injuries) {
        Map<BodyPart, List<Injury>> grouped = new EnumMap<>(BodyPart.class);
        for (Injury inj : injuries) {
            if (inj.hidden()) continue;
            grouped.computeIfAbsent(inj.bodyPart(),
                    k -> new ArrayList<>()).add(inj);
        }

        GuiBuilder b = GuiBuilder.of(holder, 6)
                .title(GuiTitles.framed("Soigner — " + name));

        for (BodyPart part : BodyPart.values()) {
            List<Injury> here = grouped.getOrDefault(part, List.of());
            b.item(part.slot(), iconFor(part, here, holder));
        }
        b.item(SLOT_CLOSE, GuiIcons.closeButton())
         .fillEmpty()
         .open(viewer);
    }

    private static ItemStack iconFor(BodyPart part, List<Injury> injuries,
                                     SoignerGui holder) {
        if (injuries.isEmpty()) {
            return GuiIcons.nav(Material.STRUCTURE_VOID, part.label(),
                    "&aRien à soigner ici.");
        }
        injuries.sort(Comparator.comparing(Injury::severity).reversed());
        Injury worst = injuries.get(0);
        holder.bodyPartAt.put(part.slot(), part);

        boolean healable = worst.isHealable();
        // When the wound is in its post-treatment recovery window,
        // swap the icon for a grey marker so the silhouette reads
        // "treated, resting" rather than "treat me again".
        Material mat = healable
                ? materialFor(worst.severity())
                : Material.GRAY_DYE;

        // Stack amount = injury count, capped at 64. The number badge
        // on the icon makes "Pied droit (×6)" visible at a glance
        // without taking up lore real estate.
        ItemStack it = new ItemStack(mat, Math.min(64, injuries.size()));
        ItemMeta m = it.getItemMeta();
        if (m != null) {
            // Title carries the count when there's more than one wound:
            // "Pied droit  (×6)" instead of just "Pied droit".
            String title = injuries.size() > 1
                    ? part.label() + "  (×" + injuries.size() + ")"
                    : part.label();
            m.displayName(Component.text(title,
                    healable ? worst.severity().color() : NamedTextColor.GRAY)
                    .decoration(TextDecoration.BOLD, true)
                    .decoration(TextDecoration.ITALIC, false));
            List<Component> lore = new ArrayList<>();
            // Severity histogram so the medic sees what they're up
            // against without opening the sub-list (e.g.
            // "URGENT ×1, MOYEN ×4, FAIBLE ×1").
            int urgent = 0, important = 0, moyen = 0, faible = 0;
            for (Injury inj : injuries) switch (inj.severity()) {
                case URGENT    -> urgent++;
                case IMPORTANT -> important++;
                case MOYEN     -> moyen++;
                case FAIBLE    -> faible++;
            }
            if (injuries.size() == 1) {
                lore.add(Component.text(
                        worst.severity().label() + " — " + worst.type().label(),
                        worst.severity().color())
                        .decoration(TextDecoration.ITALIC, false));
                lore.add(Component.text("Origine : " + worst.origin().label(),
                        NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false));
            } else {
                StringBuilder breakdown = new StringBuilder();
                if (urgent    > 0) breakdown.append("Urgent ×").append(urgent).append("  ");
                if (important > 0) breakdown.append("Important ×").append(important).append("  ");
                if (moyen     > 0) breakdown.append("Moyen ×").append(moyen).append("  ");
                if (faible    > 0) breakdown.append("Faible ×").append(faible);
                lore.add(Component.text(breakdown.toString().trim(),
                        NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false));
            }
            lore.add(Component.empty());
            if (!healable) {
                lore.add(Component.text(
                        "En convalescence — " + formatRemaining(
                                worst.cooldownRemainingMillis()),
                        NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, true));
            } else if (injuries.size() == 1) {
                lore.add(Component.text("Clique pour soigner.",
                        NamedTextColor.GREEN)
                        .decoration(TextDecoration.ITALIC, false));
            } else {
                lore.add(Component.text(
                        "Clique pour voir les " + injuries.size() + " blessures.",
                        NamedTextColor.GREEN)
                        .decoration(TextDecoration.ITALIC, false));
            }
            m.lore(lore);
            it.setItemMeta(m);
        }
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

    /** Format a remaining-cooldown duration in French — "3 h 22 min",
     *  "27 min", "14 s". Mirrors {@code TreatmentApplier} so the chat
     *  + GUI surfaces use the same wording. */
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
