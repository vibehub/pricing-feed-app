package com.vaibhav.pricing.service;

import com.vaibhav.pricing.domain.PricingRecord;
import com.vaibhav.pricing.repo.PricingRecordRepository;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class PricingIngestionService {

  private final PricingRecordRepository repo;

  public PricingIngestionService(PricingRecordRepository repo) {
    this.repo = repo;
  }

  public record UploadResult(int inserted, int updated, int rejected, List<String> errors) {}

  @Transactional
  public UploadResult ingestCsv(MultipartFile file, String sourceFileName) throws IOException {
    int inserted = 0, updated = 0, rejected = 0;
    List<String> errors = new ArrayList<>();

    try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8));
         CSVParser parser = CSVFormat.DEFAULT
           .builder()
           .setHeader()
           .setSkipHeaderRecord(true)
           .setTrim(true)
           .build()
           .parse(reader)) {

      for (CSVRecord r : parser) {
        try {
          String storeId = r.get("Store ID");
          String sku = r.get("SKU");
          String productName = r.get("Product Name");
          String priceStr = r.get("Price");
          String dateStr = r.get("Date");

          if (storeId == null || storeId.isBlank() || sku == null || sku.isBlank()
              || productName == null || productName.isBlank()
              || priceStr == null || priceStr.isBlank()
              || dateStr == null || dateStr.isBlank()) {
            rejected++;
            errors.add("Row " + r.getRecordNumber() + ": missing required fields");
            continue;
          }

          BigDecimal price = new BigDecimal(priceStr);
          LocalDate date = LocalDate.parse(dateStr);

          Optional<PricingRecord> existing = repo.findByStoreIdAndSkuAndPriceDate(storeId, sku, date);
          if (existing.isPresent()) {
            PricingRecord e = existing.get();
            e.setProductName(productName);
            e.setPrice(price);
            e.setSourceFile(sourceFileName);
            repo.save(e);
            updated++;
          } else {
            PricingRecord e = new PricingRecord();
            e.setStoreId(storeId);
            e.setSku(sku);
            e.setProductName(productName);
            e.setPrice(price);
            e.setPriceDate(date);
            e.setSourceFile(sourceFileName);
            repo.save(e);
            inserted++;
          }
        } catch (Exception ex) {
          rejected++;
          errors.add("Row " + r.getRecordNumber() + ": " + ex.getMessage());
        }
      }
    }

    return new UploadResult(inserted, updated, rejected, errors);
  }
}
