package tn.hide.orientation.accounts;

import java.time.Instant;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService implements UserDetailsService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    public AuthService(UserRepository users, PasswordEncoder encoder) { this.users = users; this.encoder = encoder; }

    /** FR-1.1 Register (NFR-5: consent timestamp stored). */
    public Student register(String email, String rawPassword) {
        if (users.findByEmail(email).isPresent()) throw new IllegalArgumentException("Email already registered");
        return users.save(new Student(email, encoder.encode(rawPassword), Instant.now()));
    }

    /** Sequence "Login": UserRepository.findByEmail then Spring Security verifies the BCrypt hash. */
    @Override
    public UserDetails loadUserByUsername(String email) {
        User u = users.findByEmail(email).orElseThrow(() -> new UsernameNotFoundException(email));
        return org.springframework.security.core.userdetails.User.withUsername(u.getEmail())
            .password(u.getPasswordHash()).roles(u.getRoleName()).disabled(!u.isActive()).build();
    }
}
