package com.akito_sekuna.drugs.effects;

import com.akito_sekuna.drugs.managers.DrugEffect;
import com.akito_sekuna.drugs.managers.SettingsManager;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;

import java.util.List;

public class AuraEffect {

    public static void trigger(Player player, String drug, SettingsManager settings) {
        int radius = settings.getAuraRadius(drug);
        List<DrugEffect> effects = settings.getAuraEffects(drug);

        player.getWorld().getNearbyEntities(player.getLocation(), radius, radius, radius).stream()
                .filter(e -> e instanceof Player && !e.equals(player))
                .map(e -> (Player) e)
                .forEach(nearby -> {
                    int displaySeconds = 0;
                    for (DrugEffect effect : effects) {
                        nearby.addPotionEffect(new PotionEffect(
                                effect.type(), effect.baseDuration(), effect.amplifier(), false, true
                        ));
                        displaySeconds = effect.baseDuration() / 20;
                    }
                    nearby.sendMessage(Component.text("You feel a warm wave of energy from nearby...", NamedTextColor.LIGHT_PURPLE));
                    final int seconds = displaySeconds;
                    nearby.sendActionBar(Component.text("Someone's energy is washing over you... ", NamedTextColor.LIGHT_PURPLE)
                            .append(Component.text("[" + seconds + "s]", NamedTextColor.GRAY)));
                });
    }
}
