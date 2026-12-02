package tn.hide.orientation.scoring;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * FR-3.2: the details of a Score FG calculation, so the student can see how it was obtained.
 * Example: "4×14 + 2×16 + 1.5×13 + 0.5×12 + 1×11 + 1×15 = 139.5"
 */
public record ScoreBreakdown(List<Line> lines, BigDecimal total) {

    /** One term of the formula: coefficient × grade = points. */
    public record Line(String subjectCode, String subjectName, BigDecimal coefficient,
                       BigDecimal grade, BigDecimal points) {}

    /** The whole calculation on one line, e.g. "4×14 + 2×16 + ... = 139.5". */
    public String asFormula() {
        String terms = lines.stream()
                .map(l -> plain(l.coefficient()) + "×" + plain(l.grade()))
                .collect(Collectors.joining(" + "));
        return terms + " = " + plain(total);
    }

    /** 139.500 -> "139.5", 2.0 -> "2" (no useless zeros on screen). */
    private static String plain(BigDecimal v) {
        return v.stripTrailingZeros().toPlainString();
    }
}
