package SpringBootBE.BackEnd.repository;

import SpringBootBE.BackEnd.model.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course, Integer> {
    List<Course> findByCategoryId(Integer categoryId);
    Course findByCourseName(String courseName);
    
    /**
     * Query để lấy số lượng học viên đã đăng ký cho một khóa học
     * Dùng cho Social Proof
     */
    @Query(value = "SELECT COUNT(*) FROM enrollment WHERE CourseID = :courseId", nativeQuery = true)
    Integer countEnrollmentsByCourseId(@Param("courseId") Integer courseId);

    @Query("SELECT c FROM Course c WHERE " +
           "(:categoryId IS NULL OR c.category.id = :categoryId) AND " +
           "(:keyword IS NULL OR LOWER(c.courseName) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "(:minPrice IS NULL OR c.price >= :minPrice) AND " +
           "(:maxPrice IS NULL OR c.price <= :maxPrice)")
    List<Course> searchCourses(@Param("categoryId") Integer categoryId,
                               @Param("keyword") String keyword,
                               @Param("minPrice") java.math.BigDecimal minPrice,
                               @Param("maxPrice") java.math.BigDecimal maxPrice,
                               org.springframework.data.domain.Sort sort);
}


