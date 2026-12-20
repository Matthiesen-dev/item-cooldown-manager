package dev.matthiesen.item_cooldown_manager.common.registry;

import dev.matthiesen.item_cooldown_manager.common.ItemCooldownManagerCommon;
import dev.matthiesen.item_cooldown_manager.common.cooldown.CooldownEventHandlers;
import dev.matthiesen.item_cooldown_manager.common.cooldown.CooldownManager;
import dev.matthiesen.matthiesen_core.common.api.events.PlatformEvents;
import dev.matthiesen.matthiesen_core.common.api.events.observable.EventObservable;

public final class EventRegistry {
    private EventRegistry() {}

    private static volatile EventObservable.Subscription configSubscription;

    public static void init(ItemCooldownManagerCommon instance) {
        instance.createInfoLog("Registering events");

        PlatformEvents.PLAYER_USE_ITEM.subscribe(CooldownEventHandlers::onPlayerUseItem);
        PlatformEvents.SERVER_STARTED.subscribe(event -> {
            instance.createInfoLog("Initializing CooldownManager");
            CooldownManager.INSTANCE.initialize();
            configSubscription = PlatformEvents.CONFIG_RELOADING(ItemCooldownManagerCommon.MOD_ID).subscribe(reloadEvent -> {
                instance.createInfoLog("Reloading CooldownManager");
                CooldownManager.INSTANCE.reload();
            });
            instance.createInfoLog("CooldownManager initialized");
        });
        PlatformEvents.SERVER_STOPPING.subscribe(event -> {
            instance.createInfoLog("Stopping CooldownManager");
            if (configSubscription != null) {
                configSubscription.unsubscribe();
                configSubscription = null;
            }
        });
        instance.createInfoLog("Registered events");
    }
}
