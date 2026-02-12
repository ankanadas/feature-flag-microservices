package com.demo.userservice.service;

import com.demo.userservice.dto.UserRequest;
import com.demo.userservice.exception.UserNotFoundException;
import com.demo.userservice.model.User;
import com.demo.userservice.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User createUser(UserRequest request) {
        User user = new User();
        user.setId(UUID.randomUUID().toString());
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setTier(request.getTier());
        user.setCreatedAt(LocalDateTime.now());
        
        return userRepository.save(user);
    }

    public User getUserById(String id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new UserNotFoundException(id));
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
}
