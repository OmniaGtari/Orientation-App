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
}
