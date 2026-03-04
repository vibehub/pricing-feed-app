package com.vaibhav.pricing.repo;

import com.vaibhav.pricing.domain.PricingRecord;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class PricingSpecs {
  private PricingSpecs(){}

  public static Specification<PricingRecord> storeIdEq(String storeId) {
    return (root, q, cb) -> storeId == null || storeId.isBlank() ? null : cb.equal(root.get("storeId"), storeId.trim());
  }

  public static Specification<PricingRecord> skuEq(String sku) {
    return (root, q, cb) -> sku == null || sku.isBlank() ? null : cb.equal(root.get("sku"), sku.trim());
  }

  public static Specification<PricingRecord> productNameLike(String productName) {
    return (root, q, cb) -> productName == null || productName.isBlank() ? null :
      cb.like(cb.lower(root.get("productName")), "%" + productName.trim().toLowerCase() + "%");
  }

  public static Specification<PricingRecord> dateGte(LocalDate from) {
    return (root, q, cb) -> from == null ? null : cb.greaterThanOrEqualTo(root.get("priceDate"), from);
  }

  public static Specification<PricingRecord> dateLte(LocalDate to) {
    return (root, q, cb) -> to == null ? null : cb.lessThanOrEqualTo(root.get("priceDate"), to);
  }

  public static Specification<PricingRecord> priceGte(BigDecimal min) {
    return (root, q, cb) -> min == null ? null : cb.greaterThanOrEqualTo(root.get("price"), min);
  }

  public static Specification<PricingRecord> priceLte(BigDecimal max) {
    return (root, q, cb) -> max == null ? null : cb.lessThanOrEqualTo(root.get("price"), max);
  }
}
