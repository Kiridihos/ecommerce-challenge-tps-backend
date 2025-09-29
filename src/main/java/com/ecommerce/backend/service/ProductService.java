package com.ecommerce.backend.service;

import com.ecommerce.backend.model.Product;
import com.ecommerce.backend.repository.ProductRepository;
import com.ecommerce.backend.repository.spec.ProductSpecifications;
import com.ecommerce.backend.web.dto.product.ProductRevisionDTO;
import com.ecommerce.backend.web.dto.product.ProductSearchRequest;
import jakarta.persistence.EntityManager;
import org.hibernate.envers.AuditReader;
import org.hibernate.envers.AuditReaderFactory;
import org.hibernate.envers.query.AuditEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProductService {
    private final ProductRepository repo;
    private final EntityManager entityManager;

    public ProductService(ProductRepository repo, EntityManager entityManager) {
        this.repo = repo;
        this.entityManager = entityManager;
    }

    public Page<Product> search(ProductSearchRequest req, int page, int size, Sort sort) {
        Specification<Product> spec = Specification.unrestricted();

        if (req.getQ() != null && !req.getQ().isBlank()) {
            spec = spec.and(ProductSpecifications.nameOrSkuContains(req.getQ()));
        }
        if (req.getCategory() != null && !req.getCategory().isBlank()) {
            spec = spec.and(ProductSpecifications.categoryEquals(req.getCategory()));
        }
        if (req.getMinPrice() != null) {
            spec = spec.and(ProductSpecifications.priceGte(req.getMinPrice()));
        }
        if (req.getMaxPrice() != null) {
            spec = spec.and(ProductSpecifications.priceLte(req.getMaxPrice()));
        }
        if (req.getActive() != null) {
            spec = spec.and(ProductSpecifications.activeIs(req.getActive()));
        }

        Pageable pageable = PageRequest.of(page, size, sort);
        return repo.findAll(spec, pageable);
    }

    public Optional<Product> findById(Long id) {
        return repo.findById(id);
    }

    public List<ProductRevisionDTO> getProductHistory(Long id) {
        AuditReader auditReader = AuditReaderFactory.get(entityManager);
        List<Object[]> revisions = auditReader.createQuery()
                .forRevisionsOfEntity(Product.class, false, true)
                .add(AuditEntity.id().eq(id))
                .getResultList();

        return revisions.stream()
                .map(rev -> new ProductRevisionDTO((Product) rev[0], (org.hibernate.envers.DefaultRevisionEntity) rev[1], (org.hibernate.envers.RevisionType) rev[2]))
                .collect(Collectors.toList());
    }
}
