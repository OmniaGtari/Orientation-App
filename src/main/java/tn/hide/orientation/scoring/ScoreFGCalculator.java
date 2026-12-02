package tn.hide.orientation.scoring;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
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

    /** FR-3.2: same calculation, with every term so the website can show the details. */
    public ScoreBreakdown explainScoreFG(BacSection section, Map<String, BigDecimal> grades, int year) {
        return explain(repo.getCoefficients(section, year), grades);
    }

    /** Pure calculation, unit-testable without a database. */
    public static BigDecimal compute(List<FormulaCoefficient> coefficients, Map<String, BigDecimal> grades) {
        return explain(coefficients, grades).total();
    }

    /** Pure calculation with details: one line per subject, then the total. */
    public static ScoreBreakdown explain(List<FormulaCoefficient> coefficients, Map<String, BigDecimal> grades) {
        // No formula for this section/year: refuse instead of silently returning a score of 0.
        if (coefficients == null || coefficients.isEmpty())
            throw new IllegalArgumentException("No coefficients for this bac section and year");
        List<ScoreBreakdown.Line> lines = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (FormulaCoefficient c : coefficients) {
            BigDecimal g = grades.get(c.getSubject().getCode());
            if (g == null) throw new IllegalArgumentException("Missing grade for " + c.getSubject().getCode());
            BigDecimal points = c.getCoefficient().multiply(g);
            lines.add(new ScoreBreakdown.Line(c.getSubject().getCode(), c.getSubject().getName(),
                    c.getCoefficient(), g, points));
            total = total.add(points);
        }
        return new ScoreBreakdown(lines, total.setScale(3, RoundingMode.HALF_UP));
    }
}
