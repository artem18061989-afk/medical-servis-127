package academy.kata.mis.medicalservice.model.exception.patient;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.INTERNAL_SERVER_ERROR)
public class PersonDataFetchException extends RuntimeException {
    public PersonDataFetchException(String message) {
        super(message);
    }
}
