package dev.matthiesen.item_cooldown_manager.common.registry;

import dev.matthiesen.item_cooldown_manager.common.ItemCooldownManagerCommon;
import dev.matthiesen.item_cooldown_manager.common.commands.*;

public final class CommandRegistry {
    public static void init(ItemCooldownManagerCommon instance) {
        instance.createInfoLog("Registering commands");

        var registry = instance.getCommandsRegistryManager();

        registry.registerCommand(AdminCooldownsCmd.INSTANCE);
        registry.registerCommand(GetCooldownsCmd.INSTANCE);
        registry.registerCommand(ResetCooldownsCmd.INSTANCE);
        registry.registerCommand(SetCooldownsCmd.INSTANCE);

        instance.createInfoLog("Registered commands");
    }
}
