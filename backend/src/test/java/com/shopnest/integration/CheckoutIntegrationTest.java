package com.shopnest.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.shopnest.dto.*;
import com.shopnest.entity.*;
import com.shopnest.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// A FULL integration test: real Spring context, real security filter chain,
// real HTTP request parsing - only the database is swapped for H2 (see
// application-test.properties). This is what proves register -> login ->
// browse -> cart -> checkout actually works end to end, not just each
// service method in isolation like the CategoryServiceImplTest unit test.
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CheckoutIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private CategoryRepository categoryRepository;
    @Autowired private ProductRepository productRepository;

    private Product testProduct;

    @BeforeEach
    void setUp() {

        Category category = categoryRepository.findByNameIgnoreCase("Test Category")
                .orElseGet(() -> categoryRepository.save(new Category(null, "Test Category", "desc")));

        testProduct = new Product();
        testProduct.setName("Test Product");
        testProduct.setDescription("A product for testing");
        testProduct.setPrice(new BigDecimal("100.00"));
        testProduct.setStockQuantity(5);
        testProduct.setCategory(category);
        testProduct.setActive(true);
        testProduct = productRepository.save(testProduct);
    }

    @Test
    void fullCheckoutFlow_registersLogsInAddsToCartAndPlacesOrder() throws Exception {
        // 1. Register
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setFullName("Test User");
        registerRequest.setEmail("testuser@example.com");
        registerRequest.setPassword("integration-passphrase");

        mockMvc.perform(post("/api/auth/register")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated());

        LoginRequest login = new LoginRequest();
        login.setEmail(registerRequest.getEmail());
        login.setPassword(registerRequest.getPassword());
        String loginJson = mockMvc.perform(post("/api/auth/login").contentType("application/json")
                        .content(objectMapper.writeValueAsString(login)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String token = objectMapper.readTree(loginJson).get("token").asText();

        // 2. Add product to cart
        CartItemRequest cartItemRequest = new CartItemRequest();
        cartItemRequest.setProductId(testProduct.getId());
        cartItemRequest.setQuantity(2);

        mockMvc.perform(post("/api/cart/items")
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(cartItemRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalAmount").value(200.0));

        // 3. Add an address
        AddressRequest addressRequest = new AddressRequest();
        addressRequest.setLine1("123 Test Street");
        addressRequest.setCity("Pune");
        addressRequest.setPincode("411001");

        String addressResponseJson = mockMvc.perform(post("/api/addresses")
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(addressRequest)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long addressId = objectMapper.readTree(addressResponseJson).get("id").asLong();

        // 4. Checkout
        CheckoutRequest checkoutRequest = new CheckoutRequest();
        checkoutRequest.setAddressId(addressId);

        mockMvc.perform(post("/api/orders/checkout")
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(checkoutRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.totalAmount").value(200.0))
                .andExpect(jsonPath("$.items[0].quantity").value(2));

        // 5. Stock should have been decremented from 5 to 3
        Product refreshed = productRepository.findById(testProduct.getId()).orElseThrow();
        org.assertj.core.api.Assertions.assertThat(refreshed.getStockQuantity()).isEqualTo(3);

        // 6. Cart should now be empty
        mockMvc.perform(get("/api/cart").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items").isEmpty());
    }

    @Test
    void checkout_rejectsWhenCartIsEmpty() throws Exception {
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setFullName("Empty Cart User");
        registerRequest.setEmail("emptycart@example.com");
        registerRequest.setPassword("integration-passphrase");

        String responseJson = mockMvc.perform(post("/api/auth/register")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String token = objectMapper.readTree(responseJson).get("token").asText();

        CheckoutRequest checkoutRequest = new CheckoutRequest();
        checkoutRequest.setAddressId(1L);

        mockMvc.perform(post("/api/orders/checkout")
                        .header("Authorization", "Bearer " + token)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(checkoutRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void protectedEndpoint_rejectsRequestWithoutToken() throws Exception {
        mockMvc.perform(get("/api/cart"))
                .andExpect(status().isUnauthorized());
    }
}
