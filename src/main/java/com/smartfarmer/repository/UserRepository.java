package com.smartfarmer.repository;

import com.smartfarmer.model.User;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class UserRepository {
    private final ConcurrentHashMap<String, User> byUsername = new ConcurrentHashMap<>();

    public Optional<User> findByUsername(String username) {
        if (username == null) return Optional.empty();
        return Optional.ofNullable(byUsername.get(username.toLowerCase()));
    }

    public boolean existsByUsername(String username) {
        return findByUsername(username).isPresent();
    }

    public User save(User user) {
        if (user.getId() == null || user.getId().isBlank()) {
            user.setId(UUID.randomUUID().toString());
        }
        if (user.getUsername() == null || user.getUsername().isBlank()) {
            throw new IllegalArgumentException("username is required");
        }
        byUsername.put(user.getUsername().toLowerCase(), user);
        return user;
    }
}

