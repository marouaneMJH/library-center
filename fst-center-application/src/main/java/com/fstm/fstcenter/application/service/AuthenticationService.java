package com.fstm.fstcenter.application.service;

import com.fstm.fstcenter.application.dto.command.LoginDTO;
import com.fstm.fstcenter.application.dto.view.UserSessionDTO;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Application service for authentication.
 * Handles librarian login/logout.
 * 
 * Note: This is a simplified implementation for demonstration.
 * In production, use proper security mechanisms (e.g., Jakarta Security).
 */
@ApplicationScoped
public class AuthenticationService {

    // Simple in-memory user store for demonstration
    // In production: use database + proper password hashing
    private static final Map<String, UserCredentials> USERS = Map.of(
            "admin", new UserCredentials("admin", "admin123", "Administrator", "ADMIN"),
            "librarian", new UserCredentials("librarian", "lib123", "Library Staff", "LIBRARIAN"),
            "staff", new UserCredentials("staff", "staff123", "Staff Member", "LIBRARIAN")
    );

    // Active sessions (in production: use proper session management)
    private final Map<String, UserSessionDTO> activeSessions = new ConcurrentHashMap<>();

    /**
     * Authenticate a user.
     * 
     * @param dto Login credentials
     * @return User session if authentication successful
     * @throws IllegalArgumentException if credentials are invalid
     */
    public UserSessionDTO login(@Valid @NotNull LoginDTO dto) {
        UserCredentials credentials = USERS.get(dto.getUsername().toLowerCase());
        
        if (credentials == null) {
            throw new IllegalArgumentException("Invalid username or password");
        }

        if (!credentials.password.equals(dto.getPassword())) {
            throw new IllegalArgumentException("Invalid username or password");
        }

        UserSessionDTO session = new UserSessionDTO(
                credentials.username,
                credentials.displayName,
                credentials.role
        );

        activeSessions.put(credentials.username, session);

        return session;
    }

    /**
     * Logout a user.
     * 
     * @param username The username to logout
     */
    public void logout(@NotNull String username) {
        activeSessions.remove(username.toLowerCase());
    }

    /**
     * Check if a user is logged in.
     * 
     * @param username The username to check
     * @return true if the user has an active session
     */
    public boolean isLoggedIn(@NotNull String username) {
        return activeSessions.containsKey(username.toLowerCase());
    }

    /**
     * Get active session for a user.
     * 
     * @param username The username
     * @return The user session if active
     */
    public Optional<UserSessionDTO> getSession(@NotNull String username) {
        return Optional.ofNullable(activeSessions.get(username.toLowerCase()));
    }

    /**
     * Validate that a user is authenticated.
     * 
     * @param username The username to validate
     * @throws SecurityException if user is not authenticated
     */
    public void requireAuthentication(@NotNull String username) {
        if (!isLoggedIn(username)) {
            throw new SecurityException("User is not authenticated");
        }
    }

    /**
     * Validate that a user has admin role.
     * 
     * @param username The username to validate
     * @throws SecurityException if user is not authenticated or not admin
     */
    public void requireAdmin(@NotNull String username) {
        UserSessionDTO session = getSession(username)
                .orElseThrow(() -> new SecurityException("User is not authenticated"));
        
        if (!session.isAdmin()) {
            throw new SecurityException("Admin access required");
        }
    }

    /**
     * Simple credentials holder.
     */
    private static class UserCredentials {
        final String username;
        final String password;
        final String displayName;
        final String role;

        UserCredentials(String username, String password, String displayName, String role) {
            this.username = username;
            this.password = password;
            this.displayName = displayName;
            this.role = role;
        }
    }
}
