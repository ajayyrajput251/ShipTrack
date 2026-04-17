package com.learning.ratingservice.service;

import com.learning.ratingservice.dto.RatingRequest;
import com.learning.ratingservice.dto.RatingResponse;
import com.learning.ratingservice.dto.RatingStatsResponse;
import com.learning.ratingservice.model.Rating;
import com.learning.ratingservice.repository.RatingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RatingService {

    private static final Logger log = LoggerFactory.getLogger(RatingService.class);

    private final RatingRepository ratingRepository;

    public RatingService(RatingRepository ratingRepository) {
        this.ratingRepository = ratingRepository;
    }

    public RatingResponse submitRating(RatingRequest request) {
        if (request.getStars() < 1 || request.getStars() > 5) {
            throw new RuntimeException("Stars must be between 1 and 5");
        }

        if (ratingRepository.existsByOrderId(request.getOrderId())) {
            throw new RuntimeException("Rating already exists for orderId: " + request.getOrderId());
        }

        Rating rating = new Rating(request.getOrderId(), request.getStars(), request.getComment());
        ratingRepository.save(rating);
        log.info("Rating submitted for orderId={}, stars={}", request.getOrderId(), request.getStars());

        return toResponse(rating);
    }

    public RatingResponse getRatingByOrderId(Long orderId) {
        Rating rating = ratingRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Rating not found for orderId: " + orderId));
        return toResponse(rating);
    }

    public List<RatingResponse> getAllRatings() {
        return ratingRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public RatingStatsResponse getRatingStats() {
        List<Rating> ratings = ratingRepository.findAll();

        long totalRatings = ratings.size();
        double averageStars = ratings.stream()
                .mapToInt(Rating::getStars)
                .average()
                .orElse(0.0);

        long fiveStarCount = ratings.stream().filter(r -> r.getStars() == 5).count();
        long fourStarCount = ratings.stream().filter(r -> r.getStars() == 4).count();
        long threeStarCount = ratings.stream().filter(r -> r.getStars() == 3).count();
        long twoStarCount = ratings.stream().filter(r -> r.getStars() == 2).count();
        long oneStarCount = ratings.stream().filter(r -> r.getStars() == 1).count();

        log.info("Rating stats computed: total={}, average={}", totalRatings, averageStars);

        return new RatingStatsResponse(totalRatings, averageStars, fiveStarCount, fourStarCount,
                threeStarCount, twoStarCount, oneStarCount);
    }

    private RatingResponse toResponse(Rating rating) {
        return new RatingResponse(
                rating.getId(),
                rating.getOrderId(),
                rating.getStars(),
                rating.getComment(),
                rating.getCreatedAt()
        );
    }
}
