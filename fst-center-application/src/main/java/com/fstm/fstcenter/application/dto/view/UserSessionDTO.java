package com.fstm.fstcenter.application.dto.view;

import java.io.Serializable;

/**
 * View DTO for authenticated user session information.
 */
public class UserSessionDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String username;
    private final String displayName;
    private final String role;

    public UserSessionDTO(String username, String displayName, String role) {
        this.username = username;
        this.displayName = displayName;
        this.role = role;
    }

    public String getUsername() {
        return username;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getRole() {
        return role;
    }

    public boolean isLibrarian() {
        return "LIBRARIAN".equals(role);
    }

    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }

    @Override
    public String toString() {
        return String.format("UserSessionDTO[username=%s, role=%s]", username, role);
    }
}
