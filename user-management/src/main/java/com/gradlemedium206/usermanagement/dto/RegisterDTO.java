package com.gradlemedium206.usermanagement.dto;

/**
 * Data Transfer Object for user registration requests.
 * This DTO captures all the necessary information required during the user registration process.
 */
public class RegisterDTO {
    
    // User registration fields
    private String username;
    private String email;
    private String password;
    private String confirmPassword;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    
    /**
     * Default constructor
     */
    public RegisterDTO() {
        // Default constructor required for serialization/deserialization
    }
    
    /**
     * Get the username for registration
     * 
     * @return the username
     */
    public String getUsername() {
        return username;
    }
    
    /**
     * Set the username for registration
     * 
     * @param username the username to set
     */
    public void setUsername(String username) {
        this.username = username;
    }
    
    /**
     * Get the email for registration
     * 
     * @return the email
     */
    public String getEmail() {
        return email;
    }
    
    /**
     * Set the email for registration
     * 
     * @param email the email to set
     */
    public void setEmail(String email) {
        this.email = email;
    }
    
    /**
     * Get the password for registration
     * 
     * @return the password
     */
    public String getPassword() {
        return password;
    }
    
    /**
     * Set the password for registration
     * 
     * @param password the password to set
     */
    public void setPassword(String password) {
        this.password = password;
    }
    
    /**
     * Get the password confirmation
     * 
     * @return the confirmation password
     */
    public String getConfirmPassword() {
        return confirmPassword;
    }
    
    /**
     * Set the password confirmation
     * 
     * @param confirmPassword the confirmation password to set
     */
    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
    
    /**
     * Get the first name of the user
     * 
     * @return the firstName
     */
    public String getFirstName() {
        return firstName;
    }
    
    /**
     * Set the first name of the user
     * 
     * @param firstName the firstName to set
     */
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }
    
    /**
     * Get the last name of the user
     * 
     * @return the lastName
     */
    public String getLastName() {
        return lastName;
    }
    
    /**
     * Set the last name of the user
     * 
     * @param lastName the lastName to set
     */
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }
    
    /**
     * Get the phone number of the user
     * 
     * @return the phoneNumber
     */
    public String getPhoneNumber() {
        return phoneNumber;
    }
    
    /**
     * Set the phone number of the user
     * 
     * @param phoneNumber the phoneNumber to set
     */
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
    
    /**
     * Get the full name of the user by combining first and last name
     * 
     * @return the full name (firstName + lastName)
     */
    public String getFullName() {
        StringBuilder fullName = new StringBuilder();
        
        if (firstName != null && !firstName.isEmpty()) {
            fullName.append(firstName);
        }
        
        if (lastName != null && !lastName.isEmpty()) {
            if (fullName.length() > 0) {
                fullName.append(" ");
            }
            fullName.append(lastName);
        }
        
        return fullName.toString();
    }
    
    /**
     * Check if password and confirm password match
     * 
     * @return true if passwords match, false otherwise
     */
    public boolean isPasswordMatching() {
        // Check both values for null to avoid NullPointerException
        if (password == null && confirmPassword == null) {
            return true;
        }
        
        if (password == null || confirmPassword == null) {
            return false;
        }
        
        return password.equals(confirmPassword);
    }
    
    /**
     * Override toString method to provide a string representation of the DTO
     * Note: Password fields are excluded for security reasons
     */
    @Override
    public String toString() {
        return "RegisterDTO{" +
               "username='" + username + '\'' +
               ", email='" + email + '\'' +
               ", firstName='" + firstName + '\'' +
               ", lastName='" + lastName + '\'' +
               ", phoneNumber='" + phoneNumber + '\'' +
               '}';
    }
    
    // TODO: Add validation annotations for fields (e.g., @NotNull, @Email, etc.)
    // FIXME: Consider adding password strength validation logic
}