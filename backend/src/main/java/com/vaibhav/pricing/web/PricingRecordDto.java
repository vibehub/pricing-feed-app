package com.vaibhav.pricing.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record PricingRecordDto(
  UUID id,
  @NotBlank String storeId,
  @NotBlank String sku,
  @NotBlank String productName,
  @NotNull BigDecimal price,
  @NotNull LocalDate priceDate,
  Long rowVersion,
  String sourceFile
) {}
