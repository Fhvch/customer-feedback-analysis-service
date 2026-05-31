const API_URL = '/api/reviews';

const labels = {
    sentiment: {
        POSITIVE: 'Позитивний',
        NEUTRAL: 'Нейтральний',
        NEGATIVE: 'Негативний'
    },
    category: {
        DELIVERY: 'Доставка',
        PRODUCT_QUALITY: 'Якість товару',
        CUSTOMER_SERVICE: 'Обслуговування',
        PAYMENT: 'Оплата',
        RETURN_OR_REFUND: 'Повернення',
        TECHNICAL_ISSUE: 'Технічна проблема',
        OTHER: 'Інше'
    }
};

const reviewForm = document.querySelector('#reviewForm');
const reviewsList = document.querySelector('#reviewsList');
const reviewTemplate = document.querySelector('#reviewTemplate');
const formMessage = document.querySelector('#formMessage');
const sentimentFilter = document.querySelector('#sentimentFilter');
const categoryFilter = document.querySelector('#categoryFilter');
const refreshButton = document.querySelector('#refreshButton');
const activeFilterText = document.querySelector('#activeFilterText');
const categoryBars = document.querySelector('#categoryBars');
const dominantCategory = document.querySelector('#dominantCategory');

reviewForm.addEventListener('submit', async (event) => {
    event.preventDefault();
    setMessage('Аналізую відгук...', '');

    const formData = new FormData(reviewForm);
    const rating = formData.get('rating');
    const payload = {
        customerName: formData.get('customerName') || null,
        text: formData.get('text'),
        rating: rating ? Number(rating) : null
    };

    try {
        const response = await fetch(API_URL, {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify(payload)
        });

        if (!response.ok) {
            const error = await response.json();
            throw new Error(error.error || 'Не вдалося створити відгук');
        }

        reviewForm.reset();
        setMessage('Відгук додано та проаналізовано.', 'success');
        await refreshData();
    } catch (error) {
        setMessage(error.message, 'error');
    }
});

sentimentFilter.addEventListener('change', () => {
    if (sentimentFilter.value) {
        categoryFilter.value = '';
    }
    loadReviews();
});

categoryFilter.addEventListener('change', () => {
    if (categoryFilter.value) {
        sentimentFilter.value = '';
    }
    loadReviews();
});

refreshButton.addEventListener('click', refreshData);

async function refreshData() {
    await Promise.all([loadReviews(), loadStatistics()]);
}

async function loadReviews() {
    reviewsList.innerHTML = '<div class="empty-state">Завантаження відгуків...</div>';
    updateActiveFilterText();

    try {
        const response = await fetch(buildReviewsUrl());
        if (!response.ok) {
            throw new Error('Не вдалося завантажити відгуки');
        }

        const reviews = await response.json();
        renderReviews(reviews);
    } catch (error) {
        reviewsList.innerHTML = `<div class="empty-state">${error.message}</div>`;
    }
}

async function loadStatistics() {
    const response = await fetch(`${API_URL}/statistics`);
    if (!response.ok) {
        return;
    }

    const statistics = await response.json();
    const sentiment = statistics.sentimentDistribution;

    document.querySelector('#totalReviews').textContent = statistics.totalReviews;
    document.querySelector('#averageRating').textContent = Number(statistics.averageRating).toFixed(2);
    document.querySelector('#positiveCount').textContent = sentiment.POSITIVE || 0;
    document.querySelector('#neutralCount').textContent = sentiment.NEUTRAL || 0;
    document.querySelector('#negativeCount').textContent = sentiment.NEGATIVE || 0;

    updatePercent('#positivePercent', sentiment.POSITIVE, statistics.totalReviews);
    updatePercent('#neutralPercent', sentiment.NEUTRAL, statistics.totalReviews);
    updatePercent('#negativePercent', sentiment.NEGATIVE, statistics.totalReviews);
    renderCategoryBars(statistics.categoryDistribution, statistics.totalReviews);
}

