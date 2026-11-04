
package com.rimpilot.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import com.rimpilot.model.SupplierPrice;
import com.rimpilot.repository.SupplierPriceRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class PricingService {

    private final SupplierPriceRepository repository;

    public PricingService(SupplierPriceRepository repository) {
    this.repository = repository;
}

    public BigDecimal calcularCusto(
            int quantidade,
            BigDecimal precoUnitario,
            BigDecimal precoConjunto,
            int unidadesPorConjunto) {

        if (quantidade <= 0 || unidadesPorConjunto <= 0) {
            throw new IllegalArgumentException(
                "As quantidades devem ser maiores que zero."
            );
        }

        if (precoUnitario == null || precoConjunto == null ||
            precoUnitario.signum() < 0 ||
            precoConjunto.signum() < 0) {
            throw new IllegalArgumentException(
                "Os preços devem ser válidos."
            );
        }

        BigDecimal precoAplicado;

        if (quantidade >= unidadesPorConjunto) {
            precoAplicado = precoConjunto.divide(
                BigDecimal.valueOf(unidadesPorConjunto),
                6,
                RoundingMode.HALF_UP
            );
        } else {
            precoAplicado = precoUnitario;
        }

        return precoAplicado
                .multiply(BigDecimal.valueOf(quantidade))
                .setScale(2, RoundingMode.HALF_UP);
    }
    public BigDecimal calcularCustoDoBanco(
        Long productId,
        Long supplierId,
        int quantidade) {

    List<SupplierPrice> precos =
            repository.findByProductIdAndSupplierIdAndActiveTrue(
                    productId, supplierId);

    SupplierPrice precoUnitario = precos.stream()
            .filter(p -> "UNIT".equals(p.getPricingUnit())
                    && p.getUnitsInPrice() == 1)
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException(
                    "Preço unitário não cadastrado."));

    SupplierPrice precoConjunto = precos.stream()
            .filter(p -> "SET".equals(p.getPricingUnit()))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException(
                    "Preço de conjunto não cadastrado."));

    if (!precoUnitario.getCurrency()
            .equals(precoConjunto.getCurrency())) {
        throw new IllegalArgumentException(
                "Os preços precisam estar na mesma moeda.");
    }

    return calcularCusto(
            quantidade,
            precoUnitario.getCostAmount(),
            precoConjunto.getCostAmount(),
            precoConjunto.getUnitsInPrice());
}
}
