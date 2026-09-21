package com.akito_sekuna.drugs.effects;

import com.akito_sekuna.drugs.Main;
import com.akito_sekuna.lobby.api.ITreasureCooldownService;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;

import java.util.Optional;

/**
 * Resets the player's AkitosLobby treasure-head cooldowns, via AkitosCore's
 * service registry. Only ITreasureCooldownService (the interface) is referenced,
 * never AkitosLobby's concrete Main class, so this stays a soft integration:
 * AkitosLobby is a provided-scope compile dependency (for the interface type
 * only) and a plugin.yml softdepend, never a hard runtime requirement.
 */
public class AmnesiaEffect {

    public static void trigger(Player player) {
        Optional<ITreasureCooldownService> service = Main.getInstance().getCoreAPI()
                .getServiceRegistry().get(ITreasureCooldownService.class);

        if (service.isPresent()) {
            service.get().resetAllCooldowns(player.getUniqueId());
            player.sendMessage(Component.text(
                    "Your mind feels wiped clean... every treasure head feels new again.",
                    NamedTextColor.LIGHT_PURPLE
            ));
            return;
        }

        player.sendMessage(Component.text(
                "You forget something, but there was nothing to forget.",
                NamedTextColor.GRAY
        ));
    }
}
