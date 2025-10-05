package fr.guerin.products.api.config;

import fr.guerin.products.api.domain.UserEntity;
import fr.guerin.products.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Profile(value = {"dev", "test"})
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmail("user@guerinshop.com")) {
            UserEntity user = UserEntity.builder()
                    .username("user")
                    .firstname("User")
                    .email("user@guerinshop.com")
                    .password(passwordEncoder.encode("user"))
                    .build();

            userRepository.save(user);
        }

        if (!userRepository.existsByEmail("admin@guerinshop.com")) {
            UserEntity admin = UserEntity.builder()
                    .username("admin")
                    .firstname("Admin")
                    .email("admin@guerinshop.com")
                    .password(passwordEncoder.encode("admin"))
                    .build();

            userRepository.save(admin);
        }
    }
}