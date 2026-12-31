package com.akito_sekuna.candy.utils;

import com.akito_sekuna.candy.Main;
import com.akito_sekuna.candy.managers.EffectEngine;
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

public class CandyEffectListener implements Listener {

    private final Main plugin;

    public CandyEffectListener(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onRightClick(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (!event.getAction().isRightClick()) return;

        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();
        String candy = CandyItemUtil.getCandyId(plugin, item);
        if (candy == null) return;

        event.setCancelled(true);

        UUID uuid = player.getUniqueId();
        long now = System.currentTimeMillis();
        long cooldownMs = plugin.getSettingsManager().getUseCooldown(candy) * 1000L;

        // Persisted in SweetToothManager's sweet-tooth.yml rather than kept in memory here,
        // so a use-cooldown survives a server restart instead of silently resetting to
        // zero for every player the moment the plugin reloads.
        long lastUse = plugin.getSweetToothManager().getCooldown(uuid, candy);
        if (lastUse > 0L) {
            long elapsed = now - lastUse;
            if (elapsed < cooldownMs) {
                long remaining = (cooldownMs - elapsed) / 1000 + 1;
                player.sendMessage(Component.text("Wait ", NamedTextColor.RED)
                        .append(Component.text(remaining + "s ", NamedTextColor.WHITE))
                        .append(Component.text("before eating ", NamedTextColor.RED))
                        .append(Component.text(candy, NamedTextColor.WHITE))
                        .append(Component.text(" again.", NamedTextColor.RED)));
                return;
            }
        }

        plugin.getSweetToothManager().setCooldown(uuid, candy, now);

        if (item.getAmount() > 1) {
            item.setAmount(item.getAmount() - 1);
        } else {
            player.getInventory().setItemInMainHand(new ItemStack(Material.AIR));
        }

        plugin.getSweetToothManager().addScore(uuid, candy, plugin.getSettingsManager().getSugarPerUse(candy));
        double scoreAfter = plugin.getSweetToothManager().getScore(uuid, candy);

        EffectEngine.applyPositives(player, candy, scoreAfter, plugin.getSettingsManager());
        EffectEngine.sendCandyMessages(player, candy, scoreAfter, plugin.getSettingsManager());

        Particle particle = Particle.valueOf(plugin.getSettingsManager().getParticleType(candy));
        int count = plugin.getSettingsManager().getParticleCount(candy);
        double spread = plugin.getSettingsManager().getParticleSpread(candy);
        double speed = plugin.getSettingsManager().getParticleSpeed(candy);
        player.spawnParticle(particle, player.getLocation().add(0, 1, 0), count, spread, spread, spread, speed);
    }
}
