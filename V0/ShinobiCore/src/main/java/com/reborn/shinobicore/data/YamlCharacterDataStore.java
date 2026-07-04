package com.reborn.shinobicore.data;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Shared persistence skeleton for per-character YAML stores — one file per
 * character under {@code <dataFolder>/<subdir>/<characterUuid>.yml}, loaded
 * on demand into an in-memory cache and flushed by a periodic autosave plus
 * explicit save points.
 *
 * <p>ShinobiTail's jinchūriki store and ShinobiLearning's academy store both
 * build on this; a subclass supplies only how to {@link #create create},
 * {@link #read read}, and {@link #write write} its record (and, optionally,
 * {@link #shouldPersist when} a pristine record isn't worth a file). The
 * cache/autosave/dirty-flag lifecycle is identical for every store and lives
 * here once.
 *
 * @param <T> the per-character record type
 */
public abstract class YamlCharacterDataStore<T extends CharacterData> {

    private final JavaPlugin plugin;
    private final String subdir;
    private final Map<UUID, T> cache = new ConcurrentHashMap<>();
    private BukkitTask autosave;

    /**
     * @param plugin owning plugin (its data folder, scheduler, config and
     *               logger are used)
     * @param subdir folder under the data folder, e.g. {@code "data/jinchuriki"}
     */
    protected YamlCharacterDataStore(JavaPlugin plugin, String subdir) {
        this.plugin = plugin;
        this.subdir = subdir;
    }

    /* ----------------------------------------------------------- lifecycle */

    /** Start the periodic autosave ({@code storage.autosave-seconds}, min 30). */
    public void start() {
        long ticks = 20L * Math.max(30,
                plugin.getConfig().getInt("storage.autosave-seconds", 120));
        autosave = plugin.getServer().getScheduler()
                .runTaskTimer(plugin, this::saveDirty, ticks, ticks);
    }

    /** Cancel the autosave and flush everything dirty. */
    public void stop() {
        if (autosave != null) autosave.cancel();
        saveDirty();
    }

    /* -------------------------------------------------------------- access */

    /** Record for a character id; loads from disk on first touch, never null. */
    public T of(UUID characterId) {
        return cache.computeIfAbsent(characterId, this::loadFromDisk);
    }

    /** Drop a character's record from the in-memory cache. */
    public void evict(UUID characterId) {
        cache.remove(characterId);
    }

    /** The backing file for a character id. */
    protected File fileFor(UUID characterId) {
        return new File(plugin.getDataFolder(), subdir + "/" + characterId + ".yml");
    }

    /** The owning plugin, for subclass logging / config reads. */
    protected JavaPlugin plugin() {
        return plugin;
    }

    /* --------------------------------------------------------- persistence */

    private T loadFromDisk(UUID characterId) {
        T data = create(characterId);
        File f = fileFor(characterId);
        if (f.exists()) {
            read(data, YamlConfiguration.loadConfiguration(f));
        }
        return data;
    }

    /** Write one record (skipping pristine shells), then mark it clean. */
    public void save(T data) {
        File f = fileFor(data.characterId());
        if (!shouldPersist(data, f.exists())) {
            data.markClean();
            return;
        }
        File parent = f.getParentFile();
        if (parent != null) parent.mkdirs();
        YamlConfiguration yml = new YamlConfiguration();
        write(data, yml);
        try {
            yml.save(f);
            data.markClean();
        } catch (IOException ex) {
            plugin.getLogger().warning("Could not save " + f.getName()
                    + ": " + ex.getMessage());
        }
    }

    /** Flush every cached record whose dirty flag is set. */
    public void saveDirty() {
        for (T d : cache.values()) {
            if (d.dirty()) save(d);
        }
    }

    /* ------------------------------------------------------- subclass hooks */

    /** A fresh, empty record for a character id (used on a cache miss). */
    protected abstract T create(UUID characterId);

    /** Populate {@code data} from a loaded YAML file. */
    protected abstract void read(T data, YamlConfiguration yml);

    /** Serialize {@code data} into {@code yml} for saving. */
    protected abstract void write(T data, YamlConfiguration yml);

    /**
     * Whether a record is worth a file. Default {@code true}; override to
     * skip writing a pristine, never-touched shell so the data folder isn't
     * littered with empty files. {@code fileExists} is true when a file is
     * already on disk (you usually still want to persist then, to overwrite).
     */
    protected boolean shouldPersist(T data, boolean fileExists) {
        return true;
    }
}
