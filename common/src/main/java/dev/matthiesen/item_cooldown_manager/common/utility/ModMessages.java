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
        String resolved = message;
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            resolved = resolved.replace("%" + entry.getKey() + "%", entry.getValue());
        }

        TextParser parser = ItemCooldownManagerConfig.COMMON_CONFIG.textParser.get().get();
        return parser == null ? Component.literal(resolved) : parser.parse(resolved);
    }
}
