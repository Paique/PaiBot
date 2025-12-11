package com.paiique.service;

import java.util.List;
import java.util.function.Supplier;

public class ServiceFactory {
    public static void initServices(List<Supplier<Service>> enabledServices) {
        for (Supplier<Service> service : enabledServices) {
            initService(service);
        }
    }

    public static void initService(Supplier<Service> serviceToInit) {
        serviceToInit.get().run();
    }


    @SafeVarargs
    public static void stopServices(Supplier<Service>... servicesToStop) throws CantStopServiceException {
        for (Supplier<Service> service : servicesToStop) {
            stopService(service);
        }
    }

    public static void stopService(Supplier<Service> serviceToStop) throws CantStopServiceException {
        try {
            serviceToStop.get().stop();
        } catch (Exception e) {
            throw new CantStopServiceException(e.getMessage(), e, serviceToStop.get().getClass());
        }
    }

    public static void restartService(Supplier<Service> serviceToRestart) {
        try {
            stopService(serviceToRestart);
        } catch (CantStopServiceException e) {
            Service.LOGGER.severe(e.getMessage());
            System.exit(1);
        }
        initService(serviceToRestart);
    }
}
