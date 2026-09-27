package com.shopnest.service;

import com.shopnest.dto.UserSummaryResponse;
import com.shopnest.entity.Role;
import com.shopnest.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;

    @Override
    public List<UserSummaryResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(u -> new UserSummaryResponse(
                        u.getId(),
                        u.getFullName(),
                        u.getEmail(),
                        u.getRoles().stream().map(Role::getName).collect(Collectors.toList()),
                        u.getCreatedAt()))
                .toList();
    }
}
