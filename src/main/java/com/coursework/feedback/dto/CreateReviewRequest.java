package com.coursework.feedback.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateReviewRequest(
        @Size(max = 120, message = "Customer name must be shorter than 120 characters")
        String customerName,

        @NotBlank(message = "Review text is required")
        @Size(min = 3, max = 4000, message = "Review text must contain from 3 to 4000 characters")
        String text,

        @Min(value = 1, message = "Rating must be at least 1")
        @Max(value = 5, message = "Rating must be at most 5")
        Integer rating
) {
}
