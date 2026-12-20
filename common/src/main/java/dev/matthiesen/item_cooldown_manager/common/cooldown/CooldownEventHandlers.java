package dev.matthiesen.item_cooldown_manager.common.cooldown;

import dev.matthiesen.item_cooldown_manager.common.config.ItemCooldownManagerConfig;
import dev.matthiesen.item_cooldown_manager.common.utility.ModMessages;
import dev.matthiesen.matthiesen_core.common.api.events.server.PlayerEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class CooldownEventHandlers {
    private static final Map<UUID, Map<Item, Integer>> PENDING_COOLDOWNS = new ConcurrentHashMap<>();

    private CooldownEventHandlers() {}

    public static InteractionResult onPlayerUseItem(PlayerEvent.UseItem event) {
        ItemStack stack = event.player().getItemInHand(event.hand());
        if (stack.isEmpty()) return InteractionResult.PASS;

        ResourceLocation itemId = CooldownManager.itemId(stack.getItem());
        Integer configured = CooldownManager.INSTANCE.getCooldown(itemId);
        if (configured == null || configured <= 0) return InteractionResult.PASS;

        int seconds = CooldownManager.INSTANCE.getCooldownForPlayer(event.player(), itemId, configured);
        if (seconds <= 0) return InteractionResult.PASS;

        Item item = stack.getItem();
        if (event.player().getCooldowns().isOnCooldown(item)) {
            Component message = ModMessages.parse(
                    ItemCooldownManagerConfig.MESSAGES_CONFIG.onCooldown.get(),
                    Map.of("%item%", itemId.toString())
            );
            event.player().displayClientMessage(message, true);
            return InteractionResult.FAIL;
        }

        int ticks = CooldownManager.secondsToTicks(seconds);
        PENDING_COOLDOWNS.computeIfAbsent(event.player().getUUID(), ignored -> new HashMap<>())
                .merge(item, ticks, Math::max);
        return InteractionResult.PASS;
    }

    public static void onPlayerEndTick(PlayerEvent.EndTick event) {
        Map<Item, Integer> pending = PENDING_COOLDOWNS.remove(event.player().getUUID());
        if (pending == null || pending.isEmpty()) return;

        pending.forEach((item, ticks) -> event.player().getCooldowns().addCooldown(item, ticks));
    }

    public static void onPlayerLeave(PlayerEvent.Leave event) {
        PENDING_COOLDOWNS.remove(event.player().getUUID());
    }
}
