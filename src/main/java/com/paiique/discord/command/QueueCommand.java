package com.paiique.discord.command;

import com.paiique.discord.JdaService;
import com.paiique.discord.audio.GuildMusicManager;
import com.paiique.discord.audio.PlayerManager;
import com.paiique.discord.youtube.YtDlp;
import com.sedmelluq.discord.lavaplayer.player.AudioPlayer;
import com.sedmelluq.discord.lavaplayer.track.AudioTrack;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.GuildVoiceState;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.channel.unions.AudioChannelUnion;
import net.dv8tion.jda.api.entities.channel.unions.MessageChannelUnion;
import net.dv8tion.jda.api.interactions.commands.SlashCommandInteraction;

import java.util.Iterator;
import java.util.Queue;
import java.util.concurrent.BlockingQueue;

public class QueueCommand extends AbstractCommand {

    public QueueCommand() {
        super("queue", "lista a queue atual");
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
        AudioPlayer audioPlayer = musicManager.audioPlayer;

        if (audioPlayer.getPlayingTrack() == null) {
            interaction.reply("There is nothing playing").queue();
            return;
        }

        AudioTrack[] queue = musicManager.scheduler.getQueue().toArray(AudioTrack[]::new);

        EmbedBuilder embedBuilder = new EmbedBuilder();

        int index = 1;

        YtDlp.VideoMetadata playingNowMeta = musicManager.audioPlayer.getPlayingTrack().getUserData(YtDlp.VideoMetadata.class);
        embedBuilder.addField("Current track" + " - " + playingNowMeta.title(), playingNowMeta.duration(), false);

        for (AudioTrack track : queue) {
            YtDlp.VideoMetadata metadata = track.getUserData(YtDlp.VideoMetadata.class);
            embedBuilder.addField("#" + index++ + " - " + metadata.title(), metadata.duration(), false);
        }
        embedBuilder.setTitle("Queue");

        interaction.replyEmbeds(embedBuilder.build()).queue();
    }
}
