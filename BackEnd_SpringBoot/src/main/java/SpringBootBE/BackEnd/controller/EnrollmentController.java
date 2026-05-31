package SpringBootBE.BackEnd.controller;

import SpringBootBE.BackEnd.Service.CertificateService;
import SpringBootBE.BackEnd.Service.EnrollmentService;
import SpringBootBE.BackEnd.config.JwtTokenService;
import SpringBootBE.BackEnd.model.Enrollment;
import jakarta.transaction.Transactional;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/enrollments")
@CrossOrigin
@Transactional
public class EnrollmentController {

    private static final String MANUAL_CREATE_BLOCKED_MESSAGE = "Chỉ có thể tạo Enrollment từ thanh toán thành công.";

    private final EnrollmentService enrollmentService;
    private final CertificateService certificateService;
    private final JwtTokenService jwtTokenService;

    public EnrollmentController(EnrollmentService enrollmentService,
                                CertificateService certificateService,
                                JwtTokenService jwtTokenService) {
        this.enrollmentService  = enrollmentService;
        this.certificateService = certificateService;
        this.jwtTokenService    = jwtTokenService;
    }

    @GetMapping
    public ResponseEntity<?> getAllEnrollments(@RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        JwtTokenService.AuthPrincipal authPrincipal = requireAuthenticatedUser(authorizationHeader);
        if (authPrincipal == null) {
            return unauthorized("Token không hợp lệ hoặc đã hết hạn.");
        }
        if (!authPrincipal.isAdmin()) {
            return forbidden("Chỉ Admin được xem toàn bộ Enrollment.");
        }
        return ResponseEntity.ok(enrollmentService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getEnrollmentById(@RequestHeader(value = "Authorization", required = false) String authorizationHeader,
                                               @PathVariable Integer id) {
        JwtTokenService.AuthPrincipal authPrincipal = requireAuthenticatedUser(authorizationHeader);
        if (authPrincipal == null) {
            return unauthorized("Token không hợp lệ hoặc đã hết hạn.");
        }

        Enrollment enrollment = enrollmentService.findById(id);
        if (enrollment == null) {
            return ResponseEntity.notFound().build();
        }
        if (!canAccessEnrollment(authPrincipal, enrollment)) {
            return forbidden("Bạn không có quyền xem Enrollment này.");
        }
        return ResponseEntity.ok(enrollment);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getEnrollmentsByUser(@RequestHeader(value = "Authorization", required = false) String authorizationHeader,
                                                  @PathVariable Integer userId) {
        JwtTokenService.AuthPrincipal authPrincipal = requireAuthenticatedUser(authorizationHeader);
        if (authPrincipal == null) {
            return unauthorized("Token không hợp lệ hoặc đã hết hạn.");
        }
        if (!authPrincipal.isAdmin() && !Objects.equals(authPrincipal.userId(), userId)) {
            return forbidden("Bạn chỉ được xem Enrollment của chính mình.");
        }
        return ResponseEntity.ok(enrollmentService.findByUserId(userId));
    }

    @GetMapping("/course/{courseId}")
    public ResponseEntity<?> getEnrollmentsByCourse(@RequestHeader(value = "Authorization", required = false) String authorizationHeader,
                                                    @PathVariable Integer courseId) {
        JwtTokenService.AuthPrincipal authPrincipal = requireAuthenticatedUser(authorizationHeader);
        if (authPrincipal == null) {
            return unauthorized("Token không hợp lệ hoặc đã hết hạn.");
        }
        if (!authPrincipal.isAdmin()) {
            return forbidden("Chỉ Admin được xem Enrollment theo khóa học.");
        }
        return ResponseEntity.ok(enrollmentService.findByCourseId(courseId));
    }

    @GetMapping("/user/{userId}/course/{courseId}")
    public ResponseEntity<?> getEnrollmentByUserAndCourse(@RequestHeader(value = "Authorization", required = false) String authorizationHeader,
                                                          @PathVariable Integer userId,
                                                          @PathVariable Integer courseId) {
        JwtTokenService.AuthPrincipal authPrincipal = requireAuthenticatedUser(authorizationHeader);
        if (authPrincipal == null) {
            return unauthorized("Token không hợp lệ hoặc đã hết hạn.");
        }
        if (!authPrincipal.isAdmin() && !Objects.equals(authPrincipal.userId(), userId)) {
            return forbidden("Bạn chỉ được xem Enrollment của chính mình.");
        }

        Enrollment enrollment = enrollmentService.findByUserIdAndCourseId(userId, courseId);
        return enrollment != null ? ResponseEntity.ok(enrollment) : ResponseEntity.notFound().build();
    }

    // ---------------------------------------------------------------
    // Certificate download
    // ---------------------------------------------------------------
    @GetMapping("/{id}/certificate")
    public ResponseEntity<?> downloadCertificate(
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader,
            @PathVariable Integer id) {

        JwtTokenService.AuthPrincipal authPrincipal = requireAuthenticatedUser(authorizationHeader);
        if (authPrincipal == null) {
            return unauthorized("Token không hợp lệ hoặc đã hết hạn.");
        }

        Enrollment enrollment = enrollmentService.findById(id);
        if (enrollment == null) {
            return ResponseEntity.notFound().build();
        }
        if (!canAccessEnrollment(authPrincipal, enrollment)) {
            return forbidden("Bạn không có quyền tải chứng chỉ này.");
        }
        if (!"Completed".equalsIgnoreCase(enrollment.getCompletionStatus())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(errorBody("Bạn chưa hoàn thành khóa học này. Hoàn thành 100% bài học để nhận chứng chỉ."));
        }

        try {
            byte[] pdfBytes = certificateService.generateCertificatePdf(enrollment);
            String filename = "chung-chi-" + id + ".pdf";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDisposition(ContentDisposition.attachment().filename(filename).build());
            headers.setContentLength(pdfBytes.length);

            return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorBody("Không thể tạo chứng chỉ: " + e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createEnrollment() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorBody(MANUAL_CREATE_BLOCKED_MESSAGE));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateEnrollment(@RequestHeader(value = "Authorization", required = false) String authorizationHeader,
                                              @PathVariable Integer id,
                                              @Valid @RequestBody Enrollment enrollment) {
        JwtTokenService.AuthPrincipal authPrincipal = requireAuthenticatedUser(authorizationHeader);
        if (authPrincipal == null) {
            return unauthorized("Token không hợp lệ hoặc đã hết hạn.");
        }
        if (!authPrincipal.isAdmin()) {
            return forbidden("Chỉ Admin được cập nhật Enrollment.");
        }

        Enrollment existingEnrollment = enrollmentService.findById(id);
        if (existingEnrollment == null) {
            return ResponseEntity.notFound().build();
        }
        enrollment.setId(id);
        return ResponseEntity.ok(enrollmentService.update(enrollment));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteEnrollment(@RequestHeader(value = "Authorization", required = false) String authorizationHeader,
                                              @PathVariable Integer id) {
        JwtTokenService.AuthPrincipal authPrincipal = requireAuthenticatedUser(authorizationHeader);
        if (authPrincipal == null) {
            return unauthorized("Token không hợp lệ hoặc đã hết hạn.");
        }
        if (!authPrincipal.isAdmin()) {
            return forbidden("Chỉ Admin được xóa Enrollment.");
        }

        enrollmentService.delete(id);
        return ResponseEntity.ok().build();
    }

    private boolean canAccessEnrollment(JwtTokenService.AuthPrincipal authPrincipal, Enrollment enrollment) {
        if (authPrincipal.isAdmin()) {
            return true;
        }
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
