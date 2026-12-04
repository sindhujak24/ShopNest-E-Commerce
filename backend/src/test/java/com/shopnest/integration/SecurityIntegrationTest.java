package com.shopnest.integration;

import com.shopnest.dto.*;
import com.shopnest.entity.Category;
import com.shopnest.entity.Product;
import com.shopnest.exception.InsufficientStockException;
import com.shopnest.repository.CategoryRepository;
import com.shopnest.repository.ProductRepository;
import com.shopnest.security.JwtUtil;
import com.shopnest.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class SecurityIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired AuthService auth;
    @Autowired AddressService addresses;
    @Autowired CartService carts;
    @Autowired OrderService orders;
    @Autowired CategoryRepository categories;
    @Autowired ProductRepository products;
    @Autowired JwtUtil jwt;

    private record Buyer(String email, String bearer, CheckoutRequest shipping) {}

    private Buyer buyer() {
        RegisterRequest account = new RegisterRequest();
        account.setEmail(UUID.randomUUID() + "@example.test");
        account.setFullName("Test customer");
        account.setPassword("test-only-passphrase");
        String token = auth.register(account).getToken();
        AddressRequest address = new AddressRequest();
        address.setLine1("Test street");
        address.setCity("Pune");
        address.setPincode("411001");
        CheckoutRequest shipping = new CheckoutRequest();
        shipping.setAddressId(addresses.addAddress(account.getEmail(), address).getId());
        return new Buyer(account.getEmail(), "Bearer " + token, shipping);
    }

    private Product product() {
        Product product = new Product();
        product.setName("Test inventory");
        product.setPrice(new BigDecimal("9.50"));
        product.setStockQuantity(1);
        product.setActive(true);
        product.setCategory(categories.save(new Category(null, UUID.randomUUID().toString(), "")));
        return products.save(product);
    }

    private void add(Buyer buyer, Product product) {
        CartItemRequest item = new CartItemRequest();
        item.setProductId(product.getId());
        item.setQuantity(1);
        carts.addItem(buyer.email(), item);
    }

    @Test
    void adminReadsRequireAnAdministrator() throws Exception {
        mvc.perform(get("/api/admin/users")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/users").header("Authorization", buyer().bearer()))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/users").with(user("manager").roles("ADMIN")))
                .andExpect(status().isOk()).andExpect(jsonPath("$[*].password").doesNotExist());
    }

    @Test
    void anotherCustomersOrderAndAddressRemainPrivate() throws Exception {
        Buyer owner = buyer();
        Buyer other = buyer();
        add(owner, product());
        Long receipt = orders.checkout(owner.email(), owner.shipping()).getId();
        mvc.perform(get("/api/orders/{id}", receipt).header("Authorization", other.bearer()))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/api/addresses/{id}", owner.shipping().getAddressId())
                        .header("Authorization", other.bearer())).andExpect(status().isForbidden());
        assertThat(addresses.getMyAddresses(owner.email())).hasSize(1);
    }

    @Test
    void invalidCartEditsPreserveThePreviousQuantity() throws Exception {
        Buyer buyer = buyer();
        Product item = product();
        add(buyer, item);
        for (String quantity : List.of("0", "-1", "2")) {
            mvc.perform(put("/api/cart/items/{id}", item.getId()).param("quantity", quantity)
                            .header("Authorization", buyer.bearer())).andExpect(status().isBadRequest());
        }
        mvc.perform(get("/api/cart").header("Authorization", buyer.bearer()))
                .andExpect(jsonPath("$.items[0].quantity").value(1))
                .andExpect(jsonPath("$.totalAmount").value(9.5));
    }

    @Test
    void aWithdrawnProductCannotBePurchased() throws Exception {
        Buyer buyer = buyer();
        Product item = product();
        add(buyer, item);
        item.setActive(false);
        products.save(item);
        mvc.perform(get("/api/products/{id}", item.getId())).andExpect(status().isNotFound());
        mvc.perform(post("/api/orders/checkout").contentType("application/json")
                        .content("{\"addressId\":" + buyer.shipping().getAddressId() + "}")
                        .header("Authorization", buyer.bearer())).andExpect(status().isNotFound());
        assertThat(products.findById(item.getId()).orElseThrow().getStockQuantity()).isOne();
    }

    @Test
    void deletedShippingAddressCannotBeUsedForNewOrder() throws Exception {
        Buyer buyer = buyer();
        Product item = product();
        add(buyer, item);
        addresses.deleteAddress(buyer.email(), buyer.shipping().getAddressId());
        mvc.perform(post("/api/orders/checkout").contentType("application/json")
                        .content("{\"addressId\":" + buyer.shipping().getAddressId() + "}")
                        .header("Authorization", buyer.bearer())).andExpect(status().isNotFound());
        assertThat(products.findById(item.getId()).orElseThrow().getStockQuantity()).isOne();
    }

    @Test
    void unknownAccountTokenReturnsUnauthorized() throws Exception {
        mvc.perform(get("/api/cart").header("Authorization", "Bearer " + jwt.generateToken("missing@example.test")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void onlyTheConfiguredBrowserOriginGetsCorsPermission() throws Exception {
        mvc.perform(options("/api/cart").header("Origin", "http://localhost:3000")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk()).andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"));
        mvc.perform(options("/api/cart").header("Origin", "https://other.example")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden()).andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }

    @Test
    void authLimitReturnsRetryAfter() throws Exception {
        for (int i = 0; i < 21; i++) {
            var request = post("/api/auth/login").contentType("application/json").content("{}")
                    .with(req -> { req.setRemoteAddr("192.0.2.5"); return req; });
            var response = mvc.perform(request);
            if (i == 20) {
                response.andExpect(status().isTooManyRequests()).andExpect(header().exists("Retry-After"));
            } else {
                response.andExpect(status().isBadRequest());
            }
        }
    }

    @Test
    void concurrentCheckoutsShareOneUnitOfStock() throws Exception {
        Product item = product();
        var buyers = List.of(buyer(), buyer());
        for (Buyer buyer : buyers) add(buyer, item);
        CyclicBarrier ready = new CyclicBarrier(2);
        List<Callable<Boolean>> tasks = buyers.stream().<Callable<Boolean>>map(buyer -> () -> {
            ready.await(10, TimeUnit.SECONDS);
            try {
                orders.checkout(buyer.email(), buyer.shipping());
                return true;
            } catch (InsufficientStockException expected) {
                return false;
            }
        }).toList();
        try (var pool = Executors.newFixedThreadPool(2)) {
            var results = pool.invokeAll(tasks, 20, TimeUnit.SECONDS);
            assertThat(List.of(results.get(0).get(), results.get(1).get())).containsExactlyInAnyOrder(true, false);
        }
        assertThat(products.findById(item.getId()).orElseThrow().getStockQuantity()).isZero();
    }
}
