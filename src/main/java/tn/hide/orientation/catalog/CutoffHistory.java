package tn.hide.orientation.catalog;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
public class CutoffHistory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private int year;
    private BigDecimal lastAdmittedScore;
    protected CutoffHistory() {}
    public CutoffHistory(int year, BigDecimal lastAdmittedScore) { this.year = year; this.lastAdmittedScore = lastAdmittedScore; }
    public int getYear() { return year; }
    public BigDecimal getLastAdmittedScore() { return lastAdmittedScore; }
}
