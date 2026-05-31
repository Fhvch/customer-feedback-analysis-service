package com.coursework.feedback.service;

import com.coursework.feedback.domain.ComplaintCategory;
import com.coursework.feedback.domain.Sentiment;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class KeywordTextAnalysisServiceTest {

    private final KeywordTextAnalysisService service = new KeywordTextAnalysisService();

    @Test
    void shouldDetectNegativeDeliveryComplaint() {
        TextAnalysisResult result = service.analyze(
                "Доставка була жахливо повільна, посилка прийшла із затримкою",
                2
        );

        assertThat(result.sentiment()).isEqualTo(Sentiment.NEGATIVE);
        assertThat(result.category()).isEqualTo(ComplaintCategory.DELIVERY);
        assertThat(result.confidence()).isGreaterThan(0.45);
    }

    @Test
    void shouldDetectPositiveReview() {
        TextAnalysisResult result = service.analyze("Чудово, товар якісний, рекомендую магазин", 5);

        assertThat(result.sentiment()).isEqualTo(Sentiment.POSITIVE);
        assertThat(result.category()).isEqualTo(ComplaintCategory.PRODUCT_QUALITY);
    }

    @Test
    void shouldDetectMissedDeliveryAsNegative() {
        TextAnalysisResult result = service.analyze(
                "Посилка не прийшла в обіцяний термін, підтримка не відповідала. Дуже розчарований.",
                1
        );

        assertThat(result.sentiment()).isEqualTo(Sentiment.NEGATIVE);
        assertThat(result.category()).isEqualTo(ComplaintCategory.DELIVERY);
    }

    @Test
    void shouldUseRatingAsAdditionalSignalForDelayedDelivery() {
        TextAnalysisResult result = service.analyze(
                "Доставка затрималась майже на тиждень. Довелося кілька разів звертатися в підтримку.",
                2
        );

        assertThat(result.sentiment()).isEqualTo(Sentiment.NEGATIVE);
        assertThat(result.category()).isEqualTo(ComplaintCategory.DELIVERY);
    }

    @Test
    void shouldPreferPositiveTextConclusionOverDeliveryIssue() {
        TextAnalysisResult result = service.analyze(
                "Товар чудовий і повністю виправдав очікування. Єдиний мінус - доставка затрималася на два дні, але загальне враження залишилось позитивним.",
                null
        );

        assertThat(result.sentiment()).isEqualTo(Sentiment.POSITIVE);
        assertThat(result.category()).isEqualTo(ComplaintCategory.DELIVERY);
    }
}
