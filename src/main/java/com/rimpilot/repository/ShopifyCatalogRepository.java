package com.rimpilot.repository;

import com.rimpilot.model.ShopifyCatalogProduct;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ShopifyCatalogRepository extends JpaRepository<ShopifyCatalogProduct, Long> {
    Optional<ShopifyCatalogProduct> findByHandle(String handle);
}
