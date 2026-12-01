package tn.hide.orientation.scoring;

import jakarta.persistence.*;
import java.math.BigDecimal;

/** Association class BacSection x Subject (NFR-6: coefficients are data). */
@Entity
public class FormulaCoefficient {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne private BacSection section;
    @ManyToOne private Subject subject;
    private BigDecimal coefficient;
    private int year;
    protected FormulaCoefficient() {}
    public FormulaCoefficient(BacSection section, Subject subject, BigDecimal coefficient, int year) {
        this.section = section; this.subject = subject; this.coefficient = coefficient; this.year = year;
    }
    public BacSection getSection() { return section; }
    public Subject getSubject() { return subject; }
    public BigDecimal getCoefficient() { return coefficient; }
    public int getYear() { return year; }
}
