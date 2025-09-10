package academy.kata.mis.medicalservice.model.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.NOT_FOUND)
public class TalonNotFoundException extends RuntimeException {
    public TalonNotFoundException(String message) {
        super(message);
    }
}
