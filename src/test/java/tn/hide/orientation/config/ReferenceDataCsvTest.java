package tn.hide.orientation.config;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.*;
import org.junit.jupiter.api.Test;
import tn.hide.orientation.scoring.*;

/**
 * NFR-1: Score FG computed from the REAL seed CSVs (Guide d'orientation 2026)
 * and compared with results computed by hand.
 */
class ReferenceDataCsvTest {

    /** Builds the coefficient list of one section straight from coefficients.csv. */
    private static List<FormulaCoefficient> coefficientsOf(String sectionCode) {
        BacSection section = new BacSection(sectionCode, sectionCode);
        List<FormulaCoefficient> list = new ArrayList<>();
        for (String[] row : ReferenceDataLoader.readCsv("seed/coefficients.csv")) {
            if (row[0].equals(sectionCode)) {
                list.add(new FormulaCoefficient(section, new Subject(row[1], row[1]),
                        new BigDecimal(row[2]), Integer.parseInt(row[3])));
            }
        }
        return list;
    }

    private static Map<String, BigDecimal> grades(Object... codeThenGrade) {
        Map<String, BigDecimal> m = new HashMap<>();
        for (int i = 0; i < codeThenGrade.length; i += 2)
            m.put((String) codeThenGrade[i], new BigDecimal(codeThenGrade[i + 1].toString()));
        return m;
    }

    @Test
    void mathStudentByHand() {
        // 4x14 + 2x16 + 1.5x13 + 0.5x12 + 1x11 + 1x15 = 56 + 32 + 19.5 + 6 + 11 + 15 = 139.5
        BigDecimal fg = ScoreFGCalculator.compute(coefficientsOf("MATH"),
                grades("MG", 14, "M", 16, "SP", 13, "SVT", 12, "F", 11, "ANG", 15));
        assertEquals(new BigDecimal("139.500"), fg);
    }

    @Test
    void mathStudentDetailsAreShown() {
        // FR-3.2: the student sees how the score was obtained.
        ScoreBreakdown b = ScoreFGCalculator.explain(coefficientsOf("MATH"),
                grades("MG", 14, "M", 16, "SP", 13, "SVT", 12, "F", 11, "ANG", 15));
        assertEquals("4×14 + 2×16 + 1.5×13 + 0.5×12 + 1×11 + 1×15 = 139.5", b.asFormula());
        assertEquals(6, b.lines().size());
    }

    @Test
    void sciencesStudentByHand() {
        // 4x12 + 1x11 + 1.5x13 + 1.5x15 + 1x10 + 1x14 = 48 + 11 + 19.5 + 22.5 + 10 + 14 = 125
        BigDecimal fg = ScoreFGCalculator.compute(coefficientsOf("SEXP"),
                grades("MG", 12, "M", 11, "SP", 13, "SVT", 15, "F", 10, "ANG", 14));
        assertEquals(new BigDecimal("125.000"), fg);
    }

    @Test
    void everySectionHasCoefficientsSummingToTen() {
        // In the official 2026 guide every FG formula's coefficients add up to 10 (max score 200).
        for (String[] s : ReferenceDataLoader.readCsv("seed/bac_sections.csv")) {
            BigDecimal sum = coefficientsOf(s[0]).stream()
                    .map(FormulaCoefficient::getCoefficient)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            assertEquals(0, sum.compareTo(BigDecimal.TEN), "section " + s[0]);
        }
    }

    @Test
    void allSevenSectionsAreLoaded() {
        assertEquals(7, ReferenceDataLoader.readCsv("seed/bac_sections.csv").size());
    }
}
