package com.akito_sekuna.drugs.utils;

import com.akito_sekuna.drugs.Main;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

/**
 * One-time migration path (per item, not per player, harmless to run repeatedly) for drug
 * items created before item identity moved from lore text to a PersistentDataContainer tag.
 * Runs on join since a player's own inventory and ender chest are already loaded then, no
 * separate world/container scan needed for what a player is actually carrying. Does not
 * reach items sitting in a world container (chest, shulker, dropped on the ground); that's
 * covered separately by the /ad migrate admin command for an on-demand chunk scan.
 */
public class DrugMigrationListener implements Listener {

    private final Main plugin;

    public DrugMigrationListener(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        PlayerInventory inv = player.getInventory();

        for (ItemStack item : inv.getStorageContents()) {
            DrugItemUtil.migrateIfNeeded(plugin, item);
        }
        for (ItemStack item : inv.getArmorContents()) {
            DrugItemUtil.migrateIfNeeded(plugin, item);
        }
        DrugItemUtil.migrateIfNeeded(plugin, inv.getItemInOffHand());

        Inventory enderChest = player.getEnderChest();
        for (ItemStack item : enderChest.getContents()) {
            DrugItemUtil.migrateIfNeeded(plugin, item);
        }
        // getStorageContents()/getArmorContents()/getContents() return live references into
        // the player's actual inventory arrays, not copies, so migrateIfNeeded's in-place
        // ItemMeta mutation is visible immediately, no explicit write-back call needed here.
    }
}
