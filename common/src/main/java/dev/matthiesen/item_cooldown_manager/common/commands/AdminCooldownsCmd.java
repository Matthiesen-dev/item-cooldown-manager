package dev.matthiesen.item_cooldown_manager.common.commands;

import com.mojang.brigadier.CommandDispatcher;
import dev.matthiesen.matthiesen_core.common.api.command.CoreCommand;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

public final class AdminCooldownsCmd implements CoreCommand {
    public static final AdminCooldownsCmd INSTANCE = new AdminCooldownsCmd();

    @Override
    public void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext registry, Commands.CommandSelection context) {

    }
}
