package com.booknplay.auth.config;

import com.booknplay.auth.domain.Role;
import com.booknplay.auth.domain.UserAccount;
import com.booknplay.auth.repository.UserAccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;

@Configuration
public class DataInitializer {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    CommandLineRunner createDefaultAdmin(UserAccountRepository repository, PasswordEncoder encoder) {
        return args -> repository.findByEmail("admin@booknplay.com").orElseGet(() -> {
            UserAccount admin = new UserAccount();
            admin.setEmail("admin@booknplay.com");
            admin.setPasswordHash(encoder.encode("ChangeMe123!"));
            admin.setName("Default Admin");
            admin.setRole(Role.ADMIN);
            admin.setCreatedAt(Instant.now());
            admin.setUpdatedAt(Instant.now());
            UserAccount saved = repository.save(admin);
            log.info("Created default admin account: {}", saved.getEmail());
            return saved;
        });
    }
}

