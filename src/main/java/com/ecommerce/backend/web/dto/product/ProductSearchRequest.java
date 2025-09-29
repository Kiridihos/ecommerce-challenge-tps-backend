package com.ecommerce.backend.web.dto.product;

import org.springframework.format.annotation.NumberFormat;

import java.math.BigDecimal;

public class ProductSearchRequest {
    private String q;
    private String category;
    @NumberFormat private BigDecimal minPrice;
    @NumberFormat private BigDecimal maxPrice;
    private Boolean active;

    public String getQ() {
        return q;
    }

    public void setQ(String q) {
        this.q = q;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public BigDecimal getMinPrice() {
        return minPrice;
    }

    public void setMinPrice(BigDecimal minPrice) {
        this.minPrice = minPrice;
    }

    public BigDecimal getMaxPrice() {
        return maxPrice;
    }

    public void setMaxPrice(BigDecimal maxPrice) {
        this.maxPrice = maxPrice;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
