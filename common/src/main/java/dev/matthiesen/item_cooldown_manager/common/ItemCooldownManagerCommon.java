package dev.matthiesen.item_cooldown_manager.common;

import dev.faststats.Token;
import dev.matthiesen.item_cooldown_manager.common.config.ItemCooldownManagerConfig;
import dev.matthiesen.item_cooldown_manager.common.cooldown.CooldownManager;
import dev.matthiesen.item_cooldown_manager.common.lp.LuckPermsAdapter;
import dev.matthiesen.item_cooldown_manager.common.lp.MetaSource;
import dev.matthiesen.item_cooldown_manager.common.registry.CommandRegistry;
import dev.matthiesen.item_cooldown_manager.common.registry.EventRegistry;
import dev.matthiesen.item_cooldown_manager.common.registry.PermissionRegistry;
import dev.matthiesen.matthiesen_core.common.AbstractCommonMod;
import dev.matthiesen.matthiesen_core.common.api.platform.loader.ModConfigType;
import org.jetbrains.annotations.NotNull;

public final class ItemCooldownManagerCommon extends AbstractCommonMod {
    public static final String MOD_ID = "item_cooldown_manager";
    public static final String MOD_NAME = "Item Cooldown Manager";
    public static @Token final String METRICS_TOKEN = "6050617d6d144d0c89d8fd5c86ba6569";
    public static final ItemCooldownManagerCommon INSTANCE = new ItemCooldownManagerCommon();

    public ItemCooldownManagerCommon() {
        super(MOD_ID, MOD_NAME);
    }

    @Override
    public @Token @NotNull String getMetricsToken() {
        return METRICS_TOKEN;
    }

    public void initialize() {
        super.initialize();

        registerModConfig(MOD_ID, ModConfigType.STARTUP, ItemCooldownManagerConfig.PERMISSIONS_SPEC, modConfigPath("permissions"));
        registerModConfig(MOD_ID, ModConfigType.STARTUP, ItemCooldownManagerConfig.MESSAGES_SPEC, modConfigPath("messages"));
        registerModConfig(MOD_ID, ModConfigType.SERVER, ItemCooldownManagerConfig.COMMON_SPEC, modConfigPath("common"));

        PermissionRegistry.init();
        CommandRegistry.init(this);
        CooldownManager.INSTANCE.initialize();
        EventRegistry.init();

        createInfoLog("Initialized");
    }

    /**
     * Returns a MetaSource implementation for LuckPerms if it is installed and its API is available.
     *
     * @return a MetaSource implementation for LuckPerms or null if LuckPerms is not installed or its API is not available
     */
    public MetaSource luckPerms() {
        if (!getCommonUtils().isModLoaded("luckperms")) {
            createInfoLog("LuckPerms is not installed, skipping integration");
            return null;
        }
        MetaSource metaSource = LuckPermsAdapter.create();
        if (metaSource != null) {
            createInfoLog("LuckPerms integration is enabled");
        }
        return metaSource;
    }
}
