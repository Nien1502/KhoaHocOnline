package SpringBootBE.BackEnd.Service;

import SpringBootBE.BackEnd.dto.CourseDTO;
import SpringBootBE.BackEnd.model.Course;
import java.util.List;

public interface CourseService {
    List<Course> findAll();
    Course findById(Integer id);
    Course findByCourseName(String courseName);
    List<Course> findByCategoryId(Integer categoryId);
    Course save(Course course);
    Course update(Course course);
    void delete(Integer id);
    
    /**
     * Lấy danh sách khóa học với số lượng học viên (Social Proof)
     */
    List<CourseDTO> getAllCoursesWithEnrollmentCount();
    
    /**
     * Lấy chi tiết khóa học với số lượng học viên (Social Proof)
     */
    CourseDTO getCourseWithEnrollmentCount(Integer courseId);
    
    /**
     * Lấy danh sách khóa theo danh mục với số lượng học viên (Social Proof)
     */
    List<CourseDTO> getCoursesByCategoryWithEnrollmentCount(Integer categoryId);

    /**
     * Tìm kiếm và lọc khóa học nâng cao
     */
    List<CourseDTO> searchCoursesWithEnrollmentCount(Integer categoryId, String keyword, java.math.BigDecimal minPrice, java.math.BigDecimal maxPrice, String sortBy);
}


