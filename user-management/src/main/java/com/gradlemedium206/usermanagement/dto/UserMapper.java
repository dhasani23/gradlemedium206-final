package com.gradlemedium206.usermanagement.dto;

import com.gradlemedium206.usermanagement.model.User;
import com.gradlemedium206.usermanagement.model.UserRole;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper class for converting between User entities and DTOs
 */
public class UserMapper {

    /**
     * Convert a User entity to a UserDTO
     *
     * @param user The User entity to convert
     * @return The resulting UserDTO
     */
    public static UserDTO toDTO(User user) {
        if (user == null) {
            return null;
        }

        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setEnabled(user.isEnabled());
        dto.setCreatedDate(user.getCreatedAt());
        dto.setLastLoginDate(user.getLastLoginDate());
        
        // Don't include password for security reasons
        
        return dto;
    }
    
    /**
     * Convert a list of User entities to a list of UserDTOs
     *
     * @param users The list of User entities to convert
     * @return The resulting list of UserDTOs
     */
    public static List<UserDTO> toDTOList(List<User> users) {
        if (users == null) {
            return null;
        }
        
        return users.stream()
            .map(UserMapper::toDTO)
            .collect(Collectors.toList());
    }
    
    /**
     * Update a User entity from a UserDTO
     *
     * @param user The User entity to update
     * @param dto The UserDTO containing the updated data
     * @return The updated User entity
     */
    public static User updateEntityFromDTO(User user, UserDTO dto) {
        if (user == null || dto == null) {
            return user;
        }
        
        // Only update fields that are allowed to be updated
        if (dto.getFirstName() != null) {
            user.setFirstName(dto.getFirstName());
        }
        
        if (dto.getLastName() != null) {
            user.setLastName(dto.getLastName());
        }
        
        if (dto.getEmail() != null) {
            user.setEmail(dto.getEmail());
        }
        
        // Don't update sensitive fields like username or password here
        // Password should be updated through a separate, secure process
        
        return user;
    }
    
    /**
     * Create a new User entity from a UserDTO
     *
     * @param dto The UserDTO to create the User from
     * @return The new User entity
     */
    public static User toEntity(UserDTO dto) {
        if (dto == null) {
            return null;
        }
        
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setEnabled(dto.getEnabled() != null ? dto.getEnabled() : true);
        
        // Password should be handled separately with encryption
        
        return user;
    }
}