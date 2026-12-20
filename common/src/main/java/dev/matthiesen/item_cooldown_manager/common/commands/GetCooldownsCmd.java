package dev.matthiesen.item_cooldown_manager.common.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import dev.matthiesen.item_cooldown_manager.common.config.ItemCooldownManagerConfig;
import dev.matthiesen.item_cooldown_manager.common.cooldown.CooldownManager;
import dev.matthiesen.item_cooldown_manager.common.registry.PermissionRegistry;
import dev.matthiesen.item_cooldown_manager.common.utility.ModMessages;
import dev.matthiesen.matthiesen_core.common.api.command.CoreCommand;
import dev.matthiesen.matthiesen_core.common.utility.commands.CommandBuilder;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;

public final class GetCooldownsCmd implements CoreCommand {
    public static final GetCooldownsCmd INSTANCE = new GetCooldownsCmd();

    @Override
    public void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext registry, Commands.CommandSelection context) {
        CommandBuilder command = CommandBuilder.create("get-cooldowns")
                .requires(source -> PermissionRegistry.checkPermission(source, PermissionRegistry.GET_COOLDOWNS))
                .argument("item", StringArgumentType.word(), arg -> arg
                        .suggests((commandContext, builder) -> SharedSuggestionProvider.suggestResource(BuiltInRegistries.ITEM.keySet(), builder))
                        .executes(this::getCooldownAction))
                .executes(commandContext -> {
                    sendFailure(commandContext.getSource(), ItemCooldownManagerConfig.MESSAGES_CONFIG.getUsage.get());
                    return 0;
                });

        dispatcher.register(command.build());
    }

    private int getCooldownAction(CommandContext<CommandSourceStack> context) {
        String itemRaw = StringArgumentType.getString(context, "item");
        ResourceLocation itemId = CooldownManager.normalizeItem(itemRaw);
        if (itemId == null || !BuiltInRegistries.ITEM.containsKey(itemId)) {
            sendFailure(context.getSource(), ItemCooldownManagerConfig.MESSAGES_CONFIG.badItem.get(), Map.of("%item%", itemRaw));
            return 0;
        }

        Integer seconds = CooldownManager.INSTANCE.getCooldown(itemId);
        if (seconds == null) {
            context.getSource().sendSystemMessage(ModMessages.parse(
                    ItemCooldownManagerConfig.MESSAGES_CONFIG.getNone.get(),
                    Map.of("%item%", itemId.toString())
            ));
            return 1;
        }

        context.getSource().sendSystemMessage(ModMessages.parse(
                ItemCooldownManagerConfig.MESSAGES_CONFIG.getSuccess.get(),
                Map.of("%item%", itemId.toString(), "%seconds%", String.valueOf(seconds))
        ));
        return 1;
    }

    private static void sendFailure(CommandSourceStack source, String message) {
        source.sendFailure(ModMessages.parse(message));
    }

    private static void sendFailure(CommandSourceStack source, String message, Map<String, String> placeholders) {
        source.sendFailure(ModMessages.parse(message, placeholders));
    }
}
