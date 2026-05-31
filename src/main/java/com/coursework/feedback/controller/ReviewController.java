package com.coursework.feedback.controller;

import com.coursework.feedback.domain.ComplaintCategory;
import com.coursework.feedback.domain.Sentiment;
import com.coursework.feedback.dto.CreateReviewRequest;
import com.coursework.feedback.dto.ReviewResponse;
import com.coursework.feedback.dto.ReviewStatisticsResponse;
import com.coursework.feedback.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@Tag(name = "Customer reviews", description = "Collects reviews and analyzes sentiment and complaint category")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a review and analyze its text")
    public ReviewResponse create(@Valid @RequestBody CreateReviewRequest request) {
        return reviewService.create(request);
    }

    @GetMapping
    @Operation(summary = "Get all reviews")
    public List<ReviewResponse> findAll() {
        return reviewService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get review by id")
    public ReviewResponse findById(@PathVariable Long id) {
        return reviewService.findById(id);
    }

    @GetMapping("/sentiment/{sentiment}")
    @Operation(summary = "Filter reviews by sentiment")
    public List<ReviewResponse> findBySentiment(@PathVariable Sentiment sentiment) {
        return reviewService.findBySentiment(sentiment);
    }

    @GetMapping("/category/{category}")
    @Operation(summary = "Filter reviews by complaint category")
    public List<ReviewResponse> findByCategory(@PathVariable ComplaintCategory category) {
        return reviewService.findByCategory(category);
    }

    @GetMapping("/statistics")
    @Operation(summary = "Get aggregated feedback statistics")
    public ReviewStatisticsResponse getStatistics() {
        return reviewService.getStatistics();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete review by id")
    public void delete(@PathVariable Long id) {
        reviewService.delete(id);
    }
}
