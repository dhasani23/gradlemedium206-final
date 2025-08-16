package com.gradlemedium206.notification.repository;

import com.gradlemedium206.notification.model.DeviceToken;
import com.gradlemedium206.notification.model.DevicePlatform;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for DeviceToken entities
 */
@Repository
public interface DeviceTokenRepository extends JpaRepository<DeviceToken, Long> {
    
    /**
     * Find device tokens by user ID
     * 
     * @param userId The user ID
     * @return List of device tokens
     */
    List<DeviceToken> findByUserId(String userId);
    
    /**
     * Find device tokens by token value
     * 
     * @param token The token value
     * @return Optional device token
     */
    Optional<DeviceToken> findByToken(String token);
    
    /**
     * Find active device tokens by user ID
     * 
     * @param userId The user ID
     * @return List of device tokens
     */
    List<DeviceToken> findByUserIdAndActiveIsTrue(String userId);
    
    /**
     * Find device tokens by platform
     * 
     * @param platform The platform
     * @return List of device tokens
     */
    List<DeviceToken> findByPlatform(DevicePlatform platform);
}