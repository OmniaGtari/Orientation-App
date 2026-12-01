package tn.hide.orientation.matching;

import tn.hide.orientation.catalog.Opportunity;
import tn.hide.orientation.catalog.OpportunityProvider;
import tn.hide.orientation.profiles.ProfileProvider;
import tn.hide.orientation.profiles.ProfileSnapshot;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

/** Pattern 3 - Facade over checker, scorer, sorting (Contract #4). */
@Service
public class MatchingService {
    private final EligibilityChecker checker;
    private final FitScorer scorer;
    private final ProfileProvider profiles;
    private final OpportunityProvider catalog;

    public MatchingService(EligibilityChecker checker, FitScorer scorer, ProfileProvider profiles, OpportunityProvider catalog) {
        this.checker = checker; this.scorer = scorer; this.profiles = profiles; this.catalog = catalog;
    }

    /** UC5. Alt flow: incomplete profile -> caller shows profiles.missingFields(studentId). */
    public List<MatchResult> recommend(Long studentId) {
        List<String> missing = profiles.missingFields(studentId);
        if (!missing.isEmpty()) throw new IncompleteProfileException(missing);
        return recommend(profiles.snapshotOf(studentId), catalog.findPublished());
    }

    public List<MatchResult> recommend(ProfileSnapshot profile, List<Opportunity> opportunities) {
        List<MatchResult> results = new ArrayList<>();
        for (Opportunity opp : opportunities) {
            EligibilityResult eligibility = checker.check(profile, opp);
            if (eligibility.isEligible())
                results.add(new MatchResult(opp, scorer.score(profile, opp), eligibility.getReasons()));
        }
        results.sort(Comparator.comparingDouble(MatchResult::getFitScore).reversed());
        return results;
    }

    public static class IncompleteProfileException extends RuntimeException {
        private final List<String> missing;
        public IncompleteProfileException(List<String> missing) { super("Incomplete profile: " + missing); this.missing = missing; }
        public List<String> getMissing() { return missing; }
    }
}
