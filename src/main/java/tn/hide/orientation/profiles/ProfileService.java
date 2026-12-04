package tn.hide.orientation.profiles;

import tn.hide.orientation.accounts.Student;
import tn.hide.orientation.accounts.User;
import tn.hide.orientation.accounts.UserRepository;
import tn.hide.orientation.scoring.BacSectionRepository;
import tn.hide.orientation.scoring.ScoreCalculator;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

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

    /** Only students have a profile: an admin gets HTTP 403 instead of a crash. */
    private Student student(Long id) {
        User u = users.findById(id).orElseThrow();
        if (!(u instanceof Student s)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Reserve aux etudiants");
        }
        return s;
    }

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
        f.setSkills(String.join(", ", new TreeSet<>(p.getSkills())));
        f.setDegrees(String.join(", ", new TreeSet<>(p.getDegrees())));
        f.setInterests(String.join(", ", new TreeSet<>(p.getInterests())));
        List<String> langs = new ArrayList<>();
        for (Map.Entry<String, String> e : new TreeMap<>(p.getLanguages()).entrySet()) {
            langs.add(e.getKey() + "=" + e.getValue());
        }
        f.setLanguages(String.join(", ", langs));
        f.setExperience(p.getExperience());
        return f;
    }

    /** Sequence "Create/edit profile": updateProfile -> profile updated (FR-2.1, FR-2.3, FR-2.4). */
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
        p.getSkills().clear(); p.getSkills().addAll(splitList(f.getSkills()));
        p.getDegrees().clear(); p.getDegrees().addAll(splitList(f.getDegrees()));
        p.getInterests().clear(); p.getInterests().addAll(splitList(f.getInterests()));
        p.getLanguages().clear(); p.getLanguages().putAll(parseLanguages(f.getLanguages()));
        p.setExperience(f.getExperience());
    }

    /** "Java, Python" -> ["Java", "Python"]; empty items are ignored. */
    private static List<String> splitList(String text) {
        List<String> out = new ArrayList<>();
        if (text == null) return out;
        for (String s : text.split(",")) {
            String t = s.trim();
            if (!t.isEmpty()) out.add(t);
        }
        return out;
    }

    /** "Français=B2, Anglais=C1" -> {Français=B2, Anglais=C1}. The format is already checked by ProfileForm. */
    private static Map<String, String> parseLanguages(String text) {
        Map<String, String> out = new LinkedHashMap<>();
        for (String item : splitList(text)) {
            String[] kv = item.split("=");
            out.put(kv[0].trim(), kv[1].trim().toUpperCase());
        }
        return out;
    }
}