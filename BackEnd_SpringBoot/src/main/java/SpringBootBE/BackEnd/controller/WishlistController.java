package SpringBootBE.BackEnd.controller;

import SpringBootBE.BackEnd.Service.WishlistService;
import SpringBootBE.BackEnd.config.JwtTokenService;
import SpringBootBE.BackEnd.model.Wishlist;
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
@RequestMapping("/api/wishlists")
@CrossOrigin
@Transactional
public class WishlistController {

    private final WishlistService wishlistService;
    private final JwtTokenService jwtTokenService;

    public WishlistController(WishlistService wishlistService,
                              JwtTokenService jwtTokenService) {
        this.wishlistService = wishlistService;
        this.jwtTokenService = jwtTokenService;
    }

    @GetMapping
    public ResponseEntity<?> getAllWishlists(@RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        JwtTokenService.AuthPrincipal authPrincipal = requireAuthenticatedUser(authorizationHeader);
        if (authPrincipal == null) {
            return unauthorized("Token không hợp lệ hoặc đã hết hạn.");
        }
        if (!authPrincipal.isAdmin()) {
            return forbidden("Chỉ Admin được xem toàn bộ wishlist.");
        }
        return ResponseEntity.ok(wishlistService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getWishlistById(@RequestHeader(value = "Authorization", required = false) String authorizationHeader,
                                             @PathVariable Integer id) {
        JwtTokenService.AuthPrincipal authPrincipal = requireAuthenticatedUser(authorizationHeader);
        if (authPrincipal == null) {
            return unauthorized("Token không hợp lệ hoặc đã hết hạn.");
        }
        Wishlist wishlist = wishlistService.findById(id);
        if (wishlist == null) {
            return ResponseEntity.notFound().build();
        }
        if (!canAccessWishlist(authPrincipal, wishlist)) {
            return forbidden("Bạn không có quyền xem wishlist này.");
        }
        return ResponseEntity.ok(wishlist);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getWishlistsByUser(@RequestHeader(value = "Authorization", required = false) String authorizationHeader,
                                                @PathVariable Integer userId) {
        JwtTokenService.AuthPrincipal authPrincipal = requireAuthenticatedUser(authorizationHeader);
        if (authPrincipal == null) {
            return unauthorized("Token không hợp lệ hoặc đã hết hạn.");
        }
        if (!authPrincipal.isAdmin() && !Objects.equals(authPrincipal.userId(), userId)) {
            return forbidden("Bạn chỉ được xem wishlist của chính mình.");
        }
        return ResponseEntity.ok(wishlistService.findByUserId(userId));
    }

    @GetMapping("/course/{courseId}")
    public ResponseEntity<?> getWishlistsByCourse(@RequestHeader(value = "Authorization", required = false) String authorizationHeader,
                                                  @PathVariable Integer courseId) {
        JwtTokenService.AuthPrincipal authPrincipal = requireAuthenticatedUser(authorizationHeader);
        if (authPrincipal == null) {
            return unauthorized("Token không hợp lệ hoặc đã hết hạn.");
        }
        if (!authPrincipal.isAdmin()) {
            return forbidden("Chỉ Admin được xem wishlist theo khóa học.");
        }
        return ResponseEntity.ok(wishlistService.findByCourseId(courseId));
    }

    @GetMapping("/user/{userId}/course/{courseId}")
    public ResponseEntity<?> getWishlistByUserAndCourse(@RequestHeader(value = "Authorization", required = false) String authorizationHeader,
                                                        @PathVariable Integer userId,
                                                        @PathVariable Integer courseId) {
        JwtTokenService.AuthPrincipal authPrincipal = requireAuthenticatedUser(authorizationHeader);
        if (authPrincipal == null) {
            return unauthorized("Token không hợp lệ hoặc đã hết hạn.");
        }
        if (!authPrincipal.isAdmin() && !Objects.equals(authPrincipal.userId(), userId)) {
            return forbidden("Bạn chỉ được xem wishlist của chính mình.");
        }
        Wishlist wishlist = wishlistService.findByUserIdAndCourseId(userId, courseId);
        return wishlist != null ? ResponseEntity.ok(wishlist) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<?> createWishlist(@RequestHeader(value = "Authorization", required = false) String authorizationHeader,
                                            @Valid @RequestBody Wishlist wishlist) {
        JwtTokenService.AuthPrincipal authPrincipal = requireAuthenticatedUser(authorizationHeader);
        if (authPrincipal == null) {
            return unauthorized("Token không hợp lệ hoặc đã hết hạn.");
        }

        Integer userId = wishlist != null && wishlist.getUser() != null ? wishlist.getUser().getId() : null;
        Integer courseId = wishlist != null && wishlist.getCourse() != null ? wishlist.getCourse().getId() : null;
        if (userId == null || courseId == null) {
            return badRequest("Wishlist phải có userId và courseId hợp lệ.");
        }
        if (!authPrincipal.isAdmin() && !Objects.equals(authPrincipal.userId(), userId)) {
            return forbidden("Bạn không thể tạo wishlist cho người dùng khác.");
        }

        Wishlist existingWishlist = wishlistService.findByUserIdAndCourseId(userId, courseId);
        if (existingWishlist != null) {
            return conflict("Khóa học đã tồn tại trong danh sách yêu thích.");
        }

        return ResponseEntity.ok(wishlistService.save(wishlist));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateWishlist(@RequestHeader(value = "Authorization", required = false) String authorizationHeader,
                                            @PathVariable Integer id,
                                            @Valid @RequestBody Wishlist wishlist) {
        JwtTokenService.AuthPrincipal authPrincipal = requireAuthenticatedUser(authorizationHeader);
        if (authPrincipal == null) {
            return unauthorized("Token không hợp lệ hoặc đã hết hạn.");
        }
        Wishlist existingWishlist = wishlistService.findById(id);
        if (existingWishlist == null) {
            return ResponseEntity.notFound().build();
        }
        if (!canAccessWishlist(authPrincipal, existingWishlist)) {
            return forbidden("Bạn không có quyền cập nhật wishlist này.");
        }

        if (wishlist.getUser() == null) {
            wishlist.setUser(existingWishlist.getUser());
        }
        if (wishlist.getCourse() == null) {
            wishlist.setCourse(existingWishlist.getCourse());
        }

        Integer userId = wishlist.getUser() != null ? wishlist.getUser().getId() : null;
        Integer courseId = wishlist.getCourse() != null ? wishlist.getCourse().getId() : null;
        if (userId == null || courseId == null) {
            return badRequest("Wishlist phải có userId và courseId hợp lệ.");
        }
        if (!authPrincipal.isAdmin() && !Objects.equals(authPrincipal.userId(), userId)) {
            return forbidden("Bạn không thể chuyển wishlist sang người dùng khác.");
        }

        Wishlist duplicatedWishlist = wishlistService.findByUserIdAndCourseId(userId, courseId);
        if (duplicatedWishlist != null && !Objects.equals(duplicatedWishlist.getId(), id)) {
            return conflict("Khóa học đã tồn tại trong danh sách yêu thích.");
        }

        wishlist.setId(id);
        return ResponseEntity.ok(wishlistService.update(wishlist));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteWishlist(@RequestHeader(value = "Authorization", required = false) String authorizationHeader,
                                            @PathVariable Integer id) {
        JwtTokenService.AuthPrincipal authPrincipal = requireAuthenticatedUser(authorizationHeader);
        if (authPrincipal == null) {
            return unauthorized("Token không hợp lệ hoặc đã hết hạn.");
        }
        Wishlist existingWishlist = wishlistService.findById(id);
        if (existingWishlist == null) {
            return ResponseEntity.notFound().build();
        }
        if (!canAccessWishlist(authPrincipal, existingWishlist)) {
            return forbidden("Bạn không có quyền xóa wishlist này.");
        }
        wishlistService.delete(id);
        return ResponseEntity.ok().build();
    }

    private boolean canAccessWishlist(JwtTokenService.AuthPrincipal authPrincipal, Wishlist wishlist) {
        if (authPrincipal.isAdmin()) {
            return true;
        }
        Integer ownerId = wishlist != null && wishlist.getUser() != null ? wishlist.getUser().getId() : null;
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

    private ResponseEntity<Map<String, Object>> conflict(String message) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorBody(message));
    }

    private Map<String, Object> errorBody(String message) {
        LinkedHashMap<String, Object> body = new LinkedHashMap<>();
        body.put("message", message);
        body.put("success", false);
        return body;
    }
}
