package com.ecommerce.productcatalog.model;

import com.gradlemedium206.common.entity.BaseEntity;

import javax.persistence.*;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * Product review entity for storing customer reviews and ratings.
 * This class represents a customer review for a product, including rating,
 * review title, comment text, and metadata such as verified purchase status
 * and helpfulness rating.
 */
@Entity
@Table(name = "product_reviews")
public class ProductReview extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Min(1)
    @Max(5)
    @Column(name = "rating", nullable = false)
    private Integer rating;

    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Column(name = "comment", columnDefinition = "TEXT")
    private String comment;

    @Column(name = "verified", nullable = false)
    private boolean verified;

    @Column(name = "helpful", nullable = false)
    private Integer helpful = 0;

    /**
     * Default constructor for JPA
     */
    public ProductReview() {
    }

    /**
     * Creates a product review with required fields
     *
     * @param product the reviewed product
     * @param userId  ID of the user who wrote the review
     * @param rating  rating given by the user (1-5)
     * @param title   title of the review
     */
    public ProductReview(@NotNull Product product, @NotNull Long userId,
                         @NotNull @Min(1) @Max(5) Integer rating,
                         @NotNull String title) {
        this.product = product;
        this.userId = userId;
        this.rating = rating;
        this.title = title;
        this.verified = false;
        this.helpful = 0;
    }

    /**
     * Get the reviewed product
     *
     * @return the product being reviewed
     */
    public Product getProduct() {
        return product;
    }

    /**
     * Set the reviewed product
     *
     * @param product product being reviewed
     */
    public void setProduct(Product product) {
        this.product = product;
    }

    /**
     * Get the ID of the user who wrote the review
     *
     * @return the user ID
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * Set the ID of the user who wrote the review
     *
     * @param userId the user ID
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * Get the rating
     *
     * @return the rating (1-5)
     */
    public Integer getRating() {
        return rating;
    }

    /**
     * Set the rating
     *
     * @param rating the rating (1-5)
     * @throws IllegalArgumentException if rating is not between 1 and 5
     */
    public void setRating(Integer rating) {
        if (rating < 1 || rating > 5) {
            // FIXME: Consider using a custom validation exception instead of IllegalArgumentException
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }
        this.rating = rating;
    }

    /**
     * Get the review title
     *
     * @return the title
     */
    public String getTitle() {
        return title;
    }

    /**
     * Set the review title
     *
     * @param title the title
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Get the review comment text
     *
     * @return the comment
     */
    public String getComment() {
        return comment;
    }

    /**
     * Set the review comment text
     *
     * @param comment the comment
     */
    public void setComment(String comment) {
        this.comment = comment;
    }

    /**
     * Check if this is a verified purchase review
     *
     * @return true if verified, false otherwise
     */
    public boolean isVerified() {
        return verified;
    }

    /**
     * Set the verified purchase status
     *
     * @param verified true if verified, false otherwise
     */
    public void setVerified(boolean verified) {
        this.verified = verified;
    }

    /**
     * Get the number of users who found this review helpful
     *
     * @return the helpful count
     */
    public Integer getHelpful() {
        return helpful;
    }

    /**
     * Set the number of users who found this review helpful
     *
     * @param helpful the helpful count
     */
    public void setHelpful(Integer helpful) {
        this.helpful = helpful;
    }

    /**
     * Increment the helpful count
     * Increments the counter that tracks how many users found this review helpful
     */
    public void incrementHelpful() {
        this.helpful++;
    }
    
    /**
     * Decrements the helpful count if it's greater than zero
     * 
     * @return true if successful, false if helpful was already zero
     * 
     * TODO: Add validation to ensure a user can only mark helpful once
     */
    public boolean decrementHelpful() {
        if (this.helpful > 0) {
            this.helpful--;
            return true;
        }
        return false;
    }
    
    @Override
    public String toString() {
        return "ProductReview{" +
               "id=" + getId() +
               ", product=" + (product != null ? product.getName() : "null") +
               ", userId=" + userId +
               ", rating=" + rating +
               ", title='" + title + '\'' +
               ", verified=" + verified +
               ", helpful=" + helpful +
               '}';
    }
}