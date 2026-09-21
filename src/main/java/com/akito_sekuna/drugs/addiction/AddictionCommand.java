package com.akito_sekuna.drugs.addiction;

import com.akito_sekuna.drugs.Main;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class AddictionCommand implements CommandExecutor {

    private final Main plugin;

    public AddictionCommand(Main plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("This command can only be used by players!"));
            return true;
        }
        showAddiction(player, player.getUniqueId(), plugin);
        return true;
    }

    public static void showAddiction(Player viewer, UUID target, Main plugin) {
        AddictionManager manager = plugin.getAddictionManager();
        if (manager.getDrugsForPlayer(target).isEmpty()) {
            viewer.sendMessage(Component.text("No active addictions.", NamedTextColor.GREEN));
            return;
        }
        viewer.sendMessage(Component.text("--- ", NamedTextColor.DARK_GRAY)
                .append(Component.text("Addictions", NamedTextColor.RED))
                .append(Component.text(" ---", NamedTextColor.DARK_GRAY)));
        for (String drug : manager.getDrugsForPlayer(target)) {
            double score = manager.getScore(target, drug);
            viewer.sendMessage(Component.text(drug + ": ", NamedTextColor.GRAY)
                    .append(Component.text(String.format("%.1f", score), NamedTextColor.RED))
                    .append(Component.text("/100", NamedTextColor.GRAY)));
        }
    }
}
