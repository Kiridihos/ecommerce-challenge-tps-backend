package com.ecommerce.backend.web.dto.order;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public class OrderResponse {
    private Long id;
    private Instant createdAt;
    private BigDecimal subtotal;
    private BigDecimal discountsApplied;
    private BigDecimal total;
    private boolean randomRequested;
    private List<Line> lines;
    private List<String> rulesApplied;

    public static class Line {
        private Long productId;
        private String productName;
        private int quantity;
        private BigDecimal unitPrice;
        private BigDecimal lineTotal;
        //Getters and Setters
        public Long getProductId() {return productId;}
        public void setProductId(Long productId) {this.productId = productId;}
        public String getProductName() {return productName;}
        public void setProductName(String productName) {this.productName = productName;}
        public int getQuantity() {return quantity;}
        public void setQuantity(int quantity) {this.quantity = quantity;}
        public BigDecimal getUnitPrice() {return unitPrice;}
        public void setUnitPrice(BigDecimal unitPrice) {this.unitPrice = unitPrice;}
        public BigDecimal getLineTotal() {return lineTotal;}
        public void setLineTotal(BigDecimal lineTotal) {this.lineTotal = lineTotal;}

    }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
    public BigDecimal getDiscountsApplied() { return discountsApplied; }
    public void setDiscountsApplied(BigDecimal discountsApplied) { this.discountsApplied = discountsApplied; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
    public boolean isRandomRequested() { return randomRequested; }
    public void setRandomRequested(boolean randomRequested) { this.randomRequested = randomRequested; }
    public List<Line> getLines() { return lines; }
    public void setLines(List<Line> lines) { this.lines = lines; }
    public List<String> getRulesApplied() { return rulesApplied; }
    public void setRulesApplied(List<String> rulesApplied) { this.rulesApplied = rulesApplied; }
}
