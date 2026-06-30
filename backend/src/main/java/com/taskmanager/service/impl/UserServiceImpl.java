package com.taskmanager.service.impl;

import com.taskmanager.dto.request.UpdatePasswordRequest;
import com.taskmanager.dto.request.UpdateProfileRequest;
import com.taskmanager.dto.response.UserResponse;
import com.taskmanager.entity.User;
import com.taskmanager.exception.DuplicateResourceException;
import com.taskmanager.exception.ResourceNotFoundException;
import com.taskmanager.exception.UnauthorizedException;
import com.taskmanager.repository.UserRepository;
import com.taskmanager.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public UserResponse getCurrentUser(User user) {
        return mapToResponse(user);
    }

    @Override
    public UserResponse updateProfile(User user, UpdateProfileRequest req) {
        if (req.getEmail() != null && !req.getEmail().equals(user.getEmail()) && userRepository.existsByEmail(req.getEmail())) {
            throw new DuplicateResourceException("Email already in use");
        }
        if (req.getUsername() != null && !req.getUsername().equals(user.getUsername()) && userRepository.existsByUsername(req.getUsername())) {
            throw new DuplicateResourceException("Username already in use");
        }

        if (req.getUsername() != null) user.setUsername(req.getUsername());
        if (req.getEmail() != null) user.setEmail(req.getEmail());
        if (req.getAvatarUrl() != null) user.setAvatarUrl(req.getAvatarUrl());

        user = userRepository.save(user);
        return mapToResponse(user);
    }

    @Override
    public void updatePassword(User user, UpdatePasswordRequest req) {
        if (!passwordEncoder.matches(req.getCurrentPassword(), user.getPassword())) {
            throw new UnauthorizedException("Incorrect current password");
        }
        user.setPassword(passwordEncoder.encode(req.getNewPassword()));
        userRepository.save(user);
    }

    @Override
    public List<UserResponse> searchUsers(String query) {
        return userRepository.findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCase(query, query)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        return mapToResponse(user);
    }

    private UserResponse mapToResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole())
                .avatarUrl(user.getAvatarUrl())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