async function deleteReview(id) {
    if (!confirm('Видалити цей відгук?')) {
        return;
    }

    const response = await fetch(`${API_URL}/${id}`, {method: 'DELETE'});
    if (!response.ok) {
        setMessage('Не вдалося видалити відгук.', 'error');
        return;
    }

    setMessage('Відгук видалено.', 'success');
    await refreshData();
}

function buildReviewsUrl() {
    if (sentimentFilter.value) {
        return `${API_URL}/sentiment/${sentimentFilter.value}`;
    }
    if (categoryFilter.value) {
        return `${API_URL}/category/${categoryFilter.value}`;
    }
    return API_URL;
}

function renderReviews(reviews) {
    reviewsList.innerHTML = '';

    if (reviews.length === 0) {
        reviewsList.innerHTML = '<div class="empty-state">Поки що немає відгуків. Додай перший через форму зліва.</div>';
        return;
    }

    reviews
        .slice()
        .sort((first, second) => second.id - first.id)
        .forEach((review) => reviewsList.appendChild(createReviewElement(review)));
}

function createReviewElement(review) {
    const element = reviewTemplate.content.firstElementChild.cloneNode(true);
    const sentimentBadge = element.querySelector('.sentiment-badge');

    element.querySelector('.review-customer').textContent = review.customerName || 'Анонімний клієнт';
    element.querySelector('.review-date').textContent = formatDate(review.createdAt);
    element.querySelector('.review-text').textContent = review.text;
    element.querySelector('.review-rating').textContent = review.rating ? `Оцінка: ${review.rating}/5` : 'Без оцінки';
    element.querySelector('.review-confidence').textContent = `Впевненість: ${Math.round(review.confidence * 100)}%`;
    element.querySelector('.delete-button').addEventListener('click', () => deleteReview(review.id));

    sentimentBadge.textContent = labels.sentiment[review.sentiment] || review.sentiment;
    sentimentBadge.classList.add(`badge-${review.sentiment.toLowerCase()}`);

    element.querySelector('.category-badge').textContent = labels.category[review.category] || review.category;
    return element;
}

function renderCategoryBars(distribution, totalReviews) {
    categoryBars.innerHTML = '';

    const entries = Object.entries(distribution)
        .sort((first, second) => second[1] - first[1]);
    const topEntry = entries.find((entry) => entry[1] > 0);

    dominantCategory.textContent = topEntry
        ? `Найчастіше: ${labels.category[topEntry[0]]}`
        : 'Немає даних';

    entries.forEach(([category, count]) => {
        const percent = totalReviews ? Math.round((count / totalReviews) * 100) : 0;
        const item = document.createElement('div');
        item.className = 'category-bar';
        item.innerHTML = `
            <div class="category-bar-top">
                <span>${labels.category[category] || category}</span>
                <strong>${count}</strong>
            </div>
            <div class="category-bar-track">
                <div class="category-bar-fill" style="width: ${percent}%"></div>
            </div>
        `;
        categoryBars.appendChild(item);
    });
}

function updateActiveFilterText() {
    if (sentimentFilter.value) {
        activeFilterText.textContent = `Фільтр: ${labels.sentiment[sentimentFilter.value]}`;
        return;
    }
    if (categoryFilter.value) {
        activeFilterText.textContent = `Фільтр: ${labels.category[categoryFilter.value]}`;
        return;
    }
    activeFilterText.textContent = 'Показано всі записи';
}

function updatePercent(selector, value, total) {
    const percent = total ? Math.round(((value || 0) / total) * 100) : 0;
    document.querySelector(selector).textContent = `${percent}%`;
}

function formatDate(value) {
    if (!value) {
        return '';
    }
    return new Intl.DateTimeFormat('uk-UA', {
        dateStyle: 'short',
        timeStyle: 'short'
    }).format(new Date(value));
}

function setMessage(message, type) {
    formMessage.textContent = message;
    formMessage.className = `form-message ${type}`;
}

refreshData();
