package tn.hide.orientation.matching;

import tn.hide.orientation.catalog.EligibilityRule;
import tn.hide.orientation.catalog.Opportunity;
import tn.hide.orientation.profiles.ProfileSnapshot;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/** Strategy context. Pure logic: no database access. */
@Component
public class EligibilityChecker {
    private final EvaluatorFactory factory;
    public EligibilityChecker(EvaluatorFactory factory) { this.factory = factory; }

    public EligibilityResult check(ProfileSnapshot profile, Opportunity opp) {
        List<RuleResult> results = new ArrayList<>();
        boolean eligible = true;
        for (EligibilityRule rule : opp.getRules()) {
            RuleResult r = factory.create(rule.getCriterion()).evaluate(profile, rule);
            results.add(r);
            if (rule.isMandatory() && !r.isPassed()) eligible = false;
        }
        return new EligibilityResult(eligible, results);
    }
}
