package SpringBootBE.BackEnd.Service;

import SpringBootBE.BackEnd.dto.CourseDTO;
import SpringBootBE.BackEnd.model.Course;
import SpringBootBE.BackEnd.repository.CourseRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;

    public CourseServiceImpl(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @Override
    public List<Course> findAll() {
        return courseRepository.findAll();
    }

    @Override
    public Course findById(Integer id) {
        return courseRepository.findById(id).orElse(null);
    }

    @Override
    public Course findByCourseName(String courseName) {
        return courseRepository.findByCourseName(courseName);
    }

    @Override
    public List<Course> findByCategoryId(Integer categoryId) {
        return courseRepository.findByCategoryId(categoryId);
    }

    @Override
    public Course save(Course course) {
        return courseRepository.save(course);
    }

    @Override
    public Course update(Course course) {
        return courseRepository.save(course);
    }

    @Override
    public void delete(Integer id) {
        courseRepository.deleteById(id);
    }

    @Override
    public List<CourseDTO> getAllCoursesWithEnrollmentCount() {
        return courseRepository.findAll().stream()
                .map(this::convertToCourseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public CourseDTO getCourseWithEnrollmentCount(Integer courseId) {
        Course course = courseRepository.findById(courseId).orElse(null);
        return course != null ? convertToCourseDTO(course) : null;
    }

    @Override
    public List<CourseDTO> getCoursesByCategoryWithEnrollmentCount(Integer categoryId) {
        return courseRepository.findByCategoryId(categoryId).stream()
                .map(this::convertToCourseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<CourseDTO> searchCoursesWithEnrollmentCount(Integer categoryId, String keyword, java.math.BigDecimal minPrice, java.math.BigDecimal maxPrice, String sortBy) {
        org.springframework.data.domain.Sort sort = org.springframework.data.domain.Sort.unsorted();
        if ("price_asc".equals(sortBy)) {
            sort = org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.ASC, "price");
        } else if ("price_desc".equals(sortBy)) {
            sort = org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "price");
        } else if ("newest".equals(sortBy)) {
            sort = org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "createdAt");
        }

        return courseRepository.searchCourses(categoryId, keyword, minPrice, maxPrice, sort).stream()
                .map(this::convertToCourseDTO)
                .collect(Collectors.toList());
    }

    /**
     * Helper method - convert Course entity to CourseDTO with enrollment count
     */
    private CourseDTO convertToCourseDTO(Course course) {
        Integer enrollmentCount = courseRepository.countEnrollmentsByCourseId(course.getId());
        
        return CourseDTO.builder()
                .id(course.getId())
                .courseName(course.getCourseName())
                .description(course.getDescription())
                .price(course.getPrice())
                .image(course.getImage())
                .createdAt(course.getCreatedAt())
                .categoryId(course.getCategory() != null ? course.getCategory().getId() : null)
                .categoryName(course.getCategory() != null ? course.getCategory().getCategoryName() : null)
                .enrollmentCount(enrollmentCount)
                .build();
    }
}


