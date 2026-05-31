package SpringBootBE.BackEnd.Service;

import SpringBootBE.BackEnd.model.Coupon;
import SpringBootBE.BackEnd.repository.CouponRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class CouponServiceImpl implements CouponService {

    private final CouponRepository couponRepository;

    public CouponServiceImpl(CouponRepository couponRepository) {
        this.couponRepository = couponRepository;
    }

    @Override
    public List<Coupon> findAll() {
        return couponRepository.findAll();
    }

    @Override
    public Coupon findById(Integer id) {
        return couponRepository.findById(id).orElse(null);
    }

    @Override
    public Coupon findByCode(String code) {
        if (code == null || code.isBlank()) return null;
        return couponRepository.findByCodeIgnoreCase(code.trim()).orElse(null);
    }

    @Override
    public Coupon validateCoupon(String code, BigDecimal originalAmount) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Mã coupon không được để trống.");
        }
        Coupon coupon = couponRepository.findByCodeIgnoreCase(code.trim())
                .orElseThrow(() -> new IllegalArgumentException("Mã coupon không tồn tại: " + code));
        if (!coupon.isValid()) {
            throw new IllegalArgumentException("Mã coupon đã hết hạn hoặc không còn hiệu lực: " + code);
        }
        return coupon;
    }

    @Override
    public BigDecimal applyDiscount(String code, BigDecimal originalAmount) {
        if (code == null || code.isBlank()) return originalAmount;
        Coupon coupon = validateCoupon(code, originalAmount);
        return coupon.applyDiscount(originalAmount);
    }

    @Override
    public Coupon save(Coupon coupon) {
        if (coupon == null) throw new IllegalArgumentException("Coupon không được null.");
        if (couponRepository.existsByCodeIgnoreCase(coupon.getCode())) {
            throw new IllegalArgumentException("Mã coupon đã tồn tại: " + coupon.getCode());
        }
        return couponRepository.save(coupon);
    }

    @Override
    public Coupon update(Coupon coupon) {
        if (coupon == null || coupon.getId() == null) {
            throw new IllegalArgumentException("Coupon hoặc ID không hợp lệ.");
        }
        if (!couponRepository.existsById(coupon.getId())) {
            throw new IllegalArgumentException("Không tìm thấy coupon ID: " + coupon.getId());
        }
        return couponRepository.save(coupon);
    }

    @Override
    public void delete(Integer id) {
        couponRepository.deleteById(id);
    }

    @Override
    public void incrementUsedCount(String code) {
        if (code == null || code.isBlank()) return;
        couponRepository.findByCodeIgnoreCase(code.trim()).ifPresent(coupon -> {
            coupon.setUsedCount(coupon.getUsedCount() == null ? 1 : coupon.getUsedCount() + 1);
            couponRepository.save(coupon);
        });
    }
}
