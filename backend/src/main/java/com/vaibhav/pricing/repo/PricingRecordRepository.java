package com.vaibhav.pricing.repo;

import com.vaibhav.pricing.domain.PricingRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface PricingRecordRepository extends JpaRepository<PricingRecord, UUID>, JpaSpecificationExecutor<PricingRecord> {
  Optional<PricingRecord> findByStoreIdAndSkuAndPriceDate(String storeId, String sku, LocalDate priceDate);
}
