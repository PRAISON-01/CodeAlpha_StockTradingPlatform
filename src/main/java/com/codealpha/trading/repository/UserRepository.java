package com.codealpha.trading.repository;

import com.codealpha.trading.model.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository {

    void save(User user);

    void update(User user);

    Optional<User> findById(String userId);

    Optional<User> findByUsername(String username);

    List<User> findAll();

    boolean existsByUsername(String username);
}
