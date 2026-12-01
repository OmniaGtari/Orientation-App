package tn.hide.orientation.matching;

import tn.hide.orientation.catalog.EligibilityRule;
import tn.hide.orientation.profiles.ProfileSnapshot;

/** Pattern 1 - Strategy: one implementation per criterion (NFR-7). */
public interface RuleEvaluator {
    RuleResult evaluate(ProfileSnapshot profile, EligibilityRule rule);
}
