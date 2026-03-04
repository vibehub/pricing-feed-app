package com.vaibhav.pricing.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(
  name = "pricing_record",
  uniqueConstraints = @UniqueConstraint(name = "uk_store_sku_date", columnNames = {"store_id","sku","price_date"})
)
public class PricingRecord {

  @Id
  @Column(name="id", nullable=false)
  private UUID id;

  @NotBlank
  @Column(name="store_id", nullable=false, length=64)
  private String storeId;

  @NotBlank
  @Column(name="sku", nullable=false, length=64)
  private String sku;

  @NotBlank
  @Column(name="product_name", nullable=false, length=255)
  private String productName;

  @NotNull
  @Column(name="price", nullable=false, precision=12, scale=2)
  private BigDecimal price;

  @NotNull
  @Column(name="price_date", nullable=false)
  private LocalDate priceDate;

  @Column(name="source_file", length=512)
  private String sourceFile;

  @Version
  @Column(name="row_version", nullable=false)
  private long rowVersion;

  @Column(name="created_at", nullable=false)
  private Instant createdAt;

  @Column(name="updated_at", nullable=false)
  private Instant updatedAt;

  @PrePersist
  public void prePersist() {
    if (id == null) id = UUID.randomUUID();
    Instant now = Instant.now();
    createdAt = now;
    updatedAt = now;
  }

  @PreUpdate
  public void preUpdate() {
    updatedAt = Instant.now();
  }

  public UUID getId() { return id; }
  public void setId(UUID id) { this.id = id; }
  public String getStoreId() { return storeId; }
  public void setStoreId(String storeId) { this.storeId = storeId; }
  public String getSku() { return sku; }
  public void setSku(String sku) { this.sku = sku; }
  public String getProductName() { return productName; }
  public void setProductName(String productName) { this.productName = productName; }
  public BigDecimal getPrice() { return price; }
  public void setPrice(BigDecimal price) { this.price = price; }
  public LocalDate getPriceDate() { return priceDate; }
  public void setPriceDate(LocalDate priceDate) { this.priceDate = priceDate; }
  public String getSourceFile() { return sourceFile; }
  public void setSourceFile(String sourceFile) { this.sourceFile = sourceFile; }
  public long getRowVersion() { return rowVersion; }
  public void setRowVersion(long rowVersion) { this.rowVersion = rowVersion; }
  public Instant getCreatedAt() { return createdAt; }
  public Instant getUpdatedAt() { return updatedAt; }
}
