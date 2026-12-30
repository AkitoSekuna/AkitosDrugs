package com.akito_sekuna.drugs.effects;

import com.akito_sekuna.drugs.Main;
import com.akito_sekuna.drugs.managers.DissociationStore;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.*;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Mannequin;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Sends the player out of their body: inventory put away, adventure mode, invisible, with
 * a mannequin left behind. The inventory lives in DissociationStore's file for the whole
 * effect, so it survives a disconnect or restart. The timer keeps running while the player
 * is offline. If they return before it ends they carry on, otherwise they are restored on
 * join. The record is dropped after the player has been online for RECORD_KEEP_SECONDS
 * since getting their inventory back.
 */
public class DissociationEffect {

    private static final int RECORD_KEEP_SECONDS = 60;

    /** Per online player with a record. mannequin is null once the effect is over. */
    private record Session(Mannequin mannequin, BukkitTask task) {}

    private static final Map<UUID, Session> sessions = new HashMap<>();

    private static DissociationStore store() {
        return Main.getInstance().getDissociationStore();
    }

    private static boolean isDissociated(UUID uuid) {
        return store().has(uuid) && !store().isRestored(uuid);
    }

    public static void activate(Player user, int durationTicks) {
        UUID uuid = user.getUniqueId();
        if (isDissociated(uuid)) return;

        // activation flash
        user.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 40, 1, false, false));
        user.sendActionBar(Component.text("You feel yourself leaving your body...", NamedTextColor.AQUA));

        // delay actual dissociation by 1 second (blindness flash first)
        Bukkit.getScheduler().runTaskLater(Main.getInstance(), () -> {
            // Looked up again: the player may have left, or left and come back, in that second.
            Player player = Bukkit.getPlayer(uuid);
            if (player == null || player.isDead() || isDissociated(uuid)) return;

            // Saved here rather than on use, so items picked up during the flash are kept too.
            Location origin = player.getLocation();
            boolean saved = store().add(uuid,
                    player.getInventory().getStorageContents(),
                    player.getInventory().getArmorContents(),
                    player.getInventory().getItemInOffHand(),
                    origin, player.getGameMode(),
                    System.currentTimeMillis() + durationTicks * 50L);
            if (!saved) return; // never clear an inventory that is not safely on disk

            ItemStack[] armor = player.getInventory().getArmorContents();
            ItemStack offhand = player.getInventory().getItemInOffHand().clone();

            // clear inventory
            player.getInventory().clear();
            player.getInventory().setArmorContents(new ItemStack[4]);
            player.getInventory().setItemInOffHand(new ItemStack(Material.AIR));

            begin(player, origin, armor, offhand, durationTicks);
        }, 20L);
    }

    /** Picks a player's record back up when they join. */
    public static void resume(Player player) {
        UUID uuid = player.getUniqueId();
        if (!store().has(uuid)) return;
        if (store().isRestored(uuid)) {
            startSession(uuid, null);
            return;
        }

        int remainingTicks = (int) Math.max(0, (store().getEndsAt(uuid) - System.currentTimeMillis()) / 50L);
        Location origin = store().getOrigin(uuid);
        if (remainingTicks <= 0 || origin == null || player.isDead()) {
            startSession(uuid, null); // its first tick restores the player
            return;
        }
        begin(player, origin, store().getArmor(uuid), store().getOffhand(uuid), remainingTicks);
    }

    /** Stops the live part of the effect. The record stays on disk and its timer keeps running. */
    public static void suspend(UUID uuid) {
        Session session = sessions.remove(uuid);
        if (session == null) return;
        session.task().cancel();
        if (session.mannequin() != null) session.mannequin().remove();
    }

    public static void suspendAll() {
        new ArrayList<>(sessions.keySet()).forEach(DissociationEffect::suspend);
    }

    private static void begin(Player player, Location origin, ItemStack[] armor, ItemStack offhand, int ticks) {
        // set adventure mode + invisibility. Removed first because these effects pause while
        // the player is offline, so on a rejoin they would outlast the timer.
        player.setGameMode(GameMode.ADVENTURE);
        player.removePotionEffect(PotionEffectType.INVISIBILITY);
        player.removePotionEffect(PotionEffectType.DARKNESS);
        player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, ticks, 0, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.DARKNESS, ticks, 0, false, false));

        // spawn mannequin
        Mannequin mannequin = (Mannequin) origin.getWorld().spawnEntity(origin, EntityType.MANNEQUIN);
        mannequin.setPersistent(false); // never left behind by a crash or an unloaded chunk
        mannequin.setImmovable(true);
        mannequin.setProfile(ResolvableProfile.resolvableProfile()
                .uuid(player.getUniqueId())
                .name(player.getName())
                .build());
        mannequin.getEquipment().setArmorContents(armor);
        mannequin.getEquipment().setItemInOffHand(offhand);
        mannequin.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, ticks + 100, 255, false, false));
        mannequin.setInvulnerable(true);

        startSession(player.getUniqueId(), mannequin);
    }

    private static void startSession(UUID uuid, Mannequin mannequin) {
        suspend(uuid);
        int[] onlineSeconds = {0};
        BukkitTask task = Bukkit.getScheduler().runTaskTimer(Main.getInstance(), () -> {
            Player player = Bukkit.getPlayer(uuid);
            if (player == null) {
                suspend(uuid);
                return;
            }
            if (!store().isRestored(uuid)) {
                tickEffect(player);
            } else if (++onlineSeconds[0] >= RECORD_KEEP_SECONDS) {
                suspend(uuid);
                store().remove(uuid);
            }
        }, 1L, 20L);
        sessions.put(uuid, new Session(mannequin, task));
    }

    private static void tickEffect(Player player) {
        // Items given to a dead player are gone after the respawn, so wait for it.
        if (player.isDead()) return;

        long remaining = (store().getEndsAt(player.getUniqueId()) - System.currentTimeMillis() + 999L) / 1000L;
        if (remaining <= 0 || !player.hasPotionEffect(PotionEffectType.INVISIBILITY)) {
            restore(player);
            return;
        }
        player.sendActionBar(Component.text("Dissociated ", NamedTextColor.AQUA)
                .append(Component.text("[" + remaining + "s remaining]", NamedTextColor.GRAY)));
    }

    private static void restore(Player player) {
        UUID uuid = player.getUniqueId();
        ItemStack[] storage;
        ItemStack[] armor;
        ItemStack offhand;
        try {
            storage = store().getStorage(uuid);
            armor = store().getArmor(uuid);
            offhand = store().getOffhand(uuid);
        } catch (RuntimeException e) {
            suspend(uuid);
            Main.getInstance().getLogger().severe("Could not read the saved inventory of " + player.getName()
                    + " (" + uuid + "), its record stays in dissociation-tmp.yml: " + e);
            player.sendMessage(Component.text("Your items could not be returned. Please contact an admin.", NamedTextColor.RED));
            return;
        }

        // snap back flash
        player.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 40, 1, false, false));
        player.sendActionBar(Component.text("You return to your body.", NamedTextColor.AQUA));

        // tp back to the body
        Location origin = store().getOrigin(uuid);
        if (origin != null) player.teleport(origin);

        // restore state
        player.setGameMode(store().getGameMode(uuid));
        player.getInventory().setStorageContents(storage);
        player.getInventory().setArmorContents(armor);
        player.getInventory().setItemInOffHand(offhand);

        // remove effects
        player.removePotionEffect(PotionEffectType.INVISIBILITY);
        player.removePotionEffect(PotionEffectType.DARKNESS);

        // Player file first, then the flag: a crash in between restores again instead of losing items.
        player.saveData();
        store().markRestored(uuid);
        startSession(uuid, null); // removes the mannequin and starts the keep-record countdown
    }

}
