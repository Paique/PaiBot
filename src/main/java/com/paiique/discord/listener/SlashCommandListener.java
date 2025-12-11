package com.paiique.discord.listener;

import com.paiique.discord.command.AbstractCommand;
import com.paiique.discord.command.CommandRegistry;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

public class SlashCommandListener extends ListenerAdapter {
    @Override
    public void onSlashCommandInteraction(@NotNull SlashCommandInteractionEvent event) {

        for (Supplier<AbstractCommand> command : CommandRegistry.enabledCommand) {
            AbstractCommand cmd = command.get();
            if (cmd.getName().equals(event.getName())) {
                cmd.execute(event.getInteraction(), event.getChannel());
            }
        }

        super.onSlashCommandInteraction(event);
    }
}
