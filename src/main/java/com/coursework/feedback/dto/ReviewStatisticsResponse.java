package com.coursework.feedback.dto;

import com.coursework.feedback.domain.ComplaintCategory;
import com.coursework.feedback.domain.Sentiment;

import java.util.Map;

public record ReviewStatisticsResponse(
        long totalReviews,
        double averageRating,
        Map<Sentiment, Long> sentimentDistribution,
        Map<ComplaintCategory, Long> categoryDistribution
) {
}
