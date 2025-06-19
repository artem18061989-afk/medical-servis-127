package academy.kata.mis.medicalservice.model.exception;

import org.apache.kafka.common.errors.AuthorizationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.UNAUTHORIZED)
public class AuthException extends AuthenticationException {
    public AuthException(String msg) {
        super(msg);
    }
}