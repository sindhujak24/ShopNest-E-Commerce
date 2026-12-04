package com.shopnest.service;

import com.shopnest.dto.CheckoutRequest;
import com.shopnest.dto.OrderItemResponse;
import com.shopnest.dto.OrderResponse;
import com.shopnest.entity.*;
import com.shopnest.exception.EmptyCartException;
import com.shopnest.exception.InsufficientStockException;
import com.shopnest.exception.ResourceNotFoundException;
import com.shopnest.repository.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Isolation;
import java.util.Comparator;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final AddressRepository addressRepository;
    private final EntityManager entityManager;
    private final UserRepository userRepository;

    // @Transactional: everything inside this method either ALL commits or ALL
    // rolls back. If, say, saving the order succeeds but decrementing stock
    // for the 3rd item fails, the whole checkout is undone - we never end up
    // with an order that exists but didn't actually reserve stock.
    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public OrderResponse checkout(String userEmail, CheckoutRequest request) {
        Cart cart = cartRepository.lockByUserEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));

        User user = cart.getUser();
        if (cart.getItems().isEmpty()) {
            throw new EmptyCartException("Cannot checkout with an empty cart");
        }

        Address address = addressRepository.findById(request.getAddressId()).filter(Address::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));
        if (!address.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("This address does not belong to you");
        }

        Order order = new Order();
        order.setUser(user);
        order.setAddress(address);
        order.setStatus(OrderStatus.PENDING);

        BigDecimal total = BigDecimal.ZERO;

        // All checkouts take product locks in the same order.
        var lines = cart.getItems().stream()
                .sorted(Comparator.comparing(line -> line.getProduct().getId())).toList();
        for (CartItem cartItem : lines) {
            Product product = cartItem.getProduct();
            entityManager.refresh(product, LockModeType.PESSIMISTIC_WRITE);
            if (!product.isActive()) {
                throw new ResourceNotFoundException("Product is unavailable");
            }
            if (cartItem.getQuantity() < 1) {
                throw new IllegalArgumentException("Quantity must be positive");
            }

            // Re-check stock at checkout time, not just at add-to-cart time -
            // stock could have changed since the item was added.
            if (cartItem.getQuantity() > product.getStockQuantity()) {
                throw new InsufficientStockException(
                        "Only " + product.getStockQuantity() + " units of '" + product.getName() + "' are in stock");
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setUnitPrice(product.getPrice()); // snapshot the price NOW
            order.getItems().add(orderItem);

            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));

            // Decrement stock
            product.setStockQuantity(product.getStockQuantity() - cartItem.getQuantity());
        }

        order.setTotalAmount(total);
        Order savedOrder = orderRepository.save(order);

        // Clear the cart now that it has become an order
        cart.getItems().clear();
        cartRepository.save(cart);

        return toResponse(savedOrder);
    }

    @Override
    public List<OrderResponse> getMyOrders(String userEmail) {
        User user = findUserOrThrow(userEmail);
        return orderRepository.findByUserIdOrderByPlacedAtDesc(user.getId())
                .stream().map(this::toResponse).toList();
    }

    @Override
    public OrderResponse getMyOrderById(String userEmail, Long orderId) {
        User user = findUserOrThrow(userEmail);
        Order order = findOrderOrThrow(orderId);
        if (!order.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("This order does not belong to you");
        }
        return toResponse(order);
    }

    @Override
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    public OrderResponse updateOrderStatus(Long orderId, String newStatus) {
        Order order = findOrderOrThrow(orderId);

        OrderStatus status;
        try {
            status = OrderStatus.valueOf(newStatus.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid status: " + newStatus
                    + ". Valid values: PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED");
        }

        order.setStatus(status);
        return toResponse(orderRepository.save(order));
    }

    private Order findOrderOrThrow(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
    }

    private User findUserOrThrow(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private OrderResponse toResponse(Order order) {
        List<OrderItemResponse> items = order.getItems().stream()
                .map(i -> new OrderItemResponse(
                        i.getProduct().getId(),
                        i.getProduct().getName(),
                        i.getQuantity(),
                        i.getUnitPrice(),
                        i.getUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity()))
                ))
                .toList();

        String shippingAddress = order.getAddress().getLine1() + ", "
                + order.getAddress().getCity() + " - " + order.getAddress().getPincode();

        return new OrderResponse(
                order.getId(), order.getStatus().name(), order.getTotalAmount(),
                order.getPlacedAt(), shippingAddress, items);
    }
}
