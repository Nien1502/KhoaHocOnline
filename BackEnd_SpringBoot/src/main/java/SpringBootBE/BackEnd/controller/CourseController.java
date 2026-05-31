package SpringBootBE.BackEnd.controller;

import SpringBootBE.BackEnd.Service.CourseService;
import SpringBootBE.BackEnd.dto.CourseDTO;
import SpringBootBE.BackEnd.model.Course;
import jakarta.transaction.Transactional;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/courses")
@CrossOrigin
@Transactional
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public ResponseEntity<List<Course>> getAllCourses() {
        return ResponseEntity.ok(courseService.findAll());
    }

    /**
     * API mới - Lấy tất cả khóa học với số lượng học viên (Social Proof)
     */
    @GetMapping("/with-enrollment-count")
    public ResponseEntity<List<CourseDTO>> getAllCoursesWithEnrollmentCount() {
        return ResponseEntity.ok(courseService.getAllCoursesWithEnrollmentCount());
    }

    @GetMapping("/search")
    public ResponseEntity<List<CourseDTO>> searchCourses(
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) java.math.BigDecimal minPrice,
            @RequestParam(required = false) java.math.BigDecimal maxPrice,
            @RequestParam(required = false) String sortBy) {
        return ResponseEntity.ok(courseService.searchCoursesWithEnrollmentCount(categoryId, keyword, minPrice, maxPrice, sortBy));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Course> getCourseById(@PathVariable Integer id) {
        Course course = courseService.findById(id);
        return course != null ? ResponseEntity.ok(course) : ResponseEntity.notFound().build();
    }

    /**
     * API mới - Lấy chi tiết khóa học với số lượng học viên (Social Proof)
     */
    @GetMapping("/{id}/with-enrollment-count")
    public ResponseEntity<CourseDTO> getCourseWithEnrollmentCount(@PathVariable Integer id) {
        CourseDTO courseDTO = courseService.getCourseWithEnrollmentCount(id);
        return courseDTO != null ? ResponseEntity.ok(courseDTO) : ResponseEntity.notFound().build();
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<Course>> getCoursesByCategory(@PathVariable Integer categoryId) {
        return ResponseEntity.ok(courseService.findByCategoryId(categoryId));
    }

    /**
     * API mới - Lấy danh sách khóa theo danh mục với số lượng học viên (Social Proof)
     */
    @GetMapping("/category/{categoryId}/with-enrollment-count")
    public ResponseEntity<List<CourseDTO>> getCoursesByCategoryWithEnrollmentCount(@PathVariable Integer categoryId) {
        return ResponseEntity.ok(courseService.getCoursesByCategoryWithEnrollmentCount(categoryId));
    }

    @PostMapping
    public ResponseEntity<Course> createCourse(@Valid @RequestBody Course course) {
        return ResponseEntity.ok(courseService.save(course));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Course> updateCourse(@PathVariable Integer id, @Valid @RequestBody Course course) {
        Course existingCourse = courseService.findById(id);
        if (existingCourse != null) {
            course.setId(id);
            return ResponseEntity.ok(courseService.update(course));
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourse(@PathVariable Integer id) {
        courseService.delete(id);
        return ResponseEntity.ok().build();
    }
}

