
package com.rimpilot.controller;

import com.rimpilot.service.PricingService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/pricing")
public class PricingController {

    private final PricingService pricingService;

    public PricingController(PricingService pricingService) {
        this.pricingService = pricingService;
    }

    @GetMapping("/cost")
    public Map<String, Object> calcularCusto(
            @RequestParam Long productId,
            @RequestParam Long supplierId,
            @RequestParam int quantity) {

        BigDecimal custo = pricingService.calcularCustoDoBanco(
                productId,
                supplierId,
                quantity
        );

        return Map.of(
                "productId", productId,
                "supplierId", supplierId,
                "quantity", quantity,
                "totalCost", custo
        );
    }
}
