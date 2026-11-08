package com.rimpilot.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name="quotes")
public class SalesQuote {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(name="lead_id",nullable=false)
    private Long leadId;
    @Column(nullable=false,length=35)
    private String status="DRAFT";
    @Column(name="version_number",nullable=false)
    private Integer versionNumber=1;
    @Column(nullable=false,length=250)
    private String wheelDescription;
    @Column(length=1000) private String wheelProductUrl;
    @Column(length=1000) private String wheelImageUrl;
    @Column(length=160)
    private String customerName;
    @Column(length=250)
    private String vehicleDescription;
    @Column(nullable=false,precision=12,scale=2)
    private BigDecimal amount;
    @Column(nullable=false,length=3)
    private String currency;
    @Column(length=2000)
    private String notes;
    private LocalDate validUntil;
    private LocalDateTime sentAt;
    @Column(insertable=false,updatable=false)
    private LocalDateTime createdAt;
    @Column(insertable=false)
    private LocalDateTime updatedAt;
    @PreUpdate public void updateTimestamp(){updatedAt=LocalDateTime.now();}
    public Long getId(){return id;}
    public Long getLeadId(){return leadId;}
    public void setLeadId(Long v){leadId=v;}
    public String getStatus(){return status;}
    public void setStatus(String v){status=v;}
    public Integer getVersionNumber(){return versionNumber;}
    public void setVersionNumber(Integer v){versionNumber=v;}
    public String getWheelProductUrl(){return wheelProductUrl;}
    public void setWheelProductUrl(String v){wheelProductUrl=v;}
    public String getWheelImageUrl(){return wheelImageUrl;}
    public void setWheelImageUrl(String v){wheelImageUrl=v;}
    public String getWheelDescription(){return wheelDescription;}
    public void setWheelDescription(String v){wheelDescription=v;}
    public String getCustomerName(){return customerName;}
    public void setCustomerName(String v){customerName=v;}
    public String getVehicleDescription(){return vehicleDescription;}
    public void setVehicleDescription(String v){vehicleDescription=v;}
    public BigDecimal getAmount(){return amount;}
    public void setAmount(BigDecimal v){amount=v;}
    public String getCurrency(){return currency;}
    public void setCurrency(String v){currency=v;}
    public String getNotes(){return notes;}
    public void setNotes(String v){notes=v;}
    public LocalDate getValidUntil(){return validUntil;}
    public void setValidUntil(LocalDate v){validUntil=v;}
    public LocalDateTime getSentAt(){return sentAt;}
    public void setSentAt(LocalDateTime v){sentAt=v;}
    public LocalDateTime getCreatedAt(){return createdAt;}
}
