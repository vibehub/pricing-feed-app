package com.vaibhav.pricing.web;

import com.vaibhav.pricing.domain.PricingRecord;

public final class PricingMapper {
  private PricingMapper(){}

  public static PricingRecordDto toDto(PricingRecord e) {
    return new PricingRecordDto(
      e.getId(),
      e.getStoreId(),
      e.getSku(),
      e.getProductName(),
      e.getPrice(),
      e.getPriceDate(),
      e.getRowVersion(),
      e.getSourceFile()
    );
  }

  public static void apply(PricingRecord e, PricingRecordDto dto) {
    e.setStoreId(dto.storeId());
    e.setSku(dto.sku());
    e.setProductName(dto.productName());
    e.setPrice(dto.price());
    e.setPriceDate(dto.priceDate());
  }
}
