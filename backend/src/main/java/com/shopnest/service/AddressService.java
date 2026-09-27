package com.shopnest.service;

import com.shopnest.dto.AddressRequest;
import com.shopnest.dto.AddressResponse;

import java.util.List;

public interface AddressService {
    AddressResponse addAddress(String userEmail, AddressRequest request);
    List<AddressResponse> getMyAddresses(String userEmail);
    AddressResponse updateAddress(String userEmail, Long addressId, AddressRequest request);
    void deleteAddress(String userEmail, Long addressId);
}
