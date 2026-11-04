package com.rimpilot.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "wheel_configurations")
public class WheelConfiguration {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "supplier_id", nullable = false)
    private Long supplierId;

    @Column(name = "diameter_inches", nullable = false)
    private Integer diameterInches;

    @Column(nullable = false, length = 100)
    private String construction;

    @Column(nullable = false, length = 100)
    private String finish;

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    protected WheelConfiguration() {}

    public Long getId() { return id; }
    public Long getProductId() { return productId; }
    public Long getSupplierId() { return supplierId; }
    public Integer getDiameterInches() { return diameterInches; }
    public String getConstruction() { return construction; }
    public String getFinish() { return finish; }
    public boolean isActive() { return active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
