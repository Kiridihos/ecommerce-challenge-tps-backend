package com.ecommerce.backend.repository.projection;

// Proyección: top produtos por unidades vendidas
public interface ProductSalesProjection {
    Long getProductId();
    String getProductName();
    Long getUnits();
}
