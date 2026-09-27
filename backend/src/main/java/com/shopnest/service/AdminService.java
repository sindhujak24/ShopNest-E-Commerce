package com.shopnest.service;

import com.shopnest.dto.UserSummaryResponse;

import java.util.List;

public interface AdminService {
    List<UserSummaryResponse> getAllUsers();
}
