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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class ResetCooldownsCmd implements CoreCommand {
    public static final ResetCooldownsCmd INSTANCE = new ResetCooldownsCmd();

    @Override
    public void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext registry, Commands.CommandSelection context) {
        CommandBuilder command = CommandBuilder.create("reset-cooldowns")
                .requires(source -> PermissionRegistry.checkPermission(source, PermissionRegistry.RESET_COOLDOWNS))
                .argument("item", StringArgumentType.word(), arg -> arg
                        .suggests((commandContext, builder) -> {
                            List<String> options = new ArrayList<>();
                            options.add("all");
                            CooldownManager.INSTANCE.snapshot().keySet().stream().map(ResourceLocation::toString).forEach(options::add);
                            return SharedSuggestionProvider.suggest(options, builder);
                        })
                        .executes(this::resetCooldownAction))
                .executes(commandContext -> {
                    sendFailure(commandContext.getSource(), ItemCooldownManagerConfig.MESSAGES_CONFIG.resetUsage.get());
                    return 0;
                });

        dispatcher.register(command.build());
    }

    private int resetCooldownAction(CommandContext<CommandSourceStack> context) {
        String itemRaw = StringArgumentType.getString(context, "item");
        if ("all".equalsIgnoreCase(itemRaw)) {
            CooldownManager.INSTANCE.clearCooldowns();
            context.getSource().sendSystemMessage(ModMessages.parse(ItemCooldownManagerConfig.MESSAGES_CONFIG.resetAll.get()));
            return 1;
        }

        ResourceLocation itemId = CooldownManager.normalizeItem(itemRaw);
        if (itemId == null || !BuiltInRegistries.ITEM.containsKey(itemId)) {
            sendFailure(context.getSource(), ItemCooldownManagerConfig.MESSAGES_CONFIG.badItem.get(), Map.of("%item%", itemRaw));
            return 0;
        }

        boolean removed = CooldownManager.INSTANCE.removeCooldown(itemId);
        if (!removed) {
            context.getSource().sendSystemMessage(ModMessages.parse(
                    ItemCooldownManagerConfig.MESSAGES_CONFIG.getNone.get(),
                    Map.of("%item%", itemId.toString())
            ));
            return 1;
        }

        context.getSource().sendSystemMessage(ModMessages.parse(
                ItemCooldownManagerConfig.MESSAGES_CONFIG.resetOne.get(),
                Map.of("%item%", itemId.toString())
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
