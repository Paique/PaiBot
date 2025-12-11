package com.paiique.service;

import lombok.Getter;

import java.util.logging.Logger;

public abstract class Service {
    protected static final Logger LOGGER = Logger.getLogger(Service.class.getName());

    @Getter
    public static Service jdaService;

    public Service() {
        jdaService = this;
    }

    public abstract void run();
    public abstract void stop();
}
