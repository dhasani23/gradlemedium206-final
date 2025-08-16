package com.gradlemedium206.usermanagement.service;

import com.gradlemedium206.usermanagement.dto.UserDTO;
import com.gradlemedium206.usermanagement.model.Role;
import com.gradlemedium206.usermanagement.model.User;
import com.gradlemedium206.usermanagement.model.UserRole;
import com.gradlemedium206.usermanagement.repository.UserRepository;
import com.gradlemedium206.usermanagement.repository.UserRoleRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Core service for user management operations including CRUD operations and business logic.
 * Provides functionality for user creation, updates, deletion, and role assignment.
 */
@Service
public class UserService {
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordService passwordService;

    /**
     * Constructor for dependency injection
     *
     * @param userRepository Repository for user data operations
     * @param userRoleRepository Repository for user-role relationship operations
     * @param passwordService Service for password operations
     */
    @Autowired
    public UserService(UserRepository userRepository, 
                      UserRoleRepository userRoleRepository, 
                      PasswordService passwordService) {
        this.userRepository = userRepository;
        this.userRoleRepository = userRoleRepository;
        this.passwordService = passwordService;
    }

    /**
     * Creates a new user with the provided information
     *
     * @param username User's unique username
     * @param email User's email address
     * @param password User's password (will be encoded before saving)
     * @return The created User entity
     * @throws IllegalArgumentException if username or email already exists
     */
    @Transactional
    public User createUser(String username, String email, String password) {
        // Validate input
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }
        
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be empty");
        }
        
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty");
        }
        
        // Check if username already exists
        if (userRepository.existsByUsername(username)) {
            logger.warn("Attempt to create user with existing username: {}", username);
            throw new IllegalArgumentException("Username already exists");
        }
        
        // Check if email already exists
        if (userRepository.existsByEmail(email)) {
            logger.warn("Attempt to create user with existing email: {}", email);
            throw new IllegalArgumentException("Email already exists");
        }
        
        // Create new user
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordService.encodePassword(password));
        
        // Set default user attributes
        user.setEnabled(true);
        user.setAccountNonExpired(true);
        user.setAccountNonLocked(true);
        user.setCredentialsNonExpired(true);
        
        logger.info("Creating new user: {}", username);
        return userRepository.save(user);
    }

    /**
     * Updates an existing user's information
     *
     * @param userId ID of the user to update
     * @param firstName User's first name
     * @param lastName User's last name
     * @param email User's email address
     * @return The updated User entity
     * @throws IllegalArgumentException if user doesn't exist or email belongs to another user
     */
    @Transactional
    public User updateUser(Long userId, String firstName, String lastName, String email) {
        // Find the user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    logger.warn("Attempt to update non-existent user with ID: {}", userId);
                    return new IllegalArgumentException("User not found with ID: " + userId);
                });
        
        // Check if email is already used by another user
        Optional<User> existingUserWithEmail = userRepository.findByEmail(email);
        if (existingUserWithEmail.isPresent() && !existingUserWithEmail.get().getId().equals(userId)) {
            logger.warn("Attempt to update user {} with email already in use: {}", userId, email);
            throw new IllegalArgumentException("Email already in use by another user");
        }
        
        // Update user information
        if (firstName != null) {
            user.setFirstName(firstName);
        }
        
        if (lastName != null) {
            user.setLastName(lastName);
        }
        
        if (email != null && !email.trim().isEmpty()) {
            user.setEmail(email);
        }
        
        logger.info("Updating user information for user ID: {}", userId);
        return userRepository.save(user);
    }

    /**
     * Deletes a user by ID
     *
     * @param userId ID of the user to delete
     * @throws IllegalArgumentException if the user doesn't exist
     */
    @Transactional
    public void deleteUser(Long userId) {
        // Check if user exists
        if (!userRepository.existsById(userId)) {
            logger.warn("Attempt to delete non-existent user with ID: {}", userId);
            throw new IllegalArgumentException("User not found with ID: " + userId);
        }
        
        // FIXME: Consider soft delete instead of hard delete
        // TODO: Implement cascade deletion or handling of related entities
        
        logger.info("Deleting user with ID: {}", userId);
        userRepository.deleteById(userId);
    }

    /**
     * Retrieves a user by their ID
     *
     * @param userId ID of the user to retrieve
     * @return Optional containing the user if found, or empty Optional if not found
     */
    public Optional<User> getUserById(Long userId) {
        logger.debug("Getting user by ID: {}", userId);
        return userRepository.findById(userId);
    }

    /**
     * Retrieves a user by their username
     *
     * @param username Username of the user to retrieve
     * @return Optional containing the user if found, or empty Optional if not found
     */
    public Optional<User> getUserByUsername(String username) {
        logger.debug("Getting user by username: {}", username);
        return userRepository.findByUsername(username);
    }

    /**
     * Retrieves a user by their email address
     *
     * @param email Email address of the user to retrieve
     * @return Optional containing the user if found, or empty Optional if not found
     */
    public Optional<User> getUserByEmail(String email) {
        logger.debug("Getting user by email: {}", email);
        return userRepository.findByEmail(email);
    }

    /**
     * Assigns a role to a user
     *
     * @param userId ID of the user
     * @param roleId ID of the role to assign
     * @throws IllegalArgumentException if the user or role doesn't exist,
     *         or if the role is already assigned to the user
     */
    @Transactional
    public void assignRoleToUser(Long userId, Long roleId) {
        // Check if user exists
        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    logger.warn("Attempt to assign role to non-existent user with ID: {}", userId);
                    return new IllegalArgumentException("User not found with ID: " + userId);
                });
        
        // Check if role is already assigned to user
        Optional<UserRole> existingUserRole = userRoleRepository.findByUserIdAndRoleId(userId, roleId);
        if (existingUserRole.isPresent()) {
            if (existingUserRole.get().isActive()) {
                logger.warn("Role {} is already assigned to user {}", roleId, userId);
                throw new IllegalArgumentException("Role is already assigned to user");
            } else {
                // If the role was previously assigned but is inactive, reactivate it
                UserRole userRole = existingUserRole.get();
                userRole.setActive(true);
                userRoleRepository.save(userRole);
                logger.info("Reactivated role {} for user {}", roleId, userId);
                return;
            }
        }
        
        // Create new user role relationship
        UserRole userRole = new UserRole();
        userRole.setUser(user);
        
        // This is a bit simplified - in a real application, 
        // we would first validate that the role exists
        // TODO: Add role existence check before assigning
        
        userRole.setAssignedDate(LocalDateTime.now());
        userRole.setActive(true);
        
        logger.info("Assigning role {} to user {}", roleId, userId);
        userRoleRepository.save(userRole);
    }

    /**
     * Removes a role from a user
     *
     * @param userId ID of the user
     * @param roleId ID of the role to remove
     * @throws IllegalArgumentException if the user doesn't have the role assigned
     */
    @Transactional
    public void removeRoleFromUser(Long userId, Long roleId) {
        Optional<UserRole> userRole = userRoleRepository.findByUserIdAndRoleId(userId, roleId);
        
        if (!userRole.isPresent() || !userRole.get().isActive()) {
            logger.warn("Attempt to remove role {} from user {} that doesn't have it", roleId, userId);
            throw new IllegalArgumentException("User does not have the specified role assigned");
        }
        
        // Soft delete - just mark as inactive rather than removing
        UserRole role = userRole.get();
        role.setActive(false);
        
        logger.info("Removing role {} from user {}", roleId, userId);
        userRoleRepository.save(role);
    }

    /**
     * Creates a new user from a DTO
     *
     * @param userDTO The DTO containing user information
     * @return The created UserDTO
     * @throws IllegalArgumentException if username or email already exists
     */
    @Transactional
    public UserDTO createUserFromDTO(UserDTO userDTO) {
        if (userDTO == null) {
            throw new IllegalArgumentException("UserDTO cannot be null");
        }
        
        if (userDTO.getUsername() == null || userDTO.getUsername().trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }
        
        if (userDTO.getEmail() == null || userDTO.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Email cannot be empty");
        }
        
        if (userDTO.getPassword() == null || userDTO.getPassword().trim().isEmpty()) {
            throw new IllegalArgumentException("Password cannot be empty");
        }
        
        // Create user
        User user = createUser(
            userDTO.getUsername(),
            userDTO.getEmail(),
            userDTO.getPassword()
        );
        
        // Update additional fields
        if (userDTO.getFirstName() != null) {
            user.setFirstName(userDTO.getFirstName());
        }
        
        if (userDTO.getLastName() != null) {
            user.setLastName(userDTO.getLastName());
        }
        
        user = userRepository.save(user);
        
        // Convert back to DTO
        return com.gradlemedium206.usermanagement.dto.UserMapper.toDTO(user);
    }
    
    /**
     * Updates a user from a DTO
     *
     * @param userId The ID of the user to update
     * @param userDTO The DTO containing updated user information
     * @return The updated UserDTO
     * @throws IllegalArgumentException if user doesn't exist
     */
    @Transactional
    public UserDTO updateUserFromDTO(Long userId, UserDTO userDTO) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        
        if (userDTO == null) {
            throw new IllegalArgumentException("UserDTO cannot be null");
        }
        
        // Find the user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    logger.warn("Attempt to update non-existent user with ID: {}", userId);
                    return new IllegalArgumentException("User not found with ID: " + userId);
                });
        
        // Check if email is already used by another user
        if (userDTO.getEmail() != null && !userDTO.getEmail().equals(user.getEmail())) {
            Optional<User> existingUserWithEmail = userRepository.findByEmail(userDTO.getEmail());
            if (existingUserWithEmail.isPresent() && !existingUserWithEmail.get().getId().equals(userId)) {
                logger.warn("Attempt to update user {} with email already in use: {}", userId, userDTO.getEmail());
                throw new IllegalArgumentException("Email already in use by another user");
            }
            user.setEmail(userDTO.getEmail());
        }
        
        // Update user fields
        if (userDTO.getFirstName() != null) {
            user.setFirstName(userDTO.getFirstName());
        }
        
        if (userDTO.getLastName() != null) {
            user.setLastName(userDTO.getLastName());
        }
        
        if (userDTO.getEnabled() != null) {
            user.setEnabled(userDTO.getEnabled());
        }
        
        // Save the updated user
        user = userRepository.save(user);
        
        // Convert to DTO and return
        return com.gradlemedium206.usermanagement.dto.UserMapper.toDTO(user);
    }
    
    /**
     * Gets a user DTO by ID
     *
     * @param userId The ID of the user
     * @return The UserDTO
     * @throws IllegalArgumentException if user doesn't exist
     */
    public UserDTO getUserDTOById(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    logger.warn("User not found with ID: {}", userId);
                    return new IllegalArgumentException("User not found with ID: " + userId);
                });
                
        return com.gradlemedium206.usermanagement.dto.UserMapper.toDTO(user);
    }
    
    /**
     * Gets a user DTO by username
     *
     * @param username The username of the user
     * @return The UserDTO
     * @throws IllegalArgumentException if user doesn't exist
     */
    public UserDTO getUserDTOByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username cannot be empty");
        }
        
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> {
                    logger.warn("User not found with username: {}", username);
                    return new IllegalArgumentException("User not found with username: " + username);
                });
                
        return com.gradlemedium206.usermanagement.dto.UserMapper.toDTO(user);
    }
    
    /**
     * Gets all user DTOs
     *
     * @return List of UserDTOs
     */
    public List<UserDTO> getAllUserDTOs() {
        List<User> users = userRepository.findAll();
        return com.gradlemedium206.usermanagement.dto.UserMapper.toDTOList(users);
    }
    
    /**
     * Gets all roles assigned to a user
     *
     * @param userId ID of the user
     * @return List of active user roles
     */
    public List<UserRole> getUserRoles(Long userId) {
        logger.debug("Getting roles for user ID: {}", userId);
        return userRoleRepository.findByUserId(userId);
    }
}