package tn.hide.orientation.matching;

import tn.hide.orientation.catalog.EligibilityRule;
import tn.hide.orientation.profiles.ProfileSnapshot;
import java.util.Arrays;
import java.util.stream.Stream;

/** Rule value = comma-separated accepted degrees or bac sections. */
public class AcceptedDegreeEvaluator implements RuleEvaluator {
    @Override
    public RuleResult evaluate(ProfileSnapshot profile, EligibilityRule rule) {
        var accepted = Arrays.stream(rule.getValue().split(",")).map(String::trim).toList();
        boolean ok = Stream.concat(profile.degrees().stream(), Stream.ofNullable(profile.bacSectionCode()))
                           .anyMatch(accepted::contains);
        return new RuleResult(ok, rule.getCriterion(), "Diplome/section accepte(s): " + accepted);
    }
}
