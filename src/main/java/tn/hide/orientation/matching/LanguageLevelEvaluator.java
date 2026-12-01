package tn.hide.orientation.matching;

import tn.hide.orientation.catalog.EligibilityRule;
import tn.hide.orientation.profiles.ProfileSnapshot;
import java.util.List;

/** Rule value = "LANG:LEVEL", e.g. "EN:B2". */
public class LanguageLevelEvaluator implements RuleEvaluator {
    private static final List<String> ORDER = List.of("A1", "A2", "B1", "B2", "C1", "C2");
    @Override
    public RuleResult evaluate(ProfileSnapshot profile, EligibilityRule rule) {
        String[] p = rule.getValue().split(":");
        String have = profile.languages().get(p[0]);
        boolean ok = have != null && ORDER.indexOf(have) >= ORDER.indexOf(p[1]);
        return new RuleResult(ok, rule.getCriterion(), "Langue " + p[0] + " niveau " + p[1] + " requis");
    }
}
