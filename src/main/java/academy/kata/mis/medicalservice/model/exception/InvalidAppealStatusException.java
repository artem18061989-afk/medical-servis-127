package academy.kata.mis.medicalservice.model.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.BAD_REQUEST)
public class InvalidAppealStatusException extends RuntimeException {
    public InvalidAppealStatusException(String message) {
        super(message);
    }
}
