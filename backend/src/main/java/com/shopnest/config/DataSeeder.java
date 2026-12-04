package com.shopnest.config;

import com.shopnest.entity.*;
import com.shopnest.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.bootstrap-admin-email:}")
    private String adminEmail;

    @Value("${app.bootstrap-admin-password:}")
    private String adminPassword;

    @Value("${app.demo-catalog:false}")
    private boolean demoCatalog;

    @Override
    @Transactional
    public void run(String... args) {
        Role customerRole = roleRepository.findByName("ROLE_CUSTOMER")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_CUSTOMER")));
        Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_ADMIN")));

        if (!adminEmail.isBlank() && adminPassword.isBlank()) {
            throw new IllegalStateException("Set a bootstrap password when specifying an administrator email");
        }
        if (!adminPassword.isBlank()) {
            String email = adminEmail.isBlank() ? "admin@shopnest.example" : adminEmail.trim();
            var existing = userRepository.findByEmail(email);
            if (existing.isPresent() && existing.get().getRoles().stream().noneMatch(role -> role.getName().equals("ROLE_ADMIN"))) {
                throw new IllegalStateException("Bootstrap email belongs to a customer. Choose an unused administrator email.");
            }
            if (existing.isEmpty()) {
                createAdmin(email, adminRole, customerRole);
            }
        }

        if (demoCatalog && categoryRepository.count() == 0) {
            seedCatalog();
        }
    }

    private void createAdmin(String email, Role adminRole, Role customerRole) {
        if (adminPassword.length() < 15 || adminPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalStateException("Use a bootstrap password of at least 15 characters and at most 72 UTF-8 bytes");
        }
        User admin = new User();
        admin.setFullName("Admin");
        admin.setEmail(email);
        admin.setPassword(passwordEncoder.encode(adminPassword));
        admin.setRoles(Set.of(adminRole, customerRole));
        User savedAdmin = userRepository.save(admin);

        Cart adminCart = new Cart();
        adminCart.setUser(savedAdmin);
        cartRepository.save(adminCart);
    }

    private void seedCatalog() {
        Category electronics = categoryRepository.save(new Category(null, "Electronics", "Phones, laptops, accessories"));
        Category clothing = categoryRepository.save(new Category(null, "Clothing", "Apparel for all ages"));
        Category books = categoryRepository.save(new Category(null, "Books", "Fiction and non-fiction"));

        seedProduct("Wireless Mouse", "Ergonomic 2.4GHz wireless mouse", "699.00", 50, electronics);
        seedProduct("Bluetooth Headphones", "Over-ear, 20hr battery life", "1999.00", 30, electronics);
        seedProduct("USB-C Charging Cable", "1m braided cable", "299.00", 100, electronics);
        seedProduct("Cotton T-Shirt", "Plain crew neck, 100% cotton", "499.00", 80, clothing);
        seedProduct("Denim Jacket", "Classic blue denim", "1799.00", 25, clothing);
        seedProduct("Clean Code", "by Robert C. Martin", "899.00", 15, books);

        System.out.println(">>> Seeded 3 categories and 6 sample products");
    }

    private void seedProduct(String name, String description, String price, int stock, Category category) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(new BigDecimal(price));
        product.setStockQuantity(stock);
        product.setCategory(category);
        product.setActive(true);
        productRepository.save(product);
    }
}
