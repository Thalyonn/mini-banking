package com.htd.banking.controller;

import com.htd.banking.dto.UserResponse;
import com.htd.banking.model.User;
import com.htd.banking.services.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * The type Admin user controller.
 */
@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    private final UserService userService;

    /**
     * Instantiates a new Admin user controller.
     *
     * @param userService the user service
     */
    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Gets all regular users.
     *
     * @return the all regular users
     */
//gets all regular users, aka users that have role USER only (list)
    @GetMapping("/regular")
    public ResponseEntity<List<UserResponse>> getAllRegularUsers() {
        List<User> users = userService.getAllRegularUsers();
        return ResponseEntity.ok(
                users.stream().map(UserResponse::new).toList()
        );
    }

    /**
     * Gets all regular users paged.
     *
     * @param pageable the pageable
     * @return the all regular users paged
     */
//get all regular users (paged)
    @GetMapping("/regular/paged")
    public ResponseEntity<Page<UserResponse>> getAllRegularUsersPaged(Pageable pageable) {
        Page<User> users = userService.getAllRegularUsers(pageable);
        Page<UserResponse> responsePage = users.map(UserResponse::new);
        return ResponseEntity.ok(responsePage);
    }

    /**
     * Gets user by id.
     *
     * @param userId the user id
     * @return the user by id
     */
//get user by ID
    @GetMapping("/{userId}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long userId) {
        return userService.getUserById(userId)
                .map(user -> ResponseEntity.ok(new UserResponse(user)))
                .orElse(ResponseEntity.notFound().build());
    }
}

