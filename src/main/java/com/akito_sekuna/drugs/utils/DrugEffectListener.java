package com.akito_sekuna.drugs.utils;

import com.akito_sekuna.drugs.Main;
import com.akito_sekuna.drugs.managers.EffectEngine;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class DrugEffectListener implements Listener {

    private final Main plugin;
    private final Map<UUID, Map<String, Long>> cooldowns = new HashMap<>();

    public DrugEffectListener(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onRightClick(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        if (!event.getAction().isRightClick()) return;

        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();
        String drug = getDrugName(item);
        if (drug == null) return;

        event.setCancelled(true);

        UUID uuid = player.getUniqueId();
        long now = System.currentTimeMillis();
        long cooldownMs = plugin.getSettingsManager().getUseCooldown(drug) * 1000L;

        cooldowns.putIfAbsent(uuid, new HashMap<>());
        Map<String, Long> playerCooldowns = cooldowns.get(uuid);

        if (playerCooldowns.containsKey(drug)) {
            long elapsed = now - playerCooldowns.get(drug);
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

        playerCooldowns.put(drug, now);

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

    private String getDrugName(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        ItemMeta meta = item.getItemMeta();
        List<Component> lore = meta.lore();
        if (lore == null) return null;
        for (Component line : lore) {
            String plain = PlainTextComponentSerializer.plainText().serialize(line);
            if (plain.contains("akitosdrugs:")) {
                return plain.replace("akitosdrugs:", "").trim();
            }
        }
        return null;
    }
}
