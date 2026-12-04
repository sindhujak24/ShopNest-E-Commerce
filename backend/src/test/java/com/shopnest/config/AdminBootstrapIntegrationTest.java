package com.shopnest.config;

import com.shopnest.dto.LoginRequest;
import com.shopnest.repository.UserRepository;
import com.shopnest.service.AuthService;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class AdminBootstrapIntegrationTest {
    private static final String PASSWORD = UUID.randomUUID().toString();
    private static final String EMAIL = "admin@shopnest.example";

    @DynamicPropertySource
    static void bootstrap(DynamicPropertyRegistry settings) {
        settings.add("app.bootstrap-admin-password", () -> PASSWORD);
    }

    @Autowired AuthService auth;
    @Autowired DataSeeder seeder;
    @Autowired UserRepository users;
    @Autowired MockMvc mvc;

    @Test
    void defaultAdminCanReadOrdersAndKeepsItsPasswordHashAcrossSeeding() throws Exception {
        String hash = users.findByEmail(EMAIL).orElseThrow().getPassword();
        assertThat(hash).isNotEqualTo(PASSWORD);
        seeder.run();
        assertThat(users.findByEmail(EMAIL).orElseThrow().getPassword()).isEqualTo(hash);

        LoginRequest login = new LoginRequest();
        login.setEmail(EMAIL);
        login.setPassword(PASSWORD);
        var session = auth.login(login);
        assertThat(session.getRoles()).contains("ROLE_ADMIN");
        mvc.perform(get("/api/admin/orders").header("Authorization", "Bearer " + session.getToken()))
                .andExpect(status().isOk());
    }
}
