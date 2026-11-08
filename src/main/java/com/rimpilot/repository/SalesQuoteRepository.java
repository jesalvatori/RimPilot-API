package com.rimpilot.repository;
import com.rimpilot.model.SalesQuote;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
public interface SalesQuoteRepository extends JpaRepository<SalesQuote,Long> {
    List<SalesQuote> findAllByOrderByIdDesc();
    boolean existsByLeadId(Long leadId);
}
