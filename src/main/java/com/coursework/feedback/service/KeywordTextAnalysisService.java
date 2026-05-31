package com.coursework.feedback.service;

import com.coursework.feedback.domain.ComplaintCategory;
import com.coursework.feedback.domain.Sentiment;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class KeywordTextAnalysisService implements TextAnalysisService {

    private static final List<String> POSITIVE_WORDS = List.of(
            "добре", "чудово", "відмінно", "якісний", "якісна", "якісне", "швидко", "задоволений",
            "задоволена", "рекомендую", "приємно", "дякую", "класний", "супер",
            "good", "great", "excellent", "fast", "recommend", "thanks", "perfect",
            "хорошо", "отлично", "быстро", "рекомендую", "спасибо"
    );

    private static final List<String> NEGATIVE_WORDS = List.of(
            "погано", "жахливо", "жахлива", "жахливий", "затримка", "затримкою",
            "зламаний", "зламана", "брак", "скарга", "незадоволений", "незадоволена",
            "повільно", "повільна", "повільний", "грубо", "проблема", "помилка",
            "не працює", "неякісний", "неякісна", "не повернули",
            "bad", "terrible", "delay", "broken", "defect", "complaint", "problem", "error",
            "плохо", "ужасно", "задержка", "сломанный", "брак", "жалоба", "проблема"
    );

    private static final Map<ComplaintCategory, List<String>> CATEGORY_KEYWORDS = Map.of(
            ComplaintCategory.DELIVERY, List.of(
                    "доставка", "кур'єр", "курьер", "посилка", "замовлення не прийшло",
                    "затримка", "shipping", "delivery", "courier", "parcel"
            ),
            ComplaintCategory.PRODUCT_QUALITY, List.of(
                    "якість", "якісний", "якісна", "товар", "брак", "зламаний", "зламана",
                    "дефект", "пошкоджений",
                    "quality", "broken", "defect", "damaged", "faulty"
            ),
            ComplaintCategory.CUSTOMER_SERVICE, List.of(
                    "підтримка", "оператор", "менеджер", "грубо", "сервіс", "обслуговування",
                    "support", "operator", "manager", "rude", "service"
            ),
            ComplaintCategory.PAYMENT, List.of(
                    "оплата", "картка", "платіж", "списали", "рахунок", "payment", "card", "invoice"
            ),
            ComplaintCategory.RETURN_OR_REFUND, List.of(
                    "повернення", "refund", "return", "гроші", "кошти", "не повернули", "обмін"
            ),
            ComplaintCategory.TECHNICAL_ISSUE, List.of(
                    "сайт", "додаток", "помилка", "не працює", "збій", "app", "site", "bug", "error"
            )
    );

    @Override
    public TextAnalysisResult analyze(String text) {
        String normalizedText = normalize(text);
        Sentiment sentiment = detectSentiment(normalizedText);
        ComplaintCategory category = detectCategory(normalizedText);
        double confidence = calculateConfidence(normalizedText, sentiment, category);
        return new TextAnalysisResult(sentiment, category, confidence);
    }

    private Sentiment detectSentiment(String text) {
        int positiveScore = countMatches(text, POSITIVE_WORDS);
        int negativeScore = countMatches(text, NEGATIVE_WORDS);

        if (positiveScore > negativeScore) {
            return Sentiment.POSITIVE;
        }
        if (negativeScore > positiveScore) {
            return Sentiment.NEGATIVE;
        }
        return Sentiment.NEUTRAL;
    }

    private ComplaintCategory detectCategory(String text) {
        EnumMap<ComplaintCategory, Integer> scores = new EnumMap<>(ComplaintCategory.class);
        CATEGORY_KEYWORDS.forEach((category, words) -> scores.put(category, countMatches(text, words)));

        return scores.entrySet().stream()
                .filter(entry -> entry.getValue() > 0)
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(ComplaintCategory.OTHER);
    }

    private double calculateConfidence(String text, Sentiment sentiment, ComplaintCategory category) {
        int sentimentMatches = sentiment == Sentiment.POSITIVE
                ? countMatches(text, POSITIVE_WORDS)
                : countMatches(text, NEGATIVE_WORDS);
        int categoryMatches = category == ComplaintCategory.OTHER
                ? 0
                : countMatches(text, CATEGORY_KEYWORDS.get(category));
        int totalSignals = sentimentMatches + categoryMatches;

        double confidence = Math.min(0.95, 0.45 + totalSignals * 0.12);
        return Math.round(confidence * 100.0) / 100.0;
    }

    private int countMatches(String text, List<String> words) {
        return (int) words.stream()
                .filter(text::contains)
                .count();
    }

    private String normalize(String text) {
        String lowered = text.toLowerCase(Locale.ROOT);
        return String.join(" ", Arrays.stream(lowered.split("\\s+")).toList());
    }
}
