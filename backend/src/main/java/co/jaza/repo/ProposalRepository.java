package co.jaza.repo;
import co.jaza.domain.Proposal;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface ProposalRepository extends JpaRepository<Proposal,UUID> {
 List<Proposal> findAllByRequest_IdOrderByVersionDesc(UUID requestId);
 Optional<Proposal> findFirstByRequest_IdOrderByVersionDesc(UUID requestId);
 Optional<Proposal> findByShareToken(UUID shareToken);
}
