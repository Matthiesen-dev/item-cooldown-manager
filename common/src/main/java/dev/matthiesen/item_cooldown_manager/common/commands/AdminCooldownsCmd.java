package dev.matthiesen.item_cooldown_manager.common.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import dev.matthiesen.item_cooldown_manager.common.config.ItemCooldownManagerConfig;
import dev.matthiesen.item_cooldown_manager.common.cooldown.CooldownManager;
import dev.matthiesen.item_cooldown_manager.common.menu.CooldownListMenu;
import dev.matthiesen.item_cooldown_manager.common.registry.PermissionRegistry;
import dev.matthiesen.item_cooldown_manager.common.utility.ModMessages;
import dev.matthiesen.matthiesen_core.common.api.command.CoreCommand;
import dev.matthiesen.matthiesen_core.common.utility.commands.CommandBuilder;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

public final class AdminCooldownsCmd implements CoreCommand {
    public static final AdminCooldownsCmd INSTANCE = new AdminCooldownsCmd();

    @Override
    public void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext registry, Commands.CommandSelection context) {
        CommandBuilder reloadCmd = CommandBuilder.create("reload")
                .requires(source -> PermissionRegistry.checkPermission(source, PermissionRegistry.ADMIN))
                .executes(this::reloadAction);

        CommandBuilder rootCommand = CommandBuilder.create("item-cooldowns")
                .requires(source -> PermissionRegistry.checkPermission(source, PermissionRegistry.ADMIN))
                .then(reloadCmd)
                .executes(this::openGuiAction);

        dispatcher.register(rootCommand.build());
    }

    private int openGuiAction(CommandContext<CommandSourceStack> context) {
        try {
            new CooldownListMenu(context.getSource().getPlayerOrException()).open();
            return 1;
        } catch (Exception exception) {
            context.getSource().sendFailure(ModMessages.parse(ItemCooldownManagerConfig.MESSAGES_CONFIG.playersOnly.get()));
            return 0;
        }
    }

    private int reloadAction(CommandContext<CommandSourceStack> context) {
        CooldownManager.INSTANCE.reload();
        context.getSource().sendSystemMessage(ModMessages.parse(ItemCooldownManagerConfig.MESSAGES_CONFIG.reloaded.get()));
        return 1;
    }
}
