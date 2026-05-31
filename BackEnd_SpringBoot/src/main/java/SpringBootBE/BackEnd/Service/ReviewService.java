package SpringBootBE.BackEnd.Service;

import SpringBootBE.BackEnd.model.Review;
import java.util.List;
import java.util.Map;

public interface ReviewService {
    Review saveReview(Review review);
    List<Review> getReviewsByCourseId(Integer courseId);
    Map<String, Object> getCourseRatingSummary(Integer courseId);
    void deleteReview(Integer reviewId);
}
