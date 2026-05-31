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
            "добре", "чудово", "чудовий", "чудова", "відмінно", "якісний", "якісна",
            "якісне", "швидко", "оперативно", "задоволений", "задоволена", "рекомендую",
            "приємно", "дякую", "класний", "супер", "ціла", "відповідає опису",
            "виправдав очікування", "позитивним", "позитивне", "позитивний",
            "загальне враження залишилось позитивним",
            "good", "great", "excellent", "fast", "recommend", "thanks", "perfect",
            "хорошо", "отлично", "быстро", "рекомендую", "спасибо"
    );

    private static final List<String> NEGATIVE_WORDS = List.of(
            "погано", "жахливо", "жахлива", "жахливий", "затримка", "затримкою",
            "затрималась", "затрималася", "затримався", "довго", "довше", "довгою",
            "зламаний", "зламана", "брак", "скарга", "незадоволений", "незадоволена",
            "розчарований", "розчарована", "розчарування", "повільно", "повільна",
            "повільний", "грубо", "проблема", "помилка", "не працює", "неякісний",
            "неякісна", "не повернули", "не прийшла", "не прийшло", "не відповіда",
            "довелося", "кілька разів", "обіцяний термін",
            "bad", "terrible", "delay", "delayed", "broken", "defect", "complaint",
            "problem", "error",
            "плохо", "ужасно", "задержка", "сломанный", "брак", "жалоба", "проблема"
    );

    private static final Map<ComplaintCategory, List<String>> CATEGORY_KEYWORDS = Map.of(
            ComplaintCategory.DELIVERY, List.of(
                    "доставка", "кур'єр", "курьер", "посилка", "замовлення не прийшло",
                    "не прийшла", "не прийшло", "затримка", "затримкою", "затрималась",
                    "затрималася", "shipping", "delivery", "courier", "parcel"
            ),
            ComplaintCategory.PRODUCT_QUALITY, List.of(
                    "якість", "якісний", "якісна", "товар", "упаковка", "брак",
                    "зламаний", "зламана", "дефект", "пошкоджений",
                    "quality", "broken", "defect", "damaged", "faulty"
            ),
            ComplaintCategory.CUSTOMER_SERVICE, List.of(
                    "підтримка", "оператор", "менеджер", "грубо", "сервіс",
                    "обслуговування", "не відповідала", "не відповідає", "звертатися",
                    "support", "operator", "manager", "rude", "service"
            ),
            ComplaintCategory.PAYMENT, List.of(
                    "оплата", "картка", "платіж", "списали", "рахунок",
                    "payment", "card", "invoice"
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
        return analyze(text, null);
    }

    @Override
    public TextAnalysisResult analyze(String text, Integer rating) {
        String normalizedText = normalize(text);
        int positiveScore = countMatches(normalizedText, POSITIVE_WORDS);
        int negativeScore = countMatches(normalizedText, NEGATIVE_WORDS);
        int textPositiveScore = positiveScore;
        int textNegativeScore = negativeScore;

        if (containsPositiveConclusion(normalizedText)) {
            positiveScore += 2;
        }

        if (textPositiveScore == textNegativeScore && rating != null && rating >= 4) {
            positiveScore++;
        } else if (textPositiveScore == textNegativeScore && rating != null && rating <= 2) {
            negativeScore++;
        }

        Sentiment sentiment = detectSentiment(positiveScore, negativeScore);
        ComplaintCategory category = detectCategory(normalizedText);
        double confidence = calculateConfidence(normalizedText, sentiment, category, positiveScore, negativeScore);
        return new TextAnalysisResult(sentiment, category, confidence);
    }

    private Sentiment detectSentiment(int positiveScore, int negativeScore) {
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

    private double calculateConfidence(
            String text,
            Sentiment sentiment,
            ComplaintCategory category,
            int positiveScore,
            int negativeScore
    ) {
        int sentimentMatches = sentiment == Sentiment.POSITIVE ? positiveScore : negativeScore;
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

    private boolean containsPositiveConclusion(String text) {
        int contrastIndex = Math.max(text.lastIndexOf("але"), text.lastIndexOf("однак"));
        if (contrastIndex < 0) {
            return false;
        }

        String conclusion = text.substring(contrastIndex);
        return countMatches(conclusion, POSITIVE_WORDS) > countMatches(conclusion, NEGATIVE_WORDS);
    }

    private String normalize(String text) {
        String lowered = text.toLowerCase(Locale.ROOT);
        return String.join(" ", Arrays.stream(lowered.split("\\s+")).toList());
    }
}
