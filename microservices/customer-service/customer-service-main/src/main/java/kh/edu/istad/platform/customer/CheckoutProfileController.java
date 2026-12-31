package kh.edu.istad.platform.customer;

import java.util.UUID;
import kh.edu.istad.platform.customer.persistence.document.CustomerDocument;
import kh.edu.istad.platform.customer.persistence.repository.CustomerMongoRepository;
import kh.edu.istad.platform.customer.domain.valueobject.CustomerStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
public class CheckoutProfileController {
    private final CustomerMongoRepository customers;

    public CheckoutProfileController(CustomerMongoRepository customers) {
        this.customers = customers;
    }

    @GetMapping("/api/customers/me")
    Mono<Profile> me(@AuthenticationPrincipal Jwt jwt) {
        String username = jwt.getClaimAsString("preferred_username");
        return customers.findByUsername(username)
                .switchIfEmpty(Mono.defer(() -> customers.save(CustomerDocument.builder()
                        .id(UUID.nameUUIDFromBytes((jwt.getIssuer() + ":" + jwt.getSubject())
                                .getBytes(java.nio.charset.StandardCharsets.UTF_8)).toString())
                        .username(username).givenName(jwt.getClaimAsString("given_name")).familyName(jwt.getClaimAsString("family_name"))
                        .status(CustomerStatus.ACTIVE).build())))
                .map(c -> new Profile(c.getId(), c.getUsername(), c.getGivenName(), c.getFamilyName(), c.getEmail()));
    }

    record Profile(String id, String username, String givenName, String familyName, String email) {}
}
