package com.gradlemedium206.inventory.model;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Column;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * JPA entity representing warehouse information including warehouse details, location, and capacity.
 * This class is used for storing and managing warehouse data in the inventory management system.
 *
 * @author gradlemedium206
 */
@Entity
@Table(name = "warehouses")
public class Warehouse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "location", nullable = false, length = 100)
    private String location;

    @Column(name = "address", nullable = false, length = 255)
    private String address;

    @Column(name = "capacity", nullable = false)
    private Integer capacity;

    @Column(name = "manager_id", nullable = true)
    private Long managerId;

    @Column(name = "active", nullable = false)
    private Boolean active;

    @Column(name = "created_date", nullable = false)
    private LocalDateTime createdDate;

    /**
     * Default constructor required by JPA
     */
    public Warehouse() {
        // Default constructor required by JPA
    }

    /**
     * Parameterized constructor for creating a warehouse with essential information
     *
     * @param name     the warehouse name
     * @param location the warehouse location
     * @param address  the warehouse address
     * @param capacity the warehouse capacity
     */
    public Warehouse(String name, String location, String address, Integer capacity) {
        this.name = name;
        this.location = location;
        this.address = address;
        this.capacity = capacity;
        this.active = true;
        this.createdDate = LocalDateTime.now();
    }

    /**
     * Activates the warehouse.
     * Sets the active status to true.
     */
    public void activate() {
        // FIXME: Should we add validation before activating?
        this.active = true;
    }

    /**
     * Deactivates the warehouse.
     * Sets the active status to false.
     */
    public void deactivate() {
        // FIXME: Should we add validation before deactivating?
        this.active = false;
    }

    /**
     * Checks if the warehouse has capacity for additional items.
     *
     * @param additionalItems the number of additional items to check capacity for
     * @return true if warehouse has capacity for the additional items, false otherwise
     */
    public boolean hasCapacity(Integer additionalItems) {
        if (additionalItems == null || additionalItems < 0) {
            throw new IllegalArgumentException("Additional items must be a non-negative value");
        }
        
        // TODO: Implement more sophisticated capacity checking based on current inventory levels
        // This is a simple implementation that doesn't account for current inventory
        return this.active && additionalItems <= this.capacity;
    }

    /**
     * Returns the available capacity in the warehouse
     * 
     * @return available capacity
     */
    public Integer getAvailableCapacity() {
        // TODO: Calculate actual available capacity based on current inventory
        return this.capacity;
    }

    // Getters and setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public void setCapacity(Integer capacity) {
        this.capacity = capacity;
    }

    public Long getManagerId() {
        return managerId;
    }

    public void setManagerId(Long managerId) {
        this.managerId = managerId;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDateTime createdDate) {
        this.createdDate = createdDate;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        Warehouse warehouse = (Warehouse) o;
        return Objects.equals(id, warehouse.id) &&
                Objects.equals(name, warehouse.name) &&
                Objects.equals(location, warehouse.location) &&
                Objects.equals(address, warehouse.address);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, location, address);
    }

    @Override
    public String toString() {
        return "Warehouse{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", location='" + location + '\'' +
                ", address='" + address + '\'' +
                ", capacity=" + capacity +
                ", managerId=" + managerId +
                ", active=" + active +
                ", createdDate=" + createdDate +
                '}';
    }
}