package com.htd.banking.dto;

import com.htd.banking.model.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * The type User response.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserResponse {
    private Long userId;
    private String username;
    private String role;

    /**
     * Instantiates a new User response.
     *
     * @param user the user
     */
    public UserResponse(User user) {
       this.userId = user.getUserId();
       this.username = user.getUsername();
       this.role = user.getRole();

    }
}
