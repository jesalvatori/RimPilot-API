package com.rimpilot.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name="shopify_catalog_products")
public class ShopifyCatalogProduct {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false, unique=true, length=255) private String handle;
    @Column(nullable=false, length=300) private String title;
    @Column(columnDefinition="text") private String description;
    @Column(name="product_type", length=200) private String productType;
    @Column(length=30) private String status;
    @Column(name="image_url",columnDefinition="text") private String imageUrl;
    @Column(name="product_url",nullable=false,columnDefinition="text") private String productUrl;
    @Column(name="listed_price",precision=12,scale=2) private BigDecimal listedPrice;
    @Column(name="price_currency",length=3) private String priceCurrency;
    @Column(name="price_note",length=100) private String priceNote;
    @Column(name="variants_json",columnDefinition="text") private String variantsJson;
    @Column(name="image_urls_json",columnDefinition="text") private String imageUrlsJson;
    @Column(name="imported_at") private LocalDateTime importedAt;

    public Long getId(){return id;}
    public String getHandle(){return handle;}
    public void setHandle(String handle){this.handle=handle;}
    public String getTitle(){return title;}
    public void setTitle(String title){this.title=title;}
    public String getDescription(){return description;}
    public void setDescription(String description){this.description=description;}
    public String getProductType(){return productType;}
    public void setProductType(String productType){this.productType=productType;}
    public String getStatus(){return status;}
    public void setStatus(String status){this.status=status;}
    public String getImageUrl(){return imageUrl;}
    public void setImageUrl(String imageUrl){this.imageUrl=imageUrl;}
    public String getProductUrl(){return productUrl;}
    public void setProductUrl(String productUrl){this.productUrl=productUrl;}
    public BigDecimal getListedPrice(){return listedPrice;}
    public void setListedPrice(BigDecimal listedPrice){this.listedPrice=listedPrice;}
    public String getPriceCurrency(){return priceCurrency;}
    public void setPriceCurrency(String priceCurrency){this.priceCurrency=priceCurrency;}
    public String getPriceNote(){return priceNote;}
    public void setPriceNote(String priceNote){this.priceNote=priceNote;}
    public String getVariantsJson(){return variantsJson;}
    public void setVariantsJson(String variantsJson){this.variantsJson=variantsJson;}
    public String getImageUrlsJson(){return imageUrlsJson;}
    public void setImageUrlsJson(String imageUrlsJson){this.imageUrlsJson=imageUrlsJson;}
    public LocalDateTime getImportedAt(){return importedAt;}
    public void setImportedAt(LocalDateTime importedAt){this.importedAt=importedAt;}
}