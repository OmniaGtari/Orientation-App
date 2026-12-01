package tn.hide.orientation.scoring;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * Data-driven Score FG: sum(coefficient x grade) over the stored coefficients of the section/year.
 * Deliberate decision: no Strategy pattern here, because formulas are data (NFR-6).
 * If the official formula includes the overall bac average, store it as a subject (e.g. code "MG")
 * with its coefficient. Coefficients MUST come from the official orientation guide.
 */
@Service
public class ScoreFGCalculator implements ScoreCalculator {
    private final ReferenceDataRepository repo;
    public ScoreFGCalculator(ReferenceDataRepository repo) { this.repo = repo; }

    @Override
    public BigDecimal computeScoreFG(BacSection section, Map<String, BigDecimal> grades, int year) {
        return compute(repo.getCoefficients(section, year), grades);
    }

    /** Pure calculation, unit-testable without a database. */
    public static BigDecimal compute(List<FormulaCoefficient> coefficients, Map<String, BigDecimal> grades) {
        BigDecimal total = BigDecimal.ZERO;
        for (FormulaCoefficient c : coefficients) {
            BigDecimal g = grades.get(c.getSubject().getCode());
            if (g == null) throw new IllegalArgumentException("Missing grade for " + c.getSubject().getCode());
            total = total.add(c.getCoefficient().multiply(g));
        }
        return total.setScale(3, RoundingMode.HALF_UP);
    }
}
