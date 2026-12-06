package co.jaza.repo;
import co.jaza.api.ApiDtos.CreateRequest;
import co.jaza.api.ApiDtos.WhatsAppInquiry;
import co.jaza.domain.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;
public interface QuoteRequestRepository extends JpaRepository<QuoteRequest,UUID> {
 List<QuoteRequest> findAllByOrderByCreatedAtDesc();
 Optional<QuoteRequest> findBySubmissionKey(UUID key);

 @Modifying
 @Query(value = """
     INSERT INTO quote_requests (id, submission_key, full_name, company, business_type, city,
                                 locations, email, phone, need, meeting)
     VALUES (gen_random_uuid(), :key, :#{#form.fullName()}, :#{#form.company()}, :#{#form.businessType()},
             :#{#form.city()}, :#{#form.locations()}, :#{#form.email()}, :#{#form.phone()},
             :#{#form.need()}, :#{#form.meeting()})
     ON CONFLICT (submission_key) DO NOTHING
     """, nativeQuery = true)
 int insertSubmission(@Param("key") UUID key, @Param("form") CreateRequest form);
 @Modifying
 @Query(value = """
     INSERT INTO quote_requests (id, submission_key, source, full_name, company, phone, need)
     VALUES (gen_random_uuid(), :key, 'WHATSAPP', :#{#form.fullName()}, :#{#form.company()},
             :#{#form.phone()}, :#{#form.need()})
     ON CONFLICT (submission_key) DO NOTHING
     """, nativeQuery = true)
 int insertWhatsApp(@Param("key") UUID key, @Param("form") WhatsAppInquiry form);
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select r from QuoteRequest r where r.id=:id") Optional<QuoteRequest> lockById(@Param("id") UUID id);
}
