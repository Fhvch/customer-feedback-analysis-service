package com.coursework.feedback.repository;

import com.coursework.feedback.domain.ComplaintCategory;
import com.coursework.feedback.domain.Review;
import com.coursework.feedback.domain.Sentiment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findBySentiment(Sentiment sentiment);

    List<Review> findByCategory(ComplaintCategory category);
}
