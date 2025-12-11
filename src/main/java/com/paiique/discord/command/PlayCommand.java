package com.paiique.discord.command;

import com.paiique.discord.JdaService;
import com.paiique.discord.UserSearchData;
import com.paiique.discord.audio.PlayerManager;
import com.paiique.discord.youtube.YtDlp;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.GuildVoiceState;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.channel.unions.AudioChannelUnion;
import net.dv8tion.jda.api.entities.channel.unions.MessageChannelUnion;
import net.dv8tion.jda.api.interactions.commands.OptionMapping;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.SlashCommandInteraction;
import net.dv8tion.jda.api.managers.AudioManager;

import java.io.File;
import java.nio.file.Path;
import java.util.LinkedList;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

public class PlayCommand extends AbstractCommand {
    private static final Logger LOGGER = Logger.getLogger(PlayCommand.class.getName());

    public PlayCommand() {
        super("play", "Toca uma música no canal de voz");
        this.addOption(OptionType.STRING, "musica", "Nome ou Link da música");
        this.addOption(OptionType.ATTACHMENT, "file", "Arquivo mp3");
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



        interaction.deferReply().queue();
        boolean result = queueAttachment(interaction, guild, audioChannel, JdaService.getPlayerManager());
        if (result) return;

        result = processSearch(interaction, guild, audioChannel, JdaService.getPlayerManager());
        if (result) return;

        interaction.getHook().editOriginal("Could not find any music to play").queue();
    }

    private boolean processSearch(SlashCommandInteraction interaction, Guild guild, AudioChannelUnion audioChannel, PlayerManager playerManager) {
        OptionMapping musicUrlOption = interaction.getOption("musica");

        if (musicUrlOption == null) {
            return false;
        }

        OptionMapping optionMapping = interaction.getOption("musica");

        if (optionMapping == null) {
            return false;
        }

        String searchString = optionMapping.getAsString();
        LinkedList<YtDlp.VideoMetadata> metadata = YtDlp.getSearchResults(searchString);

        if (metadata == null || metadata.isEmpty()) {
            interaction.getHook().editOriginal("Could not find any music to play").queue();
            return false;
        }

        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < metadata.size(); i++) {
            YtDlp.VideoMetadata videoMetadata = metadata.get(i);
            builder.append(i).append(" - ").append(videoMetadata.title()).append(" ").append(videoMetadata.duration()).append("\n");
            builder.append("https://www.youtube.com/watch?v=").append(videoMetadata.id()).append("\n");
            builder.append("\n");
        }

        EmbedBuilder embedBuilder = new EmbedBuilder();
        embedBuilder.setTitle("Resultados da busca: " + metadata.size());
        embedBuilder.setDescription(builder.toString());
        embedBuilder.addField("Instrução", "Envie uma mensagem contendo o número desejado.", true);
        embedBuilder.setColor(0x00FF00);
        interaction.getHook().editOriginalEmbeds(embedBuilder.build()).queue();
        interaction.getHook().deleteOriginal().queueAfter(20L, TimeUnit.SECONDS);

        UserSearchData.PendingSearchConfirmation pending = new UserSearchData.PendingSearchConfirmation(guild.getId(), interaction.getChannelId(), metadata, System.currentTimeMillis());
        Member member = interaction.getMember();
        if (member == null) {
            interaction.getChannel().sendMessage("Error while fetching user! Bot will not wait for the option.").queue();
            return false;
        }
        UserSearchData.addPending(interaction.getMember().getIdLong(), pending);
        return true;
    }

    private Path saveAttachment(Message.Attachment attachment) {
        try {
            String ext = attachment.getFileExtension();
            String suffix = (ext != null && !ext.isBlank()) ? ("." + ext) : ".mp3";
            java.io.File temp = java.io.File.createTempFile("discord-attach-", suffix);

            File file = attachment.getProxy().downloadToFile(temp).join();
            return file.toPath();

        } catch (Exception e) {
            throw new RuntimeException("Could not save attachment: " + e.getMessage(), e);
        }
    }


    private boolean queueAttachment(SlashCommandInteraction interaction, Guild guild, AudioChannelUnion audioChannel, PlayerManager playerManager) {
        OptionMapping attachmentOption = interaction.getOption("file");

        if (attachmentOption == null) {
            return false;
        }
        AudioManager audioManager = guild.getAudioManager();
        audioManager.openAudioConnection(audioChannel);

        Message.Attachment attachment = attachmentOption.getAsAttachment();
        Path path = saveAttachment(attachment);
        playerManager.loadAndQueue(guild, path, null);
        interaction.getHook().editOriginal("Playing " + attachment.getFileName()).queue();
        return true;
    }
}
