
package com.rimpilot.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "supplier_prices")
public class SupplierPrice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "supplier_id", nullable = false)
    private Long supplierId;

    @Column(name = "cost_amount", nullable = false)
    private BigDecimal costAmount;

    @Column(nullable = false, length = 3)
    private String currency;

    private boolean active = true;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public SupplierPrice() {
    }

    public Long getId() {
        return id;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Long getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(Long supplierId) {
        this.supplierId = supplierId;
    }

    public BigDecimal getCostAmount() {
        return costAmount;
    }

    public void setCostAmount(BigDecimal costAmount) {
        this.costAmount = costAmount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }
     @Column(name = "pricing_unit", nullable = false)
    private String pricingUnit = "UNIT";

     @Column(name = "units_in_price", nullable = false)
     private Integer unitsInPrice = 1;

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public String getPricingUnit() {
    return pricingUnit;
}

public void setPricingUnit(String pricingUnit) {
    this.pricingUnit = pricingUnit;
}

public Integer getUnitsInPrice() {
    return unitsInPrice;
}

public void setUnitsInPrice(Integer unitsInPrice) {
    this.unitsInPrice = unitsInPrice;
}
}
