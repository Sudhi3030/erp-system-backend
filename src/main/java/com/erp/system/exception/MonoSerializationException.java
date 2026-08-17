package com.erp.system.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
public class MonoSerializationException extends RuntimeException {
    public MonoSerializationException(String message, Throwable cause) {
        super(message, cause);
    }
}