package kh.edu.istad.platform.order.domain.port.output.client;

import kh.edu.istad.platform.order.domain.dto.QueryCustomerResult;
import reactor.core.publisher.Flux;

public interface CustomerServiceClient {

    Flux<QueryCustomerResult> getCustomerNames();

}
