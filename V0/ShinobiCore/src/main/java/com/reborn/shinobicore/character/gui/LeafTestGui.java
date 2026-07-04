package com.reborn.shinobicore.character.gui;

import com.reborn.shinobicore.ShinobiCore;
import com.reborn.shinobicore.character.ChakraAffinity;
import com.reborn.shinobicore.character.ShinobiCharacter;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Slot-machine Leaf Test.
 *
 * <h2>Layout (27-slot, center-packed)</h2>
 * Every clickable slot sits on the centre column (col 4) or on a
 * symmetric pair/triple around it so the reels read visually like an
 * arcade machine:
 * <pre>
 * Row 0: . . . . INFO . . . .                  ← info plaque (center)
 * Row 1: . . R1  .  R2  .  R3 . .              ← three reels (triple 2/4/6)
 * Row 2: BACK . . . ACTION . . . REROLL        ← back/action/reroll
 * </pre>
 *
 * <h2>Flow</h2>
 * Auto-progresses through affinity slots 0 → 1 → 2, each gated by level.
 * Click ACTION to start spinning; click again to stop; click a reel to
 * lock that result in; click ACTION a third time to reroll (first is
 * free, total cap {@value #MAX_REROLLS_PER_SLOT}).
 */
public class LeafTestGui implements GuiBuilder.HolderInventoryBound {

    /* ------------------------------------------------------ static layout */
    private static final int ROWS = 3;

    // Compile-time literals — switch cases in GuiListener key off these,
    // and Java requires constant expressions for switch labels. Values
    // mirror the GuiLayout helpers they were derived from; update both
    // sides in sync.
    /** Info plaque — slot 4 (= {@code GuiLayout.center(0)}). */
    public static final int SLOT_INFO      = 4;
    /** First reel — slot 11 (= {@code GuiLayout.triple(1)[0]}). */
    public static final int SLOT_RESULT_1  = 11;
    /** Middle reel — slot 13 (= {@code GuiLayout.triple(1)[1]}). */
    public static final int SLOT_RESULT_2  = 13;
    /** Third reel — slot 15 (= {@code GuiLayout.triple(1)[2]}). */
    public static final int SLOT_RESULT_3  = 15;
    /** Back arrow — slot 18 (= {@code GuiLayout.back(3)}). */
    public static final int SLOT_BACK      = 18;
    /** Primary action (spin/stop/reroll) — slot 22 (= {@code GuiLayout.home(3)}). */
    public static final int SLOT_ACTION    = 22;
    /** Reroll counter — slot 26 (= {@code GuiLayout.close(3)}). */
    public static final int SLOT_REROLL    = 26;

    public static final int[] RESULT_SLOTS = { SLOT_RESULT_1, SLOT_RESULT_2, SLOT_RESULT_3 };

    /** Hard cap of rerolls per affinity slot. First one is "free"; the rest
     *  are meant to be paywalled later but are currently all free. */
    public static final int MAX_REROLLS_PER_SLOT = 10;
    /** Level required to unlock the second affinity slot. */
    public static final int LEVEL_GATE_SECOND = 6;
    /** Level required to unlock the third affinity slot. */
    public static final int LEVEL_GATE_THIRD  = 12;

    public enum State { IDLE, SPINNING, RESULTS, LEVEL_LOCKED, COMPLETE }

    /* ---------------------------------------------------- instance fields */
    private final UUID viewer;
    private final UUID ownerId;
    private final UUID characterId;

    private Inventory inventory;
    private State state;

    /** The three locked results (populated in RESULTS state only). */
    private final ChakraAffinity[] results = new ChakraAffinity[3];
    /** Per-reel offset that powers the spin animation. */
    private final int[] spinOffsets = new int[3];
    /** Rerolls used for the CURRENT affinity-slot pick. */
    private int rerollsUsed;
    /** Affinities still rollable for this character. */
    private ChakraAffinity[] rollPool;
    private BukkitTask spinTask;

    private LeafTestGui(UUID viewer, UUID ownerId, UUID characterId) {
        this.viewer = viewer;
        this.ownerId = ownerId;
        this.characterId = characterId;
    }

    /* ------------------------------------------------------ accessors */
    public UUID viewer()              { return viewer; }
    public UUID ownerId()             { return ownerId; }
    public UUID characterId()         { return characterId; }
    public State state()              { return state; }
    public ChakraAffinity[] results() { return results; }
    public int rerollsUsed()          { return rerollsUsed; }
    public int rerollsRemaining()     { return Math.max(0, MAX_REROLLS_PER_SLOT - rerollsUsed); }

    @Override public Inventory getInventory() { return inventory; }
    @Override public void bindInventory(Inventory inv) { this.inventory = inv; }

    /** Build and open the GUI for the given character, auto-progressing to
     *  whichever affinity slot they're currently working on. */
    public static LeafTestGui open(Player viewer, ShinobiCharacter c) {
        LeafTestGui h = new LeafTestGui(viewer.getUniqueId(), c.ownerId(), c.id());
        // borderTop() paints row 0 black; render() overwrites slot 4 with
        // the info plaque, leaving a clean framed header either side.
        GuiBuilder.of(h, ROWS)
                .titleWithCharacter("Leaf Test", c)
                .borderTop()
                .build();
        h.resetForCurrentSlot(c);
        h.render(c);
        viewer.openInventory(h.inventory);
        GuiSounds.open(viewer);
        return h;
    }

    /* ----------------------------------------------------- state helpers */

    public void resetForCurrentSlot(ShinobiCharacter c) {
        cancelSpin();
        rerollsUsed = 0;
        results[0] = results[1] = results[2] = null;
        rollPool = buildRollPool(c);

        int owned = c.chakraAffinities().size();
        if (owned >= ShinobiCharacter.MAX_CHAKRA_AFFINITIES) {
            state = State.COMPLETE;
            return;
        }
        if (owned == 1 && c.level() < LEVEL_GATE_SECOND) {
            state = State.LEVEL_LOCKED;
            return;
        }
        if (owned == 2 && c.level() < LEVEL_GATE_THIRD) {
            state = State.LEVEL_LOCKED;
            return;
        }
        if (rollPool.length == 0) {
            state = State.COMPLETE;
            return;
        }
        state = State.IDLE;
    }

    public void startSpin(ShinobiCharacter c) {
        if (state != State.IDLE && state != State.RESULTS) return;
        if (rollPool == null || rollPool.length == 0) return;
        if (state == State.RESULTS) {
            if (rerollsUsed >= MAX_REROLLS_PER_SLOT) return;
            rerollsUsed++;
        }
        state = State.SPINNING;
        spinOffsets[0] = ThreadLocalRandom.current().nextInt(rollPool.length);
        spinOffsets[1] = ThreadLocalRandom.current().nextInt(rollPool.length);
        spinOffsets[2] = ThreadLocalRandom.current().nextInt(rollPool.length);

        cancelSpin();
        ShinobiCore plugin = ShinobiCore.get();
        if (plugin != null) {
            spinTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
                for (int i = 0; i < 3; i++) {
                    spinOffsets[i] = (spinOffsets[i] + 1) % Math.max(1, rollPool.length);
                }
                renderReels();
            }, 2L, 2L);
        }
        render(c);
    }

    public void stopSpin(ShinobiCharacter c) {
        if (state != State.SPINNING) return;
        cancelSpin();
        for (int i = 0; i < 3; i++) {
            results[i] = rollPool[ThreadLocalRandom.current().nextInt(rollPool.length)];
        }
        state = State.RESULTS;
        render(c);
    }

    public boolean pickResult(int reelIndex, ShinobiCharacter c, Runnable persist) {
        if (state != State.RESULTS) return false;
        if (reelIndex < 0 || reelIndex >= results.length) return false;
        ChakraAffinity picked = results[reelIndex];
        if (picked == null || picked == ChakraAffinity.NONE) return false;
        boolean added = c.addChakraAffinity(picked);
        if (!added) return false;
        persist.run();
        resetForCurrentSlot(c);
        render(c);
        return true;
    }

    public void cancelSpin() {
        if (spinTask != null) {
            try { spinTask.cancel(); } catch (Exception ignore) { /* already dead */ }
            spinTask = null;
        }
    }

    public boolean canReroll() {
        return state == State.RESULTS && rerollsUsed < MAX_REROLLS_PER_SLOT;
    }

    /* --------------------------------------------------------- rendering */

    public void render(ShinobiCharacter c) {
        // clear() wipes the header border placed at build-time, so we
        // explicitly restore row 0 as border + non-info slots below as
        // filler. The info plaque overwrites slot 4 before fill runs.
        inventory.clear();
        renderInfo(c);
        renderReels();
        renderAction(c);
        renderBack();
        renderRerollCounter();
        for (int i = 0; i < GuiLayout.size(ROWS); i++) {
            if (inventory.getItem(i) != null) continue;
            inventory.setItem(i, i < GuiLayout.ROW ? GuiIcons.border() : GuiIcons.filler());
        }
    }

    private void renderInfo(ShinobiCharacter c) {
        int owned = c.chakraAffinities().size();
        int slotIndex = Math.min(owned, 2);
        String slotLabel = slotLabel(slotIndex);

        List<String> lore = new ArrayList<>();
        lore.add("&eOwned: " + describeOwned(c));

        switch (state) {
            case IDLE         -> lore.add("&aReady to roll for " + slotLabel + ".");
            case SPINNING     -> lore.add("&eThe leaves are swirling...");
            case RESULTS      -> lore.add("&aPick a result — or reroll.");
            case LEVEL_LOCKED -> {
                int required = owned == 1 ? LEVEL_GATE_SECOND : LEVEL_GATE_THIRD;
                lore.add("&cThis slot unlocks at level " + required + ".");
                lore.add("&eCurrent level: " + c.level());
            }
            case COMPLETE     -> lore.add("&aAll three affinities discovered.");
        }
        inventory.setItem(SLOT_INFO, GuiIcons.primary(Material.OAK_LEAVES,
                "Leaf Test — " + slotLabel,
                lore.toArray(new String[0])));
    }

    private void renderReels() {
        switch (state) {
            case SPINNING -> {
                for (int i = 0; i < 3; i++) {
                    if (rollPool == null || rollPool.length == 0) {
                        inventory.setItem(RESULT_SLOTS[i], GuiIcons.filler());
                        continue;
                    }
                    ChakraAffinity cycling = rollPool[spinOffsets[i] % rollPool.length];
                    inventory.setItem(RESULT_SLOTS[i], GuiIcons.secondary(
                            elementIcon(cycling),
                            "??? " + cycling.displayName() + " ???",
                            "&eThe wind hasn't chosen yet..."));
                }
            }
            case RESULTS -> {
                for (int i = 0; i < 3; i++) {
                    ChakraAffinity r = results[i];
                    if (r == null) {
                        inventory.setItem(RESULT_SLOTS[i], GuiIcons.filler());
                        continue;
                    }
                    inventory.setItem(RESULT_SLOTS[i], GuiIcons.info(
                            elementIcon(r), r.displayName(),
                            "&e" + elementDescription(r),
                            "&aClick to choose this affinity."));
                }
            }
            case IDLE, LEVEL_LOCKED, COMPLETE -> {
                for (int slot : RESULT_SLOTS) {
                    inventory.setItem(slot, GuiIcons.coloured(Material.STRUCTURE_VOID,
                            "— empty —", net.kyori.adventure.text.format.NamedTextColor.DARK_GRAY,
                            "&eWaiting for the next spin..."));
                }
            }
        }
    }

    private void renderAction(ShinobiCharacter c) {
        switch (state) {
            case IDLE -> inventory.setItem(SLOT_ACTION, GuiIcons.primary(
                    Material.OAK_SAPLING, "Roll the Leaves",
                    "&aClick to start spinning all three reels."));
            case SPINNING -> inventory.setItem(SLOT_ACTION, GuiIcons.destructive(
                    Material.REDSTONE_TORCH, "Stop!",
                    "&aClick to stop the reels and reveal the results."));
            case RESULTS -> {
                boolean can = canReroll();
                if (can) {
                    inventory.setItem(SLOT_ACTION, GuiIcons.secondary(
                            Material.ENDER_PEARL, "Reroll",
                            "&eRerolls used: " + rerollsUsed + " / " + MAX_REROLLS_PER_SLOT,
                            rerollsUsed == 0 ? "&aFirst reroll is free."
                                    : "&eLater rerolls may be paywalled — free for now.",
                            "&aClick to respin all three reels."));
                } else {
                    inventory.setItem(SLOT_ACTION, GuiIcons.destructive(
                            Material.BARRIER, "No rerolls left",
                            "&eRerolls used: " + rerollsUsed + " / " + MAX_REROLLS_PER_SLOT,
                            "&cPick one of the current results."));
                }
            }
            case LEVEL_LOCKED -> {
                int owned = c.chakraAffinities().size();
                int required = owned == 1 ? LEVEL_GATE_SECOND : LEVEL_GATE_THIRD;
                inventory.setItem(SLOT_ACTION, GuiIcons.destructive(
                        Material.BARRIER, "Locked",
                        "&cUnlocks at level " + required + ".",
                        "&eCome back after leveling up."));
            }
            case COMPLETE -> inventory.setItem(SLOT_ACTION, GuiIcons.primary(
                    Material.EMERALD, "Training complete",
                    "&aAll three affinities discovered."));
        }
    }

    private void renderBack() {
        inventory.setItem(SLOT_BACK, GuiIcons.backButton());
    }

    private void renderRerollCounter() {
        if (state == State.RESULTS || state == State.IDLE) {
            inventory.setItem(SLOT_REROLL, GuiIcons.secondary(Material.CLOCK,
                    "Rerolls: " + rerollsUsed + " / " + MAX_REROLLS_PER_SLOT,
                    "&eFirst reroll is free.",
                    "&eSubsequent rerolls will be paywalled in the future."));
        }
    }

    /* ----------------------------------------------------------- helpers */

    private static String slotLabel(int index) {
        return switch (index) {
            case 0  -> "First Affinity";
            case 1  -> "Second Affinity";
            case 2  -> "Third Affinity";
            default -> "Affinity #" + (index + 1);
        };
    }

    private static String describeOwned(ShinobiCharacter c) {
        if (c.chakraAffinities().isEmpty()) return "(none yet)";
        StringBuilder sb = new StringBuilder();
        Iterator<ChakraAffinity> it = c.chakraAffinities().iterator();
        while (it.hasNext()) {
            sb.append(it.next().displayName());
            if (it.hasNext()) sb.append(", ");
        }
        return sb.toString();
    }

    private static ChakraAffinity[] buildRollPool(ShinobiCharacter c) {
        List<ChakraAffinity> pool = new ArrayList<>(ChakraAffinity.ROLLABLE.length);
        for (ChakraAffinity a : ChakraAffinity.ROLLABLE) {
            if (!c.hasChakraAffinity(a)) pool.add(a);
        }
        return pool.toArray(new ChakraAffinity[0]);
    }

    private static Material elementIcon(ChakraAffinity a) {
        return switch (a) {
            case NONE   -> Material.STRUCTURE_VOID;
            case KATON  -> Material.BLAZE_POWDER;
            case SUITON -> Material.WATER_BUCKET;
            case FUTON  -> Material.WHITE_WOOL;
            case DOTON  -> Material.DIRT;
            case RAITON -> Material.LIGHTNING_ROD;
        };
    }

    private static String elementDescription(ChakraAffinity a) {
        return switch (a) {
            case NONE   -> "None";
            case KATON  -> "Fire";
            case SUITON -> "Water";
            case FUTON  -> "Wind";
            case DOTON  -> "Earth";
            case RAITON -> "Lightning";
        };
    }
}
