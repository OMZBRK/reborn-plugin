package com.reborn.shinobicore.ko.gui;

import com.reborn.shinobicore.character.ShinobiCharacter;
import com.reborn.shinobicore.character.gui.GuiBuilder;
import com.reborn.shinobicore.character.gui.GuiIcons;
import com.reborn.shinobicore.character.gui.GuiTitles;
import com.reborn.shinobicore.ko.injury.BodyPart;
import com.reborn.shinobicore.ko.injury.Injury;
import com.reborn.shinobicore.ko.injury.InjuryType;
import com.reborn.shinobicore.ko.injury.Severity;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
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
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Read-only body silhouette of a character's current injuries.
 *
 * <p>Two render modes:
 * <ul>
 *   <li>{@link Mode#DETAILED} — full medical view used by
 *       {@code /osculter} (Iryō / staff) and the KO action menu.
 *       Shows the precise {@link InjuryType type}
 *       (Hématome / Brûlure / Os cassé / Plaie / Infection),
 *       {@link com.reborn.shinobicore.ko.injury.DamageOrigin origin}
 *       (Taijutsu / Katon / Doton / …), exact severity tier
 *       (Faible / Moyen / Important / Urgent), and the timestamp.</li>
 *   <li>{@link Mode#COARSE} — first-person view used by {@code /etat}.
 *       The character only feels their body, not what hit them. Each
 *       injury collapses to one of three sensations
 *       (<em>Douleur</em> / <em>Brûlure</em> / <em>Hématome</em>) and
 *       a binary severity (<em>légère</em> / <em>forte</em>). Origin
 *       and timestamp are hidden — that's medical knowledge, not
 *       proprioception.</li>
 * </ul>
 *
 * <p>Layout — 6-row chest, 16 body-part slots seeded by
 * {@link BodyPart#slot()}:
 *
 * <pre>
 * row 0 |       [tG][tD]                     ← Tête L/R
 * row 1 |       [cG][cD]                     ← Cou  L/R
 * row 2 |    [eG][bsG][bsD][eD]              ← Épaule + Buste L/R
 * row 3 |    [brG][vG] [vD][brD]             ← Bras outside, Ventre L/R inside
 * row 4 |       [jG][jD]                     ← legs adjacent
 * row 5 |       [pG][pD]               [×]   ← feet adjacent + close button
 * </pre>
 *
 * <p>Legacy injuries on the removed single-slot {@code TETE} /
 * {@code BUSTE} / {@code VENTRE} parts are silently remapped to
 * the {@code _GAUCHE} half by {@link BodyPart#parseLenient} on
 * YAML load.
 *
 * <p>For each body part:
 * <ul>
 *   <li>If at least one {@link Injury} is on that part, the slot's
 *       material is picked by the worst severity ({@code RED_DYE}
 *       for URGENT, {@code GOLD_NUGGET} for IMPORTANT,
 *       {@code YELLOW_DYE} for MOYEN, {@code GREEN_DYE} for FAIBLE)
 *       — coarse mode collapses the four severities to two visual
 *       tiers but keeps the same materials so the silhouette stays
 *       legible at a glance.</li>
 *   <li>Otherwise the slot shows a small grey {@code STRUCTURE_VOID}
 *       with the body-part label and "Aucune douleur" / "Aucune
 *       blessure".</li>
 * </ul>
 *
 * <p>The GUI is intentionally read-only — staff edits live in
 * {@code /character edit}. Clicks are cancelled.
 */
public final class EtatGui implements GuiBuilder.HolderInventoryBound {

    public static final int SLOT_CLOSE = 53; // bottom-right of 6-row chest

    /** Detail level for the silhouette render. */
    public enum Mode { DETAILED, COARSE }

    private final UUID targetPlayerId;
    private Inventory inventory;

    private EtatGui(UUID targetPlayerId) {
        this.targetPlayerId = targetPlayerId;
    }

    public UUID targetPlayerId()              { return targetPlayerId; }
    @Override public Inventory getInventory() { return inventory; }
    @Override public void bindInventory(Inventory inv) { this.inventory = inv; }

    /* -------------------------------------------------------------- open */

    /** Render the silhouette in {@link Mode#DETAILED} for {@code viewer}.
     *  Equivalent to {@code open(viewer, targetPlayerId, target, Mode.DETAILED)}.
     *  Kept as a convenience so existing call-sites (KoActionGui,
     *  /osculter) don't need to thread the mode through. */
    public static void open(Player viewer, UUID targetPlayerId,
                            ShinobiCharacter target) {
        open(viewer, targetPlayerId, target, Mode.DETAILED);
    }

    /** Render the silhouette in the requested {@link Mode}. */
    public static void open(Player viewer, UUID targetPlayerId,
                            ShinobiCharacter target, Mode mode) {
        EtatGui holder = new EtatGui(targetPlayerId);
        String name = target != null ? target.name() : "Inconnu";

        // Group injuries by body part so we can pick the worst severity
        // and list the rest in lore.
        Map<BodyPart, List<Injury>> grouped = new EnumMap<>(BodyPart.class);
        if (target != null) {
            for (Injury inj : target.injuries()) {
                if (inj.hidden()) continue;
                grouped.computeIfAbsent(inj.bodyPart(),
                        k -> new ArrayList<>()).add(inj);
            }
        }

        String titlePrefix = mode == Mode.COARSE ? "État" : "Examen";
        GuiBuilder b = GuiBuilder.of(holder, 6)
                .title(GuiTitles.framed(titlePrefix + " — " + name));

        // Place every body-part slot, even with no injuries.
        for (BodyPart part : BodyPart.values()) {
            List<Injury> here = grouped.getOrDefault(part, List.of());
            b.item(part.slot(), iconFor(part, here, mode));
        }

        b.item(SLOT_CLOSE, GuiIcons.closeButton())
         .fillEmpty()
         .open(viewer);
    }

    /** First-person convenience — same as opening {@link Mode#COARSE}
     *  on the viewer's own active character. Used by {@code /etat}. */
    public static void openSelf(Player viewer, ShinobiCharacter own) {
        open(viewer, viewer.getUniqueId(), own, Mode.COARSE);
    }

    /** Render a silhouette directly from a dummy's injury list (it has
     *  no {@link ShinobiCharacter}). Always {@link Mode#DETAILED}, since
     *  the user inspecting a dummy is implicitly staff doing test work. */
    public static void openForDummy(Player viewer,
                                    com.reborn.shinobicore.dummy.Dummy dummy) {
        EtatGui holder = new EtatGui(viewer.getUniqueId());
        String name = dummy != null ? dummy.name() : "Dummy";

        Map<BodyPart, List<Injury>> grouped = new EnumMap<>(BodyPart.class);
        if (dummy != null) {
            for (Injury inj : dummy.injuries()) {
                grouped.computeIfAbsent(inj.bodyPart(),
                        k -> new ArrayList<>()).add(inj);
            }
        }

        GuiBuilder b = GuiBuilder.of(holder, 6)
                .title(GuiTitles.framed("Examen — " + name));
        for (BodyPart part : BodyPart.values()) {
            List<Injury> here = grouped.getOrDefault(part, List.of());
            b.item(part.slot(), iconFor(part, here, Mode.DETAILED));
        }
        b.item(SLOT_CLOSE, GuiIcons.closeButton())
         .fillEmpty()
         .open(viewer);
    }

    /* ------------------------------------------------------------ rendering */

    private static ItemStack iconFor(BodyPart part, List<Injury> injuries, Mode mode) {
        if (injuries.isEmpty()) {
            return GuiIcons.nav(Material.STRUCTURE_VOID, part.label(),
                    mode == Mode.COARSE ? "&aAucune douleur." : "&aAucune blessure.");
        }
        // Sort worst-first so the headline injury sets the icon and
        // the rest follow in the lore.
        injuries.sort(Comparator.comparing(Injury::severity).reversed());
        Injury worst = injuries.get(0);
        Material mat = materialFor(worst.severity());

        ItemStack it = new ItemStack(mat);
        ItemMeta m = it.getItemMeta();
        if (m != null) {
            TextColor headColour = mode == Mode.COARSE
                    ? coarseColour(worst.severity())
                    : worst.severity().color();
            m.displayName(Component.text(part.label(), headColour)
                    .decoration(TextDecoration.BOLD, true)
                    .decoration(TextDecoration.ITALIC, false));

            List<Component> lore = new ArrayList<>();
            SimpleDateFormat fmt = new SimpleDateFormat("dd/MM HH:mm");
            for (Injury inj : injuries) {
                if (mode == Mode.COARSE) {
                    // One line per injury: "<sensation> <légère|forte>",
                    // colour-tinted by coarse severity. No origin, no
                    // timestamp — the player only feels their body.
                    String line = coarseSensation(inj.type())
                            + " " + coarseSeverityLabel(inj.severity());
                    lore.add(Component.text(line, coarseColour(inj.severity()))
                            .decoration(TextDecoration.ITALIC, false));
                } else {
                    Component head = Component.text(
                            inj.severity().label() + " — " + inj.type().label(),
                            inj.severity().color())
                            .decoration(TextDecoration.ITALIC, false);
                    lore.add(head);
                    lore.add(Component.text(
                            "  Origine : " + inj.origin().label(),
                            NamedTextColor.GRAY)
                            .decoration(TextDecoration.ITALIC, false));
                    lore.add(Component.text(
                            "  Reçu : " + fmt.format(new Date(inj.createdAtMillis())),
                            NamedTextColor.DARK_GRAY)
                            .decoration(TextDecoration.ITALIC, false));
                    lore.add(Component.empty());
                }
            }
            // Detailed mode left a trailing blank between entries; drop it.
            if (mode == Mode.DETAILED && !lore.isEmpty()) {
                lore.remove(lore.size() - 1);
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

    /* -------------------------------------------- coarse-mode mapping */

    /** Collapse the precise injury type to the rough sensation a
     *  character would feel.
     *  <ul>
     *    <li>{@code BRULURE}  → "Brûlure"</li>
     *    <li>{@code HEMATOME} → "Hématome"</li>
     *    <li>everything else  → "Douleur"</li>
     *  </ul>
     */
    private static String coarseSensation(InjuryType t) {
        return switch (t) {
            case BRULURE  -> "Brûlure";
            case HEMATOME -> "Hématome";
            default       -> "Douleur";
        };
    }

    /** Two-tier severity for the coarse view. {@code FAIBLE / MOYEN}
     *  read as "légère"; {@code IMPORTANT / URGENT} read as "forte". */
    private static String coarseSeverityLabel(Severity s) {
        return switch (s) {
            case FAIBLE, MOYEN     -> "légère";
            case IMPORTANT, URGENT -> "forte";
        };
    }

    /** Coarse colour matches the binary severity: yellow for légère,
     *  red for forte. Keeps the visual at-a-glance even when the text
     *  is intentionally vague. */
    private static TextColor coarseColour(Severity s) {
        return switch (s) {
            case FAIBLE, MOYEN     -> NamedTextColor.YELLOW;
            case IMPORTANT, URGENT -> NamedTextColor.RED;
        };
    }
}
