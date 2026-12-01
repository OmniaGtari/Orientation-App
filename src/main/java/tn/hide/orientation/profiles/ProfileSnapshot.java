package tn.hide.orientation.profiles;

import tn.hide.orientation.catalog.Level;
import java.math.BigDecimal;
import java.util.Map;
import java.util.Set;

/** Immutable value object given to the matching engine (Contract #2). The engine never touches the DB. */
public record ProfileSnapshot(BigDecimal average, BigDecimal scoreFG, Set<String> degrees, String bacSectionCode,
                              Set<String> fields, Integer age, Map<String, String> languages, Level targetLevel) {
    public BigDecimal getAverage() { return average; }
    public BigDecimal getScoreFG() { return scoreFG; }
    public Integer getAge() { return age; }
}
