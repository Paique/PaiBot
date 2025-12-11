package com.paiique;

import com.paiique.config.EnvService;
import com.paiique.discord.JdaService;
import com.paiique.service.Service;
import com.paiique.service.ServiceFactory;

import java.util.List;
import java.util.function.Supplier;

public class Main {
    public static final List<Supplier<Service>> enabledServices = List.of(
            EnvService::new,
            JdaService::new
    );

    public static void main(String[] args) {
        ServiceFactory.initServices(enabledServices);
    }
}
