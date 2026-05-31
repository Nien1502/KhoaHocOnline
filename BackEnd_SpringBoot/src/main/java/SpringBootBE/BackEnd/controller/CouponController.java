package SpringBootBE.BackEnd.controller;

import SpringBootBE.BackEnd.Service.CouponService;
import SpringBootBE.BackEnd.config.JwtTokenService;
import SpringBootBE.BackEnd.model.Coupon;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/coupons")
@CrossOrigin
@Transactional
public class CouponController {

    private final CouponService couponService;
    private final JwtTokenService jwtTokenService;

    public CouponController(CouponService couponService, JwtTokenService jwtTokenService) {
        this.couponService = couponService;
        this.jwtTokenService = jwtTokenService;
    }

    // ----------------------------------------------------------------
    // Public (authenticated) — validate coupon để xem mức giảm giá
    // ----------------------------------------------------------------

    @PostMapping("/validate")
    public ResponseEntity<?> validateCoupon(
            @RequestHeader(value = "Authorization", required = false) String auth,
            @RequestBody Map<String, Object> body) {

        JwtTokenService.AuthPrincipal principal = parsePrincipal(auth);
        if (principal == null) return unauthorized("Cần đăng nhập để áp mã giảm giá.");

        String code = body.getOrDefault("code", "").toString().trim();
        Object amountObj = body.get("amount");
        BigDecimal amount = BigDecimal.ZERO;
        if (amountObj != null) {
            try { amount = new BigDecimal(amountObj.toString()); } catch (Exception ignored) {}
        }

        try {
            Coupon coupon = couponService.validateCoupon(code, amount);
            BigDecimal finalAmount   = coupon.applyDiscount(amount);
            BigDecimal discountAmount = amount.subtract(finalAmount);

            LinkedHashMap<String, Object> resp = new LinkedHashMap<>();
            resp.put("valid", true);
            resp.put("code", coupon.getCode());
            resp.put("discountType", coupon.getDiscountType());
            resp.put("discountValue", coupon.getDiscountValue());
            resp.put("discountAmount", discountAmount);
            resp.put("finalAmount", finalAmount);
            resp.put("message", "Áp mã thành công! Giảm " + discountAmount.longValue() + " đ");
            return ResponseEntity.ok(resp);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(errorBody(e.getMessage()));
        }
    }

    // ----------------------------------------------------------------
    // Admin CRUD
    // ----------------------------------------------------------------

    @GetMapping
    public ResponseEntity<?> getAll(
            @RequestHeader(value = "Authorization", required = false) String auth) {
        JwtTokenService.AuthPrincipal principal = parsePrincipal(auth);
        if (principal == null) return unauthorized("Token không hợp lệ.");
        if (!principal.isAdmin()) return forbidden("Chỉ Admin mới được xem danh sách coupon.");
        return ResponseEntity.ok(couponService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(
            @RequestHeader(value = "Authorization", required = false) String auth,
            @PathVariable Integer id) {
        JwtTokenService.AuthPrincipal principal = parsePrincipal(auth);
        if (principal == null) return unauthorized("Token không hợp lệ.");
        if (!principal.isAdmin()) return forbidden("Chỉ Admin.");
        Coupon c = couponService.findById(id);
        return c != null ? ResponseEntity.ok(c) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<?> create(
            @RequestHeader(value = "Authorization", required = false) String auth,
            @Valid @RequestBody Coupon coupon) {
        JwtTokenService.AuthPrincipal principal = parsePrincipal(auth);
        if (principal == null) return unauthorized("Token không hợp lệ.");
        if (!principal.isAdmin()) return forbidden("Chỉ Admin mới được tạo coupon.");
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(couponService.save(coupon));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(errorBody(e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @RequestHeader(value = "Authorization", required = false) String auth,
            @PathVariable Integer id,
            @Valid @RequestBody Coupon coupon) {
        JwtTokenService.AuthPrincipal principal = parsePrincipal(auth);
        if (principal == null) return unauthorized("Token không hợp lệ.");
        if (!principal.isAdmin()) return forbidden("Chỉ Admin.");
        try {
            coupon.setId(id);
            return ResponseEntity.ok(couponService.update(coupon));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(errorBody(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(
            @RequestHeader(value = "Authorization", required = false) String auth,
            @PathVariable Integer id) {
        JwtTokenService.AuthPrincipal principal = parsePrincipal(auth);
        if (principal == null) return unauthorized("Token không hợp lệ.");
        if (!principal.isAdmin()) return forbidden("Chỉ Admin.");
        couponService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Đã xóa coupon."));
    }

    // ----------------------------------------------------------------
    // Helpers
    // ----------------------------------------------------------------

    private JwtTokenService.AuthPrincipal parsePrincipal(String auth) {
        try { return jwtTokenService.parseAuthorizationHeader(auth); }
        catch (Exception e) { return null; }
    }

    private ResponseEntity<Map<String, Object>> unauthorized(String msg) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorBody(msg));
    }

    private ResponseEntity<Map<String, Object>> forbidden(String msg) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorBody(msg));
    }

    private Map<String, Object> errorBody(String msg) {
        LinkedHashMap<String, Object> m = new LinkedHashMap<>();
        m.put("message", msg);
        m.put("success", false);
        return m;
    }
}
