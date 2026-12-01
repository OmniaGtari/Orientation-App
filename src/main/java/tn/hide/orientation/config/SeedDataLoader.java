package tn.hide.orientation.config;

import tn.hide.orientation.accounts.*;
import java.time.Instant;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Runs automatically on first start (README). Demo accounts only for now.
 * TODO(M4): load REAL bac sections, subjects and coefficients from src/main/resources/seed/*.csv
 * TODO(M5): load ~10 REAL opportunities with their actual criteria.
 * Do NOT invent formulas from memory (guideline section 11).
 */
@Component
public class SeedDataLoader implements CommandLineRunner {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    public SeedDataLoader(UserRepository users, PasswordEncoder encoder) { this.users = users; this.encoder = encoder; }

    @Override
    public void run(String... args) {
        if (users.findByEmail("student@demo.tn").isEmpty())
            users.save(new Student("student@demo.tn", encoder.encode("student123"), Instant.now()));
        if (users.findByEmail("admin@demo.tn").isEmpty())
            users.save(new Admin("admin@demo.tn", encoder.encode("admin123")));
    }
}
