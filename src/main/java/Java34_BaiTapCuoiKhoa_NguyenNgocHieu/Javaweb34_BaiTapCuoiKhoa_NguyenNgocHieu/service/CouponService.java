package Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.dto.CouponDto;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.Coupon;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.repository.CouponRepository;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service.CouponService.CouponResult;
import jakarta.validation.Valid;

@Service
public class CouponService {

    private final CouponRepository couponRepository;

    public CouponService(CouponRepository couponRepository) {
        this.couponRepository = couponRepository;
    }

    public Page<Coupon> searchByKeyword(String keyword, Pageable pageable) {
        String kw = (keyword == null || keyword.trim().isEmpty()) ? null : "%" + keyword.trim() + "%";
        return couponRepository.searchByKeyword(kw, pageable);
    }

    public List<Coupon> findAll() {
        return couponRepository.findAll();
    }

    public Optional<Coupon> findById(Integer id) {
        return couponRepository.findById(id);
    }
    public Coupon findByCode(String code){
        return couponRepository.findByCode(code).orElse(null);
    }
    @Transactional
    public Coupon save(Coupon coupon) {
        return couponRepository.save(coupon);
    }

    @Transactional
    public void deleteById(Integer id) {
        couponRepository.deleteById(id);
    }

    public boolean existsByCode(String code) {
        return couponRepository.existsByCode(code);
    }

    public boolean existsByCodeAndIdNot(String code, Integer id) {
        return couponRepository.existsByCodeAndIdNot(code, id);
    }

    public boolean existsByCodeAndStatusTrue(String code){
        return couponRepository.existsByCodeAndStatusTrue(code);
    }

    public static class CouponResult {
        private boolean valid;
        private String message;
        private BigDecimal discountAmount = BigDecimal.ZERO;
        private BigDecimal finalTotal;
        private Coupon coupon;

        public boolean isValid() {
            return valid;
        }

        public void setValid(boolean valid) {
            this.valid = valid;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public BigDecimal getDiscountAmount() {
            return discountAmount;
        }

        public void setDiscountAmount(BigDecimal v) {
            this.discountAmount = v;
        }

        public BigDecimal getFinalTotal() {
            return finalTotal;
        }

        public void setFinalTotal(BigDecimal finalTotal) {
            this.finalTotal = finalTotal;
        }

        public Coupon getCoupon() {
            return coupon;
        }

        public void setCoupon(Coupon coupon) {
            this.coupon = coupon;
        }
    }

    public List<Coupon> getActiveCoupons() {
        List<Coupon> all = couponRepository.findByStatusTrueOrderByIdDesc();
        LocalDate today = LocalDate.now();

        return all.stream().filter(c -> {

            if (c.getStartDate() != null && today.isBefore(c.getStartDate()))
                return false;

            if (c.getEndDate() != null && today.isAfter(c.getEndDate()))
                return false;

            if (c.getUsageLimit() != null && c.getUsedCount() >= c.getUsageLimit())
                return false;
            return true;
        }).toList();
    }

    public CouponResult applyCoupon(String code, BigDecimal orderTotal) {
        CouponResult result = new CouponResult();
        result.setFinalTotal(orderTotal);

        // ── 1. Kiểm tra input ──
        if (code == null || code.trim().isEmpty()) {
            result.setValid(false);
            result.setMessage("Vui lòng nhập mã giảm giá");
            return result;
        }

        // ── 2. Tìm coupon trong DB (bất kể status) ──
        Optional<Coupon> opt = couponRepository.findByCode(code.trim());
        if (opt.isEmpty()) {
            result.setValid(false);
            result.setMessage("Mã giảm giá không tồn tại");
            return result;
        }

        Coupon coupon = opt.get();

        // ── 3. Kiểm tra status (chỉ cho áp dụng khi status = true) ──
        if (coupon.getStatus() == null || !coupon.getStatus()) {
            result.setValid(false);
            result.setMessage("Mã giảm giá đã bị tắt hoặc không còn hiệu lực");
            return result;
        }

        // ── 4. Kiểm tra thời gian hiệu lực (thực hiện trong Java) ──
        LocalDate today = LocalDate.now();

        if (coupon.getStartDate() != null && today.isBefore(coupon.getStartDate())) {
            result.setValid(false);
            result.setMessage("Mã giảm giá chưa đến ngày áp dụng (từ "
                    + coupon.getStartDate() + ")");
            return result;
        }

        if (coupon.getEndDate() != null && today.isAfter(coupon.getEndDate())) {
            result.setValid(false);
            result.setMessage("Mã giảm giá đã hết hạn (hết ngày "
                    + coupon.getEndDate() + ")");
            return result;
        }

        // ── 5. Kiểm tra số lượt dùng còn lại ──
        if (coupon.getUsageLimit() != null && coupon.getUsedCount() >= coupon.getUsageLimit()) {
            result.setValid(false);
            result.setMessage("Mã giảm giá đã được sử dụng hết lượt");
            return result;
        }

        // ── 6. Kiểm tra đơn hàng tối thiểu ──
        BigDecimal minOrder = coupon.getMinOrder() != null ? coupon.getMinOrder() : BigDecimal.ZERO;
        if (orderTotal.compareTo(minOrder) < 0) {
            result.setValid(false);
            result.setMessage("Đơn hàng tối thiểu "
                    + String.format("%,.0f", minOrder)
                    + "đ để dùng mã này (đơn của bạn: "
                    + String.format("%,.0f", orderTotal) + "đ)");
            return result;
        }

        // ── 7. Tính số tiền giảm ──
        BigDecimal discount;
        if ("PERCENT".equalsIgnoreCase(coupon.getDiscountType())) {
            // Giảm theo %
            discount = orderTotal
                    .multiply(coupon.getDiscountValue())
                    .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);

            // Giới hạn giảm tối đa
            if (coupon.getMaxDiscount() != null
                    && discount.compareTo(coupon.getMaxDiscount()) > 0) {
                discount = coupon.getMaxDiscount().setScale(0, RoundingMode.HALF_UP);
            }
        } else {
            // Giảm cố định
            discount = coupon.getDiscountValue().setScale(0, RoundingMode.HALF_UP);
            if (discount.compareTo(orderTotal) > 0) {
                discount = orderTotal; // không giảm quá tổng đơn
            }
        }

