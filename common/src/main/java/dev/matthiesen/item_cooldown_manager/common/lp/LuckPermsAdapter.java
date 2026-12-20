package dev.matthiesen.item_cooldown_manager.common.lp;

import dev.matthiesen.item_cooldown_manager.common.ItemCooldownManagerCommon;
import dev.matthiesen.matthiesen_core.common.core.permissions.LuckPermsHelper;
import net.minecraft.world.entity.player.Player;

/**
 * Adapter for LuckPerms API to provide a MetaSource implementation
 */
public final class LuckPermsAdapter implements MetaSource {
    private final LuckPermsHelper api;

    private LuckPermsAdapter(LuckPermsHelper api) {
        this.api = api;
    }

    /**
     * Creates a new instance of LuckPermsAdapter if LuckPerms is installed and its API is available.
     *
     * @return a new instance of LuckPermsAdapter or null if LuckPerms is not installed or its API is not available
     */
    public static LuckPermsAdapter create() {
        try {
            return new LuckPermsAdapter(LuckPermsHelper.INSTANCE);
        } catch (IllegalStateException | NoClassDefFoundError exception) {
            ItemCooldownManagerCommon.INSTANCE.createWarnLog("LuckPerms is installed but its API is not available: " + exception.getMessage());
            return null;
        }
    }

    @Override
    public String meta(Player player, String key) {
        try {
            return api.getUser(player.getUUID()).getCachedData().getMetaData().getMetaValue(key);
        } catch (IllegalStateException exception) {
            return null;
        }
    }
}
