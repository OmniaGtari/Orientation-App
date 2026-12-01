package tn.hide.orientation.matching;

import tn.hide.orientation.catalog.Criterion;

public record RuleResult(boolean passed, Criterion criterion, String message) {
    public boolean isPassed() { return passed; }
}
