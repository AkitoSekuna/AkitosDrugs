package com.akito_sekuna.drugs.managers;

import com.akito_sekuna.drugs.Main;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Base64;
import java.util.UUID;

/**
 * Temporary on-disk copy of what a dissociating player was carrying, so a disconnect,
 * crash or restart mid effect cannot lose it. A player is only added when the effect
 * starts, and is removed again by DissociationEffect once the effect is over.
 *
 * <p>endsAt is wall-clock time, so the effect keeps counting while the player is offline.
 */
public class DissociationStore {

    private final Main plugin;
    private final File file;
    private final YamlConfiguration config = new YamlConfiguration();

    public DissociationStore(Main plugin) {
        this.plugin = plugin;
        this.file = new File(Main.getPluginFolder(), "dissociation-tmp.yml");
        if (!file.exists()) return;
        try {
            config.load(file);
        } catch (IOException | InvalidConfigurationException e) {
            // Keep the unreadable file: starting empty would overwrite the saved inventories.
            File broken = new File(file.getParentFile(), "dissociation-tmp-broken-" + System.currentTimeMillis() + ".yml");
            boolean moved = file.renameTo(broken);
            plugin.getLogger().severe("Could not read dissociation-tmp.yml: " + e.getMessage()
                    + (moved ? ". Kept it as " + broken.getName() : ". It could not be renamed, back it up now."));
        }
    }

    public boolean has(UUID uuid) {
        return config.isConfigurationSection(uuid.toString());
    }

    /** Adds the player. Returns false, leaving no record, if it could not be written to disk. */
    public boolean add(UUID uuid, ItemStack[] storage, ItemStack[] armor, ItemStack offhand,
                       Location origin, GameMode gameMode, long endsAt) {
        String key = uuid.toString();
        try {
            config.set(key, null);
            config.set(key + ".ends-at", endsAt);
            config.set(key + ".restored", false);
            config.set(key + ".game-mode", gameMode.name());
            // Plain values, not a serialized Location: that fails to load, along with the
            // whole file, when its world is missing.
            config.set(key + ".world", origin.getWorld().getName());
            config.set(key + ".x", origin.getX());
            config.set(key + ".y", origin.getY());
            config.set(key + ".z", origin.getZ());
            config.set(key + ".yaw", (double) origin.getYaw());
            config.set(key + ".pitch", (double) origin.getPitch());
            config.set(key + ".storage", encode(storage));
            config.set(key + ".armor", encode(armor));
            config.set(key + ".offhand", encode(new ItemStack[]{offhand}));
            save();
            return true;
        } catch (IOException | RuntimeException e) {
            config.set(key, null);
            plugin.getLogger().severe("Failed to save the inventory of " + uuid + " before dissociation: " + e.getMessage());
            return false;
        }
    }

    public long getEndsAt(UUID uuid) {
        return config.getLong(uuid + ".ends-at");
    }

    public boolean isRestored(UUID uuid) {
        return config.getBoolean(uuid + ".restored");
    }

    public GameMode getGameMode(UUID uuid) {
        return GameMode.valueOf(config.getString(uuid + ".game-mode", GameMode.SURVIVAL.name()));
    }

    /** Where the body is, or null if its world is not loaded. */
    public Location getOrigin(UUID uuid) {
        World world = Bukkit.getWorld(config.getString(uuid + ".world", ""));
        if (world == null) return null;
        return new Location(world,
                config.getDouble(uuid + ".x"), config.getDouble(uuid + ".y"), config.getDouble(uuid + ".z"),
                (float) config.getDouble(uuid + ".yaw"), (float) config.getDouble(uuid + ".pitch"));
    }

    public ItemStack[] getStorage(UUID uuid) {
        return decode(uuid + ".storage");
    }

    public ItemStack[] getArmor(UUID uuid) {
        return decode(uuid + ".armor");
    }

    public ItemStack getOffhand(UUID uuid) {
        return decode(uuid + ".offhand")[0];
    }

    /** Marks the inventory as handed back, so it can never be given a second time. */
    public void markRestored(UUID uuid) {
        config.set(uuid + ".restored", true);
        trySave();
    }

    public void remove(UUID uuid) {
        config.set(uuid.toString(), null);
        trySave();
    }

    private static String encode(ItemStack[] items) {
        return Base64.getEncoder().encodeToString(ItemStack.serializeItemsAsBytes(items));
    }

    private ItemStack[] decode(String path) {
        String data = config.getString(path);
        if (data == null) throw new IllegalStateException("missing " + path);
        return ItemStack.deserializeItemsFromBytes(Base64.getDecoder().decode(data));
    }

    private void trySave() {
        try {
            save();
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save dissociation-tmp.yml: " + e.getMessage());
        }
    }

    // Written to a second file and swapped in, so a crash mid-write cannot truncate the records.
    private void save() throws IOException {
        Path target = file.toPath();
        Files.createDirectories(target.getParent());
        Path part = target.resolveSibling("dissociation-tmp.yml.part");
        Files.writeString(part, config.saveToString());
        Files.move(part, target, StandardCopyOption.REPLACE_EXISTING);
    }
}
