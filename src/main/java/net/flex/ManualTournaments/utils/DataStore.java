package net.flex.ManualTournaments.utils;

import net.flex.ManualTournaments.Main;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Single owner of the kits/arenas/presets registries. Holds the runtime name
 * sets and re-seeds them from the YAML files on load and reload, so the
 * in-memory index can never drift from disk (the pre-DataStore static Sets
 * were seeded once at enable and mutated by hand in six places; /reload
 * reloaded the configs but never re-seeded the index).
 */
public final class DataStore {

    private static final DataStore INSTANCE = new DataStore();

    private final Set<String> kitNames = new HashSet<>();
    private final Set<String> arenaNames = new HashSet<>();
    private final Set<String> presetNames = new HashSet<>();

    private DataStore() {}

    public static DataStore getInstance() {
        return INSTANCE;
    }

    public Set<String> getKitNames() {
        return kitNames;
    }

    public Set<String> getArenaNames() {
        return arenaNames;
    }

    public Set<String> getPresetNames() {
        return presetNames;
    }

    public boolean hasKit(String name) {
        return kitNames.contains(name);
    }

    public boolean hasArena(String name) {
        return arenaNames.contains(name);
    }

    public boolean hasPreset(String name) {
        return presetNames.contains(name);
    }

    public void addKit(String name) {
        kitNames.add(name);
    }

    public void removeKit(String name) {
        kitNames.remove(name);
    }

    public void addArena(String name) {
        arenaNames.add(name);
    }

    public void removeArena(String name) {
        arenaNames.remove(name);
    }

    public void addPreset(String name) {
        presetNames.add(name);
    }

    public void removePreset(String name) {
        presetNames.remove(name);
    }

    /**
     * Re-seed all name sets from the on-disk YAML files. Called at enable
     * and on every /reload so the index always matches disk.
     */
    public void reload() {
        kitNames.clear();
        arenaNames.clear();
        presetNames.clear();

        File kitFile = Main.getKitConfigFile();
        File arenaFile = Main.getArenaConfigFile();
        File presetFile = Main.getPresetConfigFile();

        if (kitFile != null && kitFile.exists()) {
            FileConfiguration kits = YamlConfiguration.loadConfiguration(kitFile);
            if (kits.getConfigurationSection("Kits") != null) {
                kitNames.addAll(Objects.requireNonNull(kits.getConfigurationSection("Kits")).getKeys(false));
            }
        }
        if (arenaFile != null && arenaFile.exists()) {
            FileConfiguration arenas = YamlConfiguration.loadConfiguration(arenaFile);
            if (arenas.getConfigurationSection("Arenas") != null) {
                arenaNames.addAll(Objects.requireNonNull(arenas.getConfigurationSection("Arenas")).getKeys(false));
            }
        }
        if (presetFile != null && presetFile.exists()) {
            FileConfiguration presets = YamlConfiguration.loadConfiguration(presetFile);
            if (presets.getConfigurationSection("Presets") != null) {
                presetNames.addAll(Objects.requireNonNull(presets.getConfigurationSection("Presets")).getKeys(false));
            }
        }
    }
}
