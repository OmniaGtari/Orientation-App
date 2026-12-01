package tn.hide.orientation.scoring;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BacSectionRepository extends JpaRepository<BacSection, Long> {
    Optional<BacSection> findByCode(String code);
}
