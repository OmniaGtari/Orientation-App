package tn.hide.orientation.accounts;

import tn.hide.orientation.profiles.StudentProfile;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
public class Student extends User {
    @OneToOne(cascade = CascadeType.ALL) private StudentProfile profile = new StudentProfile();
    protected Student() {}
    public Student(String email, String passwordHash, Instant consentAt) { super(email, passwordHash, consentAt); }
    @Override public String getRoleName() { return "STUDENT"; }
    public StudentProfile getProfile() { return profile; }
}
