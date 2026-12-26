package com.auracart.service;

import com.auracart.dto.OrderItemRequest;
import com.auracart.dto.OrderRequest;
import com.auracart.model.Order;
import com.auracart.model.OrderItem;
import com.auracart.model.Product;
import com.auracart.repository.OrderRepository;
import com.auracart.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class OrderService {

    private final OrderRepository orderRepo;
    private final ProductRepository productRepo;

    public OrderService(OrderRepository orderRepo, ProductRepository productRepo) {
        this.orderRepo = orderRepo;
        this.productRepo = productRepo;
    }

    @Transactional
    public Order submitOrder(OrderRequest req) {
        Order order = new Order();
        order.setCustomerName(req.getCustomerName().trim());
        order.setCustomerEmail(req.getCustomerEmail().trim().toLowerCase());
        order.setShippingAddress(req.getShippingAddress().trim());
        order.setStatus("CONFIRMED");

        BigDecimal grandTotal = BigDecimal.ZERO;

        for (OrderItemRequest line : req.getItems()) {
            Product prod = productRepo.findById(line.getProductId())
                    .orElseThrow(() -> new NoSuchElementException(
                            "Item unavailable (product ID " + line.getProductId() + ")"));

            int qty = line.getQuantity();
            if (prod.getStock() < qty) {
                throw new IllegalArgumentException(
                        "Only " + prod.getStock() + " left in stock for " + prod.getName());
            }

            // Always calculate using the database price rather than trusting client input
            BigDecimal lineTotal = prod.getPrice().multiply(BigDecimal.valueOf(qty));
            grandTotal = grandTotal.add(lineTotal);

            prod.setStock(prod.getStock() - qty);
            productRepo.save(prod);

            order.addItem(new OrderItem(prod.getId(), prod.getName(), qty, prod.getPrice()));
        }

        order.setTotalAmount(grandTotal);
        return orderRepo.save(order);
    }

    public List<Order> findOrders(String email) {
        if (email != null && !email.isBlank()) {
            return orderRepo.findByCustomerEmailIgnoreCaseOrderByCreatedAtDesc(email.trim());
        }
        return orderRepo.findAllByOrderByCreatedAtDesc();
    }

    public Order fetchOrder(Long id) {
        return orderRepo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("No order found with ID " + id));
    }
}
