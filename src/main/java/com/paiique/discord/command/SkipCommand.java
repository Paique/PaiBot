package com.paiique.discord.command;

import com.paiique.discord.JdaService;
import com.paiique.discord.audio.GuildMusicManager;
import com.paiique.discord.audio.PlayerManager;
import com.paiique.discord.youtube.YtDlp;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.GuildVoiceState;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.channel.unions.AudioChannelUnion;
import net.dv8tion.jda.api.entities.channel.unions.MessageChannelUnion;
import net.dv8tion.jda.api.interactions.commands.SlashCommandInteraction;

public class SkipCommand extends AbstractCommand {

    public SkipCommand() {
        super("skip", "pula a música atual");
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
        GuildMusicManager musicManager = playerManager.getMusicManager(guild);
        musicManager.scheduler.nextTrack();
        YtDlp.VideoMetadata videoMetadata = musicManager.audioPlayer.getPlayingTrack().getUserData(YtDlp.VideoMetadata.class);

        EmbedBuilder embedBuilder = new EmbedBuilder();
        embedBuilder.setTitle("Skipped");
        embedBuilder.setColor(0xFF0000);
        embedBuilder.setDescription("Playing now:" + videoMetadata.title());
        embedBuilder.addField("Duration", videoMetadata.duration(), false);
        embedBuilder.setFooter("Requested by " + interaction.getUser().getAsTag());
        interaction.getHook().editOriginalEmbeds(embedBuilder.build()).queue();
    }
}
