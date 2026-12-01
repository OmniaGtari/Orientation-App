package tn.hide.orientation.matching;

import tn.hide.orientation.catalog.EligibilityRule;
import tn.hide.orientation.profiles.ProfileSnapshot;

public class FieldEvaluator implements RuleEvaluator {
    @Override
    public RuleResult evaluate(ProfileSnapshot profile, EligibilityRule rule) {
        boolean ok = profile.fields().stream().anyMatch(f -> f.equalsIgnoreCase(rule.getValue()));
        return new RuleResult(ok, rule.getCriterion(), "Domaine requis: " + rule.getValue());
    }
}
