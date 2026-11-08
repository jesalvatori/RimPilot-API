package com.rimpilot.repository;
import com.rimpilot.model.QuoteRevision;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
public interface QuoteRevisionRepository extends JpaRepository<QuoteRevision,Long> {
    List<QuoteRevision> findAllByQuoteIdOrderByVersionNumberDesc(Long quoteId);
}
