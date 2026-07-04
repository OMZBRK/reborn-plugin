package com.reborn.shinobicore.character.gui;

import org.bukkit.Sound;
import org.bukkit.entity.Player;

/**
 * One sound cue per UI intent.
 *
 * <h2>Palette</h2>
 * <ul>
 *   <li>{@link #open}        — soft chest-style thunk as a new menu appears.</li>
 *   <li>{@link #navigate}    — neutral UI click for screen transitions.</li>
 *   <li>{@link #select}      — lighter tick for hover/select actions.</li>
 *   <li>{@link #accept}      — rising pling for confirmation / "yes".</li>
 *   <li>{@link #decline}     — low bass thud for "no".</li>
 *   <li>{@link #destructive} — villager "no" grunt for delete / cancel.</li>
 *   <li>{@link #error}       — higher-pitch villager grunt for invalid input.</li>
 * </ul>
 *
 * <p>All methods are null-safe: a null player is a no-op so the call
 * sites stay tidy.
 */
public final class GuiSounds {

    private GuiSounds() {}

    /** New menu opens. */
    public static void open(Player p) {
        play(p, Sound.BLOCK_CHEST_OPEN, 0.35f, 1.3f);
    }

    /** Neutral screen transition (back, next page, navigation click). */
    public static void navigate(Player p) {
        play(p, Sound.UI_BUTTON_CLICK, 0.5f, 1.2f);
    }

    /** Light hover / selection tick. */
    public static void select(Player p) {
        play(p, Sound.UI_BUTTON_CLICK, 0.4f, 1.6f);
    }

    /** Confirmation / accept. */
    public static void accept(Player p) {
        play(p, Sound.BLOCK_NOTE_BLOCK_PLING, 0.6f, 1.8f);
    }

    /** Decline / no. */
    public static void decline(Player p) {
        play(p, Sound.BLOCK_NOTE_BLOCK_BASS, 0.6f, 0.8f);
    }

    /** Delete / cancel / destructive action. */
    public static void destructive(Player p) {
        play(p, Sound.ENTITY_VILLAGER_NO, 0.5f, 0.8f);
    }

    /** Invalid input / operation refused. */
    public static void error(Player p) {
        play(p, Sound.ENTITY_VILLAGER_NO, 0.5f, 1.4f);
    }

    private static void play(Player p, Sound s, float vol, float pitch) {
        if (p == null) return;
        try { p.playSound(p.getLocation(), s, vol, pitch); }
        catch (Throwable ignore) { /* never worth blowing up UI for an audio miss */ }
    }
}
