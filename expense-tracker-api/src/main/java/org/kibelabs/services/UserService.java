package org.kibelabs.services;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.logging.Logger;

import org.kibelabs.entities.User;
import org.kibelabs.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private static final Logger logger = Logger.getLogger(UserService.class.getName());

    @Autowired
    private UserRepository userRepository;

    public Optional<User> getUserById(int userId) {
        logger.info(() -> "Fetching user by ID: " + userId);
        return userRepository.findById(userId);
    }

    public Optional<User> getUserByEmail(String email) {
        logger.info(() -> "Fetching user by email: " + email);
        return userRepository.findByEmail(email);
    }

    public User createUser(String name, String email, String password) {
        logger.info(() -> "Creating user with email: " + email);
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(password);
        user.setCreatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }
}
