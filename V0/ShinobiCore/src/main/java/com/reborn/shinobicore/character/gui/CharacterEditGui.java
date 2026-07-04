package com.reborn.shinobicore.character.gui;

import com.reborn.shinobicore.character.Affinity;
import com.reborn.shinobicore.character.AffinityMultipliers;
import com.reborn.shinobicore.character.ChakraAffinity;
import com.reborn.shinobicore.character.NinjaArt;
import com.reborn.shinobicore.character.Rank;
import com.reborn.shinobicore.character.ShinobiCharacter;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Per-character editor.
 *
 * <h2>Layout</h2>
 * 27-slot chest. Row 0 is a decorative header. Row 1 holds the eight
 * editable attributes (Name, Clan, Age, Size, Art, Affinity, Element,
 * Rank) in cols 1-8. Row 2 holds the level controls and the destructive
 * action:
 *
 * <pre>
 * Row 0 (0-8):   border (header)
 * Row 1 (9-17):  .  Name Clan Age Size  Art Aff Elem Rank
 * Row 2 (18-26): .  L-   Lvl  L+  Leaf   .   .   .  Delete
 * </pre>
 *
 * <p>Slot numbers are the canonical {@link GuiListener} click-routing
 * contract — keep them stable even if visuals shuffle, or update both
 * the constants <em>and</em> the listener switch in the same commit.
 */
public class CharacterEditGui implements GuiBuilder.HolderInventoryBound {

    private static final int ROWS = 3;

    public static final int SLOT_NAME     = 10;
    public static final int SLOT_CLAN     = 11;
    public static final int SLOT_AGE      = 12;
    public static final int SLOT_SIZE     = 13;
    public static final int SLOT_ART      = 14;
    public static final int SLOT_AFFINITY = 15;
    public static final int SLOT_ELEMENT  = 16;
    public static final int SLOT_RANK     = 17;
    public static final int SLOT_LVL_DOWN = 19;
    public static final int SLOT_LVL      = 20;
    public static final int SLOT_LVL_UP   = 21;
    public static final int SLOT_LEAFTEST  = 22;
    /** Techniques / known-abilities browser entry — row 2 col 6.
     *  Clicks route to {@code EncyclopediaGui} in GRANT_TO_CHAR mode. */
    public static final int SLOT_ABILITIES = 24;
    /** Mort / Réveil toggle — row 2 col 7. Flips the character's
     *  {@code dead} flag so a mistakenly-validated kill can be undone
     *  or a staff-decided revive can be applied. */
    public static final int SLOT_DEATH     = 25;
    public static final int SLOT_DELETE    = 26;

    private final UUID viewer;
    private final UUID ownerId;
    private final UUID characterId;
    private Inventory inventory;

    private CharacterEditGui(UUID viewer, UUID ownerId, UUID characterId) {
        this.viewer = viewer;
        this.ownerId = ownerId;
        this.characterId = characterId;
    }

    public UUID viewer()     { return viewer; }
    public UUID ownerId()    { return ownerId; }
    public UUID characterId(){ return characterId; }

    @Override public Inventory getInventory() { return inventory; }
    @Override public void bindInventory(Inventory inv) { this.inventory = inv; }

    /* -------------------------------------------------------------- build */

    public static void open(Player viewer, ShinobiCharacter c) {
        CharacterEditGui holder = new CharacterEditGui(
                viewer.getUniqueId(), c.ownerId(), c.id());
        // First-time render goes through the builder so the header
        // border + filler land in the right places. Subsequent mutations
        // (cycle affinity, level ±) call render(c) which repaints items
        // without rebuilding the border.
        GuiBuilder.of(holder, ROWS)
                .titleWithCharacter("Edit", c)
                .borderTop()
                .build();  // build without open — populate then show below.
        holder.render(c);
        viewer.openInventory(holder.inventory);
        GuiSounds.open(viewer);
    }

