package SpringBootBE.BackEnd.controller;

import SpringBootBE.BackEnd.Service.EnrollmentService;
import SpringBootBE.BackEnd.Service.LessonProgressService;
import SpringBootBE.BackEnd.config.JwtTokenService;
import SpringBootBE.BackEnd.model.Enrollment;
import SpringBootBE.BackEnd.model.LessonProgress;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/lesson-progress")
@CrossOrigin
@Transactional
public class LessonProgressController {

    private final LessonProgressService lessonProgressService;
    private final EnrollmentService enrollmentService;
    private final JwtTokenService jwtTokenService;

    public LessonProgressController(LessonProgressService lessonProgressService,
                                    EnrollmentService enrollmentService,
                                    JwtTokenService jwtTokenService) {
        this.lessonProgressService = lessonProgressService;
        this.enrollmentService = enrollmentService;
        this.jwtTokenService = jwtTokenService;
    }

    @GetMapping
    public ResponseEntity<?> getAllLessonProgresses(@RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        JwtTokenService.AuthPrincipal authPrincipal = requireAuthenticatedUser(authorizationHeader);
        if (authPrincipal == null) {
            return unauthorized("Token không hợp lệ hoặc đã hết hạn.");
        }
        if (!authPrincipal.isAdmin()) {
            return forbidden("Chỉ Admin được xem toàn bộ lesson progress.");
        }
        return ResponseEntity.ok(lessonProgressService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getLessonProgressById(@RequestHeader(value = "Authorization", required = false) String authorizationHeader,
                                                   @PathVariable Integer id) {
        JwtTokenService.AuthPrincipal authPrincipal = requireAuthenticatedUser(authorizationHeader);
        if (authPrincipal == null) {
            return unauthorized("Token không hợp lệ hoặc đã hết hạn.");
        }

        LessonProgress lessonProgress = lessonProgressService.findById(id);
        if (lessonProgress == null) {
            return ResponseEntity.notFound().build();
        }
        if (!canAccessEnrollmentId(authPrincipal, getEnrollmentId(lessonProgress))) {
            return forbidden("Bạn không có quyền xem lesson progress này.");
        }
        return ResponseEntity.ok(lessonProgress);
    }

    @GetMapping("/enrollment/{enrollmentId}")
    public ResponseEntity<?> getLessonProgressByEnrollment(@RequestHeader(value = "Authorization", required = false) String authorizationHeader,
                                                           @PathVariable Integer enrollmentId) {
        JwtTokenService.AuthPrincipal authPrincipal = requireAuthenticatedUser(authorizationHeader);
        if (authPrincipal == null) {
            return unauthorized("Token không hợp lệ hoặc đã hết hạn.");
        }
        if (!canAccessEnrollmentId(authPrincipal, enrollmentId)) {
            return forbidden("Bạn không có quyền xem tiến độ của enrollment này.");
        }
        return ResponseEntity.ok(lessonProgressService.findByEnrollmentId(enrollmentId));
    }

    @GetMapping("/enrollment/{enrollmentId}/lesson/{lessonId}")
    public ResponseEntity<?> getLessonProgressByEnrollmentAndLesson(@RequestHeader(value = "Authorization", required = false) String authorizationHeader,
                                                                    @PathVariable Integer enrollmentId,
                                                                    @PathVariable Integer lessonId) {
        JwtTokenService.AuthPrincipal authPrincipal = requireAuthenticatedUser(authorizationHeader);
        if (authPrincipal == null) {
            return unauthorized("Token không hợp lệ hoặc đã hết hạn.");
        }
        if (!canAccessEnrollmentId(authPrincipal, enrollmentId)) {
            return forbidden("Bạn không có quyền xem tiến độ của enrollment này.");
        }

        LessonProgress lessonProgress = lessonProgressService.findByEnrollmentIdAndLessonId(enrollmentId, lessonId);
        return lessonProgress != null ? ResponseEntity.ok(lessonProgress) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<?> createLessonProgress(@RequestHeader(value = "Authorization", required = false) String authorizationHeader,
                                                  @Valid @RequestBody LessonProgress lessonProgress) {
        JwtTokenService.AuthPrincipal authPrincipal = requireAuthenticatedUser(authorizationHeader);
        if (authPrincipal == null) {
            return unauthorized("Token không hợp lệ hoặc đã hết hạn.");
        }

        Integer enrollmentId = getEnrollmentId(lessonProgress);
        if (enrollmentId == null) {
            return badRequest("Lesson progress phải gắn với enrollment hợp lệ.");
        }
        if (!canAccessEnrollmentId(authPrincipal, enrollmentId)) {
            return forbidden("Bạn không có quyền tạo lesson progress cho enrollment này.");
        }
        return ResponseEntity.ok(lessonProgressService.save(lessonProgress));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateLessonProgress(@RequestHeader(value = "Authorization", required = false) String authorizationHeader,
                                                  @PathVariable Integer id,
                                                  @Valid @RequestBody LessonProgress lessonProgress) {
        JwtTokenService.AuthPrincipal authPrincipal = requireAuthenticatedUser(authorizationHeader);
        if (authPrincipal == null) {
            return unauthorized("Token không hợp lệ hoặc đã hết hạn.");
        }

        LessonProgress existingLessonProgress = lessonProgressService.findById(id);
        if (existingLessonProgress == null) {
            return ResponseEntity.notFound().build();
        }

        Integer targetEnrollmentId = getEnrollmentId(lessonProgress);
        if (targetEnrollmentId == null) {
            targetEnrollmentId = getEnrollmentId(existingLessonProgress);
            lessonProgress.setEnrollment(existingLessonProgress.getEnrollment());
        }
        if (lessonProgress.getLesson() == null) {
            lessonProgress.setLesson(existingLessonProgress.getLesson());
        }
        if (!canAccessEnrollmentId(authPrincipal, targetEnrollmentId)) {
            return forbidden("Bạn không có quyền cập nhật lesson progress này.");
        }

        lessonProgress.setId(id);
        return ResponseEntity.ok(lessonProgressService.update(lessonProgress));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteLessonProgress(@RequestHeader(value = "Authorization", required = false) String authorizationHeader,
                                                  @PathVariable Integer id) {
        JwtTokenService.AuthPrincipal authPrincipal = requireAuthenticatedUser(authorizationHeader);
        if (authPrincipal == null) {
            return unauthorized("Token không hợp lệ hoặc đã hết hạn.");
        }

        LessonProgress existingLessonProgress = lessonProgressService.findById(id);
        if (existingLessonProgress == null) {
            return ResponseEntity.notFound().build();
        }
        if (!canAccessEnrollmentId(authPrincipal, getEnrollmentId(existingLessonProgress))) {
            return forbidden("Bạn không có quyền xóa lesson progress này.");
        }

        lessonProgressService.delete(id);
        return ResponseEntity.ok().build();
    }

    private Integer getEnrollmentId(LessonProgress lessonProgress) {
        if (lessonProgress == null || lessonProgress.getEnrollment() == null) {
            return null;
        }
        return lessonProgress.getEnrollment().getId();
    }

    private boolean canAccessEnrollmentId(JwtTokenService.AuthPrincipal authPrincipal, Integer enrollmentId) {
        if (authPrincipal.isAdmin()) {
            return true;
        }
        if (enrollmentId == null) {
            return false;
        }

        Enrollment enrollment = enrollmentService.findById(enrollmentId);
        Integer ownerId = enrollment != null && enrollment.getUser() != null ? enrollment.getUser().getId() : null;
        return Objects.equals(authPrincipal.userId(), ownerId);
    }

    private JwtTokenService.AuthPrincipal requireAuthenticatedUser(String authorizationHeader) {
        try {
            return jwtTokenService.parseAuthorizationHeader(authorizationHeader);
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }

    private ResponseEntity<Map<String, Object>> badRequest(String message) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorBody(message));
    }

    private ResponseEntity<Map<String, Object>> unauthorized(String message) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorBody(message));
    }

    private ResponseEntity<Map<String, Object>> forbidden(String message) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorBody(message));
    }

    private Map<String, Object> errorBody(String message) {
        LinkedHashMap<String, Object> body = new LinkedHashMap<>();
        body.put("message", message);
        body.put("success", false);
        return body;
    }
}
