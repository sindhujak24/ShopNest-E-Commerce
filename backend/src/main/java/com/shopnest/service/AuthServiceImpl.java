package com.shopnest.service;

import com.shopnest.dto.JwtResponse;
import com.shopnest.dto.LoginRequest;
import com.shopnest.dto.RegisterRequest;
import com.shopnest.entity.Cart;
import com.shopnest.entity.Role;
import com.shopnest.entity.User;
import com.shopnest.exception.DuplicateResourceException;
import com.shopnest.exception.InvalidCredentialsException;
import com.shopnest.repository.CartRepository;
import com.shopnest.repository.RoleRepository;
import com.shopnest.repository.UserRepository;
import com.shopnest.security.CustomUserDetails;
import com.shopnest.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final CartRepository cartRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @Override
    @Transactional
    public JwtResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("An account with this email already exists");
        }

        Role customerRole = roleRepository.findByName("ROLE_CUSTOMER")
                .orElseThrow(() -> new IllegalStateException(
                        "ROLE_CUSTOMER not found - has DataSeeder run?"));

        User user = new User();
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        // NEVER store the raw password - BCrypt hashes it one-way before saving.
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRoles(Set.of(customerRole));
        User savedUser = userRepository.save(user);

        // Every new user gets an empty cart immediately - keeps CartService
        // simple later (it can assume a cart always exists for a logged-in user).
        Cart cart = new Cart();
        cart.setUser(savedUser);
        cartRepository.save(cart);

        String token = jwtUtil.generateToken(savedUser.getEmail());
        return buildJwtResponse(token, savedUser);
    }

    @Override
    public JwtResponse login(LoginRequest request) {
        Authentication authentication;
        try {
            // Delegates to CustomUserDetailsService + PasswordEncoder under the hood -
            // throws BadCredentialsException if the email doesn't exist OR the password is wrong.
            // We never reveal which one, to avoid leaking whether an email is registered.
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        } catch (BadCredentialsException ex) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        String token = jwtUtil.generateToken(user.getEmail());
        return buildJwtResponse(token, user);
    }

    private JwtResponse buildJwtResponse(String token, User user) {
        List<String> roleNames = user.getRoles().stream().map(Role::getName).collect(Collectors.toList());
        return new JwtResponse(token, user.getId(), user.getEmail(), user.getFullName(), roleNames);
    }
}
