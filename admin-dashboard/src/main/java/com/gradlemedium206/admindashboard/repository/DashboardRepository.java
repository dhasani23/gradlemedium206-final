package com.gradlemedium206.admindashboard.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository for dashboard data access providing methods for KPI and summary statistics queries.
 * This repository handles aggregation and statistical operations on various data entities to
 * support the administrative dashboard functionalities.
 *
 * @author GradleMedium206 Team
 */
@Repository
public interface DashboardRepository extends JpaRepository<com.gradlemedium206.admindashboard.entity.DashboardMetric, Long> {

    /**
     * Returns the total count of active users in the system.
     * This query only counts users with an active status.
     *
     * @return The total number of active users
     */
    @Query("SELECT COUNT(u) FROM com.gradlemedium206.usermanagement.entity.User u WHERE u.status = 'ACTIVE'")
    Long findTotalUsers();

    /**
     * Returns the total count of products in the catalog.
     * This includes all products regardless of their inventory status.
     *
     * @return The total number of products
     */
    @Query("SELECT COUNT(p) FROM com.gradlemedium206.productcatalog.entity.Product p")
    Long findTotalProducts();

    /**
     * Returns the total count of orders placed in the system.
     * This includes orders in all statuses.
     *
     * @return The total number of orders
     */
    @Query("SELECT COUNT(o) FROM com.gradlemedium206.orderprocessing.entity.Order o")
    Long findTotalOrders();

    /**
     * Returns the total revenue generated from all completed orders.
     * This calculation only includes orders with a status of COMPLETED.
     *
     * @return The total revenue as BigDecimal
     */
    @Query("SELECT SUM(o.totalAmount) FROM com.gradlemedium206.orderprocessing.entity.Order o WHERE o.status = 'COMPLETED'")
    BigDecimal findTotalRevenue();

    /**
     * Returns daily order counts within the specified date range.
     * The result is an array of [date, count] pairs ordered by date ascending.
     *
     * @param startDate The start date of the range (inclusive)
     * @param endDate The end date of the range (inclusive)
     * @return List of Object arrays containing [date, count] pairs
     */
    @Query("SELECT FUNCTION('DATE', o.orderDate) as orderDate, COUNT(o) as orderCount " +
           "FROM com.gradlemedium206.orderprocessing.entity.Order o " +
           "WHERE o.orderDate BETWEEN :startDate AND :endDate " +
           "GROUP BY FUNCTION('DATE', o.orderDate) " +
           "ORDER BY orderDate ASC")
    List<Object[]> findDailyOrdersCount(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    // TODO: Add method to calculate average order value
    
    // FIXME: The revenue calculation doesn't account for refunds and cancellations
}