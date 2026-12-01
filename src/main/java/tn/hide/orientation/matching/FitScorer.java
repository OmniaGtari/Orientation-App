package tn.hide.orientation.matching;

import tn.hide.orientation.catalog.Opportunity;
import tn.hide.orientation.profiles.ProfileSnapshot;
import org.springframework.stereotype.Component;

/** Fit score in [0,1] for opportunities that are already eligible. */
@Component
public class FitScorer {
    private final ScoringWeights w = ScoringWeights.defaults();

    public double score(ProfileSnapshot p, Opportunity o) {
        double field = o.getRules().stream().anyMatch(r -> r.getCriterion() == tn.hide.orientation.catalog.Criterion.FIELD)
            ? 1.0 : (p.fields().isEmpty() ? 0.0 : 0.5); // TODO(M6): real field matching
        double level = p.targetLevel() == o.getLevel() ? 1.0 : 0.0;
        double margin = 0.5; // TODO(M6): Score FG margin over latest cut-off for programs
        return w.fieldMatch() * field + w.levelMatch() * level + w.marginOverCutoff() * margin;
    }
}
