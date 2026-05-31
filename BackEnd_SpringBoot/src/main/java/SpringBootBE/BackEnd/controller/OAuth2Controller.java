package SpringBootBE.BackEnd.controller;

import SpringBootBE.BackEnd.Service.EmailService;
import SpringBootBE.BackEnd.config.JwtTokenService;
import SpringBootBE.BackEnd.model.Role;
import SpringBootBE.BackEnd.model.User;
import SpringBootBE.BackEnd.model.UserRole;
import SpringBootBE.BackEnd.repository.RoleRepository;
import SpringBootBE.BackEnd.repository.UserRepository;
import SpringBootBE.BackEnd.repository.UserRoleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Đăng nhập bằng Google (Google Identity Services).
 *
 * Flow:
 *  1. Frontend lấy credential (ID token) từ Google GIS button.
 *  2. Frontend gọi POST /api/auth/oauth2/google với body { "credential": "<id_token>" }
 *  3. Backend verify token với Google tokeninfo API.
 *  4. Tìm / tạo user, trả về JWT của hệ thống.
 *
 * Cấu hình: đặt GOOGLE_CLIENT_ID vào môi trường hoặc application.properties.
 */
@RestController
@RequestMapping("/api/auth/oauth2")
@CrossOrigin
@Transactional
public class OAuth2Controller {

    private static final Logger log = LoggerFactory.getLogger(OAuth2Controller.class);
    private static final String TOKENINFO_URL = "https://oauth2.googleapis.com/tokeninfo?id_token=";
    private static final String DEFAULT_ROLE   = "Student";

    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final RoleRepository roleRepository;
    private final JwtTokenService jwtTokenService;
    private final BCryptPasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final String googleClientId;
    private final HttpClient httpClient = HttpClient.newHttpClient();

    public OAuth2Controller(UserRepository userRepository,
                            UserRoleRepository userRoleRepository,
                            RoleRepository roleRepository,
                            JwtTokenService jwtTokenService,
                            BCryptPasswordEncoder passwordEncoder,
                            EmailService emailService,
                            @Value("${google.oauth2.client-id:YOUR_GOOGLE_CLIENT_ID}") String googleClientId) {
        this.userRepository     = userRepository;
        this.userRoleRepository = userRoleRepository;
        this.roleRepository     = roleRepository;
        this.jwtTokenService    = jwtTokenService;
        this.passwordEncoder    = passwordEncoder;
        this.emailService       = emailService;
        this.googleClientId     = googleClientId;
    }

    // ------------------------------------------------------------------
    // POST /api/auth/oauth2/google
    // ------------------------------------------------------------------
    @PostMapping("/google")
    public ResponseEntity<?> googleLogin(@RequestBody Map<String, String> body) {
        String credential = body == null ? null : body.get("credential");
        if (credential == null || credential.isBlank()) {
            return ResponseEntity.badRequest().body(errorBody("Thiếu Google credential."));
        }

        // 1. Verify token với Google
        GoogleTokenInfo info = verifyGoogleToken(credential);
        if (info == null || info.email() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(errorBody("Google credential không hợp lệ hoặc đã hết hạn."));
        }

        // Nếu có cấu hình Google Client ID thì kiểm tra aud
        if (!googleClientId.equals("YOUR_GOOGLE_CLIENT_ID") &&
            !googleClientId.isBlank() &&
            !googleClientId.equals(info.aud())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(errorBody("Credential không khớp Google Client ID đã cấu hình."));
        }

        // 2. Tìm hoặc tạo user
        String email = info.email().toLowerCase().trim();
        boolean isNewUser = false;
        User user = userRepository.findByEmail(email);

        if (user == null) {
            // Tạo tài khoản mới
            user = new User();
            user.setEmail(email);
            // Username = phần trước @ của email (nếu trùng, thêm suffix)
            String baseUsername = email.split("@")[0];
            String username = baseUsername;
            int suffix = 1;
            while (userRepository.findByUsername(username) != null) {
                username = baseUsername + suffix++;
            }
            user.setUsername(username);
            // Tên hiển thị từ Google (nếu có)
            if (info.name() != null && !info.name().isBlank()) {
                user.setUsername(info.name());
            }
            // Mật khẩu random (không dùng để login thường)
            user.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
            user.setStatus("Hoạt động");
            user.setCreateTime(LocalDateTime.now());
            user = userRepository.save(user);

            // Gán role Student
            Role studentRole = roleRepository.findByRoleNameIgnoreCase(DEFAULT_ROLE);
            if (studentRole != null) {
                UserRole ur = new UserRole();
                ur.setUser(user);
                ur.setRole(studentRole);
                userRoleRepository.save(ur);
            }
            isNewUser = true;
        }

        // 3. Lấy role của user
        var userRoles = userRoleRepository.findByUserId(user.getId());
        String roleName = "Student";
        if (!userRoles.isEmpty()) {
            roleName = userRoles.get(0).getRole().getRoleName();
        }

        // 4. Sinh JWT hệ thống
        String access = roleName.equalsIgnoreCase("Admin") ? "admin"
                      : roleName.equalsIgnoreCase("Teacher") ? "teacher"
                      : "student";
        JwtTokenService.TokenData tokenData = jwtTokenService.generateToken(
                user.getId(), user.getEmail(), roleName, access);

        // 5. Gửi email chào mừng (nếu user mới)
        if (isNewUser) {
            try { emailService.sendWelcomeEmail(email, user.getUsername()); }
            catch (Exception e) { log.warn("Không gửi được welcome email: {}", e.getMessage()); }
        }

        // 6. Trả response
        LinkedHashMap<String, Object> resp = new LinkedHashMap<>();
        resp.put("message", isNewUser ? "Tạo tài khoản Google thành công!" : "Đăng nhập Google thành công!");
        resp.put("token", tokenData.token());
        resp.put("tokenType", "Bearer");
        resp.put("expiresAt", tokenData.expiresAt());
        LinkedHashMap<String, Object> userInfo = new LinkedHashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("email", user.getEmail());
        userInfo.put("username", user.getUsername());
        userInfo.put("role", roleName);
        userInfo.put("access", access);
        resp.put("user", userInfo);
        return ResponseEntity.ok(resp);
    }

    // ------------------------------------------------------------------
    // Verify Google ID token qua tokeninfo API
    // ------------------------------------------------------------------
    private GoogleTokenInfo verifyGoogleToken(String idToken) {
        try {
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create(TOKENINFO_URL + idToken))
                    .GET()
                    .build();
            HttpResponse<String> response = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                log.warn("Google tokeninfo returned {}", response.statusCode());
                return null;
            }
            String json = response.body();
            String email = extractString(json, "email");
            String name  = extractString(json, "name");
            String aud   = extractString(json, "aud");
            return new GoogleTokenInfo(email, name, aud);
        } catch (Exception e) {
            log.error("Lỗi verify Google token: {}", e.getMessage());
            return null;
        }
    }

    private String extractString(String json, String key) {
        Pattern p = Pattern.compile("\"" + Pattern.quote(key) + "\"\\s*:\\s*\"([^\"]+)\"");
        Matcher m = p.matcher(json);
        return m.find() ? m.group(1) : null;
    }

    private record GoogleTokenInfo(String email, String name, String aud) {}

    private Map<String, Object> errorBody(String msg) {
        LinkedHashMap<String, Object> m = new LinkedHashMap<>();
        m.put("message", msg);
        m.put("success", false);
        return m;
    }
}
