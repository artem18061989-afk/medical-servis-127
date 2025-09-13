package academy.kata.mis.medicalservice.model.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;


public class ParamException extends RuntimeException {
    public ParamException(String message) {
        super(message);
    }
}
