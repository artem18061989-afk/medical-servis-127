package academy.kata.mis.medicalservice.model.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class RegistrarNotFoundException extends RuntimeException {
    public RegistrarNotFoundException(String message) {
        super(message);
    }
}
