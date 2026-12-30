package com.akito_sekuna.drugs.utils;

import com.akito_sekuna.drugs.Main;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;

/**
 * Drug item identity is server-authoritative via a PersistentDataContainer tag, not the
 * lore text. The lore line ("akitosdrugs:<drug>") is kept purely for display, players
 * still see it, it is just no longer trusted to decide what an item actually is. This
 * class is the one place both new-item creation (DrugMenu) and the two migration paths
 * (join-time, on-demand chunk scan) touch that tag, so they can't drift apart.
 */
public final class DrugItemUtil {

    private DrugItemUtil() {}

    private static NamespacedKey key(Main plugin) {
        return new NamespacedKey(plugin, "drug_id");
    }

    /** Server-side identity. Returns the drug name, or null if this item isn't a tagged drug. */
    public static String getDrugId(Main plugin, ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        ItemMeta meta = item.getItemMeta();
        return meta.getPersistentDataContainer().get(key(plugin), PersistentDataType.STRING);
    }

    /**
     * Builds a fresh drug item exactly as the drug menu shows it (name, lore, identity tag), or null when no
     * drug has that name. The drug menu and /ad give both use this, so the two can't drift apart.
     */
    public static ItemStack create(Main plugin, String drug) {
        if (!plugin.getSettingsManager().getDrugNames().contains(drug)) return null;

        ItemStack item = new ItemStack(plugin.getSettingsManager().getItem(drug));
        ItemMeta meta = item.getItemMeta();
        meta.displayName(LegacyComponentSerializer.legacySection().deserialize(plugin.getSettingsManager().getDisplayName(drug)));
        List<Component> lore = new ArrayList<>();
        for (String line : plugin.getSettingsManager().getLore(drug)) {
            lore.add(LegacyComponentSerializer.legacySection().deserialize(line));
        }
        lore.add(Component.empty());
        lore.add(Component.text("akitosdrugs:" + drug, NamedTextColor.DARK_GRAY));
        meta.lore(lore);
        item.setItemMeta(meta);
        tag(plugin, item, drug);
        return item;
    }

    /** Stamps the tag. Used when a drug item is freshly created, where the drug is already known. */
    public static void tag(Main plugin, ItemStack item, String drugId) {
        ItemMeta meta = item.getItemMeta();
        meta.getPersistentDataContainer().set(key(plugin), PersistentDataType.STRING, drugId);
        item.setItemMeta(meta);
    }

    /**
     * Legacy identity, lore-only. Only used by the migration paths below to find items that
     * predate the PDC tag; never used by DrugEffectListener to decide whether to fire an effect.
     */
    private static String getDrugIdFromLore(ItemStack item) {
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

    /**
     * Migrates a single item in place if it needs it: already-tagged or non-matching items are
     * left untouched. Returns true if the item was changed (caller is responsible for writing
     * the mutated ItemStack back into whatever inventory/container it came from, since some
     * callers work off cloned/detached ItemStacks).
     */
    public static boolean migrateIfNeeded(Main plugin, ItemStack item) {
        if (item == null) return false;
        if (getDrugId(plugin, item) != null) return false; // already tagged, nothing to do
        String legacyId = getDrugIdFromLore(item);
        if (legacyId == null) return false; // not a drug item at all
        tag(plugin, item, legacyId);
        return true;
    }

    /**
     * On-demand world-container migration for the /ad migrate admin command. Covers what
     * join-time migration can't reach: items sitting in a loaded chest, barrel, shulker box,
     * hopper, dispenser, or dropped on the ground. Only scans currently LOADED chunks, an
     * unloaded chunk has no in-memory container inventories to touch; re-running the command
     * after more of the world has been loaded (players walking around) will pick up more.
     * Returns the number of items actually migrated.
     */
    public static int migrateLoadedChunk(Main plugin, org.bukkit.Chunk chunk) {
        int migrated = 0;

        // false = live BlockState, operates on the real tile entity directly. The default
        // no-arg getTileEntities() returns a detached snapshot instead, whose ItemMeta
        // mutations would silently not persist back to the actual container.
        for (org.bukkit.block.BlockState state : chunk.getTileEntities(false)) {
            if (!(state instanceof org.bukkit.inventory.InventoryHolder holder)) continue;
            for (ItemStack item : holder.getInventory().getContents()) {
                if (migrateIfNeeded(plugin, item)) migrated++;
            }
        }

        for (org.bukkit.entity.Entity entity : chunk.getEntities()) {
            if (!(entity instanceof org.bukkit.entity.Item droppedItem)) continue;
            if (migrateIfNeeded(plugin, droppedItem.getItemStack())) migrated++;
        }

        return migrated;
    }
}
