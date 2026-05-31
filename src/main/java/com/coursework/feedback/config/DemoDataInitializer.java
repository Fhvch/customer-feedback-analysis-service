package com.coursework.feedback.config;

import com.coursework.feedback.domain.Review;
import com.coursework.feedback.repository.ReviewRepository;
import com.coursework.feedback.service.TextAnalysisResult;
import com.coursework.feedback.service.TextAnalysisService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DemoDataInitializer implements CommandLineRunner {

    private final ReviewRepository reviewRepository;
    private final TextAnalysisService textAnalysisService;

    public DemoDataInitializer(ReviewRepository reviewRepository, TextAnalysisService textAnalysisService) {
        this.reviewRepository = reviewRepository;
        this.textAnalysisService = textAnalysisService;
    }

    @Override
    public void run(String... args) {
        if (reviewRepository.count() > 0) {
            return;
        }

        List<DemoReview> demoReviews = List.of(
                new DemoReview(
                        "Олена",
                        "Замовлення прийшло швидко, упаковка ціла, товар повністю відповідає опису. Дуже задоволена сервісом.",
                        5
                ),
                new DemoReview(
                        "Андрій",
                        "Чудове обслуговування та оперативна доставка. Менеджер швидко відповів на всі запитання.",
                        5
                ),
                new DemoReview(
                        "Марина",
                        "Товар чудовий і повністю виправдав очікування. Єдиний мінус - доставка затрималася на два дні, але загальне враження залишилось позитивним.",
                        4
                ),
                new DemoReview(
                        "Сергій",
                        "Замовлення виконали, але доставка була довшою, ніж очікував. Середній рівень сервісу.",
                        3
                ),
                new DemoReview(
                        "Віктор",
                        "Доставка затрималась майже на тиждень. Довелося кілька разів звертатися в підтримку.",
                        2
                ),
                new DemoReview(
                        "Дмитро",
                        "Посилка не прийшла в обіцяний термін, підтримка не відповідала. Дуже розчарований.",
                        1
                ),
                new DemoReview(
                        "Ірина",
                        "Під час оплати карткою платіж не проходив, довелося повторювати оплату кілька разів.",
                        2
                ),
                new DemoReview(
                        "Наталія",
                        "Повернення коштів затримали, гроші не повернули у зазначений термін.",
                        1
                ),
                new DemoReview(
                        "Богдан",
                        "Додаток не працює після оновлення, постійно виникає помилка під час входу.",
                        2
                ),
                new DemoReview(
                        "Катерина",
                        "Асортимент магазину зручний, але хотілося б більше варіантів кольорів і розмірів.",
                        3
                ),
                new DemoReview(
                        "Павло",
                        "На коробці був дефект, товар виглядав пошкодженим, тому якість не відповідає очікуванням.",
                        2
                ),
                new DemoReview(
                        "Юлія",
                        "Оператор підтримки відповів грубо і не допоміг вирішити питання з моїм замовленням.",
                        1
                )
        );

        demoReviews.stream()
                .map(this::toReview)
                .forEach(reviewRepository::save);
    }

    private Review toReview(DemoReview demoReview) {
        TextAnalysisResult analysis = textAnalysisService.analyze(demoReview.text(), demoReview.rating());

        Review review = new Review();
        review.setCustomerName(demoReview.customerName());
        review.setText(demoReview.text());
        review.setRating(demoReview.rating());
        review.setSentiment(analysis.sentiment());
        review.setCategory(analysis.category());
        review.setConfidence(analysis.confidence());
        return review;
    }

    private record DemoReview(String customerName, String text, Integer rating) {
    }
}
