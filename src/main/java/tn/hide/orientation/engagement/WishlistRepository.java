package tn.hide.orientation.engagement;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WishlistRepository extends JpaRepository<WishlistItem, Long> {
    List<WishlistItem> findByStudentIdOrderByRankAsc(Long studentId);
    boolean existsByStudentIdAndOpportunityId(Long studentId, Long opportunityId);
}
