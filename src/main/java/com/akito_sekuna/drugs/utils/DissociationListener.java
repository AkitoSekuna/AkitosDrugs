package com.akito_sekuna.drugs.utils;

import com.akito_sekuna.drugs.effects.DissociationEffect;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class DissociationListener implements Listener {

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        DissociationEffect.resume(event.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        DissociationEffect.suspend(event.getPlayer().getUniqueId());
    }
}
