package com.reborn.shinobiabilities.mobility;

import com.reborn.shinobicore.util.Tps;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Trails — staff-built chains of invisible jump anchors. A player
 * standing near a trail's FIRST anchor presses F (with a non-JutsuItem
 * hand) to ride: smooth velocity-driven motion through the anchors,
 * F again to drop mid-ride.
 *
 * <p>Editing is command-driven (/trail create|add|finish|…), persisted
 * in {@code trails.yml}.
 */
public final class TrailManager {

    /** A saved trail: world + ordered anchor points. */
    public record Trail(String name, String worldName, List<Vector> points) {
        public Location pointLocation(int idx) {
            World w = Bukkit.getWorld(worldName);
            if (w == null || idx < 0 || idx >= points.size()) return null;
            Vector v = points.get(idx);
            return new Location(w, v.getX(), v.getY(), v.getZ());
        }
    }

    private static final class EditSession {
        String name;
        String worldName;
        final List<Vector> points = new ArrayList<>();
    }

    private static final class Ride {
        Trail trail;
        int fromIndex;       // anchor we leap FROM
        boolean pausing;     // dwelling on an anchor before the next leap
        int phaseTick;       // tick within the current phase (pause or leap)
        int leapTicks;       // total ticks for the current leap
        Vector start;        // leap start  (fromIndex anchor)
        Vector end;          // leap end    (fromIndex + 1 anchor)
        int ticks;           // total ride ticks — safety cap
    }

    private final JavaPlugin plugin;
    private final File file;
    private final Map<String, Trail> trails = new LinkedHashMap<>();
    private final Map<UUID, EditSession> editing = new HashMap<>();
    private final Map<UUID, TrailEditorSession> editors = new HashMap<>();
    private final Map<UUID, Ride> riding = new HashMap<>();
    private BukkitTask rideTask;

