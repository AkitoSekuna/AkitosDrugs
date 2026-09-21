package com.akito_sekuna.drugs.utils;

import com.akito_sekuna.drugs.Main;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;
import java.util.stream.Collectors;

public class DrugMenu {

    public static final Component TITLE = Component.text("Drug Menu", NamedTextColor.DARK_GRAY);

    private static final Map<UUID, String> activeTabs = new HashMap<>();
    private static final Map<UUID, String> activeSorts = new HashMap<>();
    private static final String[] SORT_MODES = {"most-recent", "a-z", "most-addictive"};

    public static void open(Player player, Main plugin) {
        activeTabs.put(player.getUniqueId(), "illegal");
        activeSorts.put(player.getUniqueId(), "most-recent");
        Inventory menu = Bukkit.createInventory(null, 54, TITLE);
        fillBorder(menu);
        fillTabs(menu, "illegal");
        fillSortButton(menu, "most-recent");
        renderDrugs(menu, "illegal", "most-recent", plugin);
        player.openInventory(menu);
    }

    public static void switchTab(Player player, String tab, Main plugin) {
        activeTabs.put(player.getUniqueId(), tab);
        String sort = activeSorts.getOrDefault(player.getUniqueId(), "most-recent");
        Inventory menu = player.getOpenInventory().getTopInventory();
        clearDrugSlots(menu);
        fillTabs(menu, tab);
        renderDrugs(menu, tab, sort, plugin);
    }

    public static void cycleSort(Player player, Main plugin) {
        String current = activeSorts.getOrDefault(player.getUniqueId(), "most-recent");
        String next = SORT_MODES[(Arrays.asList(SORT_MODES).indexOf(current) + 1) % SORT_MODES.length];
        activeSorts.put(player.getUniqueId(), next);
        String tab = activeTabs.getOrDefault(player.getUniqueId(), "illegal");
        Inventory menu = player.getOpenInventory().getTopInventory();
        clearDrugSlots(menu);
        fillSortButton(menu, next);
        renderDrugs(menu, tab, next, plugin);
    }

    private static void fillBorder(Inventory menu) {
        ItemStack gray = makePane(Material.GRAY_STAINED_GLASS_PANE, Component.empty());
        int[] border = {0,1,2,3,4,5,6,7,8,9,17,18,26,27,35,36,44,45,46,47,48,49,50,51,52,53};
        for (int slot : border) menu.setItem(slot, gray);
    }

    private static void fillTabs(Inventory menu, String activeTab) {
        menu.setItem(46, makePane(activeTab.equals("legal") ? Material.LIME_STAINED_GLASS_PANE : Material.GREEN_STAINED_GLASS_PANE, Component.text("Legal", NamedTextColor.GREEN)));
        menu.setItem(49, makePane(activeTab.equals("grayzone") ? Material.YELLOW_STAINED_GLASS_PANE : Material.ORANGE_STAINED_GLASS_PANE, Component.text("Gray-zone", NamedTextColor.YELLOW)));
        menu.setItem(52, makePane(activeTab.equals("illegal") ? Material.RED_STAINED_GLASS_PANE : Material.BROWN_STAINED_GLASS_PANE, Component.text("Illegal", NamedTextColor.RED)));
    }

    private static void fillSortButton(Inventory menu, String sortMode) {
        ItemStack button = new ItemStack(Material.HOPPER);
        ItemMeta meta = button.getItemMeta();
        Component label = switch (sortMode) {
            case "a-z" -> Component.text("Sort: ", NamedTextColor.WHITE).append(Component.text("A-Z", NamedTextColor.AQUA));
            case "most-addictive" -> Component.text("Sort: ", NamedTextColor.WHITE).append(Component.text("Most Addictive", NamedTextColor.RED));
            default -> Component.text("Sort: ", NamedTextColor.WHITE).append(Component.text("Most Recent", NamedTextColor.GRAY));
        };
        meta.displayName(label);
        meta.lore(List.of(Component.text("Click to cycle sort mode", NamedTextColor.GRAY)));
        button.setItemMeta(meta);
        menu.setItem(8, button);
    }

    private static void renderDrugs(Inventory menu, String tab, String sortMode, Main plugin) {
        int[] drugSlots = {10,11,12,13,14,15,16,19,20,21,22,23,24,25,28,29,30,31,32,33,34};
        int index = 0;
        for (String drug : getSortedDrugs(tab, sortMode, plugin)) {
            if (index >= drugSlots.length) break;
            ItemStack item = new ItemStack(plugin.getSettingsManager().getItem(drug));
            ItemMeta meta = item.getItemMeta();
            meta.displayName(LegacyComponentSerializer.legacySection().deserialize(plugin.getSettingsManager().getDisplayName(drug)));
            List<Component> lore = plugin.getSettingsManager().getLore(drug).stream()
                    .map(line -> LegacyComponentSerializer.legacySection().deserialize(line))
                    .collect(Collectors.toList());
            lore.add(Component.empty());
            lore.add(Component.text("akitosdrugs:" + drug, NamedTextColor.DARK_GRAY));
            meta.lore(lore);
            item.setItemMeta(meta);
            menu.setItem(drugSlots[index++], item);
        }
    }

    private static List<String> getSortedDrugs(String tab, String sortMode, Main plugin) {
        List<String> drugs = plugin.getSettingsManager().getDrugNames().stream()
                .filter(drug -> plugin.getSettingsManager().getCategory(drug).equals(tab))
                .collect(Collectors.toList());
        switch (sortMode) {
            case "a-z" -> drugs.sort(Comparator.comparing(drug -> plugin.getSettingsManager().getDisplayName(drug).replaceAll("\u00a7.", "")));
            case "most-addictive" -> drugs.sort(Comparator.comparingDouble(drug -> -plugin.getSettingsManager().getAddictionPerUse(drug)));
            default -> Collections.reverse(drugs);
        }
        return drugs;
    }

    private static void clearDrugSlots(Inventory menu) {
        int[] drugSlots = {10,11,12,13,14,15,16,19,20,21,22,23,24,25,28,29,30,31,32,33,34};
        for (int slot : drugSlots) menu.setItem(slot, null);
    }

    private static ItemStack makePane(Material material, Component name) {
        ItemStack pane = new ItemStack(material);
        ItemMeta meta = pane.getItemMeta();
        meta.displayName(name);
        pane.setItemMeta(meta);
        return pane;
    }
}
