package SpringBootBE.BackEnd.controller;

import SpringBootBE.BackEnd.Service.CourseService;
import SpringBootBE.BackEnd.Service.EnrollmentService;
import SpringBootBE.BackEnd.Service.LessonService;
import SpringBootBE.BackEnd.config.JwtTokenService;
import SpringBootBE.BackEnd.model.Lesson;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Portal dành riêng cho giảng viên (Teacher).
 * Teacher có thể xem tất cả khóa học và quản lý bài học (thêm / sửa / xóa lesson).
 * Teacher cũng có thể xem danh sách học viên đã đăng ký từng khóa học.
 */
@RestController
@RequestMapping("/api/teacher")
@CrossOrigin
@Transactional
public class TeacherController {

    private final CourseService courseService;
    private final LessonService lessonService;
    private final EnrollmentService enrollmentService;
    private final JwtTokenService jwtTokenService;

    public TeacherController(CourseService courseService,
                             LessonService lessonService,
                             EnrollmentService enrollmentService,
                             JwtTokenService jwtTokenService) {
        this.courseService     = courseService;
        this.lessonService     = lessonService;
        this.enrollmentService = enrollmentService;
        this.jwtTokenService   = jwtTokenService;
    }

    // ------------------------------------------------------------------
    // 1. Xem danh sách tất cả khóa học
    // ------------------------------------------------------------------
    @GetMapping("/courses")
    public ResponseEntity<?> getAllCourses(
            @RequestHeader(value = "Authorization", required = false) String auth) {
        JwtTokenService.AuthPrincipal p = requireTeacherOrAdmin(auth);
        if (p == null) return unauthorized("Yêu cầu tài khoản Teacher hoặc Admin.");
        return ResponseEntity.ok(courseService.findAll());
    }

    // ------------------------------------------------------------------
    // 2. Danh sách bài học của một khóa
    // ------------------------------------------------------------------
    @GetMapping("/courses/{courseId}/lessons")
    public ResponseEntity<?> getLessons(
            @RequestHeader(value = "Authorization", required = false) String auth,
            @PathVariable Integer courseId) {
        JwtTokenService.AuthPrincipal p = requireTeacherOrAdmin(auth);
        if (p == null) return unauthorized("Yêu cầu tài khoản Teacher hoặc Admin.");
        return ResponseEntity.ok(lessonService.findByCourseId(courseId));
    }

    // ------------------------------------------------------------------
    // 3. Thêm bài học mới
    // ------------------------------------------------------------------
    @PostMapping("/lessons")
    public ResponseEntity<?> createLesson(
            @RequestHeader(value = "Authorization", required = false) String auth,
            @Valid @RequestBody Lesson lesson) {
        JwtTokenService.AuthPrincipal p = requireTeacherOrAdmin(auth);
        if (p == null) return unauthorized("Yêu cầu tài khoản Teacher hoặc Admin.");
        try {
            Lesson saved = lessonService.save(lesson);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(errorBody(e.getMessage()));
        }
    }

    // ------------------------------------------------------------------
    // 4. Cập nhật bài học
    // ------------------------------------------------------------------
    @PutMapping("/lessons/{id}")
    public ResponseEntity<?> updateLesson(
            @RequestHeader(value = "Authorization", required = false) String auth,
            @PathVariable Integer id,
            @Valid @RequestBody Lesson lesson) {
        JwtTokenService.AuthPrincipal p = requireTeacherOrAdmin(auth);
        if (p == null) return unauthorized("Yêu cầu tài khoản Teacher hoặc Admin.");
        lesson.setId(id);
        try {
            return ResponseEntity.ok(lessonService.update(lesson));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(errorBody(e.getMessage()));
        }
    }

    // ------------------------------------------------------------------
    // 5. Xóa bài học
    // ------------------------------------------------------------------
    @DeleteMapping("/lessons/{id}")
    public ResponseEntity<?> deleteLesson(
            @RequestHeader(value = "Authorization", required = false) String auth,
            @PathVariable Integer id) {
        JwtTokenService.AuthPrincipal p = requireTeacherOrAdmin(auth);
        if (p == null) return unauthorized("Yêu cầu tài khoản Teacher hoặc Admin.");
        lessonService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Đã xóa bài học."));
    }

    // ------------------------------------------------------------------
    // 6. Danh sách học viên đã đăng ký theo khóa học
    // ------------------------------------------------------------------
    @GetMapping("/courses/{courseId}/students")
    public ResponseEntity<?> getStudents(
            @RequestHeader(value = "Authorization", required = false) String auth,
            @PathVariable Integer courseId) {
        JwtTokenService.AuthPrincipal p = requireTeacherOrAdmin(auth);
        if (p == null) return unauthorized("Yêu cầu tài khoản Teacher hoặc Admin.");
        return ResponseEntity.ok(enrollmentService.findByCourseId(courseId));
    }

    // ------------------------------------------------------------------
    // 7. Thống kê nhanh cho giảng viên
    // ------------------------------------------------------------------
    @GetMapping("/stats")
    public ResponseEntity<?> getStats(
            @RequestHeader(value = "Authorization", required = false) String auth) {
        JwtTokenService.AuthPrincipal p = requireTeacherOrAdmin(auth);
        if (p == null) return unauthorized("Yêu cầu tài khoản Teacher hoặc Admin.");

        int totalCourses = courseService.findAll().size();
        int totalLessons = lessonService.findAll().size();
        int totalEnrollments = enrollmentService.findAll().size();

        LinkedHashMap<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalCourses", totalCourses);
        stats.put("totalLessons", totalLessons);
        stats.put("totalEnrollments", totalEnrollments);
        return ResponseEntity.ok(stats);
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------
    private JwtTokenService.AuthPrincipal requireTeacherOrAdmin(String auth) {
        try {
            JwtTokenService.AuthPrincipal p = jwtTokenService.parseAuthorizationHeader(auth);
            if (p == null) return null;
            boolean ok = p.isAdmin() || p.isTeacher();
            return ok ? p : null;
        } catch (Exception e) {
            return null;
        }
    }

    private ResponseEntity<Map<String, Object>> unauthorized(String msg) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorBody(msg));
    }

    private Map<String, Object> errorBody(String msg) {
        LinkedHashMap<String, Object> m = new LinkedHashMap<>();
        m.put("message", msg);
        m.put("success", false);
        return m;
    }
}
