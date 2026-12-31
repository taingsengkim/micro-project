package kh.edu.istad.iam.init;

import jakarta.annotation.PostConstruct;
import kh.edu.istad.iam.domain.Permission;
import kh.edu.istad.iam.domain.Role;
import kh.edu.istad.iam.domain.User;
import kh.edu.istad.iam.feature.permission.PermissionJpaRepository;
import kh.edu.istad.iam.feature.role.RoleJpaRepository;
import kh.edu.istad.iam.feature.user.UserJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@Configuration
@RequiredArgsConstructor
public class InitCore {

    private final PermissionJpaRepository permissionJpaRepository;
    private final RoleJpaRepository roleJpaRepository;
    private final UserJpaRepository userJpaRepository;
    private final PasswordEncoder passwordEncoder;

    @org.springframework.beans.factory.annotation.Value("${CHECKOUT_PASSWORD:}")
    private String checkoutPassword;

    @PostConstruct
    public void init(){
        if (checkoutPassword.isBlank() || userJpaRepository.existsByUsername("checkout")) {
            return;
        }
        var customer = User.builder()
                .uuid(java.util.UUID.randomUUID().toString())
                .username("checkout")
                .email("checkout@example.test")
                .familyName("Customer")
                .givenName("ISTAD")
                .password(passwordEncoder.encode(checkoutPassword))
                .isEnabled(true)
                .isAccountNonExpired(true)
                .isAccountNonLocked(true)
                .isCredentialsNonExpired(true)
                .build();
        userJpaRepository.save(customer);
    }
}
