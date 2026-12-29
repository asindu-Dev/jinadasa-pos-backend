package com.asindu.jinadasa_pos.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/** Parent of all custom exceptions. The message is shown to the user. */
@Getter
public abstract class ApiException extends RuntimeException {
    private final HttpStatus status;
    private final String code;

    protected ApiException(HttpStatus status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }
}
