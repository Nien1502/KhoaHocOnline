package SpringBootBE.BackEnd.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "coupons")
@NoArgsConstructor
@AllArgsConstructor
public class Coupon {

    public enum DiscountType { PERCENT, FIXED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "CouponID")
    private Integer id;

    @Column(name = "code", unique = true, nullable = false, length = 50)
    @NotBlank
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(name = "discountType", nullable = false)
    @NotNull
    private DiscountType discountType;

    /** Giá trị giảm: % nếu PERCENT, số tiền cố định nếu FIXED */
    @Column(name = "discountValue", nullable = false)
    @NotNull
    @Positive
    private BigDecimal discountValue;

    /** Số lần sử dụng tối đa; null = không giới hạn */
    @Column(name = "maxUses")
    private Integer maxUses;

    @Column(name = "usedCount", nullable = false)
    private Integer usedCount = 0;

    /** Ngày hết hạn; null = không hết hạn */
    @Column(name = "expiresAt")
    private LocalDateTime expiresAt;

    @Column(name = "isActive", nullable = false)
    private Boolean isActive = true;

    @Column(name = "createdAt")
    private LocalDateTime createdAt;

    @PrePersist
    void applyDefaults() {
        if (usedCount == null) usedCount = 0;
        if (isActive == null) isActive = true;
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (code != null) code = code.trim().toUpperCase();
    }

    // ---- Business logic ----

    /** Kiểm tra coupon có hợp lệ không (active, chưa hết hạn, chưa đạt giới hạn) */
    public boolean isValid() {
        if (!Boolean.TRUE.equals(isActive)) return false;
        if (expiresAt != null && LocalDateTime.now().isAfter(expiresAt)) return false;
        if (maxUses != null && usedCount != null && usedCount >= maxUses) return false;
        return true;
    }

    /** Tính số tiền sau khi áp dụng coupon */
    public BigDecimal applyDiscount(BigDecimal originalAmount) {
        if (originalAmount == null || originalAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        if (discountType == DiscountType.PERCENT) {
            // Giảm theo %: clamp [0, 100]
            BigDecimal pct = discountValue.min(new BigDecimal("100")).max(BigDecimal.ZERO);
            BigDecimal discount = originalAmount.multiply(pct).divide(new BigDecimal("100"), 0, RoundingMode.HALF_UP);
            return originalAmount.subtract(discount).max(BigDecimal.ZERO);
        } else {
            // Giảm số tiền cố định
            return originalAmount.subtract(discountValue).max(BigDecimal.ZERO);
        }
    }

    /** Tính số tiền được giảm */
    public BigDecimal getDiscountAmount(BigDecimal originalAmount) {
        if (originalAmount == null || originalAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        return originalAmount.subtract(applyDiscount(originalAmount));
    }
}
