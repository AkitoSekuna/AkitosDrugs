package com.akito_sekuna.candy.utils;

import com.akito_sekuna.candy.effects.DriftEffect;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class DriftListener implements Listener {

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        DriftEffect.resume(event.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        DriftEffect.suspend(event.getPlayer().getUniqueId());
    }
}
