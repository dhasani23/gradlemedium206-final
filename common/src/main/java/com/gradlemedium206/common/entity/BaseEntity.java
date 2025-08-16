package com.gradlemedium206.common.entity;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.MappedSuperclass;
import javax.persistence.PrePersist;
import javax.persistence.PreUpdate;
import javax.persistence.Version;

/**
 * Base entity class that provides common fields for all database entities.
 * This class implements common attributes that most entities will need,
 * including ID, creation timestamp, update timestamp, and version for optimistic locking.
 * 
 * Entity classes in the application should extend this class to inherit these common fields.
 */
@MappedSuperclass
public abstract class BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    /**
     * Returns the primary key identifier of the entity.
     *
     * @return the entity's ID
     */
    public Long getId() {
        return id;
    }

    /**
     * Sets the primary key identifier of the entity.
     *
     * @param id the ID to set
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Returns the timestamp when the entity was created.
     *
     * @return the creation timestamp
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Sets the timestamp when the entity was created.
     *
     * @param createdAt the creation timestamp to set
     */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /**
     * Returns the timestamp when the entity was last updated.
     *
     * @return the last update timestamp
     */
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    /**
     * Sets the timestamp when the entity was last updated.
     *
     * @param updatedAt the update timestamp to set
     */
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    /**
     * Returns the version number used for optimistic locking.
     *
     * @return the version number
     */
    public Long getVersion() {
        return version;
    }

    /**
     * Sets the version number used for optimistic locking.
     *
     * @param version the version number to set
     */
    public void setVersion(Long version) {
        this.version = version;
    }

    /**
     * JPA callback method executed before entity persistence.
     * Sets both createdAt and updatedAt timestamps to the current time.
     */
    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
        
        // Initialize version if not set
        if (this.version == null) {
            this.version = 0L;
        }
        
        // TODO: Add audit logging for entity creation
    }

    /**
     * JPA callback method executed before entity update.
     * Updates the updatedAt timestamp to the current time.
     */
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
        
        // FIXME: In high concurrency scenarios, this might need additional synchronization
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BaseEntity)) return false;
        
        BaseEntity that = (BaseEntity) o;
        
        // If the ids are null, entities are considered not equal
        if (this.id == null || that.getId() == null) {
            return false;
        }
        
        return this.id.equals(that.getId());
    }
    
    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : super.hashCode();
    }
    
    @Override
    public String toString() {
        return getClass().getSimpleName() + 
               "{id=" + id + 
               ", createdAt=" + createdAt + 
               ", updatedAt=" + updatedAt + 
               ", version=" + version + "}";
    }
}