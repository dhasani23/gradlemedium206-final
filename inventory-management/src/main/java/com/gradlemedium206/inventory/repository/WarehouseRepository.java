package com.gradlemedium206.inventory.repository;

import com.gradlemedium206.inventory.model.Warehouse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * JPA repository for warehouse entity operations including warehouse information and management.
 * Provides methods to query warehouse data based on different criteria like name, location, and
 * active status. Extends JpaRepository to inherit standard CRUD operations.
 *
 * @author Inventory Management Team
 * @version 1.0
 */
@Repository
public interface WarehouseRepository extends JpaRepository<Warehouse, Long> {

    /**
     * Find a warehouse by its name.
     *
     * @param name the warehouse name to search for (case sensitive)
     * @return an Optional containing the warehouse if found, or empty if not found
     */
    Optional<Warehouse> findByName(String name);

    /**
     * Find all warehouses in a specific location.
     *
     * @param location the location to search for (city, region, etc.)
     * @return a list of warehouses in the specified location
     */
    List<Warehouse> findByLocation(String location);

    /**
     * Find all warehouses by their active status.
     * Can be used to get either all active or inactive warehouses.
     *
     * @param active true to find active warehouses, false to find inactive warehouses
     * @return a list of warehouses matching the active status
     */
    List<Warehouse> findByActive(Boolean active);

    // TODO: Add method to find warehouses by capacity greater than a specified value

    // TODO: Add method to find warehouses by manager ID

    // FIXME: Consider adding case-insensitive search for warehouse name and location
}