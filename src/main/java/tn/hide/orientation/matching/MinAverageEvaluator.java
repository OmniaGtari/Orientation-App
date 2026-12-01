package tn.hide.orientation.matching;

import tn.hide.orientation.catalog.EligibilityRule;
import tn.hide.orientation.profiles.ProfileSnapshot;
import java.math.BigDecimal;

public class MinAverageEvaluator implements RuleEvaluator {
    @Override
    public RuleResult evaluate(ProfileSnapshot profile, EligibilityRule rule) {
        BigDecimal required = new BigDecimal(rule.getValue());
        boolean ok = profile.getAverage() != null && profile.getAverage().compareTo(required) >= 0;
        return new RuleResult(ok, rule.getCriterion(), "Moyenne " + profile.getAverage() + " (requis " + required + ")");
    }
}
