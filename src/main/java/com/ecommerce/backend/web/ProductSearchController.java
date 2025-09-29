package com.ecommerce.backend.web;

import com.ecommerce.backend.model.Product;
import com.ecommerce.backend.service.ProductService;
import com.ecommerce.backend.web.dto.product.ProductRevisionDTO;
import com.ecommerce.backend.web.dto.product.ProductSearchRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/products")
public class ProductSearchController {
    private final ProductService productService;

    public ProductSearchController(ProductService productService){ this.productService = productService; }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(@PathVariable Long id) {
        Optional<Product> product = productService.findById(id);
        return product.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/history")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ProductRevisionDTO>> getProductHistory(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductHistory(id));
    }

    // Ejemplo del Get /api/products/search?q=cafe&category=Alimentos&minPrice=10000&maxprice=20000&page=0&size=10&sort=price,asc
    @GetMapping("/search")
    public Page<Product> search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String minPrice,
            @RequestParam(required = false) String maxPrice,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false, defaultValue = "name,asc") String sort
    ){
        // Parseo simple de BigDecimal
        var req = new ProductSearchRequest();
        req.setQ(q);
        req.setCategory(category);
        if (minPrice != null && !minPrice.isBlank()) req.setMinPrice(new BigDecimal(minPrice));
        if (maxPrice != null && !maxPrice.isBlank()) req.setMaxPrice(new BigDecimal(maxPrice));
        req.setActive(active);

        // Soportar múltiples campos separados por coma: "price,asc" o "price,asc;name,desc"
        Sort s = parseSort(sort);
        return productService.search(req, page, size, s);
    }

    private Sort parseSort(String sort){
        // Soporta "price,asc" o "price,desc;name,asc"
        String[] groups = sort.split(";");
        Sort result = Sort.unsorted();
        for (String g : groups) {
            String[] parts = g.split(",");
            String field = parts[0].trim();
            Sort.Direction dir = (parts.length > 1 && "desc".equalsIgnoreCase(parts[1])) ? Sort.Direction.DESC : Sort.Direction.ASC;
            result = result.and(Sort.by(dir, field));
        }
        return result;
    }
}
