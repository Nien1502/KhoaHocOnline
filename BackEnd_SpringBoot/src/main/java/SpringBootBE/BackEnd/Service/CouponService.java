package SpringBootBE.BackEnd.Service;

import SpringBootBE.BackEnd.model.Coupon;

import java.math.BigDecimal;
import java.util.List;

public interface CouponService {

    List<Coupon> findAll();

    Coupon findById(Integer id);

    Coupon findByCode(String code);

    /** Validate coupon và trả về coupon nếu hợp lệ, ném exception nếu không */
    Coupon validateCoupon(String code, BigDecimal originalAmount);

    /** Tính giá sau giảm (không cập nhật DB) */
    BigDecimal applyDiscount(String code, BigDecimal originalAmount);

    Coupon save(Coupon coupon);

    Coupon update(Coupon coupon);

    void delete(Integer id);

    /** Tăng usedCount sau khi thanh toán thành công */
    void incrementUsedCount(String code);
}
