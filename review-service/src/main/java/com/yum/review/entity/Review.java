package com.yum.review.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reviews")
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Order ID is mandatory")
    @Column(nullable = false)
    private Long orderId;

    @NotNull(message = "Restaurant ID is mandatory")
    @Column(nullable = false)
    private Long restaurantId;

    @NotBlank(message = "Customer email is mandatory")
    @Email(message = "Customer email should be valid")
    @Column(nullable = false)
    private String customerEmail;

    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating must be at most 5")
    @Column(nullable = false)
    private int rating;

    @NotBlank(message = "Review comment is mandatory")
    @Size(max = 500, message = "Comment must be less than 500 characters")
    @Column(nullable = false, length = 500)
    private String comment;

    private LocalDateTime timestamp;

    @PrePersist
    protected void onCreate() {
        this.timestamp = LocalDateTime.now();
    }

    public Review() {}

    public Review(Long orderId, Long restaurantId, String customerEmail, int rating, String comment) {
        this.orderId = orderId;
        this.restaurantId = restaurantId;
        this.customerEmail = customerEmail;
        this.rating = rating;
        this.comment = comment;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public Long getRestaurantId() { return restaurantId; }
    public void setRestaurantId(Long restaurantId) { this.restaurantId = restaurantId; }
    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }
    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}
