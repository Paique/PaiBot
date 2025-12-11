package com.paiique.discord.audio;

import com.paiique.discord.youtube.YtDlp;
import com.sedmelluq.discord.lavaplayer.player.AudioLoadResultHandler;
import com.sedmelluq.discord.lavaplayer.tools.FriendlyException;
import com.sedmelluq.discord.lavaplayer.track.AudioPlaylist;
import com.sedmelluq.discord.lavaplayer.track.AudioTrack;

import java.util.logging.Logger;

public record AudioLoadResultHandlerImpl(GuildMusicManager musicManager, String trackUrl, YtDlp.VideoMetadata metadata) implements AudioLoadResultHandler {
    public static final Logger LOGGER = Logger.getLogger(AudioLoadResultHandlerImpl.class.getName());

    @Override
    public void trackLoaded(AudioTrack track) {
        track.setUserData(metadata);
        musicManager.scheduler.queue(track);
        System.out.println("Adding to queue!!!");
    }

    @Override
    public void playlistLoaded(AudioPlaylist playlist) {
        if (!playlist.isSearchResult()) {
            for (AudioTrack track : playlist.getTracks()) {
                musicManager.scheduler.queue(track);
            }
            return;
        }
        AudioTrack firstTrack = playlist.getTracks().getFirst();
        musicManager.scheduler.queue(firstTrack);
    }

    @Override
    public void noMatches() {
        LOGGER.warning("No matches for: " + trackUrl);
    }

    @Override
    public void loadFailed(FriendlyException exception) {
        LOGGER.warning("Error while loading track: " + exception.getMessage());
    }
}
