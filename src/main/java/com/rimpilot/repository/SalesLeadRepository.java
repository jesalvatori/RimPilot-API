package com.rimpilot.repository;

import com.rimpilot.model.SalesLead;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SalesLeadRepository extends JpaRepository<SalesLead,Long> {
    List<SalesLead> findAllByOrderByIdDesc();
}
