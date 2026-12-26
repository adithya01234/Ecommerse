package com.auracart.controller;

import com.auracart.dto.OrderRequest;
import com.auracart.model.Order;
import com.auracart.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Order checkout(@Valid @RequestBody OrderRequest orderRequest) {
        return orderService.submitOrder(orderRequest);
    }

    @GetMapping
    public List<Order> history(@RequestParam(required = false) String email) {
        return orderService.findOrders(email);
    }

    @GetMapping("/{id}")
    public Order receipt(@PathVariable Long id) {
        return orderService.fetchOrder(id);
    }
}
