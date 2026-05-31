package com.coursework.feedback.service;

import com.coursework.feedback.domain.ComplaintCategory;
import com.coursework.feedback.domain.Sentiment;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class KeywordTextAnalysisServiceTest {

    private final KeywordTextAnalysisService service = new KeywordTextAnalysisService();

    @Test
    void shouldDetectNegativeDeliveryComplaint() {
        TextAnalysisResult result = service.analyze("Доставка була жахливо повільна, посилка прийшла із затримкою");

        assertThat(result.sentiment()).isEqualTo(Sentiment.NEGATIVE);
        assertThat(result.category()).isEqualTo(ComplaintCategory.DELIVERY);
        assertThat(result.confidence()).isGreaterThan(0.45);
    }

    @Test
    void shouldDetectPositiveReview() {
        TextAnalysisResult result = service.analyze("Чудово, товар якісний, рекомендую магазин");

        assertThat(result.sentiment()).isEqualTo(Sentiment.POSITIVE);
        assertThat(result.category()).isEqualTo(ComplaintCategory.PRODUCT_QUALITY);
    }
}
