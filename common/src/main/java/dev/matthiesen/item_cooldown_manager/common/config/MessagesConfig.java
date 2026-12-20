package dev.matthiesen.item_cooldown_manager.common.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class MessagesConfig {
    public ModConfigSpec.ConfigValue<String> noPermission;
    public ModConfigSpec.ConfigValue<String> badItem;
    public ModConfigSpec.ConfigValue<String> setUsage;
    public ModConfigSpec.ConfigValue<String> getUsage;
    public ModConfigSpec.ConfigValue<String> resetUsage;
    public ModConfigSpec.ConfigValue<String> adminUsage;
    public ModConfigSpec.ConfigValue<String> setSuccess;
    public ModConfigSpec.ConfigValue<String> getSuccess;
    public ModConfigSpec.ConfigValue<String> getNone;
    public ModConfigSpec.ConfigValue<String> resetOne;
    public ModConfigSpec.ConfigValue<String> resetAll;
    public ModConfigSpec.ConfigValue<String> reloaded;
    public ModConfigSpec.ConfigValue<String> onCooldown;
    public ModConfigSpec.ConfigValue<String> playersOnly;
    public ModConfigSpec.ConfigValue<String> holdItemToAdd;
    public ModConfigSpec.ConfigValue<String> guiAddedOrUpdated;
    public ModConfigSpec.ConfigValue<String> guiRemoved;

    public MessagesConfig(ModConfigSpec.Builder builder) {
        builder.comment("Messages used by Item Cooldown Manager commands and actionbar notifications.")
                .push("messages");

        noPermission = builder.define("noPermission", "You do not have permission to use this command.");
        badItem = builder.define("badItem", "Invalid item id: %item%");
        setUsage = builder.define("setUsage", "Usage: /set-cooldowns <item> <seconds>");
        getUsage = builder.define("getUsage", "Usage: /get-cooldowns <item>");
        resetUsage = builder.define("resetUsage", "Usage: /reset-cooldowns <item|all>");
        adminUsage = builder.define("adminUsage", "Usage: /item-cooldowns [reload]");
        setSuccess = builder.define("setSuccess", "Set cooldown for %item% to %seconds%s.");
        getSuccess = builder.define("getSuccess", "Cooldown for %item% is %seconds%s.");
        getNone = builder.define("getNone", "No configured cooldown for %item%.");
        resetOne = builder.define("resetOne", "Removed cooldown for %item%.");
        resetAll = builder.define("resetAll", "Removed all configured cooldowns.");
        reloaded = builder.define("reloaded", "Reloaded Item Cooldown Manager cooldown cache.");
        onCooldown = builder.define("onCooldown", "%item% is on cooldown.");
        playersOnly = builder.define("playersOnly", "This command can only be used by a player.");
        holdItemToAdd = builder.define("holdItemToAdd", "Hold an item in your main hand to add it.");
        guiAddedOrUpdated = builder.define("guiAddedOrUpdated", "Added or updated cooldown for %item%.");
        guiRemoved = builder.define("guiRemoved", "Removed cooldown for %item%.");

        builder.pop();
    }
}
