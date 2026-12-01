package tn.hide.orientation.matching;

import tn.hide.orientation.catalog.EligibilityRule;
import tn.hide.orientation.profiles.ProfileSnapshot;
import java.math.BigDecimal;

public class MinScoreFGEvaluator implements RuleEvaluator {
    @Override
    public RuleResult evaluate(ProfileSnapshot profile, EligibilityRule rule) {
        BigDecimal required = new BigDecimal(rule.getValue());
        boolean ok = profile.getScoreFG() != null && profile.getScoreFG().compareTo(required) >= 0;
        return new RuleResult(ok, rule.getCriterion(), "Score FG " + profile.getScoreFG() + " (requis " + required + ")");
    }
}
