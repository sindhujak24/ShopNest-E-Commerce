package com.shopnest.controller;

import com.shopnest.dto.CheckoutRequest;
import com.shopnest.dto.OrderResponse;
import com.shopnest.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/checkout")
    public ResponseEntity<OrderResponse> checkout(
            Authentication authentication, @Valid @RequestBody CheckoutRequest request) {
        return new ResponseEntity<>(orderService.checkout(authentication.getName(), request), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> getMyOrders(Authentication authentication) {
        return ResponseEntity.ok(orderService.getMyOrders(authentication.getName()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getMyOrderById(Authentication authentication, @PathVariable Long id) {
        return ResponseEntity.ok(orderService.getMyOrderById(authentication.getName(), id));
    }
}
