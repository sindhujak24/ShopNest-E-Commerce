package com.shopnest.controller;

import com.shopnest.dto.OrderResponse;
import com.shopnest.dto.OrderStatusUpdateRequest;
import com.shopnest.dto.UserSummaryResponse;
import com.shopnest.service.AdminService;
import com.shopnest.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Every endpoint here is restricted to ROLE_ADMIN by SecurityConfig's
// "/api/admin/**" -> hasRole("ADMIN") rule - nothing extra needed in this
// class itself. Product and Category admin CRUD live in their own
// controllers (ProductController, CategoryController) with the same rule
// applied per-HTTP-method, since REST convention keeps "products" under
// /api/products regardless of who's calling.
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final OrderService orderService;

    @GetMapping("/users")
    public ResponseEntity<List<UserSummaryResponse>> getAllUsers() {
        return ResponseEntity.ok(adminService.getAllUsers());
    }

    @GetMapping("/orders")
    public ResponseEntity<List<OrderResponse>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    @PutMapping("/orders/{id}/status")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @PathVariable Long id, @Valid @RequestBody OrderStatusUpdateRequest request) {
        return ResponseEntity.ok(orderService.updateOrderStatus(id, request.getStatus()));
    }
}
