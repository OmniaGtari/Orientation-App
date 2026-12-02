package tn.hide.orientation.scoring;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ReferenceDataRepository extends JpaRepository<FormulaCoefficient, Long> {
    @Query("select c from FormulaCoefficient c where c.section = ?1 and c.year = ?2")
    List<FormulaCoefficient> getCoefficients(BacSection section, int year);

    /** Used by the seed loader so a row is never inserted twice. */
    boolean existsBySectionAndSubjectAndYear(BacSection section, Subject subject, int year);
}
