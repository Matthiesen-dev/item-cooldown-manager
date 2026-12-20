package dev.matthiesen.item_cooldown_manager.common.lp;

import net.minecraft.world.entity.player.Player;

/**
 * reads a player meta value and gives null when it is not set
 */
@FunctionalInterface
public interface MetaSource {
    /**
     * @param player the player to read the meta value from
     * @param key    the key of the meta value to read
     * @return the meta value or null if it is not set
     */
    String meta(Player player, String key);
}
