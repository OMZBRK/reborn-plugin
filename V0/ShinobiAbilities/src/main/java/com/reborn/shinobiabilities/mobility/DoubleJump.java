package com.reborn.shinobiabilities.mobility;

import com.reborn.shinobiabilities.util.CooldownTracker;
import com.reborn.shinobicore.ShinobiCore;
import com.reborn.shinobicore.character.ShinobiCharacter;
import com.reborn.shinobicore.util.Players;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Double Jump — Space mid-air, spends one air token. Pitch-curved
 * velocity: look up for height, level/down for distance. Lockout until
 * a continuous ground dwell (see {@link AirTokenManager}).
 */
public final class DoubleJump {

    public static final String COOLDOWN_ID = "double_jump";

    private final JavaPlugin plugin;
    private final ShinobiCore core;
    private final AirTokenManager tokens;
    private final ToggleStore toggles;
    private final CooldownTracker cooldowns;
    private final NarutoRun narutoRun;

    public DoubleJump(JavaPlugin plugin, ShinobiCore core, AirTokenManager tokens,
                      ToggleStore toggles, CooldownTracker cooldowns,
                      NarutoRun narutoRun) {
        this.plugin = plugin;
        this.core = core;
        this.tokens = tokens;
        this.toggles = toggles;
        this.cooldowns = cooldowns;
        this.narutoRun = narutoRun;
    }

    public boolean enabled() {
        return plugin.getConfig().getBoolean("mobility.double-jump.enabled", true);
    }

    /** Cheap pre-check used by the allowFlight arming logic. */
    public boolean couldFire(Player p, ShinobiCharacter c) {
        if (!enabled() || c == null) return false;
        if (!toggles.isEnabled(c.id(), MobilityActionSlot.DOUBLE_JUMP)) return false;
        if (!tokens.hasToken(p)) return false;
        if (plugin.getConfig().getBoolean("mobility.double-jump.require-ground-touch-between", true)
                && tokens.djLockedOut(p)) return false;
        return !cooldowns.isOnCooldown(p.getUniqueId(), COOLDOWN_ID);
    }

    /** Fire from the flight-toggle hook. Returns true on success. */
    public boolean tryActivate(Player p) {
        ShinobiCharacter c = Players.active(core, p);
        if (!couldFire(p, c)) return false;

        double cost = plugin.getConfig().getDouble("mobility.double-jump.chakra-cost", 10.0);
        if (!c.chakra().has(cost)) {
            p.sendActionBar(Component.text("Chakra insuffisant.", NamedTextColor.AQUA));
            return false;
        }
        int tokenCost = plugin.getConfig().getInt("mobility.double-jump.air-token-cost", 1);
        if (!tokens.consume(p, tokenCost)) return false;
        c.chakra().consume(cost);

        var cfg = plugin.getConfig();
        double[] hv = MobilityMath.pitchBlend(p.getLocation().getPitch(),
                cfg.getDouble("mobility.double-jump.horizontal-forward", 1.8),
                cfg.getDouble("mobility.double-jump.vertical-forward", 0.75),
                cfg.getDouble("mobility.double-jump.horizontal-up", 0.55),
                cfg.getDouble("mobility.double-jump.vertical-up", 2.0),
                cfg.getDouble("mobility.double-jump.horizontal-down", 1.8),
                cfg.getDouble("mobility.double-jump.vertical-down", 0.45));
        hv[0] *= narutoRun.hBoost(p);
        hv[1] *= narutoRun.vBoost(p);

        // Momentum-blended leap: carry part of the run speed (preserve-h)
        // redirected toward intent (look blended with travel). VMode.REPLACE
        // sets Y to the leap's pushV — discarding the client's speculative
        // flight lift (engine fix #3) without killing horizontal flow.
        double lookW = cfg.getDouble("mobility.feel.dir-look-weight", 0.7);
        MobilityMath.applyImpulse(p, MobilityMath.intentDir(p, lookW), hv[0], hv[1],
                cfg.getDouble("mobility.double-jump.preserve-h", 0.5),
                cfg.getDouble("mobility.double-jump.soft-cap-h", 1.4),
                MobilityMath.VMode.REPLACE);

        if (cfg.getBoolean("mobility.double-jump.require-ground-touch-between", true)) {
            tokens.armDjLockout(p);
        }
        cooldowns.set(p.getUniqueId(), COOLDOWN_ID,
                cfg.getLong("mobility.double-jump.cooldown-ms", 500L));

        p.getWorld().spawnParticle(Particle.CLOUD, p.getLocation(), 14, 0.25, 0.1, 0.25, 0.04);
        p.playSound(p.getLocation(), Sound.ENTITY_BREEZE_JUMP, 0.8f, 1.3f);
        return true;
    }
}
