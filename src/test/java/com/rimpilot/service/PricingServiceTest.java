
package com.rimpilot.service;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class PricingServiceTest {

    private final PricingService pricingService =
        new PricingService(null);
        
    private final BigDecimal precoUnitario =
            new BigDecimal("230.00");

    private final BigDecimal precoConjunto =
            new BigDecimal("800.00");

    @Test
    void deveCalcularUmaRodaAvulsa() {
        BigDecimal resultado = pricingService.calcularCusto(
                1, precoUnitario, precoConjunto, 4);

        assertEquals(0,
                new BigDecimal("230.00").compareTo(resultado));
    }

    @Test
    void deveCalcularTresRodasAvulsas() {
        BigDecimal resultado = pricingService.calcularCusto(
                3, precoUnitario, precoConjunto, 4);

        assertEquals(0,
                new BigDecimal("690.00").compareTo(resultado));
    }

    @Test
    void deveAplicarPrecoDeConjuntoParaQuatroRodas() {
        BigDecimal resultado = pricingService.calcularCusto(
                4, precoUnitario, precoConjunto, 4);

        assertEquals(0,
                new BigDecimal("800.00").compareTo(resultado));
    }

    @Test
    void deveAplicarPrecoDeConjuntoParaCincoRodas() {
        BigDecimal resultado = pricingService.calcularCusto(
                5, precoUnitario, precoConjunto, 4);

        assertEquals(0,
                new BigDecimal("1000.00").compareTo(resultado));
    }

    @Test
    void deveRejeitarQuantidadeInvalida() {
        assertThrows(IllegalArgumentException.class,
                () -> pricingService.calcularCusto(
                        0, precoUnitario, precoConjunto, 4));
    }
}
