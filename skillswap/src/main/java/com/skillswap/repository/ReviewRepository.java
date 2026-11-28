package com.skillswap.repository;

import com.skillswap.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    @Query("SELECT r FROM Review r JOIN FETCH r.reviewer JOIN FETCH r.reviewedUser JOIN FETCH r.exchange WHERE r.reviewedUser.id = :userId ORDER BY r.createdAt DESC")
    List<Review> findReceivedByUserId(@Param("userId") Long userId);

    @Query("SELECT r FROM Review r JOIN FETCH r.reviewer JOIN FETCH r.reviewedUser JOIN FETCH r.exchange WHERE r.reviewer.id = :userId ORDER BY r.createdAt DESC")
    List<Review> findGivenByUserId(@Param("userId") Long userId);

    boolean existsByExchangeIdAndReviewerId(Long exchangeId, Long reviewerId);

    @Query("SELECT COALESCE(AVG(r.rating), 0.0) FROM Review r WHERE r.reviewedUser.id = :userId")
    Double findAverageRatingByUserId(@Param("userId") Long userId);

    long countByReviewedUserId(Long userId);

    @Query("SELECT r FROM Review r JOIN FETCH r.reviewer JOIN FETCH r.reviewedUser WHERE r.exchange.id = :exchangeId ORDER BY r.createdAt DESC")
    List<Review> findByExchangeId(@Param("exchangeId") Long exchangeId);
}
