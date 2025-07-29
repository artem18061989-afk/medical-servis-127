package academy.kata.mis.medicalservice.model.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.FORBIDDEN)
public class RegistrarAccessException extends RuntimeException {
    public RegistrarAccessException(String message) {
        super(message);
    }
}
