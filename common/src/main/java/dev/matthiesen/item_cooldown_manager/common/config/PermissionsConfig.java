package dev.matthiesen.item_cooldown_manager.common.config;

import dev.matthiesen.matthiesen_core.common.api.permissions.PermissionLevel;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class PermissionsConfig {

    public ModConfigSpec.EnumValue<PermissionLevel> getCooldowns;
    public ModConfigSpec.EnumValue<PermissionLevel> resetCooldowns;
    public ModConfigSpec.EnumValue<PermissionLevel> setCooldowns;
    public ModConfigSpec.EnumValue<PermissionLevel> admin;

    public PermissionsConfig(ModConfigSpec.Builder builder) {
        builder.comment("Permissions for the Item Cooldown Manager mod. These permissions control access to various features and commands within the mod.")
                .push("permissions");

        getCooldowns = builder.comment("Permission level required to use the /get-cooldowns command")
                .defineEnum("getCooldowns", PermissionLevel.ALL_COMMANDS);
        resetCooldowns = builder.comment("Permission level required to use the /reset-cooldowns command")
                .defineEnum("resetCooldowns", PermissionLevel.ALL_COMMANDS);
        setCooldowns = builder.comment("Permission level required to use the /set-cooldowns command")
                .defineEnum("setCooldowns", PermissionLevel.ALL_COMMANDS);
        admin = builder.comment("Permission level required to use the /item-cooldowns command")
                .defineEnum("admin", PermissionLevel.ALL_COMMANDS);

        builder.pop();
    }
}
