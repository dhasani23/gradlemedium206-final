package com.gradlemedium206.notification.repository;

import com.gradlemedium206.notification.model.UserPreference;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for UserPreference entities
 */
@Repository
public interface UserPreferenceRepository extends JpaRepository<UserPreference, String> {
    // Spring Data JPA will automatically implement basic CRUD operations
}