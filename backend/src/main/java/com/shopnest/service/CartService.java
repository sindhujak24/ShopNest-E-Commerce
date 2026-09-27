package com.shopnest.service;

import com.shopnest.dto.CartItemRequest;
import com.shopnest.dto.CartResponse;

public interface CartService {
    CartResponse getMyCart(String userEmail);
    CartResponse addItem(String userEmail, CartItemRequest request);
    CartResponse updateItemQuantity(String userEmail, Long productId, Integer quantity);
    CartResponse removeItem(String userEmail, Long productId);
}
