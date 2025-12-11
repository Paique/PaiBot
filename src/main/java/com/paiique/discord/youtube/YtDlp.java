package com.paiique.discord.youtube;

import org.jetbrains.annotations.NotNull;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class YtDlp {
    public static CompletableFuture<Path> downloadMp3(UUID requestID, String videoID) {
        ProcessBuilder pb = new ProcessBuilder();
        pb.command("yt-dlp", "-x", "--audio-format", "mp3", "-o", "/var/tmp/" + requestID.toString() + ".mp3", "https://www.youtube.com/watch?v=" + videoID);
        try {
            Process process = pb.start();
            int exitCode = process.waitFor();

            if (exitCode != 0) {
                System.err.println("The process finished abruptly with exit code " + exitCode);
                return null;
            }

        } catch (IOException | InterruptedException e) {
            return CompletableFuture.failedFuture(e);
        }


        return CompletableFuture.completedFuture(Path.of("/var/tmp/" + requestID + ".mp3"));
    }

    public record VideoMetadata(String id, String duration, String title) {
    }

    public static LinkedList<VideoMetadata> getSearchResults(String query) {
        LinkedList<VideoMetadata> results = new LinkedList<>();
        String separator = ":::";

        ProcessBuilder processBuilder = getProcessBuilder(query, separator);

        try {
            Process process = processBuilder.start();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {

                String line;
                while ((line = reader.readLine()) != null) {
                    VideoMetadata metadata = parseLine(line, separator);
                    if (metadata != null) {
                        results.add(metadata);
                    }
                }
            }

            int exitCode = process.waitFor();
            if (exitCode != 0) {
                System.err.println("O processo terminou com erro: " + exitCode);
                return null;
            }
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return results;
    }

    @NotNull
    private static ProcessBuilder getProcessBuilder(String query, String separator) {
        String optimizedQuery = query + " audio";

        List<String> command = new ArrayList<>();
        command.add("yt-dlp");
        command.add("--print");
        command.add("%(id)s" + separator + "%(duration_string)s" + separator + "%(title)s");

        command.add("--match-filter");
        command.add("original_url!*=/shorts/ & duration > 30");

        command.add("--flat-playlist");
        command.add("ytsearch5:" + optimizedQuery);
        return new ProcessBuilder(command);
    }

    private static VideoMetadata parseLine(String line, String separator) {
        if (line == null || line.isBlank()) return null;
        String[] parts = line.split(separator);

        if (parts.length < 3) return null;

        return new VideoMetadata(parts[0], parts[1], parts[2]);
    }
}
