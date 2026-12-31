package com.akito_sekuna.candy.managers;

import org.bukkit.potion.PotionEffectType;

public record CandyEffect(PotionEffectType type, int amplifier, int baseDuration) {
}