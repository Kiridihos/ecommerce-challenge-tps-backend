package com.ecommerce.backend.repository.projection;

import java.math.BigDecimal;

public interface SalesSummaryProjection {
    BigDecimal getSubtotal();
    BigDecimal getDiscounts();
    BigDecimal getTotal();
}
