
package com.rimpilot.controller;

import com.rimpilot.model.SupplierPrice;
import com.rimpilot.repository.SupplierPriceRepository;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/supplier-prices")
public class SupplierPriceController {

    private final SupplierPriceRepository repository;

    public SupplierPriceController(SupplierPriceRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<SupplierPrice> listarTodos() {
        return repository.findAll();
    }

    @GetMapping("/product/{productId}")
    public List<SupplierPrice> listarPorProduto(
            @PathVariable Long productId) {

        return repository.findByProductId(productId);
    }

    @GetMapping("/supplier/{supplierId}")
    public List<SupplierPrice> listarPorFornecedor(
            @PathVariable Long supplierId) {

        return repository.findBySupplierId(supplierId);
    }
}
