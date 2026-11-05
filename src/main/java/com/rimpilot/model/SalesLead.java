package com.rimpilot.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "sales_leads")
public class SalesLead {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name="customer_message", nullable=false, columnDefinition="text")
    private String customerMessage;
    @Column(length=160)
    private String customerName;
    @Column(length=254)
    private String customerEmail;
    @Column(length=50)
    private String customerPhone;
    private String vehicleBrand;
    private String vehicleModel;
    private Integer vehicleYear;
    private Integer diameterInches;
    private String wheelConstruction;
    private String finish;
    private Integer quantity;
    private String wheelModel;
    private String stylePreference;
    @Column(nullable=false)
    private String intakeStatus;
    @Column(nullable=false)
    private String status;
    @Column(length=2000)
    private String internalNote;
    @Column(precision=12,scale=2)
    private BigDecimal draftPrice;
    @Column(length=3)
    private String draftCurrency;
    @Column(name="completed_at")
    private LocalDateTime completedAt;
    @Column(insertable=false,updatable=false)
    private LocalDateTime createdAt;
    @Column(insertable=false)
    private LocalDateTime updatedAt;

    public Long getId(){return id;}
    public String getCustomerMessage(){return customerMessage;}
    public void setCustomerMessage(String v){customerMessage=v;}
    public String getCustomerName(){return customerName;}
    public void setCustomerName(String v){customerName=v;}
    public String getCustomerEmail(){return customerEmail;}
    public void setCustomerEmail(String v){customerEmail=v;}
    public String getCustomerPhone(){return customerPhone;}
    public void setCustomerPhone(String v){customerPhone=v;}
    public String getVehicleBrand(){return vehicleBrand;}
    public void setVehicleBrand(String v){vehicleBrand=v;}
    public String getVehicleModel(){return vehicleModel;}
    public void setVehicleModel(String v){vehicleModel=v;}
    public Integer getVehicleYear(){return vehicleYear;}
    public void setVehicleYear(Integer v){vehicleYear=v;}
    public Integer getDiameterInches(){return diameterInches;}
    public void setDiameterInches(Integer v){diameterInches=v;}
    public String getWheelConstruction(){return wheelConstruction;}
    public void setWheelConstruction(String v){wheelConstruction=v;}
    public String getFinish(){return finish;}
    public void setFinish(String v){finish=v;}
    public Integer getQuantity(){return quantity;}
    public void setQuantity(Integer v){quantity=v;}
    public String getWheelModel(){return wheelModel;}
    public void setWheelModel(String v){wheelModel=v;}
    public String getStylePreference(){return stylePreference;}
    public void setStylePreference(String v){stylePreference=v;}
    public String getIntakeStatus(){return intakeStatus;}
    public void setIntakeStatus(String v){intakeStatus=v;}
    public String getStatus(){return status;}
    public void setStatus(String v){status=v;}
    public String getInternalNote(){return internalNote;}
    public void setInternalNote(String v){internalNote=v;}
    public BigDecimal getDraftPrice(){return draftPrice;}
    public void setDraftPrice(BigDecimal v){draftPrice=v;}
    public String getDraftCurrency(){return draftCurrency;}
    public void setDraftCurrency(String v){draftCurrency=v;}
    public LocalDateTime getCompletedAt(){return completedAt;}
    public void setCompletedAt(LocalDateTime value){completedAt=value;}
    public LocalDateTime getCreatedAt(){return createdAt;}
    public LocalDateTime getUpdatedAt(){return updatedAt;}
    @PreUpdate public void updateTimestamp(){updatedAt=LocalDateTime.now();}
}
