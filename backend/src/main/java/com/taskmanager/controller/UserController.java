package com.taskmanager.controller;

import com.taskmanager.dto.request.UpdatePasswordRequest;
import com.taskmanager.dto.request.UpdateProfileRequest;
import com.taskmanager.dto.response.ApiResponse;
import com.taskmanager.dto.response.UserResponse;
import com.taskmanager.entity.User;
import com.taskmanager.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:5173")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUser(@AuthenticationPrincipal User user) {
        UserResponse response = userService.getCurrentUser(user);
        return ResponseEntity.ok(ApiResponse.success(response, "Current user fetched"));
    }

    @PutMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> updateProfile(@AuthenticationPrincipal User user, @Valid @RequestBody UpdateProfileRequest req) {
        UserResponse response = userService.updateProfile(user, req);
        return ResponseEntity.ok(ApiResponse.success(response, "Profile updated"));
    }

    @PutMapping("/me/password")
    public ResponseEntity<ApiResponse<String>> updatePassword(@AuthenticationPrincipal User user, @Valid @RequestBody UpdatePasswordRequest req) {
        userService.updatePassword(user, req);
        return ResponseEntity.ok(ApiResponse.success("Password updated", "Password updated successfully"));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<UserResponse>>> searchUsers(@RequestParam("q") String query) {
        List<UserResponse> response = userService.searchUsers(query);
        return ResponseEntity.ok(ApiResponse.success(response, "Users found"));
    }
}
