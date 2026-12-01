package tn.hide.orientation.matching;

import static org.junit.jupiter.api.Assertions.*;

import tn.hide.orientation.catalog.*;
import tn.hide.orientation.profiles.ProfileSnapshot;
import java.math.BigDecimal;
import java.util.*;
import org.junit.jupiter.api.Test;

/** Boundary cases for rule operators (report section 10). */
class MatchingServiceTest {
    private final MatchingService service = new MatchingService(
        new EligibilityChecker(new EvaluatorFactory()), new FitScorer(), null, null);

    private ProfileSnapshot profile(String avg) {
        return new ProfileSnapshot(new BigDecimal(avg), null, Set.of(), "TEST", Set.of(), 20, Map.of(), Level.BACHELOR);
    }
    private Opportunity scholarship(String minAvg) {
        Opportunity o = new Scholarship("S", "d", Level.BACHELOR, "Tunis", null, null, null);
        o.addRule(new EligibilityRule(Criterion.MIN_AVERAGE, Operator.GTE, minAvg, true));
        return o;
    }

    @Test void averageExactlyAtThresholdIsEligible() {
        assertEquals(1, service.recommend(profile("14.00"), List.of(scholarship("14.00"))).size());
    }
    @Test void averageJustBelowThresholdIsExcluded() {
        assertTrue(service.recommend(profile("13.99"), List.of(scholarship("14.00"))).isEmpty());
    }
    @Test void unsupportedCriterionIsRejectedByFactory() {
        assertThrows(IllegalArgumentException.class, () -> new EvaluatorFactory().create(null));
    }
}
