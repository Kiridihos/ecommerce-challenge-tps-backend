package com.ecommerce.backend.repository.projection;

// Proyección: top clientes por número de órdenes
public interface CustomerStatsProjection {
    Long getCustomerId();
    String getName();
    Long getOrders();
}
