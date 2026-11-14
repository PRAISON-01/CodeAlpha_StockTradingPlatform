package com.codealpha.trading.service.impl;

import com.codealpha.trading.dto.request.LoginRequest;
import com.codealpha.trading.dto.request.RegisterUserRequest;
import com.codealpha.trading.dto.response.UserResponse;
import com.codealpha.trading.exception.AuthenticationException;
import com.codealpha.trading.exception.UserAlreadyExistsException;
import com.codealpha.trading.exception.UserNotFoundException;
import com.codealpha.trading.model.User;
import com.codealpha.trading.repository.UserRepository;
import com.codealpha.trading.service.UserService;
import com.codealpha.trading.util.IdGenerator;
import com.codealpha.trading.util.PasswordUtil;

import java.math.BigDecimal;

public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserResponse register(RegisterUserRequest request) {
        if (request.getUsername() == null || request.getUsername().isBlank()) {
            throw new IllegalArgumentException("Username must not be blank");
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new IllegalArgumentException("Password must not be blank");
        }
        if (request.getInitialBalance() == null || request.getInitialBalance().isBlank()) {
            throw new IllegalArgumentException("Initial balance must not be blank");
        }

        BigDecimal initialBalance;
        try {
            initialBalance = new BigDecimal(request.getInitialBalance());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Initial balance must be a valid number");
        }

        if (initialBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative");
        }

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new UserAlreadyExistsException("Username already taken: " + request.getUsername());
        }

        String userId = IdGenerator.generateUserId();
        String passwordHash = PasswordUtil.hash(request.getPassword());
        User user = new User(userId, request.getUsername(), passwordHash, initialBalance);
        userRepository.save(user);

        return toResponse(user);
    }

    @Override
    public UserResponse login(LoginRequest request) {
        if (request.getUsername() == null || request.getUsername().isBlank()) {
            throw new IllegalArgumentException("Username must not be blank");
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new IllegalArgumentException("Password must not be blank");
        }

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new AuthenticationException("Invalid username or password"));

        if (!PasswordUtil.matches(request.getPassword(), user.getPasswordHash())) {
            throw new AuthenticationException("Invalid username or password");
        }

        return toResponse(user);
    }

    @Override
    public UserResponse getProfile(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + userId));
        return toResponse(user);
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(user.getUserId(), user.getUsername(), user.getBalance());
    }
}
