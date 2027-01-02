package kh.edu.istad.platform.order.exception;

import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class PaymentMismatchException extends RuntimeException {
    public PaymentMismatchException(UUID id) {
        super("The payment does not match order " + id + ".");
    }
}
