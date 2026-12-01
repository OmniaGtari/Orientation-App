package tn.hide.orientation.accounts;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "app_user")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(unique = true, nullable = false) private String email;
    @Column(nullable = false) private String passwordHash;
    private boolean isActive = true;
    private Instant consentAt;

    protected User() {}
    protected User(String email, String passwordHash, Instant consentAt) {
        this.email = email; this.passwordHash = passwordHash; this.consentAt = consentAt;
    }
    public abstract String getRoleName(); // "STUDENT" / "ADMIN" (no Role enum in the class diagram)

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public boolean isActive() { return isActive; }
    public Instant getConsentAt() { return consentAt; }
}