    /** Re-paint the inventory with the character's current state. */
    public void render(ShinobiCharacter c) {
        // Editable attributes — yellow (secondary) for chat-prompt items,
        // aqua (info) for cycle items so the palette telegraphs the action.
        inventory.setItem(SLOT_NAME, GuiIcons.secondary(Material.NAME_TAG,
                "Nom : " + c.name(),
                "&eClique pour modifier dans le chat"));
        inventory.setItem(SLOT_CLAN, GuiIcons.secondary(Material.PAPER,
                "Clan : " + c.clan(),
                "&eClique pour ouvrir le sélecteur de clan"));
        inventory.setItem(SLOT_AGE, GuiIcons.secondary(Material.CLOCK,
                "Âge : " + c.age(),
                "&eClique pour modifier dans le chat"));
        inventory.setItem(SLOT_SIZE, GuiIcons.secondary(Material.RABBIT_FOOT,
                "Taille : " + String.format("%.2f", c.size()),
                "&eClique pour modifier dans le chat"));

        inventory.setItem(SLOT_ART, GuiIcons.info(artIcon(c.ninjaArt()),
                "Art Ninja : " + c.ninjaArt().displayName(),
                "&bClique pour changer"));
        inventory.setItem(SLOT_AFFINITY, GuiIcons.coloured(affinityIcon(c.affinity()),
                "Affinité : " + c.affinity().displayName(), net.kyori.adventure.text.format.NamedTextColor.LIGHT_PURPLE,
                "Multiplicateur : x" + String.format("%.3f",
                        AffinityMultipliers.multiplier(c.affinity(), c.level())),
                "&dClique pour changer"));

        inventory.setItem(SLOT_ELEMENT, GuiIcons.info(Material.OAK_LEAVES,
                "Éléments Chakra (" + c.chakraAffinities().size() + "/"
                        + ShinobiCharacter.MAX_CHAKRA_AFFINITIES + ")",
                elementLines(c)));

        inventory.setItem(SLOT_RANK, GuiIcons.accent(rankIcon(c.rank()),
                "Rang : " + c.rank().displayName(),
                "&6Clique pour changer"));

        // Level row — primary green for level-up/down, info aqua for the
        // read-only level panel so the "click me / don't click me" split
        // reads visually.
        inventory.setItem(SLOT_LVL_DOWN, GuiIcons.destructive(Material.REDSTONE,
                "Niveau −1",
                "&cClique pour diminuer"));
        inventory.setItem(SLOT_LVL, GuiIcons.primary(Material.EXPERIENCE_BOTTLE,
                "Niveau : " + c.level(),
                "PV :     " + format(c.maxHp()),
                "Chakra : " + format(c.chakra().max())));
        inventory.setItem(SLOT_LVL_UP, GuiIcons.primary(Material.EMERALD,
                "Niveau +1",
                "&aClique pour augmenter"));

        inventory.setItem(SLOT_LEAFTEST, GuiIcons.primary(Material.OAK_LEAVES,
                "Test de la Feuille (" + c.chakraAffinities().size() + "/"
                        + ShinobiCharacter.MAX_CHAKRA_AFFINITIES + " affinités)",
                "&aClique pour ouvrir le Test de la Feuille",
                c.chakraAffinities().isEmpty()
                        ? "&eAucune affinité pour l'instant."
                        : "&eAffinités : " + affinitiesJoined(c)));

        inventory.setItem(SLOT_ABILITIES, GuiIcons.info(Material.KNOWLEDGE_BOOK,
                "Techniques (" + c.knownAbilities().size() + " connue(s))",
                "&bClique pour ouvrir l'encyclopédie",
                "&bcomme panneau staff accorder/retirer.",
                "&7Clic gauche : accorder la technique",
                "&7Clic droit sur une connue : retirer"));
        // Death / revive toggle. Two visual states so staff see the
        // intent at a glance — green primary when alive (clicking would
        // KILL), red destructive when dead (clicking would REVIVE).
        if (c.dead()) {
            inventory.setItem(SLOT_DEATH, GuiIcons.primary(Material.TOTEM_OF_UNDYING,
                    "Ressusciter",
                    "&aLe personnage est marqué Mort.",
                    "&aClique pour le rendre jouable."));
        } else {
            inventory.setItem(SLOT_DEATH, GuiIcons.destructive(Material.WITHER_SKELETON_SKULL,
                    "Marquer Mort",
                    "&cClique pour le marquer Mort —",
                    "&csélection bloquée jusqu'à un nouveau clic ici."));
        }
        inventory.setItem(SLOT_DELETE, GuiIcons.destructive(Material.BARRIER,
                "Supprimer le Personnage",
                "&cShift-clic pour confirmer"));

        // Fill remaining interior with gray filler — header border is
        // already painted by the initial build.
        for (int i = GuiLayout.ROW; i < GuiLayout.size(ROWS); i++) {
            if (inventory.getItem(i) == null) inventory.setItem(i, GuiIcons.filler());
        }
    }

    /* -------------------------------------------------------------- icons */

    private static String[] elementLines(ShinobiCharacter c) {
        List<String> out = new ArrayList<>();
        if (c.chakraAffinities().isEmpty()) {
            out.add("&eAucune affinité élémentaire pour l'instant.");
            out.add("&eUtilise le Test de la Feuille pour en tirer une.");
        } else {
            int i = 1;
            for (ChakraAffinity a : c.chakraAffinities()) {
                out.add("&b" + i + ". " + a.displayName());
                i++;
            }
        }
        return out.toArray(new String[0]);
    }

    private static String affinitiesJoined(ShinobiCharacter c) {
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for (ChakraAffinity a : c.chakraAffinities()) {
            if (!first) sb.append(", ");
            sb.append(a.displayName());
            first = false;
        }
        return sb.toString();
    }

    private static Material artIcon(NinjaArt art) {
        return switch (art) {
            case TAIJUTSU -> Material.LEATHER_HELMET;
            case KENJUTSU -> Material.IRON_SWORD;
        };
    }

    private static Material affinityIcon(Affinity a) {
        return switch (a) {
            case STRENGTH     -> Material.IRON_INGOT;
            case INTELLIGENCE -> Material.ENCHANTED_BOOK;
            case AGILITY      -> Material.FEATHER;
        };
    }

    private static Material rankIcon(Rank r) {
        return switch (r) {
            case ACADEMY       -> Material.WRITABLE_BOOK;
            case GENIN         -> Material.LEATHER_CHESTPLATE;
            case CHUNIN        -> Material.CHAINMAIL_CHESTPLATE;
            case SPECIAL_JONIN -> Material.GOLDEN_CHESTPLATE;
            case JONIN         -> Material.IRON_CHESTPLATE;
            case ANBU          -> Material.WOLF_ARMOR;
            case SANNIN        -> Material.DIAMOND_CHESTPLATE;
            case KAGE          -> Material.NETHERITE_CHESTPLATE;
        };
    }

    private static String format(double v) {
        if (v == Math.floor(v)) return String.valueOf((long) v);
        return String.format("%.1f", v);
    }
}
