package com.akito_sekuna.candy.managers;

import com.akito_sekuna.candy.Main;
import com.akito_sekuna.candy.effects.*;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;

import java.util.List;
import java.util.Random;

public class EffectEngine {

    private static final Random RANDOM = new Random();

    public static void applyPositives(Player player, String candy, double score, SettingsManager settings) {
        clearNegatives(player, candy, settings);
        List<CandyEffect> effects = settings.getPositiveEffects(candy);
        double scaling = settings.getPositiveDurationScaling();
        double durationMultiplier = 1.0 - (score / 100.0 * scaling);
        for (CandyEffect effect : effects) {
            int duration = (int) (effect.baseDuration() * durationMultiplier);
            player.addPotionEffect(new PotionEffect(effect.type(), duration, effect.amplifier(), false, true));
        }

        if (settings.isDriftEnabled(candy)) {
            DriftEffect.activate(player, settings.getDriftDuration(candy));
            Main.getInstance().getEffectsTracker().record("drift");
        }
        if (settings.isPeaceEnabled(candy)) {
            PeaceEffect.activate(player, settings.getPeaceDuration(candy));
            Main.getInstance().getEffectsTracker().record("peace");
        }
        if (settings.isAuraEnabled(candy)) {
            AuraEffect.trigger(player, candy, settings);
            Main.getInstance().getEffectsTracker().record("aura");
        }
        if (settings.isDreamEnabled(candy)) {
            DreamEffect.activate(player, settings.getDreamDuration(candy));
            Main.getInstance().getEffectsTracker().record("dream");
        }
        if (settings.isInvShuffleEnabled(candy)) {
            InvShuffleEffect.startSession(player, candy, settings.getDreamDuration(candy));
            Main.getInstance().getEffectsTracker().record("inv-shuffle");
        }
        if (settings.isTeleportEffectEnabled(candy)) {
            double threshold = settings.getTeleportChanceThreshold(candy);
            if (threshold == 0 || TeleportEffect.shouldTrigger(candy, score, settings)) {
                TeleportEffect.trigger(player, candy, settings);
                Main.getInstance().getEffectsTracker().record("teleport");
            }
        }
        if (settings.isAmnesiaEffectEnabled(candy)) {
            AmnesiaEffect.trigger(player);
            Main.getInstance().getEffectsTracker().record("amnesia");
        }
    }

    public static void applyNegatives(Player player, String candy, double score, SettingsManager settings) {
        if (score <= 0) return;
        List<CandyEffect> effects = settings.getNegativeEffects(candy);
        double intensity = score / 100.0;
        double ampScaling = settings.getNegativeAmplifierScaling();
        for (CandyEffect effect : effects) {
            int duration = (int) (effect.baseDuration() * intensity);
            int amplifier = (int) (effect.amplifier() + (intensity * ampScaling));
            player.addPotionEffect(new PotionEffect(effect.type(), duration, amplifier, false, true));
        }
    }

    public static void sendCandyMessages(Player player, String candy, double score, SettingsManager settings) {
        int threshold = settings.getMessageThreshold(candy);
        List<String> pool = score >= threshold ? settings.getMessagesHigh(candy) : settings.getMessagesLow(candy);
        if (pool.isEmpty()) return;
        player.sendMessage(LegacyComponentSerializer.legacySection().deserialize(pool.get(RANDOM.nextInt(pool.size()))));
    }

    public static void clearNegatives(Player player, String candy, SettingsManager settings) {
        for (CandyEffect effect : settings.getNegativeEffects(candy)) {
            player.removePotionEffect(effect.type());
        }
    }

    public static void sendRecoveryMessage(Player player, String candy, SettingsManager settings) {
        List<String> pool = settings.getMessagesRecovery(candy);
        if (pool.isEmpty()) return;
        player.sendMessage(LegacyComponentSerializer.legacySection().deserialize(pool.get(RANDOM.nextInt(pool.size()))));
    }
}
