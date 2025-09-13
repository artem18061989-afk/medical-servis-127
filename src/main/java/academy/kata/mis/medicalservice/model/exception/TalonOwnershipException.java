package academy.kata.mis.medicalservice.model.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.FORBIDDEN)
public class TalonOwnershipException extends RuntimeException {
    public TalonOwnershipException(String message) {
        super(message);
    }
}
