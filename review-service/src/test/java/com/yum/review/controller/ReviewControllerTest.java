package com.yum.review.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yum.review.entity.Review;
import com.yum.review.repository.ReviewRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class ReviewControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ReviewRepository reviewRepository;

    @InjectMocks
    private ReviewController reviewController;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(reviewController).build();
    }

    private Review createDummyReview(Long orderId, Long restId, String email, int rating, String comment) {
        Review r = new Review(orderId, restId, email, rating, comment);
        r.setId(1L);
        return r;
    }

    // ----------------------------------------------------
    // GET REVIEWS & CREATING REVIEWS CONTROLLER (10 Cases)
    // ----------------------------------------------------

    @Test
    public void testCreateReviewSuccess() throws Exception {
        Review review = createDummyReview(10L, 1L, "customer@test.com", 5, "Excellent food!");
        when(reviewRepository.findByOrderId(10L)).thenReturn(Optional.empty());
        when(reviewRepository.save(any(Review.class))).thenReturn(review);

        mockMvc.perform(post("/api/v1/reviews")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(review)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(10L))
                .andExpect(jsonPath("$.rating").value(5))
                .andExpect(jsonPath("$.comment").value("Excellent food!"));
    }

    @Test
    public void testCreateReviewAlreadyReviewedFails() throws Exception {
        Review review = createDummyReview(10L, 1L, "customer@test.com", 5, "Excellent food!");
        when(reviewRepository.findByOrderId(10L)).thenReturn(Optional.of(review));

        mockMvc.perform(post("/api/v1/reviews")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(review)))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testGetReviewsByRestaurantSuccess() throws Exception {
        List<Review> list = new ArrayList<>();
        list.add(createDummyReview(10L, 1L, "user@test.com", 4, "Good"));
        when(reviewRepository.findByRestaurantId(1L)).thenReturn(list);

        mockMvc.perform(get("/api/v1/reviews/restaurant/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].comment").value("Good"));
    }

    @Test
    public void testGetReviewsByRestaurantEmpty() throws Exception {
        when(reviewRepository.findByRestaurantId(99L)).thenReturn(new ArrayList<>());

        mockMvc.perform(get("/api/v1/reviews/restaurant/99"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    public void testGetReviewByOrderSuccess() throws Exception {
        Review review = createDummyReview(10L, 1L, "user@test.com", 4, "Good");
        when(reviewRepository.findByOrderId(10L)).thenReturn(Optional.of(review));

        mockMvc.perform(get("/api/v1/reviews/order/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.comment").value("Good"));
    }

    @Test
    public void testGetReviewByOrderNotFound() throws Exception {
        when(reviewRepository.findByOrderId(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/reviews/order/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testCreateReviewNullPayload() throws Exception {
        mockMvc.perform(post("/api/v1/reviews")
                .contentType(MediaType.APPLICATION_JSON)
                .content(""))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testGetReviewsByRestaurantInvalidFormat() throws Exception {
        mockMvc.perform(get("/api/v1/reviews/restaurant/abc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testGetReviewsByRestaurantNegative() throws Exception {
        when(reviewRepository.findByRestaurantId(-1L)).thenReturn(new ArrayList<>());

        mockMvc.perform(get("/api/v1/reviews/restaurant/-1"))
                .andExpect(status().isOk());
    }

    @Test
    public void testGetReviewByOrderNegative() throws Exception {
        when(reviewRepository.findByOrderId(-10L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/reviews/order/-10"))
                .andExpect(status().isNotFound());
    }

    // ----------------------------------------------------
    // GET ALL REVIEWS CONTROLLER (10 Cases)
    // ----------------------------------------------------

    @Test
    public void testGetAllReviewsEmpty() throws Exception {
        when(reviewRepository.findAll()).thenReturn(new ArrayList<>());

        mockMvc.perform(get("/api/v1/reviews"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    public void testGetAllReviewsMultiple() throws Exception {
        List<Review> list = new ArrayList<>();
        list.add(createDummyReview(10L, 1L, "user1@test.com", 4, "Good"));
        list.add(createDummyReview(20L, 2L, "user2@test.com", 5, "Perfect"));
        when(reviewRepository.findAll()).thenReturn(list);

        mockMvc.perform(get("/api/v1/reviews"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].comment").value("Good"))
                .andExpect(jsonPath("$[1].comment").value("Perfect"));
    }

    @Test
    public void testCreateReviewEmptyJson() throws Exception {
        when(reviewRepository.findByOrderId(any())).thenReturn(Optional.empty());
        mockMvc.perform(post("/api/v1/reviews")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testCreateReviewWithSpecialCharactersInComment() throws Exception {
        Review review = createDummyReview(10L, 1L, "customer@test.com", 5, "Excellent! @#$^&*()_+");
        when(reviewRepository.findByOrderId(10L)).thenReturn(Optional.empty());
        when(reviewRepository.save(any(Review.class))).thenReturn(review);

        mockMvc.perform(post("/api/v1/reviews")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(review)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.comment").value("Excellent! @#$^&*()_+"));
    }

    @Test
    public void testCreateReviewWithZeroRating() throws Exception {
        Review review = createDummyReview(10L, 1L, "customer@test.com", 0, "No stars");
        when(reviewRepository.findByOrderId(10L)).thenReturn(Optional.empty());
        when(reviewRepository.save(any(Review.class))).thenReturn(review);

        mockMvc.perform(post("/api/v1/reviews")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(review)))
                .andExpect(status().isBadRequest()); // validation requires min 1 rating
    }

    @Test
    public void testGetReviewsByRestaurantZeroId() throws Exception {
        when(reviewRepository.findByRestaurantId(0L)).thenReturn(new ArrayList<>());

        mockMvc.perform(get("/api/v1/reviews/restaurant/0"))
                .andExpect(status().isOk());
    }

    @Test
    public void testGetReviewByOrderZeroId() throws Exception {
        when(reviewRepository.findByOrderId(0L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/reviews/order/0"))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testGetAllReviewsCorsHeader() throws Exception {
        when(reviewRepository.findAll()).thenReturn(new ArrayList<>());
        mockMvc.perform(get("/api/v1/reviews").header("Origin", "http://localhost:3000"))
                .andExpect(status().isOk());
    }

    @Test
    public void testCreateReviewWithLongComment() throws Exception {
        String longComment = "C".repeat(500);
        Review review = createDummyReview(10L, 1L, "customer@test.com", 5, longComment);
        when(reviewRepository.findByOrderId(10L)).thenReturn(Optional.empty());
        when(reviewRepository.save(any(Review.class))).thenReturn(review);

        mockMvc.perform(post("/api/v1/reviews")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(review)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.comment").value(longComment));
    }

    @Test
    public void testCreateReviewInvalidEmailFormat() throws Exception {
        Review review = createDummyReview(10L, 1L, "invalid-email", 5, "Excellent!");
        when(reviewRepository.findByOrderId(10L)).thenReturn(Optional.empty());
        when(reviewRepository.save(any(Review.class))).thenReturn(review);

        mockMvc.perform(post("/api/v1/reviews")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(review)))
                .andExpect(status().isBadRequest()); // validation fails for email
    }
}
