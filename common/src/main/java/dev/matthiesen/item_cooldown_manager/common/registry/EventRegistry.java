package dev.matthiesen.item_cooldown_manager.common.registry;

import dev.matthiesen.item_cooldown_manager.common.ItemCooldownManagerCommon;
import dev.matthiesen.item_cooldown_manager.common.cooldown.CooldownEventHandlers;
import dev.matthiesen.item_cooldown_manager.common.cooldown.CooldownManager;
import dev.matthiesen.matthiesen_core.common.api.events.PlatformEvents;
import dev.matthiesen.matthiesen_core.common.api.events.observable.EventObservable;

public final class EventRegistry {
    private EventRegistry() {}

    private static volatile EventObservable.Subscription configSubscription;

    public static void init() {
        PlatformEvents.PLAYER_USE_ITEM.subscribe(CooldownEventHandlers::onPlayerUseItem);
        PlatformEvents.SERVER_STARTED.subscribe(event -> {
            CooldownManager.INSTANCE.initialize();
            configSubscription = PlatformEvents.CONFIG_RELOADING(ItemCooldownManagerCommon.MOD_ID).subscribe(reloadEvent -> CooldownManager.INSTANCE.reload());
        });
        PlatformEvents.SERVER_STOPPING.subscribe(event -> {
            if (configSubscription != null) {
                configSubscription.unsubscribe();
                configSubscription = null;
            }
        });
    }
}
