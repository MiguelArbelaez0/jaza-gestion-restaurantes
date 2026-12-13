package co.jaza.repo;
import co.jaza.domain.Advisory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.EntityGraph;
import java.math.BigDecimal;
public interface AdvisoryRepository extends JpaRepository<Advisory,UUID> {
 Optional<Advisory> findByRequest_Id(UUID requestId);
 interface CurrencyTotal {
  String getCurrency();
  BigDecimal getTotal();
  long getQuantity();
 }

 @Query("""
   select p.currency as currency, sum(p.price) as total, count(a) as quantity
   from Advisory a join a.proposal p group by p.currency
   """)
 List<CurrencyTotal> acceptedAmounts();

 @EntityGraph(attributePaths = {"request", "proposal"})
 List<Advisory> findAllByOrderByAcceptedAtDesc();
}
