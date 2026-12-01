package tn.hide.orientation.matching;

import tn.hide.orientation.catalog.Opportunity;
import java.util.List;

public record MatchResult(Opportunity opportunity, double fitScore, List<String> reasons) {
    public double getFitScore() { return fitScore; }
}
