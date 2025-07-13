package academy.kata.mis.medicalservice.controller;

import academy.kata.mis.medicalservice.model.exception.authentication.AuthException;
import academy.kata.mis.medicalservice.model.exception.doctor.DoctorNotFoundException;
import academy.kata.mis.medicalservice.model.exception.doctor.DoctorStatusException;
import academy.kata.mis.medicalservice.model.exception.patient.PatientNotFoundException;
import academy.kata.mis.medicalservice.model.exception.patient.PersonDataFetchException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ExceptionHandlerAdvice {

    @ExceptionHandler(AuthException.class)
    public ResponseEntity<String> handleAuthException(AuthException ex) {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(DoctorNotFoundException.class)
    public ResponseEntity<String> handleDoctorNotFoundException(DoctorNotFoundException ex) {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(DoctorStatusException.class)
    public ResponseEntity<String> handleDoctorStatusException(DoctorStatusException ex) {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(PatientNotFoundException.class)
    public ResponseEntity<String> handlePatientNotFoundException(PatientNotFoundException ex) {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(PersonDataFetchException.class)
    public ResponseEntity<String> handlePersonDataFetchException(PersonDataFetchException ex) {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
    }

}