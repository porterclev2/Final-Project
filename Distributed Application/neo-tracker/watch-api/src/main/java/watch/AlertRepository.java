package watch;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AlertRepository extends JpaRepository<Alert, Long> {

    boolean existsByRuleIdAndObjectId(Long ruleId, String objectId);
}
