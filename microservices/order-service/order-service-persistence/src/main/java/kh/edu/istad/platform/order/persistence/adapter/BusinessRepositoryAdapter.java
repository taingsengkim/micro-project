package kh.edu.istad.platform.order.persistence.adapter;

import kh.edu.istad.platform.order.domain.entity.Business;
import kh.edu.istad.platform.order.domain.port.output.repository.BusinessRepository;
import kh.edu.istad.platform.order.persistence.repository.BusinessReactiveRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class BusinessRepositoryAdapter implements BusinessRepository {

    private final BusinessReactiveRepository businessReactiveRepository;

    @Override
    public Mono<Business> findBusiness(Business business) {
        return null;
    }
}
