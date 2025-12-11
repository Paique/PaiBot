package com.paiique.discord.command;

import com.paiique.discord.JdaService;
import com.paiique.discord.audio.PlayerManager;
import com.sedmelluq.discord.lavaplayer.player.AudioPlayer;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.GuildVoiceState;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.channel.unions.AudioChannelUnion;
import net.dv8tion.jda.api.entities.channel.unions.MessageChannelUnion;
import net.dv8tion.jda.api.interactions.commands.OptionMapping;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.SlashCommandInteraction;

public class SetVolumeCommand extends AbstractCommand {

    public SetVolumeCommand() {
        super("volume", "aumenta e abaixa o volume");
        this.addOption(OptionType.INTEGER, "volume", "Volume entre 0 e 100");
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
        AudioPlayer audioPlayer = playerManager.getMusicManager(guild).audioPlayer;

        OptionMapping optionMapping = interaction.getOption("volume");
        if (optionMapping == null) {
            interaction.reply("Volume is set to: " + audioPlayer.getVolume()).queue();
            return;
        }

        int volume = optionMapping.getAsInt();
        if (volume < 0 || volume > 100) {
            interaction.reply("Volume must be between 0 and 100").queue();
            return;
        }


        audioPlayer.setVolume(volume);

        interaction.reply("Volume set to " + audioPlayer.getVolume()).queue();
    }
}
