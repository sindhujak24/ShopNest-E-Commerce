package com.shopnest.service;

import com.shopnest.dto.CartItemRequest;
import com.shopnest.dto.CartItemResponse;
import com.shopnest.dto.CartResponse;
import com.shopnest.entity.Cart;
import com.shopnest.entity.CartItem;
import com.shopnest.entity.Product;
import com.shopnest.entity.User;
import com.shopnest.exception.InsufficientStockException;
import com.shopnest.exception.ResourceNotFoundException;
import com.shopnest.repository.CartItemRepository;
import com.shopnest.repository.CartRepository;
import com.shopnest.repository.ProductRepository;
import com.shopnest.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public CartResponse getMyCart(String userEmail) {
        return toResponse(findCartOrThrow(userEmail));
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public CartResponse addItem(String userEmail, CartItemRequest request) {
        Cart cart = lockCart(userEmail);
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + request.getProductId()));

        // If this product is already in the cart, increase quantity instead of
        // creating a second row - this is exactly why cart_items has a unique
        // constraint on (cart_id, product_id).
        CartItem item = cartItemRepository.findByCartIdAndProductId(cart.getId(), product.getId())
                .orElseGet(() -> {
                    CartItem newItem = new CartItem();
                    newItem.setCart(cart);
                    newItem.setProduct(product);
                    newItem.setQuantity(0);
                    return newItem;
                });

        long newQuantity = (long) item.getQuantity() + request.getQuantity();
        validateStock(product, newQuantity);
        item.setQuantity((int) newQuantity);
        cartItemRepository.save(item);

        return toResponse(cart);
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public CartResponse updateItemQuantity(String userEmail, Long productId, Integer quantity) {
        Cart cart = lockCart(userEmail);
        CartItem item = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not in cart"));

        validateStock(item.getProduct(), quantity);
        item.setQuantity(quantity);
        cartItemRepository.save(item);

        return toResponse(cart);
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public CartResponse removeItem(String userEmail, Long productId) {
        Cart cart = lockCart(userEmail);
        CartItem item = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not in cart"));
        cartItemRepository.delete(item);
        return toResponse(cart);
    }

    private Cart lockCart(String email) {
        return cartRepository.lockByUserEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));
    }

    private void validateStock(Product product, long requestedQuantity) {
        if (requestedQuantity < 1) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        if (!product.isActive()) {
            throw new ResourceNotFoundException("Product is unavailable");
        }
        if (requestedQuantity > product.getStockQuantity()) {
            throw new InsufficientStockException(
                    "Only " + product.getStockQuantity() + " units of '" + product.getName() + "' are in stock");
        }
    }

    private Cart findCartOrThrow(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return cartRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found for this user"));
    }

    private CartResponse toResponse(Cart cart) {
        List<CartItemResponse> itemResponses = cart.getItems().stream()
                .map(i -> new CartItemResponse(
                        i.getId(),
                        i.getProduct().getId(),
                        i.getProduct().getName(),
                        i.getProduct().getPrice(),
                        i.getQuantity(),
                        i.getProduct().getPrice().multiply(BigDecimal.valueOf(i.getQuantity()))
                ))
                .toList();

        BigDecimal total = itemResponses.stream()
                .map(CartItemResponse::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CartResponse(cart.getId(), itemResponses, total);
    }
}
