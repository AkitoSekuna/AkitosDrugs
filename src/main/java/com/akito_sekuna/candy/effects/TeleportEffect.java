package com.akito_sekuna.candy.effects;

import com.akito_sekuna.candy.managers.SettingsManager;
import com.akito_sekuna.candy.utils.LocationUtil;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Random;

public class TeleportEffect {

    private static final Random RANDOM = new Random();

    public static void trigger(Player player, String candy, SettingsManager settings) {
        int radius = settings.getTeleportRadius(candy);
        boolean cameraRotation = settings.isCameraRotationEnabled(candy);
        boolean invShuffle = settings.isTeleportInvShuffle(candy);
        boolean blindness = settings.isTeleportBlindness(candy);
        boolean nausea = settings.isTeleportNausea(candy);
        int durationTicks = settings.getTeleportDuration(candy) * 20;

        if (blindness) player.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, durationTicks, 1, false, false));
        if (nausea) player.addPotionEffect(new PotionEffect(PotionEffectType.NAUSEA, durationTicks, 0, false, false));
        if (invShuffle) InvShuffleEffect.shuffle(player);

        Location safe = LocationUtil.findSafeLocation(player.getLocation(), radius);
        if (safe == null) safe = player.getLocation();

        if (cameraRotation) {
            safe.setYaw(RANDOM.nextFloat() * 360);
            safe.setPitch((RANDOM.nextFloat() * 60) - 30);
        }

        player.teleport(safe);
        player.sendActionBar(Component.text("The floor slips away...", NamedTextColor.RED));
    }

    public static boolean shouldTrigger(String candy, double score, SettingsManager settings) {
        double threshold = settings.getTeleportChanceThreshold(candy);
        if (score < threshold) return false;
        double chance = (score - threshold) / (100 - threshold) * 0.20 + 0.05;
        return RANDOM.nextDouble() < chance;
    }
}
