package tn.hide.orientation.engagement;

import tn.hide.orientation.accounts.Student;
import tn.hide.orientation.accounts.UserRepository;
import tn.hide.orientation.catalog.OpportunityRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class WishlistService {
    private final WishlistRepository repo;
    private final UserRepository users;
    private final OpportunityRepository opportunities;
    public WishlistService(WishlistRepository repo, UserRepository users, OpportunityRepository opportunities) {
        this.repo = repo; this.users = users; this.opportunities = opportunities;
    }

    /** Sequence "Add to wish list": check not duplicate, save, return updated list. */
    public List<WishlistItem> add(Long studentId, Long opportunityId) {
        if (!repo.existsByStudentIdAndOpportunityId(studentId, opportunityId)) {
            int next = repo.findByStudentIdOrderByRankAsc(studentId).size() + 1;
            repo.save(new WishlistItem((Student) users.findById(studentId).orElseThrow(),
                                       opportunities.findById(opportunityId).orElseThrow(), next));
        }
        return repo.findByStudentIdOrderByRankAsc(studentId);
    }
}
