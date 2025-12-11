package com.paiique.config;

import com.paiique.service.Service;
import io.github.cdimascio.dotenv.Dotenv;
import lombok.Getter;

@Getter
public class EnvService extends Service {
    public static EnvService instance;
    public Dotenv dotenv;

    public EnvService() {
        instance = this;
    }

    @Override
    public void run() {
        dotenv = Dotenv.load();
    }

    @Override
    public void stop() {
        dotenv = null;
    }
}