    public TrailManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "trails.yml");
    }

    private boolean enabled() {
        return plugin.getConfig().getBoolean("mobility.trail.enabled", true);
    }

    /* ------------------------------------------------------------ storage */

    public void load() {
        trails.clear();
        if (!file.exists()) return;
        YamlConfiguration yml = YamlConfiguration.loadConfiguration(file);
        for (String name : yml.getKeys(false)) {
            ConfigurationSection s = yml.getConfigurationSection(name);
            if (s == null) continue;
            String world = s.getString("world");
            List<Vector> pts = new ArrayList<>();
            for (String raw : s.getStringList("points")) {
                String[] parts = raw.split(",");
                if (parts.length != 3) continue;
                try {
                    pts.add(new Vector(Double.parseDouble(parts[0]),
                            Double.parseDouble(parts[1]),
                            Double.parseDouble(parts[2])));
                } catch (NumberFormatException ignore) { }
            }
            if (world != null && pts.size() >= 2) {
                trails.put(name.toLowerCase(Locale.ROOT),
                        new Trail(name, world, pts));
            }
        }
        plugin.getLogger().info(trails.size() + " piste(s) chargée(s).");
    }

    public void saveSync() {
        YamlConfiguration yml = new YamlConfiguration();
        for (Trail t : trails.values()) {
            List<String> pts = new ArrayList<>(t.points().size());
            for (Vector v : t.points()) {
                pts.add(v.getX() + "," + v.getY() + "," + v.getZ());
            }
            yml.set(t.name() + ".world", t.worldName());
            yml.set(t.name() + ".points", pts);
        }
        try {
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) parent.mkdirs();
            Files.writeString(file.toPath(), yml.saveToString(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            plugin.getLogger().severe("Écriture trails.yml impossible: " + ex.getMessage());
        }
    }

    /* ------------------------------------------------------------ editing */

    public boolean editCreate(Player p, String name) {
        if (trails.containsKey(name.toLowerCase(Locale.ROOT))) return false;
        EditSession s = new EditSession();
        s.name = name;
        s.worldName = p.getWorld().getName();
        editing.put(p.getUniqueId(), s);
        return true;
    }

    public int editAdd(Player p) {
        EditSession s = editing.get(p.getUniqueId());
        if (s == null) return -1;
        if (!p.getWorld().getName().equals(s.worldName)) return -2;
        s.points.add(p.getLocation().toVector());
        return s.points.size();
    }

    public boolean editFinish(Player p) {
        EditSession s = editing.remove(p.getUniqueId());
        if (s == null || s.points.size() < 2) return false;
        trails.put(s.name.toLowerCase(Locale.ROOT),
                new Trail(s.name, s.worldName, List.copyOf(s.points)));
        saveSync();
        return true;
    }

    public boolean editCancel(Player p) {
        return editing.remove(p.getUniqueId()) != null;
    }

    public boolean isEditing(Player p) { return editing.containsKey(p.getUniqueId()); }

    /** Remove the last captured point; returns the new count, -1 if no
     *  session, or 0 when there was nothing to undo. */
    public int editUndo(Player p) {
        EditSession s = editing.get(p.getUniqueId());
        if (s == null) return -1;
        if (s.points.isEmpty()) return 0;
        s.points.remove(s.points.size() - 1);
        return s.points.size();
    }

    /** Captured-point count for the editing player, or -1 if no session. */
    public int editPointCount(Player p) {
        EditSession s = editing.get(p.getUniqueId());
        return s == null ? -1 : s.points.size();
    }

    /** A copy of the captured points (for the editor preview). */
    public List<Vector> editPoints(Player p) {
        EditSession s = editing.get(p.getUniqueId());
        return s == null ? List.of() : List.copyOf(s.points);
    }

    /* ------------------------------------------------- hotbar editor sessions */

    public boolean isHotbarEditing(UUID id) { return editors.containsKey(id); }
    public TrailEditorSession editor(UUID id) { return editors.get(id); }
    public void putEditor(UUID id, TrailEditorSession s) { editors.put(id, s); }
    public void removeEditor(UUID id) { editors.remove(id); }

    public boolean delete(String name) {
        boolean removed = trails.remove(name.toLowerCase(Locale.ROOT)) != null;
        if (removed) saveSync();
        return removed;
    }

    public Trail byName(String name) {
        return name == null ? null : trails.get(name.toLowerCase(Locale.ROOT));
    }

    public List<String> names() {
        List<String> out = new ArrayList<>();
        for (Trail t : trails.values()) out.add(t.name());
        return out;
    }

    /* --------------------------------------------------------- navigation */

    /** Closest waypoint of any trail in the player's world, role-labelled
     *  (Départ = first, Arrivée = last, Étape = middle); {@code null} if none. */
    public NearestPoint nearest(Player p) {
        Location from = p.getLocation();
        World w = from.getWorld();
        if (w == null) return null;
        NearestPoint best = null;
        double bestSq = Double.MAX_VALUE;
        for (Trail t : trails.values()) {
            if (!t.worldName().equalsIgnoreCase(w.getName())) continue;
            List<Vector> pts = t.points();
            for (int i = 0; i < pts.size(); i++) {
                Vector v = pts.get(i);
                double dx = v.getX() - from.getX();
                double dy = v.getY() - from.getY();
                double dz = v.getZ() - from.getZ();
                double sq = dx * dx + dy * dy + dz * dz;
                if (sq < bestSq) {
                    bestSq = sq;
                    String role = i == 0 ? "Départ"
                            : (i == pts.size() - 1 ? "Arrivée" : "Étape");
                    best = new NearestPoint(t.name(), role,
                            new Location(w, v.getX(), v.getY(), v.getZ()), Math.sqrt(sq));
                }
            }
        }
        return best;
    }

    /** Result of {@link #nearest(Player)}: trail name, waypoint role, the
     *  location, and the distance from the query point. */
    public record NearestPoint(String trailName, String role,
                               Location location, double distance) {}

    /* -------------------------------------------------------------- riding */

    public boolean isRiding(Player p) {
        return riding.containsKey(p.getUniqueId());
    }

    /** F near a first anchor → start riding. Returns true on start. */
    public boolean tryStartRide(Player p) {
        if (!enabled() || isRiding(p) || isHotbarEditing(p.getUniqueId())) return false;
        double radius = plugin.getConfig()
                .getDouble("mobility.trail.activation-radius", 3.0);
        for (Trail t : trails.values()) {
            Location first = t.pointLocation(0);
            if (first == null || !first.getWorld().equals(p.getWorld())) continue;
            if (first.distanceSquared(p.getLocation()) > radius * radius) continue;
            Ride r = new Ride();
            r.trail = t;
            r.fromIndex = 0;
            if (!startLeap(r, p)) continue;   // trail needs a second anchor
            riding.put(p.getUniqueId(), r);
            ensureRideTask();
            p.playSound(p.getLocation(), Sound.ENTITY_BAT_TAKEOFF, 0.7f, 1.4f);
            p.sendActionBar(Component.text("Piste « " + t.name() + " » — F pour lâcher",
                    NamedTextColor.AQUA));
            return true;
        }
        return false;
    }

    /** F mid-ride / force paths. */
    public void stopRide(Player p, boolean feedback) {
        if (riding.remove(p.getUniqueId()) == null) return;
        p.setFallDistance(0f);
        if (feedback && p.isOnline()) {
            p.sendActionBar(Component.text("Tu lâches la piste.", NamedTextColor.GRAY));
            p.playSound(p.getLocation(), Sound.ENTITY_BAT_TAKEOFF, 0.5f, 0.8f);
        }
    }

    public void stopAll() {
        for (UUID id : riding.keySet().toArray(new UUID[0])) {
            Player p = plugin.getServer().getPlayer(id);
            if (p != null) stopRide(p, false);
            else riding.remove(id);
        }
        if (rideTask != null) { rideTask.cancel(); rideTask = null; }
    }

    private void ensureRideTask() {
        if (rideTask != null) return;
        rideTask = plugin.getServer().getScheduler().runTaskTimer(plugin, () -> {
            if (riding.isEmpty()) { rideTask.cancel(); rideTask = null; return; }
            int maxTicks = plugin.getConfig().getInt("mobility.trail.max-ride-ticks", 600);
            int pauseTicks = Math.max(0, plugin.getConfig().getInt("mobility.trail.pause-ticks", 10));
            double leapHeight = plugin.getConfig().getDouble("mobility.trail.leap-height", 4.5);

            for (UUID id : riding.keySet().toArray(new UUID[0])) {
                Player p = plugin.getServer().getPlayer(id);
                if (p == null || !p.isOnline()) { riding.remove(id); continue; }
                Ride r = riding.get(id);
                if (r == null) continue;
                if (++r.ticks > maxTicks) { stopRide(p, true); continue; }

                // Dwell on the anchor for a beat (~0.5s), then spring to the next.
                if (r.pausing) {
                    p.setVelocity(new Vector(0, 0, 0));
                    p.setFallDistance(0f);
                    if (++r.phaseTick >= pauseTicks && !startLeap(r, p)) {
                        finishRide(p);   // no further anchor → dismount
                    }
                    continue;
                }

                // Mid-leap: follow a parabola toward the next anchor. Driving the
                // player onto the arc point each tick keeps the curve smooth and
                // lands them precisely, while the apex makes it a real jump.
                if (r.leapTicks <= 0) { r.pausing = true; r.phaseTick = 0; continue; }
                double pNext = Math.min(1.0, (r.phaseTick + 1.0) / r.leapTicks);
                Vector arc = arcPoint(r.start, r.end, pNext, leapHeight);
                p.setVelocity(arc.subtract(p.getLocation().toVector()));
                p.setFallDistance(0f);
                if (!Tps.shouldDefer()) {
                    p.getWorld().spawnParticle(Particle.CLOUD, p.getLocation(),
                            2, 0.1, 0.05, 0.1, 0.01);
                }
                if (++r.phaseTick >= r.leapTicks) {
                    r.fromIndex++;            // landed on the next anchor
                    r.pausing = true;
                    r.phaseTick = 0;
                    p.setVelocity(new Vector(0, 0, 0));
                    p.setFallDistance(0f);
                }
            }
        }, 1L, 1L);
    }

    /** Begin the leap from {@code r.fromIndex} to the next anchor; false when
     *  there is no next anchor (trail finished). */
    private boolean startLeap(Ride r, Player p) {
        Location to = r.trail.pointLocation(r.fromIndex + 1);
        if (to == null || to.getWorld() == null || !to.getWorld().equals(p.getWorld())) return false;
        Location from = r.trail.pointLocation(r.fromIndex);
        r.start = (from != null ? from : p.getLocation()).toVector();
        r.end = to.toVector();
        double leapSpeed = Math.max(0.1,
                plugin.getConfig().getDouble("mobility.trail.leap-speed", 0.7));
        double horiz = Math.hypot(r.end.getX() - r.start.getX(), r.end.getZ() - r.start.getZ());
        r.leapTicks = Math.max(6, Math.min(60, (int) Math.ceil(horiz / leapSpeed)));
        r.pausing = false;
        r.phaseTick = 0;
        p.playSound(p.getLocation(), Sound.ENTITY_BAT_TAKEOFF, 0.6f, 1.6f);
        return true;
    }

    /** A point on the leap parabola at progress {@code t} (0..1); the apex
     *  rises {@code leapHeight} blocks above the straight line at the midpoint. */
    private static Vector arcPoint(Vector start, Vector end, double t, double leapHeight) {
        double x = start.getX() + (end.getX() - start.getX()) * t;
        double z = start.getZ() + (end.getZ() - start.getZ()) * t;
        double y = start.getY() + (end.getY() - start.getY()) * t
                + leapHeight * 4.0 * t * (1.0 - t);
        return new Vector(x, y, z);
    }

    /** Dismount at the end of a trail with a small forward hop. */
    private void finishRide(Player p) {
        Vector hop = p.getLocation().getDirection().setY(0.25).multiply(0.6);
        p.setVelocity(hop);
        stopRide(p, false);
        p.sendActionBar(Component.text("Fin de la piste.", NamedTextColor.AQUA));
    }
}
