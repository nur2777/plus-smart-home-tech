package ru.yandex.practicum.inventory.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class InsufficientStockException extends RuntimeException {

    private static final Logger log = LoggerFactory.getLogger(InsufficientStockException.class);

    public InsufficientStockException(String message) {
        super(message);
        log.warn(message);
    }
}