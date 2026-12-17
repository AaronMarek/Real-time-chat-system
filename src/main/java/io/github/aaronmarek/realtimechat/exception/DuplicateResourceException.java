package io.github.aaronmarek.realtimechat.exception;

/** Se lanza cuando un valor unico (nombre de usuario, correo electronico, etc.) ya esta en uso. */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
