package com.akito_sekuna.candy.utils;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.Waterlogged;

import java.util.Random;
import java.util.Set;

public class LocationUtil {

    private static final Random RANDOM = new Random();

    // Passable blocks that would hurt, trap or move the player.
    private static final Set<Material> UNSAFE = Set.of(
            Material.FIRE, Material.SOUL_FIRE, Material.POWDER_SNOW, Material.COBWEB,
            Material.SWEET_BERRY_BUSH, Material.WITHER_ROSE, Material.BUBBLE_COLUMN,
            Material.KELP, Material.KELP_PLANT, Material.SEAGRASS, Material.TALL_SEAGRASS,
            Material.NETHER_PORTAL, Material.END_PORTAL, Material.END_GATEWAY);

    public static Location findSafeLocation(Location origin, int radius) {
        int attempts = 50;
        while (attempts-- > 0) {
            int dx = RANDOM.nextInt(radius * 2 + 1) - radius;
            int dz = RANDOM.nextInt(radius * 2 + 1) - radius;
            Location candidate = origin.clone().add(dx, 0, dz);

            for (int y = candidate.getBlockY() + 5; y >= candidate.getBlockY() - 5; y--) {
                Location floor = candidate.clone();
                floor.setY(y);
                Location head = floor.clone().add(0, 1, 0);
                Location body = floor.clone().add(0, 2, 0);

                if (floor.getBlock().getType().isSolid()
                        && isFree(head.getBlock())
                        && isFree(body.getBlock())) {
                    head.setPitch(origin.getPitch());
                    head.setYaw(origin.getYaw());
                    return head;
                }
            }
        }
        return null;
    }

    // Snow layers, grass and flowers count as free, liquids and waterlogged blocks do not.
    private static boolean isFree(Block block) {
        if (!block.isPassable() || block.isLiquid() || UNSAFE.contains(block.getType())) return false;
        return !(block.getBlockData() instanceof Waterlogged waterlogged) || !waterlogged.isWaterlogged();
    }
}
