package tn.hide.orientation.catalog;

import jakarta.persistence.*;

@Entity
public class EligibilityRule {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Enumerated(EnumType.STRING) private Criterion criterion;
    @Enumerated(EnumType.STRING) private Operator operator;
    @Column(name = "rule_value") private String value;
    private boolean mandatory = true;

    protected EligibilityRule() {}
    public EligibilityRule(Criterion criterion, Operator operator, String value, boolean mandatory) {
        this.criterion = criterion; this.operator = operator; this.value = value; this.mandatory = mandatory;
    }
    public Criterion getCriterion() { return criterion; }
    public Operator getOperator() { return operator; }
    public String getValue() { return value; }
    public boolean isMandatory() { return mandatory; }
}
