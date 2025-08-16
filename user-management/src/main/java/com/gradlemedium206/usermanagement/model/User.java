package com.gradlemedium206.usermanagement.model;

import com.gradlemedium206.common.entity.BaseEntity;

import javax.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Core user entity representing a user in the system with all personal information
 * and authentication details. This entity is used for authentication, authorization,
 * and profile management functionalities throughout the application.
 *
 * @see com.gradlemedium206.usermanagement.model.UserRole
 */
@Entity
@Table(name = "users")
public class User extends BaseEntity {

    @Column(name = "username", nullable = false, unique = true, length = 50)
    private String username;

    @Column(name = "email", nullable = false, unique = true, length = 100)
    private String email;

    @Column(name = "password", nullable = false, length = 255)
    private String password;

    @Column(name = "first_name", length = 50)
    private String firstName;

    @Column(name = "last_name", length = 50)
    private String lastName;

    @Column(name = "phone_number", length = 20)
    private String phoneNumber;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Column(name = "enabled", nullable = false)
    private boolean enabled;

    @Column(name = "account_non_expired", nullable = false)
    private boolean accountNonExpired;

    @Column(name = "credentials_non_expired", nullable = false)
    private boolean credentialsNonExpired;

    @Column(name = "account_non_locked", nullable = false)
    private boolean accountNonLocked;

    @Column(name = "last_login_date")
    private LocalDateTime lastLoginDate;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<UserRole> userRoles = new HashSet<>();

    /**
     * Default constructor initializing account state flags to secure defaults.
     * New accounts are disabled by default until explicitly enabled.
     */
    public User() {
        this.enabled = false;
        this.accountNonExpired = true;
        this.credentialsNonExpired = true;
        this.accountNonLocked = true;
    }

    /**
     * Constructor with basic user information.
     * Sets default values for account state flags.
     *
     * @param username the unique username for authentication
     * @param email the user's email address
     * @param password the encrypted password
     */
    public User(String username, String email, String password) {
        this();
        this.username = username;
        this.email = email;
        this.password = password;
    }

    /**
     * Gets the username used for authentication.
     *
     * @return the username
     */
    public String getUsername() {
        return username;
    }

    /**
     * Sets the username used for authentication.
     *
     * @param username the username to set
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * Gets the user's email address.
     *
     * @return the email address
     */
    public String getEmail() {
        return email;
    }

    /**
     * Sets the user's email address.
     *
     * @param email the email address to set
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Gets the encrypted password.
     *
     * @return the encrypted password
     */
    public String getPassword() {
        return password;
    }

    /**
     * Sets the encrypted password.
     *
     * @param password the encrypted password to set
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Gets the user's first name.
     *
     * @return the first name
     */
    public String getFirstName() {
        return firstName;
    }

    /**
     * Sets the user's first name.
     *
     * @param firstName the first name to set
     */
    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    /**
     * Gets the user's last name.
     *
     * @return the last name
     */
    public String getLastName() {
        return lastName;
    }

    /**
     * Sets the user's last name.
     *
     * @param lastName the last name to set
     */
    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    /**
     * Gets the user's full name by combining first and last name.
     *
     * @return the full name, or username if names are not available
     */
    public String getFullName() {
        if (firstName != null && lastName != null) {
            return firstName + " " + lastName;
        } else if (firstName != null) {
            return firstName;
        } else if (lastName != null) {
            return lastName;
        } else {
            return username;
        }
    }

    /**
     * Gets the user's phone number.
     *
     * @return the phone number
     */
    public String getPhoneNumber() {
        return phoneNumber;
    }

    /**
     * Sets the user's phone number.
     *
     * @param phoneNumber the phone number to set
     */
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    /**
     * Gets the user's date of birth.
     *
     * @return the date of birth
     */
    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    /**
     * Sets the user's date of birth.
     *
     * @param dateOfBirth the date of birth to set
     */
    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    /**
     * Checks if the user account is enabled.
     *
     * @return true if enabled, false otherwise
     */
    public boolean isEnabled() {
        return enabled;
    }

    /**
     * Sets whether the user account is enabled.
     *
     * @param enabled the enabled status to set
     */
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    /**
     * Checks if the user account is not expired.
     *
     * @return true if not expired, false if expired
     */
    public boolean isAccountNonExpired() {
        return accountNonExpired;
    }

    /**
     * Sets whether the user account is not expired.
     *
     * @param accountNonExpired the account non-expired status to set
     */
    public void setAccountNonExpired(boolean accountNonExpired) {
        this.accountNonExpired = accountNonExpired;
    }

    /**
     * Checks if the user credentials are not expired.
     *
     * @return true if not expired, false if expired
     */
    public boolean isCredentialsNonExpired() {
        return credentialsNonExpired;
    }

    /**
     * Sets whether the user credentials are not expired.
     *
     * @param credentialsNonExpired the credentials non-expired status to set
     */
    public void setCredentialsNonExpired(boolean credentialsNonExpired) {
        this.credentialsNonExpired = credentialsNonExpired;
    }

    /**
     * Checks if the user account is not locked.
     *
     * @return true if not locked, false if locked
     */
    public boolean isAccountNonLocked() {
        return accountNonLocked;
    }

    /**
     * Sets whether the user account is not locked.
     *
     * @param accountNonLocked the account non-locked status to set
     */
    public void setAccountNonLocked(boolean accountNonLocked) {
        this.accountNonLocked = accountNonLocked;
    }

    /**
     * Gets the timestamp of the user's last login.
     *
     * @return the last login date and time
     */
    public LocalDateTime getLastLoginDate() {
        return lastLoginDate;
    }

    /**
     * Sets the timestamp of the user's last login.
     *
     * @param lastLoginDate the last login date and time to set
     */
    public void setLastLoginDate(LocalDateTime lastLoginDate) {
        this.lastLoginDate = lastLoginDate;
    }

    /**
     * Gets the set of roles assigned to this user.
     *
     * @return the set of user roles
     */
    public Set<UserRole> getUserRoles() {
        return userRoles;
    }

    /**
     * Sets the set of roles assigned to this user.
     *
     * @param userRoles the set of user roles to set
     */
    public void setUserRoles(Set<UserRole> userRoles) {
        this.userRoles = userRoles;
    }

    /**
     * Adds a role to this user.
     *
     * @param userRole the user role to add
     * @return true if the role was added, false if it was already present
     */
    public boolean addUserRole(UserRole userRole) {
        userRole.setUser(this);
        return this.userRoles.add(userRole);
    }

    /**
     * Removes a role from this user.
     *
     * @param userRole the user role to remove
     * @return true if the role was removed, false if it wasn't present
     */
    public boolean removeUserRole(UserRole userRole) {
        return this.userRoles.remove(userRole);
    }

    /**
     * Checks if the user is active and can login.
     * A user is considered active if their account is enabled,
     * not expired, not locked, and their credentials are not expired.
     *
     * @return true if the user can actively use the system, false otherwise
     */
    public boolean isActive() {
        return enabled && accountNonExpired && credentialsNonExpired && accountNonLocked;
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + getId() +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", enabled=" + enabled +
                ", active=" + isActive() +
                '}';
    }

    // FIXME: Password is stored in plain text in toString(), which might lead to security issues if logged
    // TODO: Add password validation rules (e.g., complexity requirements)
    // TODO: Implement password history to prevent reuse of old passwords
}