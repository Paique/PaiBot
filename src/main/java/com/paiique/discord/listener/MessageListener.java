package com.paiique.discord.listener;

import com.paiique.discord.JdaService;
import com.paiique.discord.UserSearchData;
import com.paiique.discord.audio.PlayerManager;
import com.paiique.discord.youtube.YtDlp;
import net.dv8tion.jda.api.entities.GuildVoiceState;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.entities.channel.unions.AudioChannelUnion;
import net.dv8tion.jda.api.entities.emoji.Emoji;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.managers.AudioManager;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class MessageListener extends ListenerAdapter {
    @Override
    public void onMessageReceived(@NotNull MessageReceivedEvent event) {
        super.onMessageReceived(event);
        User user = event.getAuthor();
        if (user.isBot()) return;

        boolean hasPending = UserSearchData.hasPending(user.getIdLong());
        if (!hasPending) return;

        String message = event.getMessage().getContentRaw();


        int number;

        try {
            number = Integer.parseInt(message);
        } catch (NumberFormatException ignored) {
            event.getMessage().addReaction(Emoji.fromUnicode("❌")).queue();
            return;
        }

        UserSearchData.PendingSearchConfirmation pendingSearchConfirmation = UserSearchData.getAndRemove(user.getIdLong());

        if (pendingSearchConfirmation == null) return;

        List<YtDlp.VideoMetadata> metadataList = pendingSearchConfirmation.videoMetadata();

        if (metadataList.size() <= number) {
            event.getMessage().addReaction(Emoji.fromUnicode("❌")).queue();
            return;
        }

        YtDlp.VideoMetadata metadata = metadataList.get(number);

        Member member = event.getGuild().getMember(user);
        if (member == null) return;

        GuildVoiceState guildVoiceState = member.getVoiceState();
        if (guildVoiceState == null) return;

        AudioChannelUnion audioChannel = guildVoiceState.getChannel();
        if (audioChannel == null) return;

        AudioManager audioManager = event.getGuild().getAudioManager();
        audioManager.openAudioConnection(audioChannel);

        PlayerManager playerManager = JdaService.getPlayerManager();

        Message processingMessage = event.getChannel().sendMessage("Processing...").complete();
        event.getChannel().sendTyping().queue();

        CompletableFuture<Path> futurePath = YtDlp.downloadMp3(UUID.randomUUID(), metadata.id());
        if (futurePath == null) {
            event.getChannel().sendMessage("Could not download file").queue();
            return;
        }
        futurePath.thenAccept(path -> playerManager.loadAndQueue(event.getGuild(), path.toString(), metadata)).join();
        processingMessage.editMessage("Adding " + metadata.title() + " to the queue!").queue();
        event.getMessage().delete().queue();
        processingMessage.delete().queueAfter(20L, TimeUnit.SECONDS);
    }
}
