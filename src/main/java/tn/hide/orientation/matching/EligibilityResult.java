package tn.hide.orientation.matching;

import java.util.List;

public record EligibilityResult(boolean eligible, List<RuleResult> results) {
    public boolean isEligible() { return eligible; }
    public List<String> getReasons() { return results.stream().map(RuleResult::message).toList(); }
}
