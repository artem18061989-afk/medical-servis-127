package academy.kata.mis.medicalservice.model.exception.doctor;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.BAD_GATEWAY)
public class DoctorStatusException extends RuntimeException{
    public DoctorStatusException(String msg) {
        super(msg);
    }
}
