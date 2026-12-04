package com.shopnest.service;

import com.shopnest.dto.AddressRequest;
import com.shopnest.dto.AddressResponse;
import com.shopnest.entity.Address;
import com.shopnest.entity.User;
import com.shopnest.exception.ResourceNotFoundException;
import com.shopnest.repository.AddressRepository;
import com.shopnest.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    @Override
    public AddressResponse addAddress(String userEmail, AddressRequest request) {
        User user = findUserOrThrow(userEmail);

        Address address = new Address();
        address.setUser(user);
        address.setLine1(request.getLine1());
        address.setCity(request.getCity());
        address.setPincode(request.getPincode());

        return toResponse(addressRepository.save(address));
    }

    @Override
    public List<AddressResponse> getMyAddresses(String userEmail) {
        User user = findUserOrThrow(userEmail);
        return addressRepository.findByUserIdAndActiveTrue(user.getId())
                .stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public AddressResponse updateAddress(String userEmail, Long addressId, AddressRequest request) {
        Address address = findOwnedAddressOrThrow(userEmail, addressId);
        address.setLine1(request.getLine1());
        address.setCity(request.getCity());
        address.setPincode(request.getPincode());
        return toResponse(addressRepository.save(address));
    }

    @Override
    @Transactional
    public void deleteAddress(String userEmail, Long addressId) {
        Address address = findOwnedAddressOrThrow(userEmail, addressId);
        // Soft delete - see the note on Address.active. Past orders keep
        // pointing at this row even after the user "deletes" it.
        address.setActive(false);
        addressRepository.save(address);
    }

    // Ownership check: a logged-in user can only touch THEIR OWN addresses,
    // even though they're authenticated. This is authorization, not just
    // authentication - being logged in isn't enough, you must own the resource.
    private Address findOwnedAddressOrThrow(String userEmail, Long addressId) {
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found with id: " + addressId));
        if (!address.getUser().getEmail().equals(userEmail)) {
            throw new AccessDeniedException("You do not own this address");
        }
        return address;
    }

    private User findUserOrThrow(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private AddressResponse toResponse(Address a) {
        return new AddressResponse(a.getId(), a.getLine1(), a.getCity(), a.getPincode());
    }
}
