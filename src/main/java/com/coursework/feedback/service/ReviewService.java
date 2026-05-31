package com.coursework.feedback.service;

import com.coursework.feedback.domain.ComplaintCategory;
import com.coursework.feedback.domain.Review;
import com.coursework.feedback.domain.Sentiment;
import com.coursework.feedback.dto.CreateReviewRequest;
import com.coursework.feedback.dto.ReviewResponse;
import com.coursework.feedback.dto.ReviewStatisticsResponse;
import com.coursework.feedback.exception.ReviewNotFoundException;
import com.coursework.feedback.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final TextAnalysisService textAnalysisService;

    public ReviewService(ReviewRepository reviewRepository, TextAnalysisService textAnalysisService) {
        this.reviewRepository = reviewRepository;
        this.textAnalysisService = textAnalysisService;
    }

    @Transactional
    public ReviewResponse create(CreateReviewRequest request) {
        TextAnalysisResult result = textAnalysisService.analyze(request.text(), request.rating());

        Review review = new Review();
        review.setCustomerName(request.customerName());
        review.setText(request.text());
        review.setRating(request.rating());
        review.setSentiment(result.sentiment());
        review.setCategory(result.category());
        review.setConfidence(result.confidence());

        return toResponse(reviewRepository.save(review));
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> findAll() {
        return reviewRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ReviewResponse findById(Long id) {
        return reviewRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ReviewNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> findBySentiment(Sentiment sentiment) {
        return reviewRepository.findBySentiment(sentiment).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> findByCategory(ComplaintCategory category) {
        return reviewRepository.findByCategory(category).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ReviewStatisticsResponse getStatistics() {
        List<Review> reviews = reviewRepository.findAll();
        Map<Sentiment, Long> sentimentDistribution = initializeSentimentDistribution(reviews);
        Map<ComplaintCategory, Long> categoryDistribution = initializeCategoryDistribution(reviews);
        double averageRating = reviews.stream()
                .filter(review -> review.getRating() != null)
                .collect(Collectors.averagingInt(Review::getRating));

        return new ReviewStatisticsResponse(
                reviews.size(),
                Math.round(averageRating * 100.0) / 100.0,
                sentimentDistribution,
                categoryDistribution
        );
    }

    @Transactional
    public void delete(Long id) {
        if (!reviewRepository.existsById(id)) {
            throw new ReviewNotFoundException(id);
        }
        reviewRepository.deleteById(id);
    }

    private Map<Sentiment, Long> initializeSentimentDistribution(List<Review> reviews) {
        EnumMap<Sentiment, Long> distribution = new EnumMap<>(Sentiment.class);
        Arrays.stream(Sentiment.values()).forEach(sentiment -> distribution.put(sentiment, 0L));
        reviews.forEach(review -> distribution.merge(review.getSentiment(), 1L, Long::sum));
        return distribution;
    }

    private Map<ComplaintCategory, Long> initializeCategoryDistribution(List<Review> reviews) {
        EnumMap<ComplaintCategory, Long> distribution = new EnumMap<>(ComplaintCategory.class);
        Arrays.stream(ComplaintCategory.values()).forEach(category -> distribution.put(category, 0L));
        reviews.forEach(review -> distribution.merge(review.getCategory(), 1L, Long::sum));
        return distribution;
    }

    private ReviewResponse toResponse(Review review) {
        return new ReviewResponse(
                review.getId(),
                review.getCustomerName(),
                review.getText(),
                review.getRating(),
                review.getSentiment(),
                review.getCategory(),
                review.getConfidence(),
                review.getCreatedAt()
        );
    }
}
