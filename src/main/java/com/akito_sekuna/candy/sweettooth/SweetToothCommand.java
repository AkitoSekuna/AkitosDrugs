package com.akito_sekuna.candy.sweettooth;

import com.akito_sekuna.candy.Main;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class SweetToothCommand implements CommandExecutor {

    private final Main plugin;

    public SweetToothCommand(Main plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("This command can only be used by players!"));
            return true;
        }
        showSweetTooth(player, player.getUniqueId(), "Sweet Tooth", plugin);
        return true;
    }

    public static void showSweetTooth(Player viewer, UUID target, String title, Main plugin) {
        SweetToothManager manager = plugin.getSweetToothManager();
        if (manager.getCandiesForPlayer(target).isEmpty()) {
            viewer.sendMessage(Component.text("No sweet tooth right now.", NamedTextColor.GREEN));
            return;
        }
        viewer.sendMessage(Component.text("--- ", NamedTextColor.DARK_GRAY)
                .append(Component.text(title, NamedTextColor.RED))
                .append(Component.text(" ---", NamedTextColor.DARK_GRAY)));
        for (String candy : manager.getCandiesForPlayer(target)) {
            double score = manager.getScore(target, candy);
            viewer.sendMessage(Component.text(candy + ": ", NamedTextColor.GRAY)
                    .append(Component.text(String.format("%.1f", score), NamedTextColor.RED))
                    .append(Component.text("/100", NamedTextColor.GRAY)));
        }
    }
}
