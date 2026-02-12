package com.demo.userservice.controller;

import com.demo.userservice.dto.UserRequest;
import com.demo.userservice.dto.UserResponse;
import com.demo.userservice.model.User;
import com.demo.userservice.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/users")
@Tag(name = "User Service", description = "User management API")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new user")
    public UserResponse createUser(@RequestBody UserRequest request) {
        User user = userService.createUser(request);
        return UserResponse.fromUser(user);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get user by ID")
    public UserResponse getUserById(@PathVariable String id) {
        User user = userService.getUserById(id);
        return UserResponse.fromUser(user);
    }

    @GetMapping
    @Operation(summary = "Get all users")
    public List<UserResponse> getAllUsers() {
        return userService.getAllUsers().stream()
            .map(UserResponse::fromUser)
            .collect(Collectors.toList());
    }
}
