package co.jaza.repo;
import co.jaza.domain.InternalNote;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface InternalNoteRepository extends JpaRepository<InternalNote,UUID> { List<InternalNote> findAllByRequest_IdOrderByCreatedAtDesc(UUID requestId); }
