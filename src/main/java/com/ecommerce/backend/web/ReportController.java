package com.ecommerce.backend.web;

import com.ecommerce.backend.model.Product;
import com.ecommerce.backend.repository.projection.CustomerStatsProjection;
import com.ecommerce.backend.repository.projection.ProductSalesProjection;
import com.ecommerce.backend.repository.projection.SalesSummaryProjection;
import com.ecommerce.backend.service.ReportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
@PreAuthorize("hasRole('ADMIN')")
public class ReportController {
    private final ReportService reports;

    public ReportController(ReportService reports){
        this.reports = reports;
    }

    @GetMapping("/top-products")
    public ResponseEntity<List<ProductSalesProjection>> topProducts(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
            @RequestParam(defaultValue = "5") int limit
    ){
        var range = ReportService.lastDaysOr(from, to, 30);
        return ResponseEntity.ok(reports.topProducts(range[0], range[1], limit));
    }

    @GetMapping("/top-customers")
    public ResponseEntity<List<CustomerStatsProjection>> topCustomers(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
            @RequestParam(defaultValue = "5") int limit
    ){
        var range = ReportService.lastDaysOr(from, to, 30);
        return ResponseEntity.ok(reports.topCustomers(range[0], range[1], limit));
    }

    @GetMapping("/summary")
    public ResponseEntity<SalesSummaryProjection> summary(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to
    ){
        var range = ReportService.lastDaysOr(from, to, 30);
        return ResponseEntity.ok(reports.salesSummary(range[0], range[1]));
    }

    @GetMapping("/active-products")
    public ResponseEntity<List<Product>> activeProducts(){
        return ResponseEntity.ok(reports.activeProducts());
    }

}
