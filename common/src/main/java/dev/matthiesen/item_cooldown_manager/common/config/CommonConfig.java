package dev.matthiesen.item_cooldown_manager.common.config;

import dev.matthiesen.matthiesen_core.common.api.text_parsers.BuiltInTextParsers;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

public final class CommonConfig {
    public ModConfigSpec.ConfigValue<List<? extends String>> itemCooldowns;
    public ModConfigSpec.ConfigValue<String> luckPermsMetaPrefix;
    public ModConfigSpec.ConfigValue<String> luckPermsMultiplierMetaKey;
    public ModConfigSpec.EnumValue<BuiltInTextParsers> textParser;
    public ModConfigSpec.BooleanValue showActionBarMessages;

    public CommonConfig(ModConfigSpec.Builder builder) {
        builder.comment("Common server-side settings for item cooldown behavior.")
                .push("common");

        itemCooldowns = builder.comment(
                        "Item cooldown definitions in the format item_definition=seconds.",
                        "Examples: minecraft:ender_pearl=15",
                        "          minecraft:diamond_sword[minecraft:damage=5,minecraft:unbreakable={}]=30")
                .defineListAllowEmpty(
                        List.of("itemCooldowns"),
                        List.of(
                                "minecraft:ender_pearl=15",
                                "minecraft:chorus_fruit=10",
                                "minecraft:trident=8",
                                "minecraft:diamond_sword[minecraft:damage=5,minecraft:unbreakable={}]=30"
                        ),
                        null,
                        value -> value instanceof String
                );
        luckPermsMetaPrefix = builder.comment(
                        "LuckPerms meta prefix for item overrides.",
                        "Example: itemcooldowns.ender_pearl=5 overrides ender pearl cooldown to 5s for a player.")
                .define("luckPermsMetaPrefix", "itemcooldowns.");
        luckPermsMultiplierMetaKey = builder.comment(
                        "LuckPerms meta key for a per-player cooldown multiplier.",
                        "Example: itemcooldowns.multiplier=0.5 halves all configured cooldowns for a player.")
                .define("luckPermsMultiplierMetaKey", "itemcooldowns.multiplier");
        textParser = builder.comment("Text parser used for command and actionbar messages.")
                .defineEnum("textParser", BuiltInTextParsers.VANILLA);
        showActionBarMessages = builder.comment("Whether to show action bar messages for cooldowns.")
                .define("showActionBarMessages", true);

        builder.pop();
    }
}
