package academy.kata.mis.medicalservice.model.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.BAD_GATEWAY)
public class DoctorException extends RuntimeException{
    public DoctorException(String msg) {
        super(msg);
    }
}
