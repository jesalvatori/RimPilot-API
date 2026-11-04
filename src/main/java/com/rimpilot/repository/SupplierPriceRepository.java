
package com.rimpilot.repository;

import com.rimpilot.model.SupplierPrice;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SupplierPriceRepository
        extends JpaRepository<SupplierPrice, Long> {

    List<SupplierPrice> findByProductId(Long productId);

    List<SupplierPrice> findBySupplierId(Long supplierId);

    List<SupplierPrice> findByProductIdAndSupplierIdAndActiveTrue(
            Long productId,
            Long supplierId
    );
}
