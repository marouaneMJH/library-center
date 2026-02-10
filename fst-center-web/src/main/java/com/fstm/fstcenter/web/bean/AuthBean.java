package com.fstm.fstcenter.web.bean;

import com.fstm.fstcenter.application.dto.command.LoginDTO;
import com.fstm.fstcenter.application.dto.view.UserSessionDTO;
import com.fstm.fstcenter.application.service.AuthenticationService;

import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;

/**
 * Session-scoped backing bean for authentication.
 * Manages user login/logout and session state.
 */
@Named
@SessionScoped
public class AuthBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Inject
    private AuthenticationService authService;

    private String username;
    private String password;
    private UserSessionDTO currentUser;

    /**
     * Attempt to log in the user.
     * 
     * @return Navigation outcome
     */
    public String login() {
        try {
            LoginDTO dto = new LoginDTO(username, password);
            currentUser = authService.login(dto);
            password = null; // Clear password immediately
            
            // Add message to flash scope so it persists through redirect
            FacesContext context = FacesContext.getCurrentInstance();
            context.getExternalContext().getFlash().setKeepMessages(true);
            addMessage(FacesMessage.SEVERITY_INFO, "Welcome", 
                    "Welcome back, " + currentUser.getDisplayName() + "!");
            
            return "/index.xhtml?faces-redirect=true";
        } catch (IllegalArgumentException e) {
            addMessage(FacesMessage.SEVERITY_ERROR, "Login Failed", e.getMessage());
            return null;
        }
    }

    /**
     * Log out the current user.
     * 
     * @return Navigation outcome to login page
     */
    public String logout() {
        String displayName = currentUser != null ? currentUser.getDisplayName() : "User";
        
        if (currentUser != null) {
            authService.logout(currentUser.getUsername());
            currentUser = null;
        }
        
        // Add message to flash scope so it persists through redirect
        FacesContext context = FacesContext.getCurrentInstance();
        context.getExternalContext().getFlash().setKeepMessages(true);
        addMessage(FacesMessage.SEVERITY_INFO, "Logged Out", 
                "Goodbye, " + displayName + "! You have been successfully logged out.");
        
        // Invalidate session
        context.getExternalContext().invalidateSession();
        
        return "/login.xhtml?faces-redirect=true";
    }

    /**
     * Check if user is logged in.
     */
    public boolean isLoggedIn() {
        return currentUser != null;
    }

    /**
     * Check if current user is admin.
     */
    public boolean isAdmin() {
        return currentUser != null && currentUser.isAdmin();
    }

    /**
     * Check if current user is librarian (or admin).
     */
    public boolean isLibrarian() {
        return currentUser != null && (currentUser.isLibrarian() || currentUser.isAdmin());
    }

    /**
     * Get current user display name.
     */
    public String getDisplayName() {
        return currentUser != null ? currentUser.getDisplayName() : "Guest";
    }

    // Getters and Setters

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public UserSessionDTO getCurrentUser() {
        return currentUser;
    }

    private void addMessage(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext.getCurrentInstance().addMessage(null, 
                new FacesMessage(severity, summary, detail));
    }
}
