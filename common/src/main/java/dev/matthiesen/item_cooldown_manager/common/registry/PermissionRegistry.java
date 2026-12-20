package dev.matthiesen.item_cooldown_manager.common.registry;

import dev.matthiesen.item_cooldown_manager.common.ItemCooldownManagerCommon;
import dev.matthiesen.item_cooldown_manager.common.config.ItemCooldownManagerConfig;
import dev.matthiesen.matthiesen_core.common.api.permissions.Permission;
import dev.matthiesen.matthiesen_core.common.api.permissions.PermissionLevel;
import dev.matthiesen.matthiesen_core.common.utility.AbstractPermission;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;

public final class PermissionRegistry {
    public static final Permission GET_COOLDOWNS = register(
            "get_cooldowns",
            ItemCooldownManagerConfig.PERMISSIONS_CONFIG.getCooldowns.get()
    );
    public static final Permission RESET_COOLDOWNS = register(
            "reset_cooldowns",
            ItemCooldownManagerConfig.PERMISSIONS_CONFIG.resetCooldowns.get()
    );
    public static final Permission SET_COOLDOWNS = register(
            "set_cooldowns",
            ItemCooldownManagerConfig.PERMISSIONS_CONFIG.setCooldowns.get()
    );
    public static final Permission ADMIN = register(
            "admin",
            ItemCooldownManagerConfig.PERMISSIONS_CONFIG.admin.get()
    );

    public static void init(ItemCooldownManagerCommon instance) {
        instance.createInfoLog("Registered permissions");
    }

    public static boolean checkPermission(CommandSourceStack source, Permission permission) {
        return ItemCooldownManagerCommon.INSTANCE.getPermissionsManager().getPermissionValidator().hasPermission(source, permission);
    }

    public static boolean checkPermission(ServerPlayer source, Permission permission) {
        return ItemCooldownManagerCommon.INSTANCE.getPermissionsManager().getPermissionValidator().hasPermission(source, permission);
    }

    private static Permission register(String node, PermissionLevel level) {
        Permission permission = new AbstractPermission(node, level) {
            @Override
            protected String getModId() {
                return ItemCooldownManagerCommon.MOD_ID;
            }

            @Override
            protected String getPermissionNamespace() {
                return "ItemCooldownManager";
            }
        };
        ItemCooldownManagerCommon.INSTANCE.getPermissionsManager().registerPermission(permission);
        return permission;
    }
}
