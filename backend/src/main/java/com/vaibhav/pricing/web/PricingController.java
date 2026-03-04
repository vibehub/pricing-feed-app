package com.vaibhav.pricing.web;

import com.vaibhav.pricing.domain.PricingRecord;
import com.vaibhav.pricing.repo.PricingRecordRepository;
import com.vaibhav.pricing.repo.PricingSpecs;
import com.vaibhav.pricing.service.PricingIngestionService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/prices")
public class PricingController {

  private final PricingRecordRepository repo;
  private final PricingIngestionService ingestionService;

  public PricingController(PricingRecordRepository repo, PricingIngestionService ingestionService) {
    this.repo = repo;
    this.ingestionService = ingestionService;
  }

  @PostMapping(value="/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public PricingIngestionService.UploadResult upload(@RequestPart("file") MultipartFile file) throws Exception {
    if (file == null || file.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "file is required");
    String sourceFileName = file.getOriginalFilename() == null ? "upload.csv" : file.getOriginalFilename();
    return ingestionService.ingestCsv(file, sourceFileName);
  }

  @GetMapping
  public Page<PricingRecordDto> search(
		  @RequestParam(name="storeId", required=false) String storeId,
		  @RequestParam(name="sku", required=false) String sku,
		  @RequestParam(name="productName", required=false) String productName,
		  @RequestParam(name="dateFrom", required=false) LocalDate dateFrom,
		  @RequestParam(name="dateTo", required=false) LocalDate dateTo,
		  @RequestParam(name="minPrice", required=false) BigDecimal minPrice,
		  @RequestParam(name="maxPrice", required=false) BigDecimal maxPrice,
		  Pageable pageable
  ) {
    Specification<PricingRecord> spec = Specification
        .where(PricingSpecs.storeIdEq(storeId))
        .and(PricingSpecs.skuEq(sku))
        .and(PricingSpecs.productNameLike(productName))
        .and(PricingSpecs.dateGte(dateFrom))
        .and(PricingSpecs.dateLte(dateTo))
        .and(PricingSpecs.priceGte(minPrice))
        .and(PricingSpecs.priceLte(maxPrice));

    return repo.findAll(spec, pageable).map(PricingMapper::toDto);
  }

  @GetMapping("/{id}")
  public PricingRecordDto get(@PathVariable("id") UUID id) {
    PricingRecord e = repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    return PricingMapper.toDto(e);
  }

  @PutMapping("/{id}")
  public PricingRecordDto update(@PathVariable("id") UUID id, @Valid @RequestBody PricingRecordDto dto) {
    PricingRecord e = repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

    if (dto.rowVersion() != null && dto.rowVersion() != e.getRowVersion()) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Record was modified by someone else. Refresh and retry.");
    }

    PricingMapper.apply(e, dto);
    PricingRecord saved = repo.save(e);
    return PricingMapper.toDto(saved);
  }
}
