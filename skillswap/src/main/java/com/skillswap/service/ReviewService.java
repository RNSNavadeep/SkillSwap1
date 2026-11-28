package com.skillswap.service;

import com.skillswap.dto.ReviewForm;
import com.skillswap.entity.Exchange;
import com.skillswap.entity.Review;
import com.skillswap.entity.User;
import com.skillswap.enums.ExchangeStatus;
import com.skillswap.enums.NotificationType;
import com.skillswap.exception.BusinessValidationException;
import com.skillswap.exception.ResourceNotFoundException;
import com.skillswap.exception.UnauthorizedActionException;
import com.skillswap.repository.ExchangeRepository;
import com.skillswap.repository.ReviewRepository;
import com.skillswap.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ExchangeRepository exchangeRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public ReviewService(ReviewRepository reviewRepository,
                         ExchangeRepository exchangeRepository,
                         UserRepository userRepository,
                         NotificationService notificationService) {
        this.reviewRepository = reviewRepository;
        this.exchangeRepository = exchangeRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public List<Review> getReviewsReceived(Long userId) {
        return reviewRepository.findReceivedByUserId(userId);
    }

    @Transactional(readOnly = true)
    public List<Review> getReviewsGiven(Long userId) {
        return reviewRepository.findGivenByUserId(userId);
    }

    @Transactional(readOnly = true)
    public List<Exchange> getReviewableCompletedExchanges(Long userId) {
        return exchangeRepository.findByParticipantIdAndStatuses(userId, List.of(ExchangeStatus.COMPLETED))
                .stream()
                .filter(ex -> !reviewRepository.existsByExchangeIdAndReviewerId(ex.getId(), userId))
                .toList();
    }

    @Transactional
    public Review submitReview(Long currentUserId, ReviewForm form) {
        Exchange exchange = exchangeRepository.findByIdWithParticipants(form.getExchangeId())
                .orElseThrow(() -> new ResourceNotFoundException("Exchange not found."));

        if (!exchange.isParticipant(currentUserId)) {
            throw new UnauthorizedActionException("Only exchange participants can submit a review.");
        }
        if (exchange.getStatus() != ExchangeStatus.COMPLETED) {
            throw new BusinessValidationException("Only completed exchanges can be reviewed.");
        }
        if (reviewRepository.existsByExchangeIdAndReviewerId(exchange.getId(), currentUserId)) {
            throw new BusinessValidationException("You have already reviewed this exchange.");
        }

        User reviewer = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        User reviewedUser = exchange.getOtherParticipant(currentUserId);

        Review review = new Review();
        review.setExchange(exchange);
        review.setReviewer(reviewer);
        review.setReviewedUser(reviewedUser);
        review.setRating(form.getRating());
        review.setComment(form.getComment().trim());

        Review saved = reviewRepository.save(review);

        notificationService.notify(
                reviewedUser,
                NotificationType.REVIEW_RECEIVED,
                "New " + form.getRating() + "-Star Review from " + reviewer.getFullName(),
                reviewer.getFullName() + " reviewed your completed exchange ("
                        + exchange.getInitiatorTeachSkillName() + " ↔ " + exchange.getPartnerTeachSkillName() + ").",
                "/reviews"
        );

        return saved;
    }
}
