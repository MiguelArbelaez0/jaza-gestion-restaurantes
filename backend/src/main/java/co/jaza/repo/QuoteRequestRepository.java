package co.jaza.repo;
import co.jaza.domain.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;
public interface QuoteRequestRepository extends JpaRepository<QuoteRequest,UUID> {
 List<QuoteRequest> findAllByOrderByCreatedAtDesc();
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select r from QuoteRequest r where r.id=:id") Optional<QuoteRequest> lockById(@Param("id") UUID id);
}
