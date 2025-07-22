package academy.kata.mis.medicalservice.model.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.BAD_REQUEST)
public class RegistrarStatusException extends RuntimeException {
    public RegistrarStatusException(String msg) {
        super(msg);
    }
}
