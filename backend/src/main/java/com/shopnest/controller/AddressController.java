package com.shopnest.controller;

import com.shopnest.dto.AddressRequest;
import com.shopnest.dto.AddressResponse;
import com.shopnest.service.AddressService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;

    // Authentication is injected by Spring Security - it holds whoever the
    // JwtAuthFilter resolved from the token. Authentication.getName() returns
    // the email (see CustomUserDetails.getUsername()). We never trust a user
    // ID from the request body/path for "my" endpoints - always derive it
    // from the verified token instead.
    @PostMapping
    public ResponseEntity<AddressResponse> addAddress(
            Authentication authentication, @Valid @RequestBody AddressRequest request) {
        AddressResponse response = addressService.addAddress(authentication.getName(), request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<AddressResponse>> getMyAddresses(Authentication authentication) {
        return ResponseEntity.ok(addressService.getMyAddresses(authentication.getName()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AddressResponse> updateAddress(
            Authentication authentication, @PathVariable Long id, @Valid @RequestBody AddressRequest request) {
        return ResponseEntity.ok(addressService.updateAddress(authentication.getName(), id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAddress(Authentication authentication, @PathVariable Long id) {
        addressService.deleteAddress(authentication.getName(), id);
        return ResponseEntity.noContent().build();
    }
}
