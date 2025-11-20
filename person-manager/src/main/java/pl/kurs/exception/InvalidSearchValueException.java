package pl.kurs.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidSearchValueException extends RuntimeException{
    public InvalidSearchValueException() {
    }

    public InvalidSearchValueException(String message) {
        super(message);
    }
}
