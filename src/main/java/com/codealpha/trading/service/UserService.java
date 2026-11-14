package com.codealpha.trading.service;

import com.codealpha.trading.dto.request.LoginRequest;
import com.codealpha.trading.dto.request.RegisterUserRequest;
import com.codealpha.trading.dto.response.UserResponse;

public interface UserService {

    UserResponse register(RegisterUserRequest request);

    UserResponse login(LoginRequest request);

    UserResponse getProfile(String userId);
}
