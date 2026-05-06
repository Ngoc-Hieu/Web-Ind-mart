package Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.controller.administrator;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.bind.BindResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.controller.BaseController;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.dto.CouponDto;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.model.Coupon;
import Java34_BaiTapCuoiKhoa_NguyenNgocHieu.Javaweb34_BaiTapCuoiKhoa_NguyenNgocHieu.service.CouponService;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/admin/coupon")
public class AdminCouponController extends BaseController {
    @Autowired
    private CouponService couponService;

    @GetMapping({ "", "/" })
    public String list(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "4") int size,
            Model model) {

        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        Page<Coupon> couponPage = couponService.searchByKeyword(keyword, pageable);

        model.addAttribute("coupons", couponPage.getContent());
        model.addAttribute("couponPage", couponPage);
        model.addAttribute("keyword", keyword);
        model.addAttribute("page", page);
        model.addAttribute("size", size);

        return "administrator/coupon/pages-DanhSachCoupon";
    }

    // ===== FORM THÊM COUPON =====
    // @GetMapping("/add")
    // public String addForm(Model model) {
    // model.addAttribute("coupon", new Coupon());
    // model.addAttribute("pageTitle", "Thêm mã giảm giá");
    // return "administrator/coupon/pages-ThemCoupon";
    // }

    // @PostMapping("/add")
    // public String addSubmit(@ModelAttribute Coupon coupon,
    // RedirectAttributes redirectAttrs) {

    // // Validate
    // if (coupon.getCode() == null || coupon.getCode().trim().isEmpty()) {
    // redirectAttrs.addFlashAttribute("error", "Mã coupon không được để trống");
    // return "redirect:/admin/coupon/add";
    // }

    // String code = coupon.getCode().trim().toUpperCase();
    // coupon.setCode(code);

    // if (couponService.existsByCode(code)) {
    // redirectAttrs.addFlashAttribute("error", "Mã coupon '" + code + "' đã tồn
    // tại");
    // return "redirect:/admin/coupon/add";
    // }

    // if (coupon.getCreatedAt() == null) {
    // coupon.setCreatedAt(LocalDate.now());
    // }
    // if (coupon.getUsedCount() == null) {
    // coupon.setUsedCount(0);
    // }

    // couponService.save(coupon);
    // redirectAttrs.addFlashAttribute("success", "Thêm mã giảm giá thành công!");
    // return "redirect:/admin/coupon";
    // }
    @GetMapping("/add")
    public String showFormAdd(final Model model) {
        CouponDto couponDto = new CouponDto();
        couponDto.setStartDate(LocalDate.now());
        model.addAttribute("couponDto", couponDto);
        model.addAttribute("pageTitle", "Thêm mã giảm giá");
        return "administrator/coupon/pages-ThemCoupon";
    }

    @PostMapping("/add/save")
    public String saveAdd(final Model model,
            @Valid @ModelAttribute CouponDto couponDto,
            BindingResult result,
            RedirectAttributes redirectAttrs) {
        if (couponDto.getCode() == null || couponDto.getCode().trim().isEmpty()) {
            redirectAttrs.addFlashAttribute("error", "Mã coupon không được để trống");
            return "redirect:/admin/coupon/add";
        }

        if (couponService.existsByCode(couponDto.getCode().trim().toUpperCase())) {
            redirectAttrs.addFlashAttribute("error",
                    "Mã coupon '" + couponDto.getCode().trim().toUpperCase() + "' đã tồn tại");
            return "redirect:/admin/coupon/add";
        }

        if (couponDto.getCreatedAt() == null) {
            couponDto.setCreatedAt(LocalDate.now());
        }
        if (couponDto.getUsedCount() == null) {
            couponDto.setUsedCount(0);
        }

        couponService.create(couponDto);
        redirectAttrs.addFlashAttribute("success", "Thêm mã giảm giá thành công!");
        return "redirect:/admin/coupon";
    }

    @GetMapping("/delete")
    public String delete(@RequestParam Integer id) {
        if (id != null && id > 0)
            couponService.inactive(id);
        return "redirect:/admin/coupon";
    }

    @PostMapping("/toggle-status/{id}")
    @ResponseBody
    public java.util.Map<String, Object> toggleStatus(@PathVariable Integer id) {
        java.util.Map<String, Object> res = new java.util.HashMap<>();
        Optional<Coupon> opt = couponService.findById(id);
        if (opt.isEmpty()) {
            res.put("success", false);
            return res;
        }
        Coupon coupon = opt.get();
        coupon.setStatus(!coupon.getStatus());
        couponService.save(coupon);
        res.put("success", true);
        res.put("status", coupon.getStatus());
        return res;
    }

    @GetMapping("/edit")
    public String editForm(@RequestParam Integer id, Model model, RedirectAttributes redirectAttrs) {
        Optional<Coupon> opt = couponService.findById(id);
        Coupon coupon = couponService.findById(id).orElse(null);
        if (opt.isEmpty()) {
            redirectAttrs.addFlashAttribute("error", "Không tìm thấy mã giảm giá");
            return "redirect:/admin/coupon";
        }

        CouponDto couponDto = new CouponDto();
        couponDto.setCode(coupon.getCode());
        couponDto.setDiscountType(coupon.getDiscountType());
        couponDto.setDiscountValue(coupon.getDiscountValue());
        couponDto.setMinOrder(coupon.getMinOrder());
        couponDto.setMaxDiscount(coupon.getMaxDiscount());
        couponDto.setUsageLimit(coupon.getUsageLimit());
        couponDto.setUsedCount(coupon.getUsedCount());
        couponDto.setStartDate(coupon.getStartDate());
        couponDto.setEndDate(coupon.getEndDate());
        couponDto.setStatus(coupon.getStatus());
        couponDto.setDescription(coupon.getDescription());

        model.addAttribute("couponDto", couponDto);
        model.addAttribute("pageTitle", "Sửa mã giảm giá");
        model.addAttribute("coupon", coupon);
        return "administrator/coupon/pages-SuaCoupon";
    }

    @PostMapping("/edit/save")
    public String editSubmit(@RequestParam Integer id,
            final Model model,
            @Valid @ModelAttribute CouponDto couponDto,
            RedirectAttributes redirectAttrs) {

        Optional<Coupon> opt = couponService.findById(id);
        Coupon coupon = couponService.findById(id).orElse(null);
        if (opt.isEmpty()) {
            redirectAttrs.addFlashAttribute("error", "Không tìm thấy mã giảm giá");
            return "redirect:/admin/coupon";
        }

        String code = couponDto.getCode().trim().toUpperCase();
        if (couponService.existsByCodeAndIdNot(code, id)) {
            redirectAttrs.addFlashAttribute("error", "Mã coupon '" + code + "' đã được dùng");
            return "redirect:/admin/coupon/edit/" + id;
        }

        // Coupon existing = opt.get();
        // existing.setCode(code);
        // existing.setDiscountType(coupon.getDiscountType());
        // existing.setDiscountValue(coupon.getDiscountValue());
        // existing.setMinOrder(coupon.getMinOrder());
        // existing.setMaxDiscount(coupon.getMaxDiscount());
        // existing.setUsageLimit(coupon.getUsageLimit());
        // existing.setStartDate(coupon.getStartDate());
        // existing.setEndDate(coupon.getEndDate());
        // existing.setStatus(coupon.getStatus());
        // existing.setDescription(coupon.getDescription());

        // couponService.save(existing);

        couponService.update(id, couponDto);
        redirectAttrs.addFlashAttribute("success", "Cập nhật mã giảm giá thành công!");
        return "redirect:/admin/coupon";
    }

}
