package com.akito_sekuna.candy.utils;

import com.akito_sekuna.candy.Main;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CandyMenuListener implements Listener {

    private final Main plugin;
    private final Map<UUID, Long> cooldowns = new HashMap<>();
    private static final long COOLDOWN_MS = 100L;

    public CandyMenuListener(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (!event.getView().title().equals(CandyMenu.TITLE)) return;

        event.setCancelled(true);
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null) return;

        int slot = event.getRawSlot();

        if (slot == 46) { CandyMenu.switchTab(player, "sweet", plugin); return; }
        if (slot == 49) { CandyMenu.switchTab(player, "fizzy", plugin); return; }
        if (slot == 52) { CandyMenu.switchTab(player, "sour", plugin); return; }
        if (slot == 8) { CandyMenu.cycleSort(player, plugin); return; }

        if (clicked.getType().name().contains("STAINED_GLASS_PANE")) return;

        UUID uuid = player.getUniqueId();
        long now = System.currentTimeMillis();
        if (cooldowns.containsKey(uuid) && now - cooldowns.get(uuid) < COOLDOWN_MS) {
            player.sendMessage(Component.text("Wait a moment!", NamedTextColor.RED));
            return;
        }
        cooldowns.put(uuid, now);
        player.getInventory().addItem(clicked.clone());
    }
}
