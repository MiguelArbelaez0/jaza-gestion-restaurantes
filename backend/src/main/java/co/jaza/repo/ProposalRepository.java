package co.jaza.repo;
import co.jaza.domain.Proposal;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
import org.springframework.data.jpa.repository.Query;
public interface ProposalRepository extends JpaRepository<Proposal,UUID> {
 @Query("select count(distinct p.request.id) from Proposal p where p.sharedAt is not null")
 long countSharedRequests();
 List<Proposal> findAllByRequest_IdOrderByVersionDesc(UUID requestId);
 Optional<Proposal> findFirstByRequest_IdOrderByVersionDesc(UUID requestId);
 Optional<Proposal> findByShareToken(UUID shareToken);
}
