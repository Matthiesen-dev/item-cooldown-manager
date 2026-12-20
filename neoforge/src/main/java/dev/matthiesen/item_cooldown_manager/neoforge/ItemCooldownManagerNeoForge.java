package dev.matthiesen.item_cooldown_manager.neoforge;

import dev.matthiesen.item_cooldown_manager.common.ItemCooldownManagerCommon;
import net.neoforged.fml.common.Mod;

@Mod(ItemCooldownManagerCommon.MOD_ID)
public final class ItemCooldownManagerNeoForge {
    public static final ItemCooldownManagerCommon INSTANCE = ItemCooldownManagerCommon.INSTANCE;

    public ItemCooldownManagerNeoForge() {
        INSTANCE.createInfoLog("Loading for NeoForge Mod Loader");
        INSTANCE.initialize();
    }
}
