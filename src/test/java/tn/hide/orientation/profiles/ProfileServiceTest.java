package tn.hide.orientation.profiles;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import tn.hide.orientation.accounts.Student;
import tn.hide.orientation.accounts.UserRepository;
import tn.hide.orientation.catalog.Level;
import tn.hide.orientation.scoring.BacSectionRepository;
import tn.hide.orientation.scoring.ScoreCalculator;

class ProfileServiceTest {

    @Test
    void updateProfileCopiesEveryFormField() {
        UserRepository users = mock(UserRepository.class);
        Student student = new Student("omnia@test.com", "hash", Instant.now());
        when(users.findById(1L)).thenReturn(Optional.of(student));
        ProfileService service = new ProfileService(users, mock(BacSectionRepository.class),
                mock(ScoreCalculator.class), 2026);

        ProfileForm f = new ProfileForm();
        f.setFirstName("Omnia");
        f.setLastName("Gtari");
        f.setDateOfBirth(LocalDate.of(2006, 7, 22));
        f.setGovernorate("Tunis");
        f.setNationality("tunisienne");
        f.setTargetLevel(Level.MASTER);
        f.setBacAverage(new BigDecimal("15.5"));
        f.setMobility(true);
        f.setSkills("Java, Python, ");
        f.setLanguages("Francais=b2, Anglais=C1");
        f.setDegrees("Licence");
        f.setInterests("Informatique");
        f.setExperience("Stage 2026");

        service.updateProfile(1L, f);

        StudentProfile p = student.getProfile();
        assertEquals("Omnia", p.getFirstName());
        assertEquals("Gtari", p.getLastName());
        assertEquals(Level.MASTER, p.getTargetLevel());
        assertEquals(new BigDecimal("15.5"), p.getBacAverage());
        assertTrue(p.isMobility());
        assertEquals(2, p.getSkills().size());
        assertEquals("B2", p.getLanguages().get("Francais"));
        assertEquals("C1", p.getLanguages().get("Anglais"));
        assertTrue(p.getDegrees().contains("Licence"));
        assertTrue(p.getInterests().contains("Informatique"));
        assertEquals("Stage 2026", p.getExperience());
    }
}