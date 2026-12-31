package com.akito_sekuna.candy.utils;

import com.akito_sekuna.candy.Main;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;

/**
 * Candy item identity is a server-side PersistentDataContainer tag, not the lore text.
 * The lore line ("akitoscandy:<candy>") is only for display.
 */
public final class CandyItemUtil {

    private CandyItemUtil() {}

    private static NamespacedKey key(Main plugin) {
        return new NamespacedKey(plugin, "candy_id");
    }

    /** Server-side identity. Returns the candy name, or null if this item isn't a tagged candy. */
    public static String getCandyId(Main plugin, ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        ItemMeta meta = item.getItemMeta();
        return meta.getPersistentDataContainer().get(key(plugin), PersistentDataType.STRING);
    }

    /**
     * Builds a fresh candy item exactly as the candy menu shows it (name, lore, identity tag), or null when no
     * candy has that name. The candy menu and /candy give both use this, so the two can't drift apart.
     */
    public static ItemStack create(Main plugin, String candy) {
        if (!plugin.getSettingsManager().getCandyNames().contains(candy)) return null;

        ItemStack item = new ItemStack(plugin.getSettingsManager().getItem(candy));
        ItemMeta meta = item.getItemMeta();
        meta.displayName(LegacyComponentSerializer.legacySection().deserialize(plugin.getSettingsManager().getDisplayName(candy)));
        List<Component> lore = new ArrayList<>();
        for (String line : plugin.getSettingsManager().getLore(candy)) {
            lore.add(LegacyComponentSerializer.legacySection().deserialize(line));
        }
        lore.add(Component.empty());
        lore.add(Component.text("akitoscandy:" + candy, NamedTextColor.DARK_GRAY));
        meta.lore(lore);
        item.setItemMeta(meta);
        tag(plugin, item, candy);
        return item;
    }

    /** Stamps the tag. Used when a candy item is freshly created, where the candy is already known. */
    public static void tag(Main plugin, ItemStack item, String candyId) {
        ItemMeta meta = item.getItemMeta();
        meta.getPersistentDataContainer().set(key(plugin), PersistentDataType.STRING, candyId);
        item.setItemMeta(meta);
    }
}
