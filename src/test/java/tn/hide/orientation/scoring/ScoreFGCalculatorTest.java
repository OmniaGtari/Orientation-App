package tn.hide.orientation.scoring;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** SYNTHETIC coefficients to test the mechanism only. Replace/add cases with REAL official ones (NFR-1). */
class ScoreFGCalculatorTest {
    @Test
    void sumsCoefficientTimesGrade() {
        BacSection s = new BacSection("TEST", "Test section");
        Subject a = new Subject("A", "Subject A"), b = new Subject("B", "Subject B");
        List<FormulaCoefficient> coefs = List.of(
            new FormulaCoefficient(s, a, new BigDecimal("2"), 2026),
            new FormulaCoefficient(s, b, new BigDecimal("1.5"), 2026));
        BigDecimal r = ScoreFGCalculator.compute(coefs, Map.of("A", new BigDecimal("10"), "B", new BigDecimal("12")));
        assertEquals(new BigDecimal("38.000"), r); // 2*10 + 1.5*12
    }

    @Test
    void missingGradeIsRejected() {
        BacSection s = new BacSection("TEST", "Test");
        List<FormulaCoefficient> coefs = List.of(new FormulaCoefficient(s, new Subject("A", "A"), BigDecimal.ONE, 2026));
        assertThrows(IllegalArgumentException.class, () -> ScoreFGCalculator.compute(coefs, Map.of()));
    }

    @Test
    void noCoefficientsIsRejected() {
        // A section with no formula must not give a score of 0.
        assertThrows(IllegalArgumentException.class,
            () -> ScoreFGCalculator.compute(List.of(), Map.of("MG", new BigDecimal("15"))));
    }
}
