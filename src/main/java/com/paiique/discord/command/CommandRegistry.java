package com.paiique.discord.command;

import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.interactions.commands.build.CommandData;

import java.util.List;
import java.util.function.Supplier;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class CommandRegistry {
    protected static final Logger LOGGER = Logger.getLogger(CommandRegistry.class.getName());
    public static final List<Supplier<AbstractCommand>> enabledCommand = List.of(
            PlayCommand::new,
            StopCommand::new,
            SkipCommand::new,
            SetVolumeCommand::new,
            QueueCommand::new
    );

    public static void registerCommands(JDA jda) {
        List<CommandData> commandList = enabledCommand.stream()
                .map(Supplier::get)
                .peek(cmd -> LOGGER.info("Registering command in memory: " + cmd.getName()))
                .collect(Collectors.toList());

        jda.updateCommands()
                .addCommands(commandList)
                .queue(
                        cmds -> LOGGER.info("Successfully updated " + cmds.size() + " commands globally."),
                        error -> LOGGER.severe("Failed to update commands: " + error)
                );
        LOGGER.info("Updated commands");
    }
}
