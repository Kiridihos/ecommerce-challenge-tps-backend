package com.ecommerce.backend.service;

import com.ecommerce.backend.model.Product;
import com.ecommerce.backend.repository.OrderRepository;
import com.ecommerce.backend.repository.ProductRepository;
import com.ecommerce.backend.repository.projection.CustomerStatsProjection;
import com.ecommerce.backend.repository.projection.ProductSalesProjection;
import com.ecommerce.backend.repository.projection.SalesSummaryProjection;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
public class ReportService {
    private final OrderRepository orders;
    private final ProductRepository products;

    public ReportService(OrderRepository orders, ProductRepository products) {
        this.orders = orders;
        this.products = products;
    }

    public List<ProductSalesProjection> topProducts(Instant from, Instant to, int limit) {
        return orders.topProducts(from, to, PageRequest.of(0, limit));
    }

    public List<CustomerStatsProjection> topCustomers(Instant from, Instant to, int limit) {
        return orders.topCustomers(from, to, PageRequest.of(0, limit));
    }

    public SalesSummaryProjection salesSummary(Instant from, Instant to) {
        return orders.salesSummary(from, to);
    }

    public List<Product> activeProducts() {
        return products.findAllByActive(true);
    }

    // Utilidad si no pasan fechas
    public static Instant[] lastDaysOr(Instant from, Instant to, int days) {
        if (from != null && to != null) {
            return new Instant[]{from, to};
        };
        Instant end = Instant.now();
        Instant start = end.minus(Duration.ofDays(days));
        return new Instant[]{start, end};
    }
}
