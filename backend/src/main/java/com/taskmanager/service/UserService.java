package com.taskmanager.service;

import com.taskmanager.dto.request.UpdatePasswordRequest;
import com.taskmanager.dto.request.UpdateProfileRequest;
import com.taskmanager.dto.response.UserResponse;
import com.taskmanager.entity.User;
import java.util.List;

public interface UserService {
    UserResponse getCurrentUser(User user);
    UserResponse updateProfile(User user, UpdateProfileRequest req);
    void updatePassword(User user, UpdatePasswordRequest req);
    List<UserResponse> searchUsers(String query);
    UserResponse getUserById(Long id);
}
