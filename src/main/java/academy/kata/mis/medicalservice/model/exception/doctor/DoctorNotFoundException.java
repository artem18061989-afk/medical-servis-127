package academy.kata.mis.medicalservice.model.exception.doctor;

import jakarta.ws.rs.NotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.NOT_FOUND)
public class DoctorNotFoundException extends NotFoundException {
    public DoctorNotFoundException(String msg) {super(msg);}
}
