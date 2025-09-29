package com.ecommerce.backend.service;

import com.ecommerce.backend.config.DiscountProperties;
import com.ecommerce.backend.model.Customer;
import com.ecommerce.backend.model.Order;
import com.ecommerce.backend.model.OrderLine;
import com.ecommerce.backend.model.OrderStatus;
import com.ecommerce.backend.repository.*;
import com.ecommerce.backend.web.dto.order.CreateOrderRequest;
import com.ecommerce.backend.web.dto.order.OrderResponse;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {
    private final OrderRepository orderRepo;
    private final CustomerRepository customerRepo;
    private final ProductRepository productRepo;
    private final InventoryRepository inventoryRepo;
    private final OrderLineRepository orderLineRepo;
    private final DiscountProperties props;

    public OrderService(CustomerRepository customerRepo,
                        ProductRepository productRepo,
                        InventoryRepository inventoryRepo,
                        OrderRepository orderRepo,
                        OrderLineRepository orderLineRepo,
                        DiscountProperties props){
        this.customerRepo = customerRepo;
        this.productRepo = productRepo;
        this.inventoryRepo = inventoryRepo;
        this.orderRepo = orderRepo;
        this.orderLineRepo = orderLineRepo;
        this.props = props;
    }

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest req) {
        var customer = customerRepo.findById(req.getCustomerId())
                .orElseThrow(()-> new IllegalArgumentException("Cliente no existe"));

        // Construir Order + lines calculando precios y validando el stock
        Order order = new Order();
        order.setCustomer(customer);
        order.setRandomRequested(req.isRandomRequested());
        order.setStatus(OrderStatus.PENDING);
        order.setCreatedAt(Instant.now());

        BigDecimal subtotal = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        List<OrderLine> lines = new ArrayList<>();

        for (var l : req.getLines()){
            var product = productRepo.findById(l.getProductId())
                    .orElseThrow(()-> new IllegalArgumentException("Producto no existe" + l.getProductId()));

            var inventory = inventoryRepo.findByProduct(product)
                    .orElseThrow(()-> new IllegalArgumentException("Sin inventario para producto " + product.getId()));

            if (inventory.getStock() < l.getQuantity()){
                throw new IllegalStateException("Stock insuficinete para "+ product.getName());
            }

            // Precios
            BigDecimal unitPrice = product.getPrice().setScale(2, RoundingMode.HALF_UP);
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(l.getQuantity()))
                    .setScale(2, RoundingMode.HALF_UP);

            // Crear line
            OrderLine ol = new OrderLine();
            ol.setOrder(order);
            ol.setProduct(product);
            ol.setQuantity(l.getQuantity());
            ol.setUnitPrice(unitPrice);
            ol.setLineTotal(lineTotal);
            lines.add(ol);

            //Acumular
            subtotal = subtotal.add(lineTotal);

            //Descontar Stock "Se hace dentro de la transacción"
            inventory.setStock(inventory.getStock() - l.getQuantity());
            inventoryRepo.save(inventory);
        }
        order.setLines(lines);

        // Calcular descuentos segun las reglas
        var discountResult = calculateDiscounts(order, subtotal, customer);

        order.setDiscountsApplied(discountResult.discount());
        order.setTotal(subtotal.subtract(discountResult.discount()).setScale(2, RoundingMode.HALF_UP));

        // Persistir
        order = orderRepo.save(order);
        for (OrderLine ol : lines){ orderLineRepo.save(ol); }

        // Construir Respuesta
        return toResponse(order, subtotal, discountResult.appliedRules());
    }
    private record DiscountResult(BigDecimal discount, List<String> appliedRules) {}

    private DiscountResult calculateDiscounts(Order order, BigDecimal subtotal, Customer customer) {
        List<String> rules = new ArrayList<>();
        BigDecimal discount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        boolean inWindow = isWithinWindow(order.getCreatedAt());
        if (!inWindow){
            return new DiscountResult(discount, rules); // 0% fuera de la ventana
        }
        boolean isFrequent = isFrequentCustomer(customer);
        if (order.isRandomRequested()){
            // 50% + opcional +5%
            BigDecimal d50 = percent(subtotal, 50);
            discount = discount.add(d50);
            rules.add("RANDOM_50%");
            if (isFrequent){
                BigDecimal d5 = percent(subtotal, 5);
                discount = discount.add(d5);
                rules.add("FREQUENT_+5%");
            }
        } else {
            //10% + opcional + 5%
            BigDecimal d10 = percent(subtotal, 10);
            discount = discount.add(d10);
            rules.add("WINDOW_10%");
            if (isFrequent){
                BigDecimal d5 = percent(subtotal, 5);
                discount = discount.add(d5);
                rules.add("FREQUENT_+5%");
            }
        }
        return new DiscountResult(discount.setScale(2, RoundingMode.HALF_UP), rules);

    }

    private static BigDecimal percent(BigDecimal base, int pct) {
        return base.multiply(BigDecimal.valueOf(pct)).setScale(2, RoundingMode.HALF_UP);
    }

    private boolean isWithinWindow(Instant when) {
        var zone = ZoneId.systemDefault();
        var start = props.getWindow().getStart();
        var end = props.getWindow().getEnd();
        if (start == null || end == null) return false;

        Instant s = start.atZone(zone).toInstant();
        Instant e = end.atZone(zone).toInstant();
        return (when.equals(s) || when.isAfter(s)) && (when.equals(e) || when.isBefore(e));
    }

    private boolean isFrequentCustomer(Customer c) {
        int days = props.getFrequentCustomerWithinDays();
        int minOrders = props.getFrequentCustomerMinOrders();
        Instant to = Instant.now();
        Instant from = to.minus(Duration.ofDays(days));
        long count = orderRepo.countByCustomerAndCreatedAtBetween(c, from, to);
        return count >= minOrders;
    }

    // Mapeo a respuesta
    private OrderResponse toResponse(Order order, BigDecimal subtotal, List<String> rules) {
        OrderResponse out = new OrderResponse();
        out.setId(order.getId());
        out.setCreatedAt(order.getCreatedAt());
        out.setSubtotal(subtotal);
        out.setDiscountsApplied(order.getDiscountsApplied());
        out.setTotal(order.getTotal());
        out.setRandomRequested(order.isRandomRequested());
        out.setRulesApplied(rules);

        List<OrderResponse.Line> lines = new ArrayList<>();
        for (OrderLine ol : order.getLines()){
            OrderResponse.Line l = new OrderResponse.Line();
            l.setProductId(ol.getProduct().getId());
            l.setProductName(ol.getProduct().getName());
            l.setQuantity(ol.getQuantity());
            l.setUnitPrice(ol.getUnitPrice());
            l.setLineTotal(ol.getLineTotal());
            lines.add(l);
        }
        out.setLines(lines);
        return out;
    }

}
