
package com.quoteflow.controller;

import com.quoteflow.model.Supplier;
import com.quoteflow.repository.SupplierRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/suppliers")
public class SupplierController {

    private final SupplierRepository repository;

    public SupplierController(SupplierRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Supplier> listar() {
        return repository.findAll();
    }

    @PostMapping
    public ResponseEntity<?> cadastrar(@RequestBody Supplier supplier) {

        if (supplier.getName() == null ||
            supplier.getName().isBlank()) {

            return ResponseEntity.badRequest()
                    .body("O nome do fornecedor é obrigatório.");
        }

        Supplier salvo = repository.save(supplier);

        return ResponseEntity.ok(salvo);
    }
}
