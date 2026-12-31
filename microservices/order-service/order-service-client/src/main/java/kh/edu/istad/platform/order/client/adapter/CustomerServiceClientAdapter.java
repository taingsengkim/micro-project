package kh.edu.istad.platform.order.client.adapter;

import kh.edu.istad.platform.order.client.httpclient.CustomerHttpClient;
import kh.edu.istad.platform.order.domain.dto.QueryCustomerResult;
import kh.edu.istad.platform.order.domain.port.output.client.CustomerServiceClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

@Component
@RequiredArgsConstructor
public class CustomerServiceClientAdapter implements CustomerServiceClient {

    private final CustomerHttpClient customerHttpClient;

    @Override
    public Flux<QueryCustomerResult> getCustomerNames() {
//        WebClient webClient = webClientBuilder
//                .baseUrl("http://customer-service")
//                .build();
//
//        var response = webClient
//                .get()
//                .uri("/api/customers")
//                .retrieve()
//                .bodyToFlux(GivenName.class);
//        return response.map(GivenName::givenName);

        return customerHttpClient.queryCustomer();
    }
}
