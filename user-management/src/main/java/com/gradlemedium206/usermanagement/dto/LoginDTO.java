package com.gradlemedium206.usermanagement.dto;

/**
 * Data Transfer Object for user login requests.
 * This class encapsulates user credentials for authentication purposes
 * and tracks whether the user wishes to maintain a persistent session.
 */
public class LoginDTO {

    /** Username for login authentication */
    private String username;
    
    /** Password for login authentication */
    private String password;
    
    /** Flag to determine if user session should be remembered */
    private boolean rememberMe;
    
    /**
     * Default constructor.
     * Creates an empty LoginDTO instance.
     */
    public LoginDTO() {
        // Default constructor with no parameters
        this.rememberMe = false; // Default value for rememberMe is false
    }
    
    /**
     * Constructor with username and password.
     * Creates a LoginDTO with the specified credentials.
     *
     * @param username The user's username
     * @param password The user's password
     */
    public LoginDTO(String username, String password) {
        this.username = username;
        this.password = password;
        this.rememberMe = false; // Default value for rememberMe is false
    }
    
    /**
     * Get the username.
     *
     * @return The username
     */
    public String getUsername() {
        return username;
    }
    
    /**
     * Set the username.
     *
     * @param username The username to set
     */
    public void setUsername(String username) {
        this.username = username;
    }
    
    /**
     * Get the password.
     *
     * @return The password
     */
    public String getPassword() {
        return password;
    }
    
    /**
     * Set the password.
     *
     * @param password The password to set
     */
    public void setPassword(String password) {
        this.password = password;
    }
    
    /**
     * Check if remember me is enabled.
     *
     * @return True if remember me is enabled, false otherwise
     */
    public boolean isRememberMe() {
        return rememberMe;
    }
    
    /**
     * Set the remember me flag.
     *
     * @param rememberMe True to enable remember me, false otherwise
     */
    public void setRememberMe(boolean rememberMe) {
        this.rememberMe = rememberMe;
    }
    
    /**
     * Returns a string representation of the LoginDTO.
     * Note that password is not included for security reasons.
     *
     * @return String representation of the LoginDTO
     */
    @Override
    public String toString() {
        return "LoginDTO{" +
               "username='" + username + '\'' +
               ", rememberMe=" + rememberMe +
               // Password intentionally excluded for security
               '}';
    }
    
    // TODO: Consider adding validation annotations for input validation
    
    // FIXME: Ensure this DTO is properly sanitized before processing
}