# Архітектура мікросервісу

## Призначення

`Customer Feedback Service` приймає відгуки клієнтів через REST API, аналізує текст відгуку, визначає тональність і категорію скарги, після чого зберігає результат у базі даних.

## Основні шари

- `controller` - REST endpoints для роботи з відгуками.
- `service` - бізнес-логіка створення, пошуку, видалення та аналізу відгуків.
- `repository` - доступ до бази даних через Spring Data JPA.
- `domain` - JPA-сутність `Review` та enum-и `Sentiment`, `ComplaintCategory`.
- `dto` - об'єкти запитів і відповідей API.
- `exception` - централізована обробка помилок.

## Алгоритм аналізу

1. Користувач надсилає текст відгуку.
2. Сервіс приводить текст до нижнього регістру.
3. Сервіс шукає збіги зі словниками позитивних і негативних слів.
4. Якщо позитивних сигналів більше - тональність `POSITIVE`.
5. Якщо негативних сигналів більше - тональність `NEGATIVE`.
6. Якщо кількість сигналів однакова або сигналів немає - тональність `NEUTRAL`.
7. Окремо перевіряються словники категорій скарг.
8. Результат зберігається разом із текстом відгуку.

## Категорії скарг

- `DELIVERY` - доставка.
- `PRODUCT_QUALITY` - якість товару.
- `CUSTOMER_SERVICE` - обслуговування клієнтів.
- `PAYMENT` - оплата.
- `RETURN_OR_REFUND` - повернення або компенсація.
- `TECHNICAL_ISSUE` - технічна проблема.
- `OTHER` - інше.

## Схема взаємодії

```mermaid
flowchart LR
    Client["Client / Swagger / Postman"] --> Controller["ReviewController"]
    Controller --> Service["ReviewService"]
    Service --> Analyzer["KeywordTextAnalysisService"]
    Service --> Repository["ReviewRepository"]
    Repository --> Database["H2 Database"]
```

## Модель даних

```mermaid
classDiagram
    class Review {
        Long id
        String customerName
        String text
        Integer rating
        Sentiment sentiment
        ComplaintCategory category
        double confidence
        LocalDateTime createdAt
    }

    class Sentiment {
        POSITIVE
        NEUTRAL
        NEGATIVE
    }

    class ComplaintCategory {
        DELIVERY
        PRODUCT_QUALITY
        CUSTOMER_SERVICE
        PAYMENT
        RETURN_OR_REFUND
        TECHNICAL_ISSUE
        OTHER
    }

    Review --> Sentiment
    Review --> ComplaintCategory
```
