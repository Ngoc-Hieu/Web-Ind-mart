package Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.controller.customer;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.controller.BaseController;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service.CouponService;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service.CouponService.CouponResult;


@Controller
public class CouponController extends BaseController {

    @Autowired
    private CouponService couponService;

    
    @PostMapping("/coupon/apply")
    @ResponseBody
    public Map<String, Object> applyCoupon(
            @RequestParam String code,
            @RequestParam BigDecimal orderTotal) {

        Map<String, Object> res = new HashMap<>();

        CouponResult result = couponService.applyCoupon(code, orderTotal);

        res.put("valid", result.isValid());
        res.put("message", result.getMessage());
        res.put("discountAmount", result.getDiscountAmount());
        res.put("finalTotal", result.getFinalTotal());

        return res;
    }
}