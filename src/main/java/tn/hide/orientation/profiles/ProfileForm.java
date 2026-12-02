package tn.hide.orientation.profiles;

import tn.hide.orientation.catalog.Level;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

/** Data typed in the profile form (FR-2.1, FR-2.4). Not a database entity. */
public class ProfileForm {
    @Size(max = 100) private String firstName;
    @Size(max = 100) private String lastName;
    @Past(message = "La date de naissance doit etre dans le passe")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) private LocalDate dateOfBirth;
    @Size(max = 100) private String governorate;
    @Size(max = 100) private String nationality;
    private Level targetLevel;
    @DecimalMin(value = "0.0", message = "La moyenne doit etre entre 0 et 20")
    @DecimalMax(value = "20.0", message = "La moyenne doit etre entre 0 et 20")
    private BigDecimal bacAverage;
    private boolean mobility;

    public String getFirstName() { return firstName; } public void setFirstName(String v) { firstName = v; }
    public String getLastName() { return lastName; } public void setLastName(String v) { lastName = v; }
    public LocalDate getDateOfBirth() { return dateOfBirth; } public void setDateOfBirth(LocalDate v) { dateOfBirth = v; }
    public String getGovernorate() { return governorate; } public void setGovernorate(String v) { governorate = v; }
    public String getNationality() { return nationality; } public void setNationality(String v) { nationality = v; }
    public Level getTargetLevel() { return targetLevel; } public void setTargetLevel(Level v) { targetLevel = v; }
    public BigDecimal getBacAverage() { return bacAverage; } public void setBacAverage(BigDecimal v) { bacAverage = v; }
    public boolean isMobility() { return mobility; } public void setMobility(boolean v) { mobility = v; }
}