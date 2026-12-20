package dev.matthiesen.item_cooldown_manager.fabric;

import dev.matthiesen.item_cooldown_manager.common.ItemCooldownManagerCommon;
import net.fabricmc.api.ModInitializer;

public final class ItemCooldownManagerFabric implements ModInitializer {
    public static final ItemCooldownManagerCommon INSTANCE = ItemCooldownManagerCommon.INSTANCE;

    @Override
    public void onInitialize() {
        INSTANCE.createInfoLog("Loading for Fabric Mod Loader");
        INSTANCE.initialize();
    }
}
