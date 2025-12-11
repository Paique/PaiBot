package com.paiique.service;

public class CantStopServiceException extends Exception {
    public CantStopServiceException(String message, Throwable cause, Class<? extends Service> service) {
        super(String.format("Can't stop service %s: %s", service.getSimpleName(), message), cause);
    }
}
