package com.chat.common.exceptions;

import lombok.Getter;
import org.springframework.http.HttpStatus;


@Getter
public class CustomExceptions extends RuntimeException {
    private final HttpStatus status;
    
    public CustomExceptions(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }
}
