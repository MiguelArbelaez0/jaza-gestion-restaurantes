package co.jaza.repo;
import co.jaza.domain.Advisory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface AdvisoryRepository extends JpaRepository<Advisory,UUID> {
 Optional<Advisory> findByRequest_Id(UUID requestId);
 List<Advisory> findAllByOrderByAcceptedAtDesc();
}
