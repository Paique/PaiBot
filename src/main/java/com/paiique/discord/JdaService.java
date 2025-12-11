package com.paiique.discord;

import com.paiique.config.EnvService;
import com.paiique.discord.audio.PlayerManager;
import com.paiique.discord.command.CommandRegistry;
import com.paiique.discord.listener.MessageListener;
import com.paiique.discord.listener.SlashCommandListener;
import com.paiique.service.Service;
import com.sedmelluq.discord.lavaplayer.filter.equalizer.EqualizerConfiguration;
import com.sedmelluq.discord.lavaplayer.player.AudioPlayerManager;
import com.sedmelluq.discord.lavaplayer.player.DefaultAudioPlayerManager;
import com.sedmelluq.discord.lavaplayer.source.AudioSourceManagers;
import io.github.cdimascio.dotenv.Dotenv;
import lombok.Getter;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.requests.GatewayIntent;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class JdaService extends Service {
    public static JdaService instance;
    private JDA jda;

    @Getter
    private static PlayerManager playerManager;

    public JdaService() {
        jdaService = this;
    }

    private static final ListenerAdapter[] LISTENERS = {
            new SlashCommandListener(),
            new MessageListener()
    };

    @Override
    public void run() {
        Dotenv dotenv = EnvService.instance.getDotenv();

        jda = JDABuilder
                .createDefault(dotenv.get("DISCORD_TOKEN"))
                .enableIntents(parseIntents(dotenv))
                .build();

        AudioPlayerManager apm = new DefaultAudioPlayerManager();
        AudioSourceManagers.registerRemoteSources(apm);
        AudioSourceManagers.registerLocalSource(apm);
        playerManager = new PlayerManager(apm);

        CommandRegistry.registerCommands(jda);
        jda.addEventListener(LISTENERS);
        LOGGER.info("Starting JDA Service");
    }

    private Collection<GatewayIntent> parseIntents(Dotenv dotenv) {
        Collection<GatewayIntent> intents = new ArrayList<>();
        String intentsString = dotenv.get("DISCORD_INTENTS");

        for (String intentName : intentsString.split(",")) {
            intentName = intentName.toUpperCase();
            GatewayIntent intent = GatewayIntent.valueOf(intentName);
            intents.add(intent);
        }

        if (!intents.isEmpty()) {
            return intents;
        }
        throw new IllegalArgumentException("Invalid intents on DISCORD_INTENTS enviroment variable.");
    }

    @Override
    public void stop() {
        LOGGER.info("Stopping JDA Service");
        jda.shutdownNow();
    }
}