        BigDecimal finalTotal = orderTotal.subtract(discount).max(BigDecimal.ZERO);

        result.setValid(true);
        result.setMessage("Áp dụng mã thành công! Giảm "
                + String.format("%,.0f", discount) + "đ");
        result.setDiscountAmount(discount);
        result.setFinalTotal(finalTotal);
        result.setCoupon(coupon);
        return result;
    }

    @Transactional
    public void incrementUsedCount(String code) {
        if (code == null || code.trim().isEmpty())
            return;

        Optional<Coupon> opt = couponRepository.findByCode(code.trim());
        if (opt.isEmpty())
            return;

        Coupon coupon = opt.get();

        int newCount = coupon.getUsedCount() + 1;
        coupon.setUsedCount(newCount);

        if (coupon.getUsageLimit() != null && newCount >= coupon.getUsageLimit()) {
            coupon.setStatus(false); 
        }

        couponRepository.save(coupon);
    }

    public Coupon create(CouponDto couponDto) {
        Coupon coupon = new Coupon();
        coupon.setCode(couponDto.getCode());
        coupon.setDiscountType(couponDto.getDiscountType());
        coupon.setDiscountValue(couponDto.getDiscountValue());
        coupon.setMinOrder(couponDto.getMinOrder());
        coupon.setMaxDiscount(couponDto.getMaxDiscount());
        coupon.setUsageLimit(couponDto.getUsageLimit());
        coupon.setUsedCount(couponDto.getUsedCount());
        coupon.setStartDate(couponDto.getStartDate());
        coupon.setEndDate(couponDto.getEndDate());
        coupon.setStatus(couponDto.getStatus());
        coupon.setDescription(couponDto.getDescription());
        coupon.setCreatedAt(LocalDate.now());
        return couponRepository.save(coupon);
    }

    public void inactive(Integer id) {
        Coupon coupon = couponRepository.findById(id).orElse(null);
        if ((coupon == null)) {
            return;
        }
        coupon.setStatus(false);
        couponRepository.save(coupon);
    }

    public Coupon update(Integer id, CouponDto couponDto) {
        Coupon coupon = couponRepository.findById(id).orElse(null);
        if (coupon == null)
            return null;

        coupon.setCode(couponDto.getCode().trim().toUpperCase());
        coupon.setDiscountType(couponDto.getDiscountType());
        coupon.setDiscountValue(couponDto.getDiscountValue());
        coupon.setMinOrder(couponDto.getMinOrder());
        coupon.setMaxDiscount(couponDto.getMaxDiscount());
        coupon.setUsageLimit(couponDto.getUsageLimit());
        coupon.setStartDate(couponDto.getStartDate());
        coupon.setEndDate(couponDto.getEndDate());
        coupon.setStatus(couponDto.getStatus());
        coupon.setDescription(couponDto.getDescription());

        return couponRepository.save(coupon);

    }

    /**
     * Tự động tắt (status = false) các coupon đã hết hạn.
     * Chạy mỗi ngày lúc 00:05 AM.
     */
    @Scheduled(cron = "0 5 0 * * *")
    @Transactional
    public void autoDisableExpiredCoupons() {
        LocalDate today = LocalDate.now();
        List<Coupon> activeCoupons = couponRepository.findByStatusTrueOrderByIdDesc();
        for (Coupon c : activeCoupons) {
            boolean expired = c.getEndDate() != null && today.isAfter(c.getEndDate());
            boolean usedUp = c.getUsageLimit() != null && c.getUsedCount() >= c.getUsageLimit();
            if (expired || usedUp) {
                c.setStatus(false);
                couponRepository.save(c);
            }
        }
    }
}