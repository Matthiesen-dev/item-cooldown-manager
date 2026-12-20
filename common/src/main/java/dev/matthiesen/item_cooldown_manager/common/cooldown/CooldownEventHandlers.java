package dev.matthiesen.item_cooldown_manager.common.cooldown;

import dev.matthiesen.item_cooldown_manager.common.config.ItemCooldownManagerConfig;
import dev.matthiesen.item_cooldown_manager.common.utility.ModMessages;
import dev.matthiesen.matthiesen_core.common.api.events.server.PlayerEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;

import java.util.Map;

public final class CooldownEventHandlers {
    private CooldownEventHandlers() {}

    public static InteractionResult onPlayerUseItem(PlayerEvent.UseItem event) {
        ItemStack stack = event.player().getItemInHand(event.hand());
        if (stack.isEmpty()) return InteractionResult.PASS;

        ResourceLocation itemId = CooldownManager.itemId(stack.getItem());
        Integer configured = CooldownManager.INSTANCE.getCooldown(itemId);
        if (configured == null || configured <= 0) return InteractionResult.PASS;

        int seconds = CooldownManager.INSTANCE.getCooldownForPlayer(event.player(), itemId, configured);
        if (seconds <= 0) return InteractionResult.PASS;

        if (event.player().getCooldowns().isOnCooldown(stack.getItem())) {
            Component message = ModMessages.parse(
                    ItemCooldownManagerConfig.MESSAGES_CONFIG.onCooldown.get(),
                    Map.of("item", itemId.toString())
            );
            event.player().displayClientMessage(message, true);
            return InteractionResult.FAIL;
        }

        event.player().getCooldowns().addCooldown(stack.getItem(), CooldownManager.secondsToTicks(seconds));
        return InteractionResult.PASS;
    }
}
