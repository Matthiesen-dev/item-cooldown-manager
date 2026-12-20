package dev.matthiesen.item_cooldown_manager.common.utility;

import dev.matthiesen.item_cooldown_manager.common.config.ItemCooldownManagerConfig;
import dev.matthiesen.matthiesen_core.common.api.text_parsers.TextParser;
import net.minecraft.network.chat.Component;

import java.util.Map;

public final class ModMessages {
    private ModMessages() {}

    public static Component parse(String message) {
        return parse(message, Map.of());
    }

    public static Component parse(String message, Map<String, String> placeholders) {
        TextParser parser = ItemCooldownManagerConfig.COMMON_CONFIG.textParser.get().get();
        return parser == null ? Component.literal(message) : parser.parse(message, placeholders);
    }
}
