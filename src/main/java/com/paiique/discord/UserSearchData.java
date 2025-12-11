package com.paiique.discord;

import com.paiique.discord.youtube.YtDlp;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class UserSearchData {
    public record PendingSearchConfirmation(
            String guildId,
            String channelId,
            LinkedList<YtDlp.VideoMetadata> videoMetadata,
            long timestamp
    ) {}

    private static final Map<Long, PendingSearchConfirmation> pendingSearchConfirmations = new ConcurrentHashMap<>();

    public static void addPending(Long userId, PendingSearchConfirmation data) {
        pendingSearchConfirmations.put(userId, data);
    }

    public static PendingSearchConfirmation getAndRemove(Long userId) {
        return pendingSearchConfirmations.remove(userId);
    }

    public static boolean hasPending(Long userId) {
        return pendingSearchConfirmations.containsKey(userId);
    }

    public static void cleanupOldRequests() {
        long now = System.currentTimeMillis();
        long fiveMinutes = 5 * 60 * 1000;

        pendingSearchConfirmations.entrySet().removeIf(entry ->
                (now - entry.getValue().timestamp()) > fiveMinutes
        );
    }
}
