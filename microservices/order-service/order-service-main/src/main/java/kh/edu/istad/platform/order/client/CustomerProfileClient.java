package kh.edu.istad.platform.order.client;

import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/** Asks Customer Service who the signed-in customer is. */
@Component
public class CustomerProfileClient {
    private final WebClient http;

    public CustomerProfileClient(@Value("${CUSTOMER_SERVICE_URL:http://localhost:9091}") String baseUrl) {
        this.http = WebClient.create(baseUrl);
    }

    public Mono<UUID> findCustomerId(String accessToken) {
        return http.get().uri("/api/customers/me")
                .headers(headers -> headers.setBearerAuth(accessToken))
                .retrieve().bodyToMono(Profile.class).map(Profile::id);
    }

    private record Profile(UUID id) {}
}
