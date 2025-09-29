package com.ecommerce.backend.web.dto.order;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class CreateOrderRequest {
    @NotNull
    private Long customerId;
    private boolean randomRequested;
    @NotNull
    private List<Line> lines;

    public static class Line {
        @NotNull
        private Long productId;
        @Min(1)
        private int quantity;
        public Long getProductId() {return productId;}
        public void setProductId(Long productId) {this.productId = productId;}
        public int getQuantity() {return quantity;}
        public void setQuantity(int quantity) {this.quantity = quantity;}
    }
    public Long getCustomerId() {return customerId;}
    public void setCustomerId(Long customerId) {this.customerId = customerId;}
    public boolean isRandomRequested() {return randomRequested;}
    public void setRandomRequested(boolean randomRequested) {this.randomRequested = randomRequested;}
    public List<Line> getLines() {return lines;}
    public void setLines(List<Line> lines) {this.lines = lines;}

}
