package com.coursework.feedback.dto;

import com.coursework.feedback.domain.ComplaintCategory;
import com.coursework.feedback.domain.Sentiment;

import java.time.LocalDateTime;

public record ReviewResponse(
        Long id,
        String customerName,
        String text,
        Integer rating,
        Sentiment sentiment,
        ComplaintCategory category,
        double confidence,
        LocalDateTime createdAt
) {
}
