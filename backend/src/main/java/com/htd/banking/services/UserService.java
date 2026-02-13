package com.htd.banking.services;

import com.htd.banking.model.User;
import com.htd.banking.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * This is a service for managing some user operations such as registration, and getting users.
 */
@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Registers a new user into the user repository.
     * @param username The username to register.
     * @param password The password to register.
     * @return the user that was saved to the repository
     * @throws IllegalArgumentException if username already exists in database
     */
    @Transactional
    public User registerUser(String username,
                             String password,
                             String role
                             ) {
        if (userRepository.findByUsername(username).isPresent())
        { throw new IllegalArgumentException("Username already exists"); }
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        return userRepository.save(user);

    }

    /**
     * Gets a user given a username.
     * @param username The username of the User.
     * @return an Optional of User based on username found in user repository
     */
    public Optional<User> getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Transactional(readOnly = true)
    public List<User> getAllRegularUsers() {
        return userRepository.findByRole("USER");
    }

    @Transactional(readOnly = true)
    public Page<User> getAllRegularUsers(Pageable pageable) {
        return userRepository.findByRole("USER", pageable);
    }

    @Transactional(readOnly = true)
    public Optional<User> getUserById(Long userId) {
        return userRepository.findById(userId);
    }

}
