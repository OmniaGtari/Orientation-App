package tn.hide.orientation.accounts;

import jakarta.persistence.Entity;
import java.time.Instant;

@Entity
public class Admin extends User {
    protected Admin() {}
    public Admin(String email, String passwordHash) { super(email, passwordHash, Instant.now()); }
    @Override public String getRoleName() { return "ADMIN"; }
}
