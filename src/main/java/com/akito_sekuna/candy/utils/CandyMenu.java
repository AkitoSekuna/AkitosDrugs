package com.akito_sekuna.candy.utils;

import com.akito_sekuna.candy.Main;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;
import java.util.stream.Collectors;

public class CandyMenu {

    public static final Component TITLE = Component.text("Candy Menu", NamedTextColor.DARK_GRAY);

    private static final Map<UUID, String> activeTabs = new HashMap<>();
    private static final Map<UUID, String> activeSorts = new HashMap<>();
    private static final String[] SORT_MODES = {"most-recent", "a-z", "most-sugar"};

    public static void open(Player player, Main plugin) {
        activeTabs.put(player.getUniqueId(), "sour");
        activeSorts.put(player.getUniqueId(), "most-recent");
        Inventory menu = Bukkit.createInventory(null, 54, TITLE);
        fillBorder(menu);
        fillTabs(menu, "sour");
        fillSortButton(menu, "most-recent");
        renderCandies(menu, "sour", "most-recent", plugin);
        player.openInventory(menu);
    }

    public static void switchTab(Player player, String tab, Main plugin) {
        activeTabs.put(player.getUniqueId(), tab);
        String sort = activeSorts.getOrDefault(player.getUniqueId(), "most-recent");
        Inventory menu = player.getOpenInventory().getTopInventory();
        clearCandySlots(menu);
        fillTabs(menu, tab);
        renderCandies(menu, tab, sort, plugin);
    }

    public static void cycleSort(Player player, Main plugin) {
        String current = activeSorts.getOrDefault(player.getUniqueId(), "most-recent");
        String next = SORT_MODES[(Arrays.asList(SORT_MODES).indexOf(current) + 1) % SORT_MODES.length];
        activeSorts.put(player.getUniqueId(), next);
        String tab = activeTabs.getOrDefault(player.getUniqueId(), "sour");
        Inventory menu = player.getOpenInventory().getTopInventory();
        clearCandySlots(menu);
        fillSortButton(menu, next);
        renderCandies(menu, tab, next, plugin);
    }

    private static void fillBorder(Inventory menu) {
        ItemStack gray = makePane(Material.GRAY_STAINED_GLASS_PANE, Component.empty());
        int[] border = {0,1,2,3,4,5,6,7,8,9,17,18,26,27,35,36,44,45,46,47,48,49,50,51,52,53};
        for (int slot : border) menu.setItem(slot, gray);
    }

    private static void fillTabs(Inventory menu, String activeTab) {
        menu.setItem(46, makePane(activeTab.equals("sweet") ? Material.LIME_STAINED_GLASS_PANE : Material.GREEN_STAINED_GLASS_PANE, Component.text("Sweet", NamedTextColor.GREEN)));
        menu.setItem(49, makePane(activeTab.equals("fizzy") ? Material.YELLOW_STAINED_GLASS_PANE : Material.ORANGE_STAINED_GLASS_PANE, Component.text("Fizzy", NamedTextColor.YELLOW)));
        menu.setItem(52, makePane(activeTab.equals("sour") ? Material.RED_STAINED_GLASS_PANE : Material.BROWN_STAINED_GLASS_PANE, Component.text("Sour", NamedTextColor.RED)));
    }

    private static void fillSortButton(Inventory menu, String sortMode) {
        ItemStack button = new ItemStack(Material.HOPPER);
        ItemMeta meta = button.getItemMeta();
        Component label = switch (sortMode) {
            case "a-z" -> Component.text("Sort: ", NamedTextColor.WHITE).append(Component.text("A-Z", NamedTextColor.AQUA));
            case "most-sugar" -> Component.text("Sort: ", NamedTextColor.WHITE).append(Component.text("Most Sugar", NamedTextColor.RED));
            default -> Component.text("Sort: ", NamedTextColor.WHITE).append(Component.text("Most Recent", NamedTextColor.GRAY));
        };
        meta.displayName(label);
        meta.lore(List.of(Component.text("Click to cycle sort mode", NamedTextColor.GRAY)));
        button.setItemMeta(meta);
        menu.setItem(8, button);
    }

    private static void renderCandies(Inventory menu, String tab, String sortMode, Main plugin) {
        int[] candySlots = {10,11,12,13,14,15,16,19,20,21,22,23,24,25,28,29,30,31,32,33,34};
        int index = 0;
        for (String candy : getSortedCandies(tab, sortMode, plugin)) {
            if (index >= candySlots.length) break;
            ItemStack item = CandyItemUtil.create(plugin, candy);
            if (item == null) continue;
            menu.setItem(candySlots[index++], item);
        }
    }

    private static List<String> getSortedCandies(String tab, String sortMode, Main plugin) {
        List<String> candies = plugin.getSettingsManager().getCandyNames().stream()
                .filter(candy -> plugin.getSettingsManager().getCategory(candy).equals(tab))
                .collect(Collectors.toList());
        switch (sortMode) {
            case "a-z" -> candies.sort(Comparator.comparing(candy -> plugin.getSettingsManager().getDisplayName(candy).replaceAll("\u00a7.", "")));
            case "most-sugar" -> candies.sort(Comparator.comparingDouble(candy -> -plugin.getSettingsManager().getSugarPerUse(candy)));
            default -> Collections.reverse(candies);
        }
        return candies;
    }

    private static void clearCandySlots(Inventory menu) {
        int[] candySlots = {10,11,12,13,14,15,16,19,20,21,22,23,24,25,28,29,30,31,32,33,34};
        for (int slot : candySlots) menu.setItem(slot, null);
    }

    private static ItemStack makePane(Material material, Component name) {
        ItemStack pane = new ItemStack(material);
        ItemMeta meta = pane.getItemMeta();
        meta.displayName(name);
        pane.setItemMeta(meta);
        return pane;
    }
}
