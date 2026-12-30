package com.akito_sekuna.drugs.utils;

import com.akito_sekuna.drugs.Main;
import com.akito_sekuna.drugs.managers.EffectEngine;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

public class DrugEffectListener implements Listener {

    private final Main plugin;

    public DrugEffectListener(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onRightClick(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (!event.getAction().isRightClick()) return;

        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();
        String drug = DrugItemUtil.getDrugId(plugin, item);
        if (drug == null) return;

        event.setCancelled(true);

        UUID uuid = player.getUniqueId();
        long now = System.currentTimeMillis();
        long cooldownMs = plugin.getSettingsManager().getUseCooldown(drug) * 1000L;

        // Persisted in AddictionManager's addiction.yml rather than kept in memory here,
        // so a use-cooldown survives a server restart instead of silently resetting to
        // zero for every player the moment the plugin reloads.
        long lastUse = plugin.getAddictionManager().getCooldown(uuid, drug);
        if (lastUse > 0L) {
            long elapsed = now - lastUse;
            if (elapsed < cooldownMs) {
                long remaining = (cooldownMs - elapsed) / 1000 + 1;
                player.sendMessage(Component.text("Wait ", NamedTextColor.RED)
                        .append(Component.text(remaining + "s ", NamedTextColor.WHITE))
                        .append(Component.text("before using ", NamedTextColor.RED))
                        .append(Component.text(drug, NamedTextColor.WHITE))
                        .append(Component.text(" again.", NamedTextColor.RED)));
                return;
            }
        }

        plugin.getAddictionManager().setCooldown(uuid, drug, now);

        if (item.getAmount() > 1) {
            item.setAmount(item.getAmount() - 1);
        } else {
            player.getInventory().setItemInMainHand(new ItemStack(Material.AIR));
        }

        plugin.getAddictionManager().addScore(uuid, drug, plugin.getSettingsManager().getAddictionPerUse(drug));
        double scoreAfter = plugin.getAddictionManager().getScore(uuid, drug);

        EffectEngine.applyPositives(player, drug, scoreAfter, plugin.getSettingsManager());
        EffectEngine.sendDrugMessages(player, drug, scoreAfter, plugin.getSettingsManager());

        Particle particle = Particle.valueOf(plugin.getSettingsManager().getParticleType(drug));
        int count = plugin.getSettingsManager().getParticleCount(drug);
        double spread = plugin.getSettingsManager().getParticleSpread(drug);
        double speed = plugin.getSettingsManager().getParticleSpeed(drug);
        player.spawnParticle(particle, player.getLocation().add(0, 1, 0), count, spread, spread, spread, speed);
    }
}
