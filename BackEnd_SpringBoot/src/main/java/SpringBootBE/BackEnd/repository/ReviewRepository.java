package SpringBootBE.BackEnd.repository;

import SpringBootBE.BackEnd.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Integer> {
    
    // Find all reviews for a specific course, ordered by newest first
    List<Review> findByCourseIdOrderByCreatedAtDesc(Integer courseId);
    
    // Calculate average rating for a course
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.course.id = :courseId")
    Double getAverageRatingByCourseId(@Param("courseId") Integer courseId);
    
    // Count total reviews for a course
    Integer countByCourseId(Integer courseId);
}
