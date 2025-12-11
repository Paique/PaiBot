package com.paiique.discord.command;

import com.paiique.discord.JdaService;
import com.paiique.discord.audio.PlayerManager;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.GuildVoiceState;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.channel.unions.AudioChannelUnion;
import net.dv8tion.jda.api.entities.channel.unions.MessageChannelUnion;
import net.dv8tion.jda.api.interactions.commands.OptionMapping;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.SlashCommandInteraction;
import net.dv8tion.jda.api.managers.AudioManager;

public class StopCommand extends AbstractCommand {

    public StopCommand() {
        super("stop", "Para a música e sai do canal de voz");
    }


    @Override
    public void execute(SlashCommandInteraction interaction, MessageChannelUnion channel) {
        Member member = interaction.getMember();
        Guild guild = interaction.getGuild();

        if (guild == null) {
            interaction.reply("This command can only be used in a guild").queue();
            return;
        }

        if (interaction.getUser().isBot()) {
            interaction.reply("Bots can't use this command").queue();
            return;
        }

        if (member == null) {
            interaction.reply("You are not in a guild").queue();
            return;
        }

        GuildVoiceState voiceState = member.getVoiceState();
        if (voiceState == null) {
            interaction.reply("You are not connected to a voice channel").queue();
            return;
        }

        AudioChannelUnion audioChannel = voiceState.getChannel();
        if (audioChannel == null) {
            interaction.reply("You are not connected to a voice channel").queue();
            return;
        }

        PlayerManager playerManager = JdaService.getPlayerManager();
        playerManager.getMusicManager(guild).audioPlayer.stopTrack();
        guild.getAudioManager().closeAudioConnection();
    }
}
