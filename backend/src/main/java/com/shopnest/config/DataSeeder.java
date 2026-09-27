package com.shopnest.config;

import com.shopnest.entity.*;
import com.shopnest.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Set;

// CommandLineRunner.run() executes once, automatically, right after the
// Spring context finishes starting up. Used here to seed data that MUST
// exist before the app is usable: the two roles (registration assigns
// ROLE_CUSTOMER and would crash without it), one ready-made admin account
// (since there's no "become admin" API - by design, admin accounts aren't
// self-service), and a few sample categories/products so Postman/React
// testing has something to look at immediately.
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        Role customerRole = roleRepository.findByName("ROLE_CUSTOMER")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_CUSTOMER")));
        Role adminRole = roleRepository.findByName("ROLE_ADMIN")
                .orElseGet(() -> roleRepository.save(new Role("ROLE_ADMIN")));

        if (!userRepository.existsByEmail("admin@shopnest.com")) {
            User admin = new User();
            admin.setFullName("Admin");
            admin.setEmail("admin@shopnest.com");
            admin.setPassword(passwordEncoder.encode("Admin@123"));
            admin.setRoles(Set.of(adminRole, customerRole));
            User savedAdmin = userRepository.save(admin);

            Cart adminCart = new Cart();
            adminCart.setUser(savedAdmin);
            cartRepository.save(adminCart);

            System.out.println(">>> Seeded admin login: admin@shopnest.com / Admin@123");
        }

        if (categoryRepository.count() == 0) {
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
