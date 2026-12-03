 package tn.hide.orientation.profiles;

import tn.hide.orientation.accounts.Student;
import tn.hide.orientation.accounts.UserRepository;
import tn.hide.orientation.scoring.BacSectionRepository;
import tn.hide.orientation.scoring.ScoreCalculator;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfileService implements ProfileProvider {
    private final UserRepository users;
    private final BacSectionRepository sections;
    private final ScoreCalculator calculator;
    private final int year;

    public ProfileService(UserRepository users, BacSectionRepository sections, ScoreCalculator calculator,
                          @Value("${app.score-fg.default-year}") int year) {
        this.users = users; this.sections = sections; this.calculator = calculator; this.year = year;
    }

    private Student student(Long id) { return (Student) users.findById(id).orElseThrow(); }

    @Override @Transactional(readOnly = true)
    public ProfileSnapshot snapshotOf(Long studentId) { return student(studentId).getProfile().toSnapshot(); }

    @Override @Transactional(readOnly = true)
    public List<String> missingFields(Long studentId) { return student(studentId).getProfile().missingFields(); }

    /** Sequence "Compute Score FG": saveGrades -> computeScoreFG -> stored and returned (FR-3.1). */
    @Transactional
    public BigDecimal saveGrades(Long studentId, String sectionCode, Map<String, BigDecimal> grades) {
        StudentProfile p = student(studentId).getProfile();
        p.setBacSection(sections.findByCode(sectionCode).orElseThrow());
        p.getBacGrades().clear(); p.getBacGrades().putAll(grades);
        p.setScoreFG(calculator.computeScoreFG(p.getBacSection(), grades, year));
        return p.getScoreFG();
    }

    @Transactional(readOnly = true)
    public Long studentIdByEmail(String email) {
        return users.findByEmail(email).orElseThrow().getId();
    }

    @Transactional(readOnly = true)
    public ProfileForm getForm(Long studentId) {
        StudentProfile p = student(studentId).getProfile();
        ProfileForm f = new ProfileForm();
        f.setFirstName(p.getFirstName());
        f.setLastName(p.getLastName());
        f.setDateOfBirth(p.getDateOfBirth());
        f.setGovernorate(p.getGovernorate());
        f.setNationality(p.getNationality());
        f.setTargetLevel(p.getTargetLevel());
        f.setBacAverage(p.getBacAverage());
        f.setMobility(p.isMobility());
        return f;
    }

    /** Sequence "Create/edit profile": updateProfile -> profile updated (FR-2.1, FR-2.4). */
    @Transactional
    public void updateProfile(Long studentId, ProfileForm f) {
        StudentProfile p = student(studentId).getProfile();
        p.setFirstName(f.getFirstName());
        p.setLastName(f.getLastName());
        p.setDateOfBirth(f.getDateOfBirth());
        p.setGovernorate(f.getGovernorate());
        p.setNationality(f.getNationality());
        p.setTargetLevel(f.getTargetLevel());
        p.setBacAverage(f.getBacAverage());
        p.setMobility(f.isMobility());
    }
} 