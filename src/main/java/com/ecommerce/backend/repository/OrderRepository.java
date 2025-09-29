package com.ecommerce.backend.repository;

import com.ecommerce.backend.model.Customer;
import com.ecommerce.backend.model.Order;
import com.ecommerce.backend.repository.projection.CustomerStatsProjection;
import com.ecommerce.backend.repository.projection.ProductSalesProjection;
import com.ecommerce.backend.repository.projection.SalesSummaryProjection;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    long countByCustomerAndCreatedAtBetween(Customer customer, Instant from, Instant to);
    List<Order> findByCreatedAtBetween(Instant from, Instant to);


    @Query("""
        select ol.product.id as productId,
               ol.product.name as productName,
               sum(ol.quantity) as units
        from OrderLine ol
        where ol.order.createdAt between :from and :to
        group by ol.product.id, ol.product.name
        order by units desc
    """)
    List<ProductSalesProjection> topProducts(Instant from, Instant to, Pageable pageable);

    @Query("""
      select o.customer.id as customerId,
             o.customer.name as name,
             count(o.id) as orders
      from Order o
      where o.createdAt between :from and :to
      group by o.customer.id, o.customer.name
      order by orders desc
    """)
    List<CustomerStatsProjection> topCustomers(Instant from, Instant to, Pageable pageable);

    @Query("""
     select
        coalesce(sum(ol.lineTotal), 0) as subtotal,
        coalesce(sum(o.discountsApplied), 0) as discounts,
        coalesce(sum(o.total), 0) as total
     from Order o
     join o.lines ol
     where o.createdAt between :from and :to
    """)
    SalesSummaryProjection salesSummary(Instant from, Instant to);
}