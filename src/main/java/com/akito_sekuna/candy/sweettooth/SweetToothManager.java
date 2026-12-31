package com.akito_sekuna.candy.sweettooth;

import com.akito_sekuna.candy.Main;
import com.akito_sekuna.candy.effects.InvShuffleEffect;
import com.akito_sekuna.candy.managers.EffectEngine;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class SweetToothManager {

    private final Main plugin;
    private final File file;
    private final FileConfiguration config;

    public SweetToothManager(Main plugin) {
        this.plugin = plugin;
        file = new File(Main.getPluginFolder(), "sweet-tooth.yml");
        if (!file.exists()) {
            if (!Main.getPluginFolder().mkdirs()) {
                plugin.getLogger().warning("Plugin folder already exists or could not be created.");
            }
            try {
                file.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Failed to create sweet-tooth.yml: " + e.getMessage());
            }
        }
        config = YamlConfiguration.loadConfiguration(file);
    }

    public double getScore(UUID uuid, String candy) {
        return config.getDouble(uuid + "." + candy, 0.0);
    }

    public void setScore(UUID uuid, String candy, double score) {
        updateScore(uuid, candy, score);
        save();
    }

    // Changes the score in memory only. The caller must call save().
    private void updateScore(UUID uuid, String candy, double score) {
        double clamped = Math.max(0, Math.min(100, score));
        if (clamped == 0) {
            config.set(uuid + "." + candy, null);
            if (config.contains(uuid.toString()) &&
                    config.getConfigurationSection(uuid.toString()).getKeys(false).isEmpty()) {
                config.set(uuid.toString(), null);
            }
        } else {
            config.set(uuid + "." + candy, clamped);
        }
    }

    public void decayAll(double rate) {
        boolean changed = false;
        for (String uuidKey : config.getKeys(false)) {
            // "cooldowns" is a sibling top-level section (see getCooldown/setCooldown
            // below), not a player UUID; skip it rather than letting UUID.fromString throw.
            if (uuidKey.equals("cooldowns")) continue;
            UUID uuid = UUID.fromString(uuidKey);
            for (String candy : config.getConfigurationSection(uuidKey).getKeys(false)) {
                double current = config.getDouble(uuidKey + "." + candy);
                if (current <= 0) continue;

                updateScore(uuid, candy, current - rate);
                changed = true;
                double newScore = getScore(uuid, candy);

                int oldMilestone = (int) (current / 10);
                int newMilestone = (int) (newScore / 10);

                if (newMilestone < oldMilestone) {
                    org.bukkit.entity.Player player = Bukkit.getPlayer(uuid);
                    if (player != null) {
                        if (newScore <= 0) {
                            player.sendMessage(Component.text("My sweet tooth for " + candy + " is gone.", NamedTextColor.GREEN)
                                    .decorate(TextDecoration.BOLD));
                        } else {
                            EffectEngine.sendRecoveryMessage(player, candy, plugin.getSettingsManager());
                        }
                    }
                }

                if (plugin.getSettingsManager().isInvShuffleEnabled(candy) &&
                        current >= plugin.getSettingsManager().getPassiveShuffleThreshold(candy)) {
                    org.bukkit.entity.Player player = Bukkit.getPlayer(uuid);
                    if (player != null) InvShuffleEffect.shuffle(player);
                }
            }
        }
        // One save per pass: saving per score rewrote the whole file for every
        // player with a score and candy in the same tick.
        if (changed) save();
    }

    public void resetPlayer(UUID uuid) {
        config.set(uuid.toString(), null);
        save();
    }

    public List<String> getCandiesForPlayer(UUID uuid) {
        if (!config.contains(uuid.toString())) return new ArrayList<>();
        return new ArrayList<>(config.getConfigurationSection(uuid.toString()).getKeys(false));
    }

    public void addScore(UUID uuid, String candy, double amount) {
        setScore(uuid, candy, getScore(uuid, candy) + amount);
    }

    // Per-candy use cooldowns, kept in the same file as sweet tooth scores under a
    // separate top-level "cooldowns" section so they never collide with the candy-name
    // keys getCandiesForPlayer()/decayAll() read directly under each player's UUID.
    public long getCooldown(UUID uuid, String candy) {
        return config.getLong("cooldowns." + uuid + "." + candy, 0L);
    }

    public void setCooldown(UUID uuid, String candy, long timestamp) {
        config.set("cooldowns." + uuid + "." + candy, timestamp);
        save();
    }

    private void save() {
        try {
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save sweet-tooth.yml: " + e.getMessage());
        }
    }
}
