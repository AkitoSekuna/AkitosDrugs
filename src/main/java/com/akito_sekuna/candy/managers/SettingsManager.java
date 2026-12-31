package com.akito_sekuna.candy.managers;

import com.akito_sekuna.candy.Main;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.potion.PotionEffectType;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.*;

public class SettingsManager {

    private final FileConfiguration config;
    private final Main plugin;

    public SettingsManager(Main plugin) {
        this.plugin = plugin;
        File file = new File(Main.getPluginFolder(), "settings.yml");
        if (!file.exists()) {
            if (!Main.getPluginFolder().mkdirs()) {
                plugin.getLogger().warning("Plugin folder already exists or could not be created.");
            }
            try (InputStream in = plugin.getResource("settings.yml")) {
                if (in != null) Files.copy(in, file.toPath());
            } catch (Exception e) {
                plugin.getLogger().severe("Failed to copy default settings.yml: " + e.getMessage());
            }
        }
        config = YamlConfiguration.loadConfiguration(file);
    }

    public Set<String> getCandyNames() {
        if (!config.contains("candies")) return new LinkedHashSet<>();
        return new LinkedHashSet<>(config.getConfigurationSection("candies").getKeys(false));
    }

    public String getDisplayName(String candy) { return config.getString("candies." + candy + ".display-name", candy); }
    public Material getItem(String candy) {
        String mat = config.getString("candies." + candy + ".item", "PAPER");
        try { return Material.valueOf(mat); } catch (Exception e) { return Material.PAPER; }
    }
    public String getCategory(String candy) { return config.getString("candies." + candy + ".category", "sour"); }
    public List<String> getLore(String candy) { return config.getStringList("candies." + candy + ".lore"); }
    public double getSugarPerUse(String candy) { return config.getDouble("candies." + candy + ".sugar-per-use", 5.0); }
    public double getDecayRate() { return config.getDouble("sweet-tooth.decay-rate", 0.5); }
    public int getDecayInterval() { return config.getInt("sweet-tooth.decay-interval-seconds", 30); }
    public int getCrashInterval() { return config.getInt("sweet-tooth.crash-interval-seconds", 5); }
    public double getPositiveDurationScaling() { return config.getDouble("sweet-tooth.positive-duration-scaling", 0.9); }
    public double getNegativeAmplifierScaling() { return config.getDouble("sweet-tooth.negative-amplifier-scaling", 2.0); }
    public int getMessageThreshold(String candy) { return config.getInt("candies." + candy + ".message-threshold", 50); }
    public List<CandyEffect> getPositiveEffects(String candy) { return parseEffects("candies." + candy + ".positive-effects"); }
    public List<CandyEffect> getNegativeEffects(String candy) { return parseEffects("candies." + candy + ".negative-effects"); }
    public boolean isDriftEnabled(String candy) { return config.getBoolean("candies." + candy + ".drift.enabled", false); }
    public int getDriftDuration(String candy) { return config.getInt("candies." + candy + ".drift.duration", 200); }
    public boolean isPeaceEnabled(String candy) { return config.getBoolean("candies." + candy + ".peace.enabled", false); }
    public int getPeaceDuration(String candy) { return config.getInt("candies." + candy + ".peace.duration", 200); }
    public boolean isAuraEnabled(String candy) { return config.getBoolean("candies." + candy + ".aura.enabled", false); }
    public int getAuraRadius(String candy) { return config.getInt("candies." + candy + ".aura.radius", 5); }
    public List<CandyEffect> getAuraEffects(String candy) { return parseEffects("candies." + candy + ".aura.effects"); }
    public boolean isDreamEnabled(String candy) { return config.getBoolean("candies." + candy + ".dream.enabled", false); }
    public int getDreamDuration(String candy) { return config.getInt("candies." + candy + ".dream.duration", 200); }
    public int getPassiveShuffleThreshold(String candy) { return config.getInt("candies." + candy + ".inv-shuffle.passive-threshold", 70); }
    public boolean isInvShuffleEnabled(String candy) { return config.getBoolean("candies." + candy + ".inv-shuffle.enabled", false); }
    public int getInvShuffleInterval(String candy) { return config.getInt("candies." + candy + ".inv-shuffle.interval-seconds", 30); }
    public boolean isTeleportEffectEnabled(String candy) { return config.getBoolean("candies." + candy + ".teleport-effect.enabled", false); }
    public boolean isAmnesiaEffectEnabled(String candy) { return config.getBoolean("candies." + candy + ".amnesia-effect.enabled", false); }
    public int getTeleportRadius(String candy) { return config.getInt("candies." + candy + ".teleport-effect.tp-radius", 10); }
    public boolean isCameraRotationEnabled(String candy) { return config.getBoolean("candies." + candy + ".teleport-effect.camera-rotation", false); }
    public boolean isTeleportInvShuffle(String candy) { return config.getBoolean("candies." + candy + ".teleport-effect.inv-shuffle", false); }
    public boolean isTeleportBlindness(String candy) { return config.getBoolean("candies." + candy + ".teleport-effect.blindness", true); }
    public boolean isTeleportNausea(String candy) { return config.getBoolean("candies." + candy + ".teleport-effect.nausea", false); }
    public int getTeleportDuration(String candy) { return config.getInt("candies." + candy + ".teleport-effect.duration-seconds", 5); }
    public double getTeleportChanceThreshold(String candy) { return config.getDouble("candies." + candy + ".teleport-effect.chance-threshold", 80); }
    public String getParticleType(String candy) { return config.getString("candies." + candy + ".particles.type", "HAPPY_VILLAGER"); }
    public int getParticleCount(String candy) { return config.getInt("candies." + candy + ".particles.count", 30); }
    public double getParticleSpread(String candy) { return config.getDouble("candies." + candy + ".particles.spread", 0.5); }
    public double getParticleSpeed(String candy) { return config.getDouble("candies." + candy + ".particles.speed", 0.1); }
    public List<String> getMessagesLow(String candy) { return config.getStringList("candies." + candy + ".messages-low"); }
    public List<String> getMessagesHigh(String candy) { return config.getStringList("candies." + candy + ".messages-high"); }
    public List<String> getMessagesRecovery(String candy) { return config.getStringList("candies." + candy + ".messages-recovery"); }
    public int getUseCooldown(String candy) { return config.getInt("candies." + candy + ".use-cooldown-seconds", 30); }

    private List<CandyEffect> parseEffects(String path) {
        List<String> raw = config.getStringList(path);
        List<CandyEffect> effects = new ArrayList<>();
        for (String entry : raw) {
            String[] parts = entry.split(",");
            if (parts.length != 3) continue;
            try {
                PotionEffectType type = Registry.EFFECT.get(NamespacedKey.minecraft(parts[0].trim().toLowerCase(Locale.ROOT)));
                int amplifier = Integer.parseInt(parts[1].trim());
                int baseDuration = Integer.parseInt(parts[2].trim());
                if (type != null) effects.add(new CandyEffect(type, amplifier, baseDuration));
            } catch (NumberFormatException e) {
                plugin.getLogger().warning("Failed to parse effect entry '" + entry + "': " + e.getMessage());
            }
        }
        return effects;
    }
}
