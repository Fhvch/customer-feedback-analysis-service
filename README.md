# Customer Feedback Service

Java/Spring Boot мікросервіс для збору та аналізу відгуків клієнтів.

## Можливості

- створення та збереження відгуків клієнтів;
- автоматичне визначення тональності тексту: `POSITIVE`, `NEUTRAL`, `NEGATIVE`;
- автоматичне визначення категорії скарги: доставка, якість товару, обслуговування, оплата, повернення, технічна проблема або інше;
- перегляд усіх відгуків;
- фільтрація за тональністю та категорією;
- агрегована статистика;
- веб-інтерфейс для додавання, перегляду, фільтрації та видалення відгуків;
- автоматичне створення демонстраційних відгуків після запуску;
- Swagger UI для тестування REST API;
- in-memory H2 база даних для простого запуску курсового проєкту.

## Технології

- Java 17
- Spring Boot 3
- Spring Web
- Spring Data JPA
- H2 Database
- Bean Validation
- OpenAPI/Swagger
- JUnit 5

## Запуск

Потрібні JDK 17+ та Maven.

```bash
mvn spring-boot:run
```

Після запуску:

- Web UI: `http://localhost:8080/`
- API: `http://localhost:8080/api/reviews`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- H2 Console: `http://localhost:8080/h2-console`

Параметри H2:

- JDBC URL: `jdbc:h2:mem:feedbackdb`
- User Name: `sa`
- Password: порожній

## Приклад запиту

```http
POST /api/reviews
Content-Type: application/json

{
  "customerName": "Олена",
  "text": "Доставка була жахлива, посилка прийшла із затримкою",
  "rating": 2
}
```

Приклад відповіді:

```json
{
  "id": 1,
  "customerName": "Олена",
  "text": "Доставка була жахлива, посилка прийшла із затримкою",
  "rating": 2,
  "sentiment": "NEGATIVE",
  "category": "DELIVERY",
  "confidence": 0.81,
  "createdAt": "2026-05-31T12:00:00"
}
```

## Основні endpoints

| Method | URL | Опис |
| --- | --- | --- |
| `POST` | `/api/reviews` | Створити відгук |
| `GET` | `/api/reviews` | Отримати всі відгуки |
| `GET` | `/api/reviews/{id}` | Отримати відгук за id |
| `GET` | `/api/reviews/sentiment/{sentiment}` | Фільтр за тональністю |
| `GET` | `/api/reviews/category/{category}` | Фільтр за категорією |
| `GET` | `/api/reviews/statistics` | Статистика |
| `DELETE` | `/api/reviews/{id}` | Видалити відгук |

## Перевірка

```bash
mvn test
```

## Примітка щодо аналізу тексту

Для курсової роботи використано локальний словниковий алгоритм. Він не потребує зовнішніх API, тому сервіс можна запускати офлайн. Алгоритм можна розширити новими словами або замінити на ML/NLP модель без зміни REST API.
