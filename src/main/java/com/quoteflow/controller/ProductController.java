
package com.quoteflow.controller;

import com.quoteflow.model.Product;
import com.quoteflow.repository.ProductRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductRepository repository;

    public ProductController(ProductRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Product> listarProdutos() {
        return repository.findAll();
    }

    @PostMapping
    public Product cadastrarProduto(@RequestBody Product product) {

        if (product.getName() == null ||
            product.getName().isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "O nome do produto é obrigatório"
            );
        }

        return repository.save(product);
    }
}
