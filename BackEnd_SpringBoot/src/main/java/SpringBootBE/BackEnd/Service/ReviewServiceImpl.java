package SpringBootBE.BackEnd.Service;

import SpringBootBE.BackEnd.model.Review;
import SpringBootBE.BackEnd.repository.ReviewRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;

    public ReviewServiceImpl(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    @Override
    public Review saveReview(Review review) {
        return reviewRepository.save(review);
    }

    @Override
    public List<Review> getReviewsByCourseId(Integer courseId) {
        return reviewRepository.findByCourseIdOrderByCreatedAtDesc(courseId);
    }

    @Override
    public Map<String, Object> getCourseRatingSummary(Integer courseId) {
        Double avgRating = reviewRepository.getAverageRatingByCourseId(courseId);
        Integer totalReviews = reviewRepository.countByCourseId(courseId);
        
        Map<String, Object> summary = new HashMap<>();
        summary.put("averageRating", avgRating != null ? Math.round(avgRating * 10.0) / 10.0 : 0.0);
        summary.put("totalReviews", totalReviews != null ? totalReviews : 0);
        
        return summary;
    }

    @Override
    public void deleteReview(Integer reviewId) {
        reviewRepository.deleteById(reviewId);
    }
}
