package dev.matthiesen.item_cooldown_manager.common.cooldown;

import dev.matthiesen.item_cooldown_manager.common.config.ItemCooldownManagerConfig;
import dev.matthiesen.item_cooldown_manager.common.utility.ModMessages;
import dev.matthiesen.matthiesen_core.common.api.events.server.PlayerEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class CooldownEventHandlers {
    private static final Map<UUID, Map<String, Long>> ACTIVE_COOLDOWNS = new ConcurrentHashMap<>();

    private CooldownEventHandlers() {}

    public static InteractionResult onPlayerUseItem(PlayerEvent.UseItem event) {
        ItemStack stack = event.player().getItemInHand(event.hand());
        if (stack.isEmpty()) return InteractionResult.PASS;

        CooldownManager.CooldownRule cooldownRule = CooldownManager.INSTANCE.getCooldown(stack);
        if (cooldownRule == null || cooldownRule.seconds() <= 0) return InteractionResult.PASS;

        int seconds = CooldownManager.INSTANCE.getCooldownForPlayer(event.player(), stack, cooldownRule.seconds());
        if (seconds <= 0) return InteractionResult.PASS;

        long now = event.player().level().getGameTime();
        Map<String, Long> playerCooldowns = ACTIVE_COOLDOWNS.computeIfAbsent(event.player().getUUID(), ignored -> new ConcurrentHashMap<>());
        long expiresAt = playerCooldowns.getOrDefault(cooldownRule.key(), 0L);
        if (expiresAt > now) {
            if (ItemCooldownManagerConfig.COMMON_CONFIG.showActionBarMessages.getAsBoolean()) {
                Component message = ModMessages.parse(
                        ItemCooldownManagerConfig.MESSAGES_CONFIG.onCooldown.get(),
                        Map.of("%item%", cooldownRule.key())
                );
                event.player().displayClientMessage(message, true);
            }
            return InteractionResult.FAIL;
        }

        int ticks = CooldownManager.secondsToTicks(seconds);
        playerCooldowns.put(cooldownRule.key(), now + ticks);
        return InteractionResult.PASS;
    }

    public static void onPlayerEndTick(PlayerEvent.EndTick event) {
        Map<String, Long> cooldowns = ACTIVE_COOLDOWNS.get(event.player().getUUID());
        if (cooldowns == null || cooldowns.isEmpty()) return;
        long now = event.player().level().getGameTime();
        cooldowns.entrySet().removeIf(entry -> entry.getValue() <= now);
        if (cooldowns.isEmpty()) {
            ACTIVE_COOLDOWNS.remove(event.player().getUUID());
        }
    }

    public static void onPlayerLeave(PlayerEvent.Leave event) {
        ACTIVE_COOLDOWNS.remove(event.player().getUUID());
    }
}
