package com.rimpilot.repository;

import com.rimpilot.model.WheelConfiguration;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WheelConfigurationRepository extends JpaRepository<WheelConfiguration, Long> {
    @Query("""
        SELECT c FROM WheelConfiguration c
        WHERE c.active = true
          AND c.diameterInches = :diameter
          AND LOWER(TRIM(c.construction)) = :construction
          AND LOWER(TRIM(c.finish)) = :finish
        ORDER BY c.id ASC
        """)
    List<WheelConfiguration> findExactMatches(
        @Param("diameter") int diameter,
        @Param("construction") String construction,
        @Param("finish") String finish
    );
}
