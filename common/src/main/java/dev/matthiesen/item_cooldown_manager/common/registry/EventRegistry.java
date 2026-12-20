package dev.matthiesen.item_cooldown_manager.common.registry;

import dev.matthiesen.item_cooldown_manager.common.ItemCooldownManagerCommon;
import dev.matthiesen.item_cooldown_manager.common.cooldown.CooldownEventHandlers;
import dev.matthiesen.item_cooldown_manager.common.cooldown.CooldownManager;
import dev.matthiesen.matthiesen_core.common.api.events.PlatformEvents;

public final class EventRegistry {
    private EventRegistry() {}

    public static void init() {
        PlatformEvents.PLAYER_USE_ITEM.subscribe(CooldownEventHandlers::onPlayerUseItem);
        PlatformEvents.CONFIG_RELOADING(ItemCooldownManagerCommon.MOD_ID).subscribe(event -> CooldownManager.INSTANCE.reload());
    }
}
