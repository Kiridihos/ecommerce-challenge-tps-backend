package com.ecommerce.backend.repository.spec;

import com.ecommerce.backend.model.Product;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

public class ProductSpecifications {
    public static Specification<Product> nameOrSkuContains(String q) {
        if (q == null || q.isBlank()) return Specification.unrestricted();
        String like = "%" + q.toLowerCase() + "%";
        return (root, cq, cb) -> cb.or(
                cb.like(cb.lower(root.get("name")), like),
                cb.like(cb.lower(root.get("sku")), like),
                cb.like(cb.lower(root.get("description")), like)
        );
    }

    public static Specification<Product> categoryEquals(String category) {
        if (category == null || category.isBlank()) return Specification.unrestricted();
        return (root, cq, cb) -> cb.equal(cb.lower(root.get("category")), category.toLowerCase());
    }

    public static Specification<Product> priceGte(BigDecimal min) {
        if (min == null) return Specification.unrestricted();
        return (root, cq, cb) -> cb.greaterThanOrEqualTo(root.get("price"), min);
    }

    public static Specification<Product> priceLte(BigDecimal max) {
        if (max == null) return Specification.unrestricted();
        return (root, cq, cb) -> cb.lessThanOrEqualTo(root.get("price"), max);
    }

    public static Specification<Product> activeIs(Boolean active){
        if (active == null) return Specification.unrestricted();
        return (root, cq, cb) -> cb.equal(root.get("active"), active);
    }
}
