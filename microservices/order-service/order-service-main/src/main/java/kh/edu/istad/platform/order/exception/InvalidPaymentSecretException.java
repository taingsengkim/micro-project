package kh.edu.istad.platform.order.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.FORBIDDEN)
public class InvalidPaymentSecretException extends RuntimeException {
    public InvalidPaymentSecretException() {
        super("The payment secret is not correct.");
    }
}
