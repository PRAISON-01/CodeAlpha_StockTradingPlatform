package com.codealpha.trading.repository.impl;

import com.codealpha.trading.exception.PersistenceException;
import com.codealpha.trading.model.User;
import com.codealpha.trading.repository.UserRepository;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FileUserRepository implements UserRepository {

    private static final String DELIMITER = ",";
    private final Path filePath;

    public FileUserRepository(Path filePath) {
        this.filePath = filePath;
        initFile();
    }

    private void initFile() {
        try {
            if (!Files.exists(filePath)) {
                Files.createDirectories(filePath.getParent());
                Files.createFile(filePath);
            }
        } catch (IOException e) {
            throw new PersistenceException("Failed to initialize users file: " + filePath, e);
        }
    }

    @Override
    public void save(User user) {
        String line = serialize(user);
        try {
            Files.writeString(filePath, line + System.lineSeparator(), StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new PersistenceException("Failed to save user: " + user.getUserId(), e);
        }
    }

    @Override
    public void update(User user) {
        List<User> all = findAll();
        List<String> lines = new ArrayList<>();
        boolean found = false;
        for (User u : all) {
            if (u.getUserId().equals(user.getUserId())) {
                lines.add(serialize(user));
                found = true;
            } else {
                lines.add(serialize(u));
            }
        }
        if (!found) {
            throw new PersistenceException("Cannot update user that does not exist: " + user.getUserId());
        }
        writeAll(lines);
    }

    @Override
    public Optional<User> findById(String userId) {
        return findAll().stream()
                .filter(u -> u.getUserId().equals(userId))
                .findFirst();
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return findAll().stream()
                .filter(u -> u.getUsername().equalsIgnoreCase(username))
                .findFirst();
    }

    @Override
    public List<User> findAll() {
        try {
            List<String> lines = Files.readAllLines(filePath);
            List<User> users = new ArrayList<>();
            for (String line : lines) {
                if (line.isBlank()) continue;
                users.add(deserialize(line));
            }
            return users;
        } catch (IOException e) {
            throw new PersistenceException("Failed to read users file", e);
        }
    }

    @Override
    public boolean existsByUsername(String username) {
        return findByUsername(username).isPresent();
    }

    private void writeAll(List<String> lines) {
        try {
            StringBuilder sb = new StringBuilder();
            for (String line : lines) {
                sb.append(line).append(System.lineSeparator());
            }
            Files.writeString(filePath, sb.toString(), StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            throw new PersistenceException("Failed to write users file", e);
        }
    }

    private String serialize(User user) {
        return String.join(DELIMITER,
                user.getUserId(),
                user.getUsername(),
                user.getPasswordHash(),
                user.getBalance().toPlainString());
    }

    private User deserialize(String line) {
        String[] parts = line.split(DELIMITER, -1);
        if (parts.length != 4) {
            throw new PersistenceException("Malformed user record: " + line);
        }
        return new User(
                parts[0].trim(),
                parts[1].trim(),
                parts[2].trim(),
                new BigDecimal(parts[3].trim()));
    }
}
