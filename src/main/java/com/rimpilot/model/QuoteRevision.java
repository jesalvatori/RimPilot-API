package com.rimpilot.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name="quote_revisions")
public class QuoteRevision {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false) private Long quoteId;
    @Column(nullable=false) private Integer versionNumber;
    @Column(nullable=false,length=250) private String wheelDescription;
    @Column(length=1000) private String wheelProductUrl;
    @Column(length=1000) private String wheelImageUrl;
    @Column(nullable=false,precision=12,scale=2) private BigDecimal amount;
    @Column(nullable=false,length=3) private String currency;
    @Column(length=2000) private String notes;
    @Column(insertable=false,updatable=false) private LocalDateTime savedAt;
    public Long getId(){return id;}
    public Long getQuoteId(){return quoteId;}
    public void setQuoteId(Long v){quoteId=v;}
    public Integer getVersionNumber(){return versionNumber;}
    public void setVersionNumber(Integer v){versionNumber=v;}
    public String getWheelProductUrl(){return wheelProductUrl;}
    public void setWheelProductUrl(String v){wheelProductUrl=v;}
    public String getWheelImageUrl(){return wheelImageUrl;}
    public void setWheelImageUrl(String v){wheelImageUrl=v;}
    public String getWheelDescription(){return wheelDescription;}
    public void setWheelDescription(String v){wheelDescription=v;}
    public BigDecimal getAmount(){return amount;}
    public void setAmount(BigDecimal v){amount=v;}
    public String getCurrency(){return currency;}
    public void setCurrency(String v){currency=v;}
    public String getNotes(){return notes;}
    public void setNotes(String v){notes=v;}
    public LocalDateTime getSavedAt(){return savedAt;}
}
