package com.akito_sekuna.candy;

import com.akito_sekuna.candy.sweettooth.SweetToothCommand;
import com.akito_sekuna.candy.utils.CandyMenu;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class MainCommand implements CommandExecutor {

    private final Main plugin;

    public MainCommand(Main plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 0) { sendHelp(sender); return true; }

        if (args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("akitoscandy.admin.reload")) {
                sender.sendMessage(Component.text("You don't have permission to do this!", NamedTextColor.RED));
                return true;
            }
            plugin.onCoreReload(plugin.getCoreAPI(), com.akito_sekuna.core.ReloadReason.ADMIN_COMMAND);
            sender.sendMessage(Component.text("AkitosCandy reloaded!", NamedTextColor.GREEN));
            return true;
        }

        if (args[0].equalsIgnoreCase("give")) {
            if (!sender.hasPermission("akitoscandy.admin.give")) {
                sender.sendMessage(Component.text("You don't have permission to do this!", NamedTextColor.RED));
                return true;
            }
            if (args.length < 3 || args.length > 4) { sendHelp(sender); return true; }

            Player target = Bukkit.getPlayer(args[1]);
            if (target == null) { sender.sendMessage(Component.text("Player not found!", NamedTextColor.RED)); return true; }

            org.bukkit.inventory.ItemStack item = com.akito_sekuna.candy.utils.CandyItemUtil.create(plugin, args[2]);
            if (item == null) {
                sender.sendMessage(Component.text("Unknown candy: ", NamedTextColor.RED).append(Component.text(args[2], NamedTextColor.WHITE)));
                return true;
            }

            int amount = 1;
            if (args.length == 4) {
                try {
                    amount = Integer.parseInt(args[3]);
                } catch (NumberFormatException e) {
                    sender.sendMessage(Component.text("Invalid amount!", NamedTextColor.RED));
                    return true;
                }
                if (amount < 1 || amount > item.getMaxStackSize()) {
                    sender.sendMessage(Component.text("Amount must be between 1 and " + item.getMaxStackSize() + ".", NamedTextColor.RED));
                    return true;
                }
            }

            item.setAmount(amount);
            for (org.bukkit.inventory.ItemStack rest : target.getInventory().addItem(item).values()) {
                target.getWorld().dropItemNaturally(target.getLocation(), rest);
            }
            sender.sendMessage(Component.text("Gave ", NamedTextColor.GREEN)
                    .append(Component.text(amount + "x " + args[2], NamedTextColor.WHITE))
                    .append(Component.text(" to ", NamedTextColor.GREEN))
                    .append(Component.text(target.getName(), NamedTextColor.WHITE))
                    .append(Component.text(".", NamedTextColor.GREEN)));
            return true;
        }

        if (args[0].equalsIgnoreCase("menu")) {
            if (!(sender instanceof Player player)) { sender.sendMessage(Component.text("Players only!")); return true; }
            if (!player.hasPermission("akitoscandy.admin.menu")) { player.sendMessage(Component.text("No permission!", NamedTextColor.RED)); return true; }
            CandyMenu.open(player, plugin);
            return true;
        }

        if (args[0].equalsIgnoreCase("sweettooth")) {
            if (!(sender instanceof Player player)) { sender.sendMessage(Component.text("Players only!")); return true; }
            if (!player.hasPermission("akitoscandy.admin.sweettooth")) { player.sendMessage(Component.text("No permission!", NamedTextColor.RED)); return true; }
            if (args.length == 2) {
                Player target = Bukkit.getPlayer(args[1]);
                if (target == null) { player.sendMessage(Component.text("Player not found!", NamedTextColor.RED)); return true; }
                player.sendMessage(Component.text("--- ", NamedTextColor.DARK_GRAY)
                        .append(Component.text(target.getName() + "'s Sweet Tooth", NamedTextColor.RED))
                        .append(Component.text(" ---", NamedTextColor.DARK_GRAY)));
                SweetToothCommand.showSweetTooth(player, target.getUniqueId(), plugin);
                return true;
            }
            if (args.length == 3 && args[1].equalsIgnoreCase("reset")) {
                Player target = Bukkit.getPlayer(args[2]);
                if (target == null) { player.sendMessage(Component.text("Player not found!", NamedTextColor.RED)); return true; }
                plugin.getSweetToothManager().resetPlayer(target.getUniqueId());
                player.sendMessage(Component.text("Reset ", NamedTextColor.GREEN)
                        .append(Component.text(target.getName(), NamedTextColor.WHITE))
                        .append(Component.text("'s sweet tooth.", NamedTextColor.GREEN)));
                target.sendMessage(Component.text("Your sweet tooth has been reset by an admin.", NamedTextColor.GREEN));
                return true;
            }
            if (args.length == 5 && args[1].equalsIgnoreCase("set")) {
                Player target = Bukkit.getPlayer(args[2]);
                if (target == null) { player.sendMessage(Component.text("Player not found!", NamedTextColor.RED)); return true; }
                String candy = args[3];
                if (!plugin.getSettingsManager().getCandyNames().contains(candy)) {
                    player.sendMessage(Component.text("Unknown candy: ", NamedTextColor.RED).append(Component.text(candy, NamedTextColor.WHITE)));
                    return true;
                }
                try {
                    double amount = Double.parseDouble(args[4]);
                    plugin.getSweetToothManager().setScore(target.getUniqueId(), candy, amount);
                    player.sendMessage(Component.text("Set ", NamedTextColor.GREEN)
                            .append(Component.text(target.getName(), NamedTextColor.WHITE))
                            .append(Component.text("'s ", NamedTextColor.GREEN))
                            .append(Component.text(candy, NamedTextColor.WHITE))
                            .append(Component.text(" sweet tooth to ", NamedTextColor.GREEN))
                            .append(Component.text(String.valueOf(amount), NamedTextColor.WHITE))
                            .append(Component.text(".", NamedTextColor.GREEN)));
                    target.sendMessage(Component.text("An admin has modified your " + candy + " sweet tooth.", NamedTextColor.RED));
                } catch (NumberFormatException e) {
                    player.sendMessage(Component.text("Invalid amount!", NamedTextColor.RED));
                }
                return true;
            }
            sendHelp(sender);
            return true;
        }

        if (args[0].equalsIgnoreCase("reset") && args.length == 2) {
            if (!sender.hasPermission("akitoscandy.admin.sweettooth")) { sender.sendMessage(Component.text("No permission!", NamedTextColor.RED)); return true; }
            Player target = Bukkit.getPlayer(args[1]);
            if (target == null) { sender.sendMessage(Component.text("Player not found!", NamedTextColor.RED)); return true; }
            plugin.getSweetToothManager().resetPlayer(target.getUniqueId());
            sender.sendMessage(Component.text("Reset ", NamedTextColor.GREEN)
                    .append(Component.text(target.getName(), NamedTextColor.WHITE))
                    .append(Component.text("'s sweet tooth.", NamedTextColor.GREEN)));
            target.sendMessage(Component.text("Your sweet tooth has been reset by an admin.", NamedTextColor.GREEN));
            return true;
        }

        if (args[0].equalsIgnoreCase("set") && args.length == 4) {
            if (!sender.hasPermission("akitoscandy.admin.sweettooth")) { sender.sendMessage(Component.text("No permission!", NamedTextColor.RED)); return true; }
            Player target = Bukkit.getPlayer(args[1]);
            if (target == null) { sender.sendMessage(Component.text("Player not found!", NamedTextColor.RED)); return true; }
            String candy = args[2];
            if (!plugin.getSettingsManager().getCandyNames().contains(candy)) {
                sender.sendMessage(Component.text("Unknown candy: ", NamedTextColor.RED).append(Component.text(candy, NamedTextColor.WHITE)));
                return true;
            }
            try {
                double amount = Double.parseDouble(args[3]);
                plugin.getSweetToothManager().setScore(target.getUniqueId(), candy, amount);
                sender.sendMessage(Component.text("Set ", NamedTextColor.GREEN)
                        .append(Component.text(target.getName(), NamedTextColor.WHITE))
                        .append(Component.text("'s ", NamedTextColor.GREEN))
                        .append(Component.text(candy, NamedTextColor.WHITE))
                        .append(Component.text(" sweet tooth to ", NamedTextColor.GREEN))
                        .append(Component.text(String.valueOf(amount), NamedTextColor.WHITE))
                        .append(Component.text(".", NamedTextColor.GREEN)));
                target.sendMessage(Component.text("An admin has modified your " + candy + " sweet tooth.", NamedTextColor.RED));
            } catch (NumberFormatException e) {
                sender.sendMessage(Component.text("Invalid amount!", NamedTextColor.RED));
            }
            return true;
        }

        sendHelp(sender);
        return true;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(Component.text("--- ", NamedTextColor.DARK_GRAY)
                .append(Component.text("Akito's Candy", NamedTextColor.AQUA))
                .append(Component.text(" ---", NamedTextColor.DARK_GRAY)));
        sendHelpLine(sender, "/candy reload", "Reload config");
        sendHelpLine(sender, "/candy menu", "Open candy menu");
        sendHelpLine(sender, "/candy give <player> <candy> [amount]", "Give a candy item");
        sendHelpLine(sender, "/candy sweettooth <player>", "View sweet tooth");
        sendHelpLine(sender, "/candy sweettooth reset <player>", "Reset sweet tooth");
        sendHelpLine(sender, "/candy sweettooth set <player> <candy> <amount>", "Set sweet tooth");
        sendHelpLine(sender, "/candy reset <player>", "Reset sweet tooth (shortcut)");
        sendHelpLine(sender, "/candy set <player> <candy> <amount>", "Set sweet tooth (shortcut)");
    }

    private void sendHelpLine(CommandSender sender, String usage, String description) {
        sender.sendMessage(Component.text(usage + " ", NamedTextColor.GRAY)
                .append(Component.text("- ", NamedTextColor.DARK_GRAY))
                .append(Component.text(description, NamedTextColor.GRAY)));
    }
}
