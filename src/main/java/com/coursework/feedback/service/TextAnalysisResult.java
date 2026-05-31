package com.coursework.feedback.service;

import com.coursework.feedback.domain.ComplaintCategory;
import com.coursework.feedback.domain.Sentiment;

public record TextAnalysisResult(
        Sentiment sentiment,
        ComplaintCategory category,
        double confidence
) {
}
