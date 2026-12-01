package tn.hide.orientation.catalog;

import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CatalogService implements OpportunityProvider {
    private final OpportunityRepository repo;
    public CatalogService(OpportunityRepository repo) { this.repo = repo; }

    @Override public List<Opportunity> findPublished() {
        return repo.findByStatus(OpportunityStatus.PUBLISHED).stream().filter(Opportunity::isOpen).toList();
    }
    public List<Opportunity> search(String q) {
        return (q == null || q.isBlank()) ? repo.findAll() : repo.findByTitleContainingIgnoreCase(q);
    }
    public void validateRules(Opportunity o) {
        for (EligibilityRule r : o.getRules())
            if (r.getCriterion() == null || r.getOperator() == null || r.getValue() == null || r.getValue().isBlank())
                throw new IllegalArgumentException("Invalid rule data");
    }
    public Opportunity publish(Opportunity o) { // TODO(M5): admin role check in controller
        validateRules(o);
        o.publish();
        return repo.save(o);
    }
}
