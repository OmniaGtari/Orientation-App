package tn.hide.orientation.scoring;

import java.math.BigDecimal;
import java.util.Map;

/** Provided interface of the Scoring component. Contract #1. */
public interface ScoreCalculator {
    BigDecimal computeScoreFG(BacSection section, Map<String, BigDecimal> gradesBySubjectCode, int year);
}
