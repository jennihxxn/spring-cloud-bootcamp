package com.njone.orderservice.controller;

import com.njone.orderservice.model.Order;
import com.njone.orderservice.repository.OrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderRepository orderRepository;

    public OrderController(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    // 주문 생성
    @PostMapping
    public ResponseEntity<Order> createOrder(@RequestBody Order request) {
        Order order = new Order(UUID.randomUUID().toString(),
                request.getUserEmail(), request.getProductName(), request.getQuantity());
        orderRepository.save(order);
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    // 주문 목록
    @GetMapping
    public List<Order> list() {
        return orderRepository.findAll().stream().toList();
    }
}
