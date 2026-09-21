package com.akito_sekuna.drugs;

import com.akito_sekuna.drugs.addiction.AddictionCommand;
import com.akito_sekuna.drugs.utils.DrugMenu;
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
            if (!sender.hasPermission("akitosdrugs.admin.reload")) {
                sender.sendMessage(Component.text("You don't have permission to do this!", NamedTextColor.RED));
                return true;
            }
            plugin.onCoreReload(plugin.getCoreAPI(), com.akito_sekuna.core.ReloadReason.ADMIN_COMMAND);
            sender.sendMessage(Component.text("AkitosDrugs reloaded!", NamedTextColor.GREEN));
            return true;
        }

        if (args[0].equalsIgnoreCase("drugs")) {
            if (!(sender instanceof Player player)) { sender.sendMessage(Component.text("Players only!")); return true; }
            if (!player.hasPermission("akitosdrugs.admin.drugs")) { player.sendMessage(Component.text("No permission!", NamedTextColor.RED)); return true; }
            DrugMenu.open(player, plugin);
            return true;
        }

        if (args[0].equalsIgnoreCase("addiction")) {
            if (!(sender instanceof Player player)) { sender.sendMessage(Component.text("Players only!")); return true; }
            if (!player.hasPermission("akitosdrugs.admin.addiction")) { player.sendMessage(Component.text("No permission!", NamedTextColor.RED)); return true; }
            if (args.length == 2) {
                Player target = Bukkit.getPlayer(args[1]);
                if (target == null) { player.sendMessage(Component.text("Player not found!", NamedTextColor.RED)); return true; }
                player.sendMessage(Component.text("--- ", NamedTextColor.DARK_GRAY)
                        .append(Component.text(target.getName() + "'s Addictions", NamedTextColor.RED))
                        .append(Component.text(" ---", NamedTextColor.DARK_GRAY)));
                AddictionCommand.showAddiction(player, target.getUniqueId(), plugin);
                return true;
            }
            if (args.length == 3 && args[1].equalsIgnoreCase("reset")) {
                Player target = Bukkit.getPlayer(args[2]);
                if (target == null) { player.sendMessage(Component.text("Player not found!", NamedTextColor.RED)); return true; }
                plugin.getAddictionManager().resetPlayer(target.getUniqueId());
                player.sendMessage(Component.text("Reset ", NamedTextColor.GREEN)
                        .append(Component.text(target.getName(), NamedTextColor.WHITE))
                        .append(Component.text("'s addiction.", NamedTextColor.GREEN)));
                target.sendMessage(Component.text("Your addiction has been reset by an admin.", NamedTextColor.GREEN));
                return true;
            }
            if (args.length == 5 && args[1].equalsIgnoreCase("set")) {
                Player target = Bukkit.getPlayer(args[2]);
                if (target == null) { player.sendMessage(Component.text("Player not found!", NamedTextColor.RED)); return true; }
                String drug = args[3];
                if (!plugin.getSettingsManager().getDrugNames().contains(drug)) {
                    player.sendMessage(Component.text("Unknown drug: ", NamedTextColor.RED).append(Component.text(drug, NamedTextColor.WHITE)));
                    return true;
                }
                try {
                    double amount = Double.parseDouble(args[4]);
                    plugin.getAddictionManager().setScore(target.getUniqueId(), drug, amount);
                    player.sendMessage(Component.text("Set ", NamedTextColor.GREEN)
                            .append(Component.text(target.getName(), NamedTextColor.WHITE))
                            .append(Component.text("'s ", NamedTextColor.GREEN))
                            .append(Component.text(drug, NamedTextColor.WHITE))
                            .append(Component.text(" addiction to ", NamedTextColor.GREEN))
                            .append(Component.text(String.valueOf(amount), NamedTextColor.WHITE))
                            .append(Component.text(".", NamedTextColor.GREEN)));
                    target.sendMessage(Component.text("An admin has modified your " + drug + " addiction.", NamedTextColor.RED));
                } catch (NumberFormatException e) {
                    player.sendMessage(Component.text("Invalid amount!", NamedTextColor.RED));
                }
                return true;
            }
            sendHelp(sender);
            return true;
        }

        if (args[0].equalsIgnoreCase("reset") && args.length == 2) {
            if (!sender.hasPermission("akitosdrugs.admin.addiction")) { sender.sendMessage(Component.text("No permission!", NamedTextColor.RED)); return true; }
            Player target = Bukkit.getPlayer(args[1]);
            if (target == null) { sender.sendMessage(Component.text("Player not found!", NamedTextColor.RED)); return true; }
            plugin.getAddictionManager().resetPlayer(target.getUniqueId());
            sender.sendMessage(Component.text("Reset ", NamedTextColor.GREEN)
                    .append(Component.text(target.getName(), NamedTextColor.WHITE))
                    .append(Component.text("'s addiction.", NamedTextColor.GREEN)));
            target.sendMessage(Component.text("Your addiction has been reset by an admin.", NamedTextColor.GREEN));
            return true;
        }

        if (args[0].equalsIgnoreCase("set") && args.length == 4) {
            if (!sender.hasPermission("akitosdrugs.admin.addiction")) { sender.sendMessage(Component.text("No permission!", NamedTextColor.RED)); return true; }
            Player target = Bukkit.getPlayer(args[1]);
            if (target == null) { sender.sendMessage(Component.text("Player not found!", NamedTextColor.RED)); return true; }
            String drug = args[2];
            if (!plugin.getSettingsManager().getDrugNames().contains(drug)) {
                sender.sendMessage(Component.text("Unknown drug: ", NamedTextColor.RED).append(Component.text(drug, NamedTextColor.WHITE)));
                return true;
            }
            try {
                double amount = Double.parseDouble(args[3]);
                plugin.getAddictionManager().setScore(target.getUniqueId(), drug, amount);
                sender.sendMessage(Component.text("Set ", NamedTextColor.GREEN)
                        .append(Component.text(target.getName(), NamedTextColor.WHITE))
                        .append(Component.text("'s ", NamedTextColor.GREEN))
                        .append(Component.text(drug, NamedTextColor.WHITE))
                        .append(Component.text(" addiction to ", NamedTextColor.GREEN))
                        .append(Component.text(String.valueOf(amount), NamedTextColor.WHITE))
                        .append(Component.text(".", NamedTextColor.GREEN)));
                target.sendMessage(Component.text("An admin has modified your " + drug + " addiction.", NamedTextColor.RED));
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
                .append(Component.text("Akito's Drugs", NamedTextColor.AQUA))
                .append(Component.text(" ---", NamedTextColor.DARK_GRAY)));
        sendHelpLine(sender, "/ad reload", "Reload config");
        sendHelpLine(sender, "/ad drugs", "Open drug menu");
        sendHelpLine(sender, "/ad addiction <player>", "View addiction");
        sendHelpLine(sender, "/ad addiction reset <player>", "Reset addiction");
        sendHelpLine(sender, "/ad addiction set <player> <drug> <amount>", "Set addiction");
        sendHelpLine(sender, "/ad reset <player>", "Reset addiction (shortcut)");
        sendHelpLine(sender, "/ad set <player> <drug> <amount>", "Set addiction (shortcut)");
    }

    private void sendHelpLine(CommandSender sender, String usage, String description) {
        sender.sendMessage(Component.text(usage + " ", NamedTextColor.GRAY)
                .append(Component.text("- ", NamedTextColor.DARK_GRAY))
                .append(Component.text(description, NamedTextColor.GRAY)));
    }
}
