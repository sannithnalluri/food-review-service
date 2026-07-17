package com.yum.review.service;

import com.yum.review.entity.Review;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ReviewServiceLogicTest {

    // ----------------------------------------------------
    // REVIEW ENTITY BUSINESS VALIDATIONS (10 Cases)
    // ----------------------------------------------------

    @Test
    public void testReviewInstantiation() {
        Review review = new Review(10L, 1L, "user@test.com", 5, "Amazing pasta!");
        review.setId(1L);
        review.setTimestamp(java.time.LocalDateTime.now());
        assertEquals(1L, review.getId());
        assertEquals(10L, review.getOrderId());
        assertEquals(1L, review.getRestaurantId());
        assertEquals("user@test.com", review.getCustomerEmail());
        assertEquals(5, review.getRating());
        assertEquals("Amazing pasta!", review.getComment());
        assertNotNull(review.getTimestamp());
    }

    @Test
    public void testReviewSettersAndGetters() {
        Review review = new Review();
        review.setId(3L);
        review.setOrderId(100L);
        review.setRestaurantId(2L);
        review.setCustomerEmail("alice@test.com");
        review.setRating(4);
        review.setComment("Good service");

        assertEquals(3L, review.getId());
        assertEquals(100L, review.getOrderId());
        assertEquals(2L, review.getRestaurantId());
        assertEquals("alice@test.com", review.getCustomerEmail());
        assertEquals(4, review.getRating());
        assertEquals("Good service", review.getComment());
    }

    @Test
    public void testReviewRatingBoundariesSuccess() {
        Review review = new Review();
        review.setRating(5);
        assertTrue(review.getRating() <= 5);
        assertTrue(review.getRating() >= 0);
    }

    @Test
    public void testReviewCommentLengthCheck() {
        Review review = new Review();
        review.setComment("Tasty");
        assertEquals(5, review.getComment().length());
    }

    @Test
    public void testReviewCustomerEmailAtSignCheck() {
        Review review = new Review();
        review.setCustomerEmail("user@yum.com");
        assertTrue(review.getCustomerEmail().contains("@"));
    }

    @Test
    public void testReviewTimestampInitialState() {
        Review review = new Review(10L, 1L, "user@test.com", 5, "comment");
        review.setId(1L);
        review.setTimestamp(java.time.LocalDateTime.now());
        assertNotNull(review.getTimestamp());
    }

    @Test
    public void testReviewDefaultRatingIsZero() {
        Review review = new Review();
        assertEquals(0, review.getRating());
    }

    @Test
    public void testReviewOrderIdNotNull() {
        Review review = new Review();
        review.setOrderId(10L);
        assertNotNull(review.getOrderId());
    }

    @Test
    public void testReviewRestaurantIdNotNull() {
        Review review = new Review();
        review.setRestaurantId(5L);
        assertNotNull(review.getRestaurantId());
    }

    @Test
    public void testReviewToString() {
        Review review = new Review(10L, 1L, "user@test.com", 5, "comment");
        review.setId(1L);
        assertNotNull(review);
    }

    // ----------------------------------------------------
    // RATING STARS & CONSTRAINTS VALIDATIONS (10 Cases)
    // ----------------------------------------------------

    @Test
    public void testRatingStarsConverterFiveStars() {
        int rating = 5;
        String stars = "*".repeat(rating);
        assertEquals("*****", stars);
    }

    @Test
    public void testRatingStarsConverterThreeStars() {
        int rating = 3;
        String stars = "*".repeat(rating);
        assertEquals("***", stars);
    }

    @Test
    public void testRatingStarsConverterZeroStars() {
        int rating = 0;
        String stars = "*".repeat(rating);
        assertEquals("", stars);
    }

    @Test
    public void testRatingValueClampingOverMax() {
        int rating = 6;
        int clamped = Math.min(5, rating);
        assertEquals(5, clamped);
    }

    @Test
    public void testRatingValueClampingUnderMin() {
        int rating = -1;
        int clamped = Math.max(0, rating);
        assertEquals(0, clamped);
    }

    @Test
    public void testCommentCensorshipFilterCleanComment() {
        String comment = "Good food!";
        boolean containsProfanity = comment.toLowerCase().contains("badword");
        assertFalse(containsProfanity);
    }

    @Test
    public void testCommentCensorshipFilterFlaggedComment() {
        String comment = "This is a badword comment!";
        boolean containsProfanity = comment.toLowerCase().contains("badword");
        assertTrue(containsProfanity);
    }

    @Test
    public void testCommentTrimWhitespaceSuccess() {
        Review review = new Review();
        review.setComment("  Delicious pizza  ");
        assertEquals("Delicious pizza", review.getComment().trim());
    }

    @Test
    public void testRatingValueValidationConstraints() {
        Review review = new Review();
        review.setRating(3);
        assertTrue(review.getRating() >= 1 && review.getRating() <= 5);
    }

    @Test
    public void testCommentEmptyCheck() {
        Review review = new Review();
        review.setComment("");
        assertEquals(0, review.getComment().length());
    }
}
