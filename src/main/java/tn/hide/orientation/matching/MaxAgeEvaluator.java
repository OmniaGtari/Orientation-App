package tn.hide.orientation.matching;

import tn.hide.orientation.catalog.EligibilityRule;
import tn.hide.orientation.profiles.ProfileSnapshot;

public class MaxAgeEvaluator implements RuleEvaluator {
    @Override
    public RuleResult evaluate(ProfileSnapshot profile, EligibilityRule rule) {
        int max = Integer.parseInt(rule.getValue());
        boolean ok = profile.getAge() != null && profile.getAge() <= max;
        return new RuleResult(ok, rule.getCriterion(), "Age " + profile.getAge() + " (maximum " + max + ")");
    }
}
